package swervelib.commands2;

import java.io.File;
import java.io.UncheckedIOException;
import yams.commands2.config.SmartMotorControllerConfig;
import yams.commands2.config.SwerveDriveConfig;
import yams.commands2.swerve.SwerveDrive;

/**
 * {@link swervelib.core.parser.SwerveParser} for WPILib Commands v2. Creates a {@link SwerveDrive} whose motor controllers are
 * bound to the {@link org.wpilib.command2.Subsystem} of the given {@link SwerveDriveConfig}.
 */
public class SwerveParser extends swervelib.core.parser.SwerveParser
{

  /**
   * Construct a swerve parser.
   */
  public SwerveParser()
  {
  }

  /**
   * Read the swerve configuration in a directory and create a {@link SwerveDrive} from it.
   *
   * @param directory         Directory holding {@code swervedrive.json} and its {@code modules} folder, such as
   *                          {@code new File(Filesystem.getDeployDirectory(), "swerve/base")}.
   * @param swerveDriveConfig {@link SwerveDriveConfig} to apply to the created {@link SwerveDrive}.
   * @return Configured {@link SwerveDrive}.
   * @throws UncheckedIOException if the directory or any of its configuration files can't be read.
   */
  public static SwerveDrive createSwerveDrive(File directory, SwerveDriveConfig swerveDriveConfig)
  {
    return createSwerveDriveDevices(directory, swerveDriveConfig).swerveDrive();
  }

  /**
   * Read the swerve configuration in a directory and create a {@link SwerveDrive} from it, exposing the raw vendor
   * hardware devices created along the way (drive/azimuth motor controllers, absolute encoders, and the gyro) alongside
   * it. Useful when code needs direct access to a vendor device for configuration that isn't exposed through
   * {@link yams.core.motorcontrollers.SmartMotorController} -- everything else should prefer
   * {@link #createSwerveDrive(File, SwerveDriveConfig)}.
   *
   * @param directory         Directory holding {@code swervedrive.json} and its {@code modules} folder, such as
   *                          {@code new File(Filesystem.getDeployDirectory(), "swerve/base")}.
   * @param swerveDriveConfig {@link SwerveDriveConfig} to apply to the created {@link SwerveDrive}.
   * @return {@link SwerveDriveDevices} containing the configured {@link SwerveDrive} and every raw device created for
   * it.
   * @throws UncheckedIOException if the directory or any of its configuration files can't be read.
   */
  public static SwerveDriveDevices<SwerveDrive> createSwerveDriveDevices(File directory,
                                                                        SwerveDriveConfig swerveDriveConfig)
  {
    SwerveDriveHardware hardware = buildSwerveDrive(
        directory,
        swerveDriveConfig,
        () -> new SmartMotorControllerConfig(swerveDriveConfig.getSubsystem()));
    return new SwerveDriveDevices<>(new SwerveDrive(swerveDriveConfig), hardware.gyro(), hardware.modules());
  }

  /**
   * {@link #createSwerveDrive(File, SwerveDriveConfig)}, starting every drive and azimuth motor's config from a copy of
   * {@code motorConfig}. Use it for settings the JSON doesn't cover, such as
   * {@link yams.core.motorcontrollers.SmartMotorControllerConfig#withSimulationPeriod(org.wpilib.units.measure.Time)}.
   * The JSON's settings (inversion, gearing, gains, current limits, idle mode, wrapping and telemetry) are applied on
   * top of the copies.
   *
   * @param directory         Directory holding {@code swervedrive.json} and its {@code modules} folder.
   * @param swerveDriveConfig {@link SwerveDriveConfig} to apply to the created {@link SwerveDrive}.
   * @param motorConfig       Config every drive and azimuth motor's config starts from, bound to the drive's
   *                          Subsystem. It is copied, not changed.
   * @return Configured {@link SwerveDrive}.
   * @throws UncheckedIOException if the directory or any of its configuration files can't be read.
   */
  public static SwerveDrive createSwerveDrive(File directory, SwerveDriveConfig swerveDriveConfig,
                                              SmartMotorControllerConfig motorConfig)
  {
    return createSwerveDrive(directory, swerveDriveConfig, motorConfig, motorConfig);
  }

  /**
   * {@link #createSwerveDriveDevices(File, SwerveDriveConfig)}, starting every drive and azimuth motor's config from
   * a copy of {@code motorConfig}. See {@link #createSwerveDrive(File, SwerveDriveConfig, SmartMotorControllerConfig)}.
   *
   * @param directory         Directory holding {@code swervedrive.json} and its {@code modules} folder.
   * @param swerveDriveConfig {@link SwerveDriveConfig} to apply to the created {@link SwerveDrive}.
   * @param motorConfig       Config every drive and azimuth motor's config starts from. It is copied, not changed.
   * @return {@link SwerveDriveDevices} containing the configured {@link SwerveDrive} and every raw device created for
   * it.
   * @throws UncheckedIOException if the directory or any of its configuration files can't be read.
   */
  public static SwerveDriveDevices<SwerveDrive> createSwerveDriveDevices(File directory,
                                                                        SwerveDriveConfig swerveDriveConfig,
                                                                        SmartMotorControllerConfig motorConfig)
  {
    return createSwerveDriveDevices(directory, swerveDriveConfig, motorConfig, motorConfig);
  }

  /**
   * {@link #createSwerveDrive(File, SwerveDriveConfig)}, starting every drive motor's config from a copy of
   * {@code driveMotorConfig} and every azimuth motor's config from a copy of {@code azimuthMotorConfig}. Use it for
   * settings the JSON doesn't cover, such as
   * {@link yams.core.motorcontrollers.SmartMotorControllerConfig#withSimulationPeriod(org.wpilib.units.measure.Time)}.
   * The JSON's settings (inversion, gearing, gains, current limits, idle mode, wrapping and telemetry) are applied on
   * top of the copies.
   *
   * @param directory          Directory holding {@code swervedrive.json} and its {@code modules} folder.
   * @param swerveDriveConfig  {@link SwerveDriveConfig} to apply to the created {@link SwerveDrive}.
   * @param driveMotorConfig   Config each drive motor's config starts from, bound to the drive's Subsystem. It is
   *                           copied, not changed.
   * @param azimuthMotorConfig Config each azimuth motor's config starts from, bound to the same Subsystem. It is
   *                           copied, not changed.
   * @return Configured {@link SwerveDrive}.
   * @throws UncheckedIOException if the directory or any of its configuration files can't be read.
   */
  public static SwerveDrive createSwerveDrive(File directory, SwerveDriveConfig swerveDriveConfig,
                                              SmartMotorControllerConfig driveMotorConfig,
                                              SmartMotorControllerConfig azimuthMotorConfig)
  {
    return createSwerveDriveDevices(directory, swerveDriveConfig, driveMotorConfig, azimuthMotorConfig).swerveDrive();
  }

  /**
   * {@link #createSwerveDriveDevices(File, SwerveDriveConfig)}, starting every drive and azimuth motor's config from
   * a copy of a base config. See {@link #createSwerveDrive(File, SwerveDriveConfig, SmartMotorControllerConfig,
   * SmartMotorControllerConfig)}.
   *
   * @param directory          Directory holding {@code swervedrive.json} and its {@code modules} folder.
   * @param swerveDriveConfig  {@link SwerveDriveConfig} to apply to the created {@link SwerveDrive}.
   * @param driveMotorConfig   Config each drive motor's config starts from. It is copied, not changed.
   * @param azimuthMotorConfig Config each azimuth motor's config starts from. It is copied, not changed.
   * @return {@link SwerveDriveDevices} containing the configured {@link SwerveDrive} and every raw device created for
   * it.
   * @throws UncheckedIOException if the directory or any of its configuration files can't be read.
   */
  public static SwerveDriveDevices<SwerveDrive> createSwerveDriveDevices(File directory,
                                                                        SwerveDriveConfig swerveDriveConfig,
                                                                        SmartMotorControllerConfig driveMotorConfig,
                                                                        SmartMotorControllerConfig azimuthMotorConfig)
  {
    SwerveDriveHardware hardware = buildSwerveDrive(
        directory,
        swerveDriveConfig,
        driveMotorConfig::clone,
        azimuthMotorConfig::clone);
    return new SwerveDriveDevices<>(new SwerveDrive(swerveDriveConfig), hardware.gyro(), hardware.modules());
  }
}
