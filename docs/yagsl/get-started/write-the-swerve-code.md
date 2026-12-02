# 4. Write the swerve code

Wire YAGSL into your robot code. `SwerveParser` reads your `swerve/base` config directory and builds a YAMS `SwerveDrive` for you, so you only write the subsystem (Commands v2) or mechanism (Commands v3) and the controller bindings around it.

## Create a swerve subsystem

{% tabs %}
{% tab title="Commands v2" %}
```java
package first.robot.subsystems.swervedrive;

import static org.wpilib.units.Units.Milliseconds;

import java.io.File;
import java.util.function.DoubleSupplier;
import org.wpilib.command2.Command;
import org.wpilib.command2.Commands;
import org.wpilib.command2.SubsystemBase;
import org.wpilib.math.controller.PIDController;
import org.wpilib.math.geometry.Pose2d;
import org.wpilib.math.geometry.Rotation2d;
import org.wpilib.system.Filesystem;
import org.wpilib.units.measure.Time;
import swervelib.commands2.SwerveParser;
import yams.commands2.config.SmartMotorControllerConfig;
import yams.commands2.config.SwerveDriveConfig;
import yams.commands2.swerve.SwerveDrive;
import yams.commands2.swerve.SwerveInputStream;
import yams.core.telemetry.SwerveDriveTelemetryConfig;
import yams.core.telemetry.enums.TelemetryVerbosity;

public class SwerveDriveSubsystem extends SubsystemBase
{

  /** How much time each simIterate() simulates. The robot steps the simulation this often. */
  public static final Time SIMULATION_PERIOD = Milliseconds.of(1);

  private final SwerveDrive drive;

  public SwerveDriveSubsystem()
  {
    var cfg = new SwerveDriveConfig()
        .withStartingPose(new Pose2d(3, 3, Rotation2d.ZERO))
        .withSubsystem(this)
        // Live tuning (steps 5 and 7) needs both drive-to-pose controllers.
        .withTranslationController(new PIDController(4, 0, 0))
        .withRotationController(new PIDController(3, 0, 0))
        .withTelemetry("swerve", new SwerveDriveTelemetryConfig(TelemetryVerbosity.HIGH));

    // Every drive and azimuth motor's config starts from a copy of this one, then YAGSL applies the JSON on top.
    var motorConfig = new SmartMotorControllerConfig(this).withSimulationPeriod(SIMULATION_PERIOD);
    drive = SwerveParser.createSwerveDrive(new File(Filesystem.getDeployDirectory(), "swerve/base"), cfg,
                                           motorConfig);
  }

  public SwerveInputStream getAngularVelocityStream(DoubleSupplier x, DoubleSupplier y,
                                                    DoubleSupplier rot)
  {
    return SwerveInputStream.of(drive, x, y, rot);
  }

  /** Drive with a field relative SwerveInputStream. */
  public Command driveFieldRelative(SwerveInputStream stream)
  {
    return run(() -> drive.setFieldRelativeChassisSpeeds(stream.get())).withName("Drive Field Relative");
  }

  /** Zero the odometry heading. Bind this to a button combo for field recovery. */
  public Command zeroOdometryHeading()
  {
    return Commands.runOnce(drive::zeroOdometryHeading, this).withName("Zero Odometry Heading");
  }

  @Override
  public void periodic()
  {
    drive.updateTelemetry();
  }

  /** Step the swerve drive simulation by SIMULATION_PERIOD. The robot's simulation Notifier calls it. */
  public void simIterate()
  {
    drive.simIterate();
  }
}
```

In simulation, a `Notifier` started in `Robot.simulationInit()` calls `simIterate()` every millisecond: the motor controllers close their loops every millisecond on the real robot, so this simulates them much more closely than one 20 ms step per loop. The `Notifier` runs on its own thread. The YAMS `SwerveDrive` holds its own lock, so the robot loop can use the drive at the same time:

```java
// In Robot.java, with a getSwerve() on your RobotContainer that returns the SwerveDriveSubsystem.
@Override
public void simulationInit()
{
  m_simulationNotifier = new Notifier(m_robotContainer.getSwerve()::simIterate);
  m_simulationNotifier.startPeriodic(SwerveDriveSubsystem.SIMULATION_PERIOD.in(Seconds));
}
```
{% endtab %}

{% tab title="Commands v3" %}
```java
package first.robot.mechanisms;

import static org.wpilib.units.Units.Milliseconds;

import java.io.File;
import org.wpilib.command3.Command;
import org.wpilib.command3.Mechanism;
import org.wpilib.math.controller.PIDController;
import org.wpilib.math.geometry.Pose2d;
import org.wpilib.math.geometry.Rotation2d;
import org.wpilib.math.kinematics.ChassisVelocities;
import org.wpilib.system.Filesystem;
import org.wpilib.units.measure.Time;
import swervelib.commands3.SwerveParser;
import yams.commands3.config.SmartMotorControllerConfig;
import yams.commands3.config.SwerveDriveConfig;
import yams.commands3.swerve.SwerveDrive;
import yams.core.telemetry.SwerveDriveTelemetryConfig;
import yams.core.telemetry.enums.TelemetryVerbosity;

public class SwerveDriveMechanism implements Mechanism
{

  /** How much time each simIterate() simulates. The robot steps the simulation this often. */
  public static final Time SIMULATION_PERIOD = Milliseconds.of(1);

  private final SwerveDrive drive;

  public SwerveDriveMechanism()
  {
    var cfg = new SwerveDriveConfig()
        .withStartingPose(new Pose2d(3, 3, Rotation2d.ZERO))
        .withMechanism(this)
        // Live tuning (steps 5 and 7) needs both drive-to-pose controllers.
        .withTranslationController(new PIDController(4, 0, 0))
        .withRotationController(new PIDController(3, 0, 0))
        .withTelemetry("swerve", new SwerveDriveTelemetryConfig(TelemetryVerbosity.HIGH));

    // Every drive and azimuth motor's config starts from a copy of this one, then YAGSL applies the JSON on top.
    var motorConfig = new SmartMotorControllerConfig(this).withSimulationPeriod(SIMULATION_PERIOD);
    drive = SwerveParser.createSwerveDrive(new File(Filesystem.getDeployDirectory(), "swerve/base"), cfg,
                                           motorConfig);
  }

  /** The underlying YAMS SwerveDrive, used to build a SwerveInputStream. */
  public SwerveDrive getDrive()
  {
    return drive;
  }

  /** Drive with field relative ChassisVelocities. */
  public void drive(ChassisVelocities velocity)
  {
    drive.setFieldRelativeChassisSpeeds(velocity);
  }

  /** Zero the odometry heading. Bind this to a button combo for field recovery. */
  public Command zeroOdometryHeading()
  {
    return run(coroutine -> drive.zeroOdometryHeading()).named("Zero Odometry Heading");
  }

  /** Call every loop. Commands v3 mechanisms have no periodic() hook of their own. */
  public void periodic()
  {
    drive.updateTelemetry();
  }

  /** Call every SIMULATION_PERIOD in simulation. */
  public void simIterate()
  {
    drive.simIterate();
  }
}
```

Call `periodic()` from your robot class, before the scheduler runs. In simulation, a `Notifier` started in `simulationInit()` calls `simIterate()` every millisecond: the motor controllers close their loops every millisecond on the real robot, so this simulates them much more closely than one 20 ms step per loop. The `Notifier` runs on its own thread. The YAMS `SwerveDrive` holds its own lock, so the robot loop can use the drive at the same time:

```java
package first.robot;

import static org.wpilib.units.Units.Seconds;

import first.robot.mechanisms.SwerveDriveMechanism;
import org.wpilib.command3.Scheduler;
import org.wpilib.framework.OpModeRobot;
import org.wpilib.system.Notifier;

public class Robot extends OpModeRobot
{

  public final SwerveDriveMechanism swerve = new SwerveDriveMechanism();

  private final Scheduler scheduler = Scheduler.getDefault();

  private final Notifier simulationNotifier = new Notifier(swerve::simIterate);

  @Override
  public void simulationInit()
  {
    simulationNotifier.startPeriodic(SwerveDriveMechanism.SIMULATION_PERIOD.in(Seconds));
  }

  @Override
  public void robotPeriodic()
  {
    swerve.periodic();
    scheduler.run();
  }
}
```
{% endtab %}
{% endtabs %}

The drive publishes its telemetry under `Mechanisms/swerve`, which the next steps read. Turn `TelemetryVerbosity.HIGH` down once you've finished tuning.

## Bind your controller

{% tabs %}
{% tab title="Commands v2" %}
```java
package first.robot;

import first.robot.subsystems.swervedrive.SwerveDriveSubsystem;
import org.wpilib.command2.Commands;
import org.wpilib.command2.button.CommandXboxController;
import org.wpilib.command2.button.RobotModeTriggers;
import yams.commands2.swerve.SwerveInputStream;

public class RobotContainer
{

  final CommandXboxController driverXbox = new CommandXboxController(0);

  private final SwerveDriveSubsystem swerve = new SwerveDriveSubsystem();

  // Xbox sticks read negative when pushed forward/left, so every axis is negated:
  // left stick forward drives away from the driver station, right stick right spins clockwise.
  private final SwerveInputStream driveAngularVelocity =
      swerve.getAngularVelocityStream(
                () -> -driverXbox.getLeftY(),
                () -> -driverXbox.getLeftX(),
                () -> -driverXbox.getRightX())
            .withDeadband(0.05)
            .withAllianceRelativeControl();

  public RobotContainer()
  {
    configureBindings();
  }

  private void configureBindings()
  {
    // Default drive command
    swerve.setDefaultCommand(swerve.driveFieldRelative(driveAngularVelocity));

    // Utility mode is for live tuning: hold the drive idle so the default command doesn't fight it.
    RobotModeTriggers.utility().whileTrue(Commands.idle(swerve).withName("Live Tuning"));

    // Zero the heading with Menu + View. Use this if the field-relative heading drifts.
    driverXbox.menu().and(driverXbox.view()).onTrue(swerve.zeroOdometryHeading());
  }
}
```
{% endtab %}

{% tab title="Commands v3" %}
In Commands v3 the bindings live in a teleop opmode:

```java
package first.robot.opmodes.teleop;

import first.robot.Robot;
import org.wpilib.command3.Command;
import org.wpilib.command3.button.CommandXboxController;
import org.wpilib.command3.button.RobotModeTriggers;
import org.wpilib.driverstation.XboxController;
import org.wpilib.opmode.OpMode;
import org.wpilib.opmode.Teleop;
import yams.commands3.swerve.SwerveInputStream;

@Teleop(name = "Angular Velocity Control")
public class AngularVelocityTeleop implements OpMode
{

  private final CommandXboxController driverXbox = new CommandXboxController(0);
  private final SwerveInputStream     driveStream;

  public AngularVelocityTeleop(Robot robot)
  {
    // Xbox sticks read negative when pushed forward/left, so every axis is negated.
    XboxController hid = driverXbox.getController();
    driveStream = SwerveInputStream.of(robot.swerve.getDrive(), () -> -hid.getLeftY(), () -> -hid.getLeftX())
        .withControllerRotationAxis(() -> -hid.getRightX())
        .withDeadband(0.05)
        .withAllianceRelativeControl();

    Command driveCommand = robot.swerve.run(coroutine -> {
      while (true)
      {
        robot.swerve.drive(driveStream.get());
        coroutine.yield();
      }
    }).named("Drive Angular Velocity");

    RobotModeTriggers.teleop().whileTrue(driveCommand);

    // Zero the heading with Menu + View. Use this if the field-relative heading drifts.
    driverXbox.menu().and(driverXbox.view()).onTrue(robot.swerve.zeroOdometryHeading());
  }
}
```
{% endtab %}
{% endtabs %}

{% hint style="info" %}
**Why bind `zeroOdometryHeading()` to a button combo?** Gyros can drift, or power on facing the wrong direction. A button combo (Menu + View, or both bumpers) lets the driver instantly re-align field-relative control without touching the Driver Station. Always bind this. It has saved matches. `zeroOdometryHeading()` turns the odometry's heading, which field-relative driving uses, to 0. The gyro itself keeps its reading. It replaces `zeroGyro()`, which YAMS deprecates.
{% endhint %}

Complete projects for both are in the [YAGSL examples](../../../examples).

Build the project, and make sure it compiles.
