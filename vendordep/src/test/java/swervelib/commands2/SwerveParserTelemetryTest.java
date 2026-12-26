package swervelib.commands2;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Optional;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.wpilib.command2.SubsystemBase;
import org.wpilib.hardware.hal.HAL;
import org.wpilib.networktables.NetworkTableInstance;
import swervelib.core.parser.SwerveParser;
import yams.commands2.config.SwerveDriveConfig;
import yams.commands2.swerve.SwerveDrive;
import yams.core.mechanisms.swerve.SwerveModule;
import yams.core.telemetry.SwerveDriveTelemetryConfig;
import yams.core.telemetry.SwerveModuleTelemetryConfig;
import yams.core.telemetry.SmartMotorControllerTelemetryConfig;
import yams.core.telemetry.enums.TelemetryVerbosity;

/**
 * {@code withTelemetry(name, TelemetryVerbosity)} logs the drive, every module and every motor to the DataLog under
 * "Swerve", and gives the modules that verbosity, so at HIGH each module publishes its state. A
 * {@code SwerveDriveTelemetryConfig} without a DataLog name logs nothing to the DataLog, and its modules publish at LOW.
 * Each drive has its own CAN IDs, as vendor simulations keep every device a JVM creates, whatever its CAN bus, and
 * IDs 1 to 33 are the cosine compensation test's.
 */
class SwerveParserTelemetryTest {

  @TempDir static Path tempDir;

  private static final String[] MODULES = {"fl", "fr", "bl", "br"};

  @BeforeAll
  static void initializeHal() {
    HAL.initialize();
  }

  /**
   * Write a SparkMax and CANcoder drive config.
   *
   * @param name                Folder name.
   * @param firstId             First CAN ID: the drive uses this and the 12 after it.
   * @param canbus              CAN bus of every device: empty for can_s0, or a bus number.
   * @return The config folder.
   */
  private static Path writeConfig(String name, int firstId, String canbus) throws IOException {
    Path dir = Files.createDirectories(tempDir.resolve(name));
    Path modules = Files.createDirectories(dir.resolve("modules"));
    Files.writeString(
        dir.resolve("swervedrive.json"),
        "{\"gyro\":{\"type\":\"pigeon2_can\",\"id\":"
            + (firstId + 12)
            + ",\"canbus\":\"" + canbus + "\"},\"gyroAxis\":\"yaw\",\"gyroInvert\":false,"
            + "\"modules\":[\"fl.json\",\"fr.json\",\"bl.json\",\"br.json\"]}");
    Files.writeString(
        modules.resolve("pidfproperties.json"),
        "{\"drive\":{\"p\":1,\"i\":0,\"d\":0},\"angle\":{\"p\":40,\"i\":0,\"d\":0.3}}");
    Files.writeString(
        modules.resolve("physicalproperties.json"),
        "{\"gearing\":{\"drive\":{\"gearRatio\":6.12,\"diameter\":4.0},\"angle\":{\"gearRatio\":21.43}},"
            + "\"statorCurrentLimit\":{\"drive\":40,\"angle\":20}}");
    for (int i = 0; i < MODULES.length; i++) {
      Files.writeString(
          modules.resolve(MODULES[i] + ".json"),
          "{\"drive\":{\"type\":\"sparkmax_neo\",\"id\":"
              + (firstId + i * 3)
              + ",\"canbus\":\"" + canbus + "\"},\"angle\":{\"type\":\"sparkmax_neo\",\"id\":"
              + (firstId + i * 3 + 1)
              + ",\"canbus\":\"" + canbus + "\"},\"absoluteEncoder\":{\"type\":\"cancoder_can\",\"id\":"
              + (firstId + i * 3 + 2)
              + ",\"canbus\":\"" + canbus + "\"},\"inverted\":{\"drive\":false,\"angle\":false},"
              + "\"absoluteEncoderOffset\":0,\"absoluteEncoderInverted\":false,"
              + "\"location\":{\"front\":"
              + (i < 2 ? 6.75 : -6.75)
              + ",\"left\":"
              + (i % 2 == 0 ? 6.75 : -6.75)
              + "}}");
    }
    return dir;
  }

  /** Whether a module publishes its state, which only HIGH verbosity does. */
  private static boolean publishesState(String driveName, String module) {
    return NetworkTableInstance.getDefault().getTopic("/Mechanisms/" + driveName + "/modules/" + module + "/state").exists();
  }

  private static Optional<String> moduleDataLogName(SwerveModule module) {
    return module.getConfig().getSwerveModuleTelemetryConfig().flatMap(SwerveModuleTelemetryConfig::getDataLogName);
  }

  private static Optional<String> motorDataLogName(yams.core.motorcontrollers.SmartMotorController motor) {
    return motor.getConfig().getSmartControllerTelemetryConfig().flatMap(SmartMotorControllerTelemetryConfig::getDataLogName);
  }

  @Test
  void verbosityLogsEveryModuleAndMotorAndSetsTheModulesVerbosity() throws IOException {
    SwerveDriveConfig cfg = new SwerveDriveConfig()
        .withSubsystem(new SubsystemBase() {})
        .withTelemetry("TelemetryShortForm", TelemetryVerbosity.HIGH);
    SwerveDrive drive = swervelib.commands2.SwerveParser.createSwerveDrive(writeConfig("short", 34, "").toFile(), cfg);
    drive.updateTelemetry();

    assertEquals(Optional.of(SwerveParser.SHORT_FORM_DATALOG_NAME),
                 cfg.getSwerveDriveTelemetryConfig().flatMap(SwerveDriveTelemetryConfig::getDataLogName));
    SwerveModule[] modules = drive.getModules();
    for (int i = 0; i < modules.length; i++) {
      String prefix = "Swerve/modules/" + MODULES[i];
      assertEquals(Optional.of(prefix), moduleDataLogName(modules[i]), MODULES[i] + " module");
      assertEquals(Optional.of(prefix + "/drive"), motorDataLogName(modules[i].getDriveMotorController()), MODULES[i] + " drive");
      assertEquals(Optional.of(prefix + "/azimuth"), motorDataLogName(modules[i].getAzimuthMotorController()), MODULES[i] + " azimuth");
      assertTrue(publishesState("TelemetryShortForm", MODULES[i]), MODULES[i] + " publishes its state at HIGH");
      // The config generator's Guided Setup compares the azimuth motor's own encoder with the absolute encoder.
      assertTrue(NetworkTableInstance.getDefault()
                                     .getTopic("/Mechanisms/TelemetryShortForm/modules/" + MODULES[i] + "/azimuth/rotor/position")
                                     .exists(),
                 MODULES[i] + " publishes its azimuth motor's own encoder");
    }
  }

  @Test
  void aTelemetryConfigWithoutADataLogNameLogsNothing() throws IOException {
    SwerveDriveConfig cfg = new SwerveDriveConfig()
        .withSubsystem(new SubsystemBase() {})
        .withTelemetry("TelemetryConfigForm", new SwerveDriveTelemetryConfig(TelemetryVerbosity.HIGH));
    SwerveDrive drive = swervelib.commands2.SwerveParser.createSwerveDrive(writeConfig("config", 50, "").toFile(), cfg);
    drive.updateTelemetry();

    for (int i = 0; i < drive.getModules().length; i++) {
      SwerveModule module = drive.getModules()[i];
      assertEquals(Optional.empty(), moduleDataLogName(module), MODULES[i] + " module");
      assertEquals(Optional.empty(), motorDataLogName(module.getDriveMotorController()), MODULES[i] + " drive");
      assertFalse(publishesState("TelemetryConfigForm", MODULES[i]), MODULES[i] + " publishes at LOW");
    }
  }
}
