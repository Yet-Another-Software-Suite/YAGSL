package first.robot.mechanisms;

import static org.wpilib.units.Units.Degrees;
import static org.wpilib.units.Units.Inches;
import static org.wpilib.units.Units.Milliseconds;

import com.ctre.phoenix6.hardware.Pigeon2;
import java.io.File;
import java.util.List;
import org.wpilib.command3.Command;
import org.wpilib.command3.Mechanism;
import org.wpilib.math.controller.PIDController;
import org.wpilib.math.estimator.SwerveDrivePoseEstimator;
import org.wpilib.math.geometry.Pose2d;
import org.wpilib.math.geometry.Rotation2d;
import org.wpilib.math.geometry.Rotation3d;
import org.wpilib.math.geometry.Transform2d;
import org.wpilib.math.kinematics.ChassisVelocities;
import org.wpilib.smartdashboard.Field2d;
import org.wpilib.system.Filesystem;
import org.wpilib.units.measure.Angle;
import org.wpilib.units.measure.Distance;
import org.wpilib.units.measure.Time;
import swervelib.commands3.SwerveParser;
import swervelib.core.parser.SwerveParser.SwerveDriveDevices;
import yams.commands3.config.SmartMotorControllerConfig;
import yams.commands3.config.SwerveDriveConfig;
import yams.commands3.swerve.SwerveDrive;
import yams.core.telemetry.enums.TelemetryVerbosity;

/**
 * Swerve drive built by YAGSL from the JSON configuration in {@code deploy/swerve/base}, as a Commands v3
 * {@link Mechanism}.
 */
public class SwerveDriveMechanism implements Mechanism
{

  /**
   * How close {@link #driveToPose(Pose2d)} has to get to its target, in translation, before it ends.
   */
  private static final Distance POSE_TRANSLATION_TOLERANCE = Inches.of(2);
  /**
   * How close {@link #driveToPose(Pose2d)} has to get to its target, in heading, before it ends.
   */
  private static final Angle    POSE_ROTATION_TOLERANCE    = Degrees.of(5);
  /**
   * How much time each {@link #simIterate()} simulates. The robot steps the simulation this often with a
   * {@link org.wpilib.system.Notifier}: the motor controllers close their loops every millisecond on the real robot, so a
   * 1 ms simulation behaves much more like it than one 20 ms step per robot loop.
   */
  public static final Time  SIMULATION_PERIOD          = Milliseconds.of(1);

  private final SwerveDrive drive;
  // private Pigeon2           gyro;

  /**
   * Parse the YAGSL configuration and create the swerve drive.
   */
  public SwerveDriveMechanism()
  {
    var cfg = new SwerveDriveConfig()
        .withStartingPose(new Pose2d(3, 3, Rotation2d.ZERO))
        .withMechanism(this)
        .withTranslationController(new PIDController(4, 0, 0))
        // YAMS stops any module asked for less than 0.1 m/s (its default module velocity deadband), so a weak
        // rotation gain leaves a heading error it can never close. At kP = 3 that dead zone is under 4.5 degrees,
        // inside driveToPose's 5 degree tolerance.
        .withRotationController(new PIDController(3, 0, 0))
        .withTelemetry("swerve", TelemetryVerbosity.HIGH);

    // Every drive and azimuth motor's config starts from a copy of this one, then YAGSL applies the JSON on top.
    var motorConfig = new SmartMotorControllerConfig(this).withSimulationPeriod(SIMULATION_PERIOD);

    File swerveDirectory = new File(Filesystem.getDeployDirectory(), "swerve/base");

    // If you need the gyro you would retrieve from the SwerveDriveDevices.
    // SwerveDriveDevices<SwerveDrive> devices = SwerveParser.createSwerveDriveDevices(swerveDirectory, cfg, motorConfig);
    // drive = devices.swerveDrive();
    // gyro = (Pigeon2) devices.gyro();
    // You can also create the SwerveDrive without the ability to retrieve the devices like this.
    drive = SwerveParser.createSwerveDrive(swerveDirectory, cfg, motorConfig);
  }

  /**
   * Get the underlying YAMS {@link SwerveDrive}.
   *
   * @return The swerve drive.
   */
  public SwerveDrive getDrive()
  {
    return drive;
  }

  /**
   * Drive the robot with the given field-relative {@link ChassisVelocities}.
   *
   * @param velocity Field-relative {@link ChassisVelocities} to apply.
   */
  public void drive(ChassisVelocities velocity)
  {
    drive.setFieldRelativeChassisSpeeds(velocity);
  }

  /**
   * Lock the swerve drive wheels in an X pattern so the robot is difficult to push.
   *
   * @return {@link Command} that locks the wheels in place until canceled.
   */
  public Command lockPose()
  {
    return run(coroutine -> {
      while (true)
      {
        drive.lockPose();
        coroutine.yield();
      }
    }).named("Lock Pose");
  }

  /**
   * Lock the swerve drive wheels in an X pattern so the robot is difficult to push.
   *
   * @return {@link Command} that locks the wheels in place until canceled.
   */
  public Command lock()
  {
    return lockPose();
  }

  /**
   * Drive to a series of poses relative to wherever the robot is when the command starts, one after another, with
   * {@link #driveToPose(Pose2d)}, then hold the last one. Because the poses are relative, the routine works from any
   * starting position and on either alliance.
   *
   * @param name      Name of the command.
   * @param waypoints Poses to drive to, each relative to the robot's pose when the command starts.
   * @return {@link Command} that drives to each pose in turn and holds the last one until it is canceled.
   */
  public Command driveRelativeWaypoints(String name, List<Transform2d> waypoints)
  {
    return run(coroutine -> {
      Pose2d start = getPose();
      for (int i = 0; i < waypoints.size() - 1; i++)
      {
        coroutine.await(driveToPose(start.transformBy(waypoints.get(i))));
      }
      // driveToPose ends as soon as the robot is within tolerance, even if it is still moving fast, so the last
      // waypoint is held instead. Otherwise the robot would coast past it once the routine ended.
      coroutine.await(drive.driveToPose(start.transformBy(waypoints.get(waypoints.size() - 1))));
    }).named(name);
  }

  /**
   * Drive straight to the given pose with YAMS' {@link SwerveDrive#driveToPose(Pose2d, Distance, Angle)}, using the
   * translation and rotation PID controllers from the {@link SwerveDriveConfig}. There is no path planning (Commands
   * v3 has no PathPlanner support), so nothing steers it around obstacles.
   *
   * @param pose {@link Pose2d} to drive to. Field relative, blue-origin where 0deg is facing towards RED alliance.
   * @return {@link Command} that drives to the pose, ending once it is within 2in and 5deg of it.
   */
  public Command driveToPose(Pose2d pose)
  {
    return drive.driveToPose(pose, POSE_TRANSLATION_TOLERANCE, POSE_ROTATION_TOLERANCE);
  }

  /**
   * Zero the odometry heading, so the way the robot faces becomes field-relative "forward" (0deg, red alliance side).
   * The gyro is not changed.
   *
   * @return {@link Command} that zeroes the odometry heading.
   */
  public Command zeroOdometryHeading()
  {
    return run(coroutine -> drive.zeroOdometryHeading()).named("Zero Odometry Heading");
  }

  /**
   * Gets the measured pose (position and rotation) of the robot, as reported by odometry.
   *
   * @return The robot's pose.
   */
  public Pose2d getPose()
  {
    return drive.getPose();
  }

  /**
   * Get the {@link Field2d} used to display the robot's pose.
   *
   * @return {@link Field2d} of the drive.
   */
  public Field2d getField2d()
  {
    return drive.getField2d();
  }

  /**
   * Reset the pose estimator (and, in simulation, the ground truth pose) to the given pose.
   *
   * @param pose Pose to reset to. Field relative, blue-origin.
   */
  public void resetOdometry(Pose2d pose)
  {
    drive.resetOdometry(pose);
  }

  /**
   * Fuse a vision-derived pose measurement.
   *
   * @param visionPose       Vision-measured {@link Pose2d}, field relative, blue-origin.
   * @param timestampSeconds Timestamp the measurement was taken at, matching
   *                         {@link org.wpilib.system.Timer#getTimestamp()}.
   */
  public void addVisionMeasurement(Pose2d visionPose, double timestampSeconds)
  {
    drive.addVisionMeasurement(visionPose, timestampSeconds);
  }

  /**
   * Create a separate {@link SwerveDrivePoseEstimator} that starts where the drive's configured initial pose is.
   *
   * @return A new {@link SwerveDrivePoseEstimator}.
   */
  public SwerveDrivePoseEstimator createPoseEstimator()
  {
    return new SwerveDrivePoseEstimator(drive.getKinematics(), drive.getGyroRotation3d().toRotation2d(),
                                        drive.getModulePositions(), drive.getConfig().getInitialPose());
  }

  /**
   * Update a pose estimator made by {@link #createPoseEstimator()} with the gyro heading and module positions.
   *
   * @param visionPoseEstimator Pose estimator to update.
   */
  public void updatePoseEstimator(SwerveDrivePoseEstimator visionPoseEstimator)
  {
    visionPoseEstimator.update(drive.getGyroRotation3d().toRotation2d(), drive.getModulePositions());
  }

  /**
   * Get the current heading of the robot, as reported by odometry. Field relative driving uses it, and vision
   * measurements correct it.
   *
   * @return {@link Rotation2d} of the robot's heading.
   */
  public Rotation2d getHeading()
  {
    return drive.getRotation();
  }

  /**
   * Get the gyro's 3D orientation.
   *
   * @return {@link Rotation3d} of the gyro.
   */
  public Rotation3d getGyroRotation3d()
  {
    return drive.getGyroRotation3d();
  }

  /**
   * Update odometry and telemetry. Call every loop; Commands v3 mechanisms have no periodic() hook of their own.
   */
  public void periodic()
  {
    drive.updateTelemetry();
  }

  /**
   * Step the swerve drive simulation by {@link #SIMULATION_PERIOD}. Call it every {@link #SIMULATION_PERIOD} in
   * simulation. The robot's simulation {@link org.wpilib.system.Notifier} calls it from its own thread: the YAMS
   * {@link SwerveDrive} holds its own lock, so the robot loop can use the drive at the same time.
   */
  public void simIterate()
  {
    drive.simIterate();
  }
}
