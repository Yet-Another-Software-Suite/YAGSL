package swervelib.commands3;

import java.io.File;
import java.io.UncheckedIOException;
import yams.commands3.config.SmartMotorControllerConfig;
import yams.commands3.config.SwerveDriveConfig;
import yams.commands3.swerve.SwerveDrive;

/**
 * {@link swervelib.core.parser.SwerveParser} for WPILib Commands v3. Creates a {@link SwerveDrive} whose motor controllers are
 * bound to the {@link org.wpilib.command3.Mechanism} of the given {@link SwerveDriveConfig}.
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
        () -> new SmartMotorControllerConfig(swerveDriveConfig.getMechanism()));
    return new SwerveDriveDevices<>(new SwerveDrive(swerveDriveConfig), hardware.gyro(), hardware.modules());
  }
}
