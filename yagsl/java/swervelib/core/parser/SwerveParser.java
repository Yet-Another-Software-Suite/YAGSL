package swervelib.core.parser;

import static org.wpilib.units.Units.Amps;
import static org.wpilib.units.Units.Degrees;
import static org.wpilib.units.Units.Inches;
import static org.wpilib.units.Units.KilogramSquareMeters;
import static org.wpilib.units.Units.MetersPerSecond;
import static org.wpilib.units.Units.Millisecond;
import static org.wpilib.units.Units.Radians;
import static org.wpilib.units.Units.RadiansPerSecond;
import static org.wpilib.units.Units.Rotations;
import static org.wpilib.units.Units.RotationsPerSecond;
import static org.wpilib.units.Units.Seconds;

import org.wpilib.util.Pair;
import org.wpilib.math.controller.SimpleMotorFeedforward;
import org.wpilib.math.geometry.Rotation3d;
import org.wpilib.units.measure.Angle;
import org.wpilib.units.measure.LinearVelocity;
import org.wpilib.framework.RobotBase;
import io.avaje.jsonb.Jsonb;
import java.io.File;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.util.Arrays;
import java.util.HashMap;
import java.util.Locale;
import java.util.function.Supplier;
import swervelib.core.parser.json.ADRCLoopJson;
import swervelib.core.parser.json.ADRCPropertiesJson;
import swervelib.core.parser.json.DeviceJson.VENDOR;
import swervelib.core.parser.json.ModuleJson;
import swervelib.core.parser.json.PIDFPropertiesJson;
import swervelib.core.parser.json.PhysicalPropertiesJson;
import swervelib.core.parser.json.SwerveDriveJson;
import swervelib.core.parser.json.modules.AngleGearingJson;
import swervelib.core.parser.json.modules.DriveGearingJson;
import yams.core.gearing.GearBox;
import yams.core.math.ADRCConfig;
import yams.core.mechanisms.config.SwerveDriveConfig;
import yams.core.mechanisms.config.SwerveModuleConfig;
import yams.core.mechanisms.config.enums.GyroAxis;
import yams.core.mechanisms.swerve.SwerveDrive;
import yams.core.mechanisms.swerve.SwerveModule;
import yams.core.motorcontrollers.SmartMotorController;
import yams.core.motorcontrollers.SmartMotorControllerConfig;
import yams.core.motorcontrollers.enums.ControlMode;
import yams.core.motorcontrollers.enums.MotorMode;
import yams.core.telemetry.enums.TelemetryVerbosity;
import yams.core.telemetry.SmartMotorControllerTelemetry;
import yams.core.telemetry.SmartMotorControllerTelemetryConfig;
import yams.core.telemetry.SwerveDriveTelemetryConfig;
import yams.core.telemetry.SwerveModuleTelemetryConfig;

/**
 * Helper class used to parse the JSON directory with specified configuration options.
 *
 * <p>This class is command-framework agnostic. Robot code should use {@code swervelib.commands2.SwerveParser} or
 * {@code swervelib.commands3.SwerveParser} to create a {@code SwerveDrive} bound to its command framework.
 */
public class SwerveParser {

  /**
   * Module number mapped to the JSON name.
   */
  private static final HashMap<String, Integer> moduleConfigs = new HashMap<>();
  /** The DataLog name of a drive given only a telemetry verbosity, with withTelemetry(name, verbosity). */
  public static final String SHORT_FORM_DATALOG_NAME = "Swerve";
  /**
   * JSON reader. Uses the adapters avaje-jsonb generates for the {@code @Json} classes at compile time.
   */
  private static final Jsonb JSONB = Jsonb.builder().build();
  /**
   * JSON reader for {@code modules/adrcproperties.json}. Unlike {@link #JSONB}, which ignores
   * properties a type doesn't have, this one refuses them: a misspelled field in the file that holds
   * every loop's ADRC settings, {@code settlngTime} for {@code settlingTime} say, would otherwise
   * tune nothing in silence. The {@code $schema} key is a property of {@link ADRCPropertiesJson}, so
   * it passes like any other.
   */
  private static final Jsonb STRICT_JSONB = Jsonb.builder().failOnUnknown(true).build();
  /**
   * Parsed swervedrive.json
   */
  public static SwerveDriveJson swerveDriveJson;
  /**
   * Parsed modules/pidfproperties.json
   */
  public static PIDFPropertiesJson pidfPropertiesJson;
  /**
   * Parsed modules/adrcproperties.json, or {@code null} when the directory has no ADRC settings and
   * every loop keeps the PID and feedforward gains from {@link #pidfPropertiesJson}.
   */
  public static ADRCPropertiesJson adrcPropertiesJson;
  /**
   * Parsed modules/physicalproperties.json
   */
  public static PhysicalPropertiesJson physicalPropertiesJson;
  /**
   * Array holding the module jsons given in {@link SwerveDriveJson}.
   */
  public static ModuleJson[] moduleJsons;

  /**
   * Construct a swerve parser.
   */
  public SwerveParser() {
  }

  /**
   * Read a swerve configuration directory into {@link #swerveDriveJson}, {@link #pidfPropertiesJson},
   * {@link #physicalPropertiesJson} and {@link #moduleJsons}. Robot code doesn't call this: the command framework's
   * {@code SwerveParser.createSwerveDrive(directory, config)} reads the directory itself. Package-private so the parser
   * tests can check what was read.
   *
   * @param directory Directory holding {@code swervedrive.json} and its {@code modules} folder.
   * @throws UncheckedIOException if the directory or any of its configuration files can't be read.
   */
  static void parse(File directory) {
    checkDirectory(directory);
    try {
      swerveDriveJson = readJson(new File(directory, "swervedrive.json"), SwerveDriveJson.class);
      var pidfFile = new File(directory, "modules/pidfproperties.json");
      var simPidfFile = new File(directory, "modules/pidfproperties_sim.json");
      if (simPidfFile.exists() && RobotBase.isSimulation()) {
        pidfFile = simPidfFile;
      }
      pidfPropertiesJson = readJson(pidfFile, PIDFPropertiesJson.class);
      // Optional: a loop with a section here runs ADRC instead of the PID and feedforward gains.
      // This is the one config file whose unknown fields are refused, not ignored: see
      // readAdrcProperties.
      var adrcFile = new File(directory, "modules/adrcproperties.json");
      adrcPropertiesJson = adrcFile.exists() ? readAdrcProperties(adrcFile) : null;
      physicalPropertiesJson = readJson(new File(directory, "modules/physicalproperties.json"),
          PhysicalPropertiesJson.class);
      moduleJsons = new ModuleJson[swerveDriveJson.modules.length];
      for (int i = 0; i < moduleJsons.length; i++) {
        moduleConfigs.put(swerveDriveJson.modules[i], i);
        File moduleFile = new File(directory, "modules/" + swerveDriveJson.modules[i]);
        assert moduleFile.exists();
        moduleJsons[i] = readJson(moduleFile, ModuleJson.class);
      }
    } catch (IOException e) {
      throw new UncheckedIOException("Failed to parse swerve directory: " + directory, e);
    }
  }

  /**
   * Read a JSON file into the given type with WPILib's JSON library (avaje-jsonb). Properties in the file that the
   * type doesn't have (e.g. {@code $schema}) are ignored.
   *
   * @param file JSON file to read.
   * @param type Type to read the file into.
   * @param <T>  Type to read the file into.
   * @return Parsed file.
   * @throws IOException If the file can't be read.
   */
  public static <T> T readJson(File file, Class<T> type) throws IOException {
    return JSONB.type(type).fromJson(Files.readString(file.toPath()));
  }

  /**
   * Read the optional {@code modules/adrcproperties.json}, refusing properties no loop section has,
   * where {@link #readJson} ignores them. Every other config file keeps a field it doesn't know,
   * because a field left over from an older config is harmless there. Here an unknown field is a
   * misspelling YAGSL can't guess at: {@code settlngTime} would leave the loop at the default
   * settling time with no error, so the file fails to parse instead, naming the property.
   * Package-private so the parser tests can check what was read.
   *
   * @param file The {@code adrcproperties.json} file to read.
   * @return The parsed settings.
   * @throws IOException If the file can't be read.
   * @throws IllegalArgumentException If the file has a property this type doesn't have.
   */
  static ADRCPropertiesJson readAdrcProperties(File file) throws IOException {
    try {
      return STRICT_JSONB.type(ADRCPropertiesJson.class).fromJson(Files.readString(file.toPath()));
    } catch (RuntimeException e) {
      throw new IllegalArgumentException("adrcproperties.json: " + e.getMessage(), e);
    }
  }

  /**
   * Check directory structure.
   *
   * @param directory JSON Configuration Directory
   */
  private static void checkDirectory(File directory) {
    assert new File(directory, "swervedrive.json").exists();
    assert new File(directory, "modules").exists() && new File(directory, "modules").isDirectory();
    assert new File(directory, "modules/pidfproperties.json").exists();
    assert new File(directory, "modules/physicalproperties.json").exists();
  }

  /**
   * Read the JSON configuration in a directory, build the {@link SwerveModule}s and gyro from it and apply them to the
   * given {@link SwerveDriveConfig}. The gyro and absolute encoder objects go to YAMS along with them, so
   * {@code SwerveDrive.getGyro()} and {@code SwerveModule.getAbsoluteEncoder()} return them. The command-framework
   * specific parsers create the {@code SwerveDrive} from the configured {@link SwerveDriveConfig} afterwards.
   *
   * @param directory           Directory holding {@code swervedrive.json} and its {@code modules} folder.
   * @param swerveDriveConfig   {@link SwerveDriveConfig} to apply the modules, gyro, etc. to.
   * @param motorConfigSupplier Creates a new, empty {@link SmartMotorControllerConfig} bound to the swerve drive's
   *                            command-framework owner (Subsystem or Mechanism).
   * @param <C>                 {@link SmartMotorControllerConfig} type of the command framework.
   * @throws UncheckedIOException if the directory or any of its configuration files can't be read.
   */
  protected static <C extends SmartMotorControllerConfig<C>> void buildSwerveDrive(
      File directory, SwerveDriveConfig<?> swerveDriveConfig, Supplier<C> motorConfigSupplier) {
    buildSwerveDrive(directory, swerveDriveConfig, motorConfigSupplier, motorConfigSupplier);
  }

  /**
   * {@link #buildSwerveDrive(File, SwerveDriveConfig, Supplier)}, starting the drive and azimuth motor configs from
   * separate suppliers, such as copies of a base config. The JSON's settings (inversion, gearing, gains, current
   * limits, idle mode, wrapping and telemetry) are applied on top of what each supplied config already sets.
   *
   * @param directory                  Directory holding {@code swervedrive.json} and its {@code modules} folder.
   * @param swerveDriveConfig          {@link SwerveDriveConfig} to apply the modules, gyro, etc. to.
   * @param driveMotorConfigSupplier   Creates the config each drive motor starts from, bound to the swerve drive's
   *                                   command-framework owner (Subsystem or Mechanism).
   * @param azimuthMotorConfigSupplier Creates the config each azimuth motor starts from, bound to the same owner.
   * @param <C>                        {@link SmartMotorControllerConfig} type of the command framework.
   * @throws UncheckedIOException if the directory or any of its configuration files can't be read.
   */
  protected static <C extends SmartMotorControllerConfig<C>> void buildSwerveDrive(
      File directory, SwerveDriveConfig<?> swerveDriveConfig, Supplier<C> driveMotorConfigSupplier,
      Supplier<C> azimuthMotorConfigSupplier) {
    parse(directory);
    // withTelemetry(name, verbosity), the short form, gives the modules that verbosity and logs the whole drive, its
    // modules and motors to the DataLog under "Swerve", as withTelemetry(name, new SwerveDriveTelemetryConfig(verbosity)
    // .withDataLogName("Swerve")) does. Converted before the modules are built, so they get their DataLog names too.
    TelemetryVerbosity moduleVerbosity = swerveDriveConfig.getTelemetryVerbosity().orElse(TelemetryVerbosity.LOW);
    if (swerveDriveConfig.getSwerveDriveTelemetryConfig().isEmpty() && swerveDriveConfig.getTelemetryVerbosity().isPresent())
    {
      swerveDriveConfig.withTelemetry(swerveDriveConfig.getTelemetryName(),
                                      new SwerveDriveTelemetryConfig(moduleVerbosity).withDataLogName(SHORT_FORM_DATALOG_NAME));
    }
    SwerveModule[] modules = new SwerveModule[swerveDriveJson.modules.length];
    LinearVelocity maxModuleSpeed = null;

    for (int i = 0; i < modules.length; i++) {
      ModuleJson moduleJson = moduleJsons[i];

      ModuleGearings gearings = resolveGearings(moduleJson);

      ADRCLoopJson driveAdrc = adrcPropertiesJson == null ? null : adrcPropertiesJson.drive;
      ADRCLoopJson azimuthAdrc = adrcPropertiesJson == null ? null : adrcPropertiesJson.angle;

      C driveConfig = createDriveMotorConfig(driveMotorConfigSupplier.get(), swerveDriveConfig, moduleJson, gearings.drive, i, driveAdrc);

      C azimuthConfig = createAzimuthMotorConfig(azimuthMotorConfigSupplier.get(), swerveDriveConfig, moduleJson,
          gearings.azimuth, i, azimuthAdrc);

      ModuleHardware hardware = createModuleHardware(moduleJson, azimuthConfig, driveConfig, swerveDriveConfig);

      // Desaturate towards the slowest module so every module can reach its commanded speed.
      LinearVelocity moduleMaxSpeed = calculateMaxModuleSpeed(driveConfig, hardware.driveMotorController);
      if (maxModuleSpeed == null || moduleMaxSpeed.lt(maxModuleSpeed)) {
        maxModuleSpeed = moduleMaxSpeed;
      }

      // Automatic theorhetical feedforward for drive motors. A drive motor running ADRC gets
      // neither the feedforward nor the motor's own: ADRC's observer estimates the disturbance
      // feedforward models, so keeping both would double-count the plant gain.
      if ((pidfPropertiesJson.drive.v) == 0 && driveAdrc == null) {
        var sff = new SimpleMotorFeedforward(
            pidfPropertiesJson.drive.s,
            12.0 / driveConfig.convertToMechanism(moduleMaxSpeed)
                .in(RotationsPerSecond),
            pidfPropertiesJson.drive.a);
        driveConfig.withFeedforward(sff);
        hardware.driveMotorController.setFeedforward(sff.getKs(), sff.getKv(), sff.getKa(), 0);
      }

      modules[i] = createSwerveModule(
          moduleJson,
          hardware,
          i,
          swerveDriveConfig,
          moduleVerbosity);
    }

    configureSwerveDrive(
        swerveDriveConfig,
        modules,
        maxModuleSpeed);
  }

  /**
   * Get a module's drive and azimuth gearing: the module's own gearing where it sets a gear ratio, otherwise the shared
   * gearing from {@code physicalproperties.json}.
   *
   * @param moduleJson Module to get the gearing of.
   * @return The module's drive and azimuth gearing.
   */
  static ModuleGearings resolveGearings(ModuleJson moduleJson) {
    var driveGearing = physicalPropertiesJson.gearing.drive;
    var azimuthGearing = physicalPropertiesJson.gearing.angle;

    if (moduleJson.gearing.drive.gearRatio != 0) {
      if (moduleJson.gearing.drive.diameter != 0) {
        driveGearing = moduleJson.gearing.drive;
      } else {
        // A module that only overrides the gear ratio keeps the shared wheel diameter.
        var moduleDriveGearing = new DriveGearingJson();
        moduleDriveGearing.gearRatio = moduleJson.gearing.drive.gearRatio;
        moduleDriveGearing.diameter = physicalPropertiesJson.gearing.drive.diameter;
        driveGearing = moduleDriveGearing;
      }
    }

    if (moduleJson.gearing.angle.gearRatio != 0) {
      azimuthGearing = moduleJson.gearing.angle;
    }

    return new ModuleGearings(driveGearing, azimuthGearing);
  }

  private static <C extends SmartMotorControllerConfig<C>> C createDriveMotorConfig(
      C motorConfig,
      SwerveDriveConfig<?> swerveDriveConfig,
      ModuleJson moduleJson,
      DriveGearingJson driveGearing,
      int moduleIndex,
      ADRCLoopJson adrc) {
    SmartMotorControllerTelemetryConfig driveTelemetryConfig = new SmartMotorControllerTelemetryConfig()
        .withCustom(SmartMotorControllerTelemetry.BooleanTelemetryField.SimpleMotorFeedForward, false)
        .withCustom(new SmartMotorControllerTelemetry.DoubleTelemetryField[]{
            SmartMotorControllerTelemetry.DoubleTelemetryField.StatorCurrent,
            SmartMotorControllerTelemetry.DoubleTelemetryField.SupplyCurrent,
            SmartMotorControllerTelemetry.DoubleTelemetryField.MeasurementPosition,
            SmartMotorControllerTelemetry.DoubleTelemetryField.MeasurementVelocity,
            // For the config generator's Auto gains: the wheel's rotations per second, which the gains are
            // per, how often the closed loop runs, and how late the velocity is measured.
            SmartMotorControllerTelemetry.DoubleTelemetryField.MechanismVelocity,
            SmartMotorControllerTelemetry.DoubleTelemetryField.ClosedLoopPeriod,
            SmartMotorControllerTelemetry.DoubleTelemetryField.VelocityMeasurementDelay
        }, true);
    swerveDriveConfig.getSwerveDriveTelemetryConfig()
                     .flatMap(SwerveDriveTelemetryConfig::getDataLogName)
                     .ifPresent(driveDataLogName -> driveTelemetryConfig.withDataLogName(
                         driveDataLogName + "/modules/" + getModuleName(moduleIndex) + "/drive"));

    var config = motorConfig
        .withMotorInverted(moduleJson.inverted.drive)
        .withControlMode(ControlMode.CLOSED_LOOP)
        .withWheelDiameter(Inches.of(driveGearing.diameter))
        .withGearing(driveGearing.gearRatio);
    if (adrc != null) {
      // ADRC replaces the drive motor's PID and feedforward: its observer estimates the disturbance
      // the feedforward models, so keeping both would double-count the plant gain.
      config = applyADRC(config, adrc);
    } else {
      config = config
          .withClosedLoopController(
              pidfPropertiesJson.drive.p,
              pidfPropertiesJson.drive.i,
              pidfPropertiesJson.drive.d)
          .withFeedforward(new SimpleMotorFeedforward(
              pidfPropertiesJson.drive.s,
              pidfPropertiesJson.drive.v,
              pidfPropertiesJson.drive.a));
    }
    return config
        .withZeroPower(MotorMode.COAST)
        .withStatorCurrentLimit(
            Amps.of(physicalPropertiesJson.statorCurrentLimit.drive))
        .withTelemetry("drive", driveTelemetryConfig);
  }

  private static <C extends SmartMotorControllerConfig<C>> C createAzimuthMotorConfig(
      C motorConfig,
      SwerveDriveConfig<?> swerveDriveConfig,
      ModuleJson moduleJson,
      AngleGearingJson azimuthGearing,
      int moduleIndex,
      ADRCLoopJson adrc) {
    SmartMotorControllerTelemetryConfig azimuthTelemetryConfig = new SmartMotorControllerTelemetryConfig()
        .withCustom(SmartMotorControllerTelemetry.BooleanTelemetryField.SimpleMotorFeedForward, false)
        .withCustom(new SmartMotorControllerTelemetry.DoubleTelemetryField[]{
            SmartMotorControllerTelemetry.DoubleTelemetryField.StatorCurrent,
            SmartMotorControllerTelemetry.DoubleTelemetryField.SupplyCurrent,
            SmartMotorControllerTelemetry.DoubleTelemetryField.MechanismPosition,
            SmartMotorControllerTelemetry.DoubleTelemetryField.MechanismVelocity,
            SmartMotorControllerTelemetry.DoubleTelemetryField.ExternalEncoderPosition,
            SmartMotorControllerTelemetry.DoubleTelemetryField.ExternalEncoderVelocity,
            // For the config generator's Auto gains: how often the closed loop runs, and how late the
            // velocity is measured.
            SmartMotorControllerTelemetry.DoubleTelemetryField.ClosedLoopPeriod,
            SmartMotorControllerTelemetry.DoubleTelemetryField.VelocityMeasurementDelay
        }, true);
    swerveDriveConfig.getSwerveDriveTelemetryConfig()
                     .flatMap(SwerveDriveTelemetryConfig::getDataLogName)
                     .ifPresent(driveDataLogName -> azimuthTelemetryConfig.withDataLogName(
                         driveDataLogName + "/modules/" + getModuleName(moduleIndex) + "/azimuth"));

    var config = motorConfig
        .withMotorInverted(moduleJson.inverted.angle)
        .withControlMode(ControlMode.CLOSED_LOOP)
        .withGearing(azimuthGearing.gearRatio);
    if (adrc != null) {
      // ADRC replaces the angle motor's PID and feedforward the same way it does the drive motor's.
      // The continuous wrapping below still applies: SmartMotorController wraps the setpoint and the
      // measurement to the short way round before the controller runs, ADRC included.
      config = applyADRC(config, adrc);
    } else {
      config = config
          .withClosedLoopController(
              pidfPropertiesJson.angle.p,
              pidfPropertiesJson.angle.i,
              pidfPropertiesJson.angle.d)
          .withFeedforward(new SimpleMotorFeedforward(
              pidfPropertiesJson.angle.s,
              pidfPropertiesJson.angle.v,
              pidfPropertiesJson.angle.a));
    }
    return config
        .withContinuousWrapping(
            Rotations.of(-0.5),
            Rotations.of(0.5))
        .withZeroPower(MotorMode.BRAKE)
        .withStatorCurrentLimit(
            Amps.of(physicalPropertiesJson.statorCurrentLimit.angle))
        .withTelemetry("azimuth", azimuthTelemetryConfig);
  }

  private static ModuleHardware createModuleHardware(
      ModuleJson moduleJson,
      SmartMotorControllerConfig<?> azimuthConfig, SmartMotorControllerConfig<?> driveConfig,
      SwerveDriveConfig<?> swerveDriveConfig) {
    var azimuthMotorVendor = moduleJson.angle.getVendor(VENDOR.UNKNOWN);

    var absoluteEncoderVendor = moduleJson.absoluteEncoder.getVendor(azimuthMotorVendor);

    // Create the azimuth motor controller exactly once: an attached absolute encoder is read through its vendor
    // device, and YAMS wrappers register Alerts keyed by CAN ID, so a second wrapper for the same device would throw
    // "Alert already allocated".
    var azimuthMotorController = moduleJson.angle.getSmartMotorController(azimuthConfig);

    var absoluteEncoder = moduleJson.absoluteEncoder.getAbsoluteEncoder(
        moduleJson.angle.getMotorController(),
        azimuthMotorController,
        moduleJson.absoluteEncoderInverted);

    if (absoluteEncoderVendor == azimuthMotorVendor
        && swerveDriveConfig.useExternalFeedbackSensor()) {
      azimuthConfig
          .withExternalEncoder(absoluteEncoder.getSecond())
          .withExternalEncoderZeroOffset(Degrees.of(moduleJson.absoluteEncoderOffset))
          .withUseExternalFeedbackEncoder(true)
          .withExternalEncoderInverted(moduleJson.absoluteEncoderInverted);
      if (!azimuthMotorController.applyConfig(azimuthConfig)) {
        System.err.println("Failed to apply the external encoder configuration to the azimuth motor controller of "
                           + moduleJson.angle.type + " (CAN ID " + moduleJson.angle.id + ")");
      }
    }

    var driveMotorController = moduleJson.drive.getSmartMotorController(driveConfig);

    return new ModuleHardware(
        driveMotorController,
        azimuthMotorController,
        absoluteEncoder,
        azimuthMotorVendor,
        absoluteEncoderVendor);
  }

  private static LinearVelocity calculateMaxModuleSpeed(
      SmartMotorControllerConfig<?> driveConfig,
      SmartMotorController driveMotorController) {
    // DCMotor free speed is at the rotor, so reduce it through the gearing to get the wheel speed.
    return driveConfig.convertFromMechanism(
        RadiansPerSecond.of(
            driveMotorController.getDCMotor().freeSpeed
                * driveConfig.getGearing().getRotorToMechanismRatio()));
  }

  private static SwerveModule createSwerveModule(
      ModuleJson moduleJson,
      ModuleHardware hardware,
      int moduleIndex,
      SwerveDriveConfig<?> swerveDriveConfig,
      TelemetryVerbosity telemetryVerbosity)
  {
    SwerveModuleTelemetryConfig moduleTelemetryConfig = new SwerveModuleTelemetryConfig(telemetryVerbosity);
    swerveDriveConfig.getSwerveDriveTelemetryConfig()
                     .flatMap(SwerveDriveTelemetryConfig::getDataLogName)
                     .ifPresent(driveDataLogName -> moduleTelemetryConfig.withDataLogName(
                         driveDataLogName + "/modules/" + getModuleName(moduleIndex)));
    SwerveModuleConfig config = new SwerveModuleConfig(
        hardware.driveMotorController,
        hardware.azimuthMotorController)
        .withCosineCompensation(swerveDriveJson.cosineCompensation)
        //.withOptimization(true)
        .withAbsoluteEncoderOffset(
            Degrees.of(moduleJson.absoluteEncoderOffset))
        .withAbsoluteEncoderGearing(GearBox.fromReductionStages(moduleJson.absoluteEncoderGearRatio))
        .withLocation(
            Inches.of(moduleJson.location.front),
            Inches.of(moduleJson.location.left))
        .withTelemetry(getModuleName(moduleIndex), moduleTelemetryConfig);

    if (hardware.absoluteEncoderVendor != hardware.azimuthMotorVendor) {
      config.withAbsoluteEncoder(hardware.absoluteEncoder.getSecond(), hardware.absoluteEncoder.getFirst());
    }

    return new SwerveModule(config);
  }

  private static String getModuleName(int moduleIndex) {
    return swerveDriveJson.modules[moduleIndex].split("\\.json")[0];
  }

  /**
   * Apply the swerve drive's non-module configuration (module array, max speed, discretization, gyro).
   *
   * @param config       {@link SwerveDriveConfig} to apply the gyro/modules/etc. to.
   * @param modules      {@link SwerveModule}s to apply.
   * @param maxModuleSpeed Maximum module speed to apply.
   */
  private static void configureSwerveDrive(
      SwerveDriveConfig<?> config,
      SwerveModule[] modules,
      LinearVelocity maxModuleSpeed) {
    config
        .withModules(modules)
        .withMaximumModuleSpeed(maxModuleSpeed)
        .withDiscretizationTime(Millisecond.of(20))
        .withSimDiscretizationTime(Millisecond.of(20));

    // "custom" gyro type: skip applying the gyro so the user can configure it
    // themselves.
    if ("custom".equalsIgnoreCase(swerveDriveJson.gyro.type)) {
      return;
    }

    // YAMS rotates the raw gyro attitude into the robot's frame (withGyroHeadingAxis) and inverts the heading
    // (withGyroInverted) itself, so the gyro attitude is passed through untouched.
    Pair<Supplier<Rotation3d>, Object> gyro = swerveDriveJson.gyro.getGyro();
    config
        .withGyro(gyro.getSecond(), gyro.getFirst())
        .withGyroHeadingAxis(parseGyroAxis(swerveDriveJson.gyroAxis))
        .withGyroInverted(swerveDriveJson.gyroInvert);
  }

  static GyroAxis parseGyroAxis(String rawAxis) {
    if (rawAxis == null || rawAxis.isBlank()) {
      return GyroAxis.YAW;
    }
    return GyroAxis.valueOf(rawAxis.trim().toUpperCase(Locale.ROOT));
  }

  /**
   * Apply one loop's ADRC settings to a motor config: the moment of inertia the input gain
   * derivation needs when {@code b0} is unset, then the controller itself, which clears the slot's
   * PID and feedforward because ADRC's observer estimates the disturbance they model.
   *
   * @param motorConfig Motor config to apply the ADRC settings to.
   * @param adrc        The loop's parsed adrcproperties.json section, never {@code null}.
   * @param <C>         {@link SmartMotorControllerConfig} type of the command framework.
   * @return The configured motor config.
   * @throws IllegalArgumentException if the section's momentOfInertia is not a positive number.
   */
  static <C extends SmartMotorControllerConfig<C>> C applyADRC(
      C motorConfig,
      ADRCLoopJson adrc) {
    if (adrc.momentOfInertia != null) {
      // YAMS accepts any inertia, and a POSITION loop would read a zero or negative one as a
      // first-order plant without a word, so the file's value is checked here instead.
      if (!Double.isFinite(adrc.momentOfInertia) || adrc.momentOfInertia <= 0.0) {
        throw new IllegalArgumentException(
            "adrcproperties.json: momentOfInertia must be a positive number, got "
                + adrc.momentOfInertia + ". The input gain is derived from it, and a POSITION loop "
                + "chooses its order from it, so a zero or negative inertia would build the wrong "
                + "controller or none.");
      }
      motorConfig = motorConfig.withMomentOfInertia(
          KilogramSquareMeters.of(adrc.momentOfInertia));
    }
    return motorConfig.withADRCController(buildADRCController(adrc));
  }

  /**
   * Build the ADRC config one loop's adrcproperties.json section describes. Every value the section
   * leaves out stays unset, and {@link ADRCConfig} fills it with its default when the controller is
   * built; {@code systemOrder} has no default, so it is required.
   *
   * @param adrc The loop's parsed adrcproperties.json section.
   * @return The ADRC config to hand to {@link SmartMotorControllerConfig#withADRCController(ADRCConfig)}.
   * @throws IllegalArgumentException if the section's systemOrder is missing or unknown, or its b0
   *                                 is not a positive number.
   */
  static ADRCConfig buildADRCController(ADRCLoopJson adrc) {
    var config = new ADRCConfig().withSystemOrder(parseSystemOrder(adrc.systemOrder));
    if (adrc.settlingTime != null) {
      config.withSettlingTime(Seconds.of(adrc.settlingTime));
    }
    if (adrc.b0 != null) {
      // YAMS only refuses a zero b0, and a negative one would drive the loop the wrong way, so the
      // file's value is checked here.
      if (!Double.isFinite(adrc.b0) || adrc.b0 <= 0.0) {
        throw new IllegalArgumentException(
            "adrcproperties.json: b0 must be a positive number, got " + adrc.b0
                + ". The input gain is how strongly one volt moves the measured quantity; a zero or "
                + "negative gain would drive the loop the wrong way or not at all.");
      }
      config.withB0(adrc.b0);
    }
    if (adrc.bandwidthScale != null) {
      config.withBandwidthScale(adrc.bandwidthScale);
    }
    if (adrc.inputDelay != null) {
      config.withInputDelay(Seconds.of(adrc.inputDelay));
    }
    if (adrc.cascaded != null) {
      config.withCascaded(adrc.cascaded);
    }
    return config;
  }

  /**
   * Parse a loop's {@code systemOrder}, matched case-insensitively like the gyro axis. Unlike the
   * gyro axis there is no default to fall back to: a controller with no plant order throws when it
   * is built, so a missing or unknown value fails here, naming the file the value came from.
   *
   * @param rawOrder The raw systemOrder string from adrcproperties.json.
   * @return The matching {@link ADRCConfig.SystemOrder}.
   * @throws IllegalArgumentException if the value is missing or not a system order.
   */
  static ADRCConfig.SystemOrder parseSystemOrder(String rawOrder) {
    if (rawOrder == null || rawOrder.isBlank()) {
      throw new IllegalArgumentException(
          "adrcproperties.json: every ADRC loop needs a systemOrder, the plant the loop commands "
              + "and measures, like FIRST for the drive motor's velocity loop or POSITION for the "
              + "angle motor's position loop.");
    }
    try {
      return ADRCConfig.SystemOrder.valueOf(rawOrder.trim().toUpperCase(Locale.ROOT));
    } catch (IllegalArgumentException e) {
      throw new IllegalArgumentException(
          "adrcproperties.json: unknown systemOrder '" + rawOrder.trim() + "', expected one of "
              + Arrays.toString(ADRCConfig.SystemOrder.values()) + ".", e);
    }
  }

  record ModuleGearings(
      DriveGearingJson drive,
      AngleGearingJson azimuth) {
  }

  private static record ModuleHardware(
      SmartMotorController driveMotorController,
      SmartMotorController azimuthMotorController,
      Pair<Supplier<Angle>, Object> absoluteEncoder,
      VENDOR azimuthMotorVendor,
      VENDOR absoluteEncoderVendor) {
  }
}
