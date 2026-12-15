# 4. Write the swerve code

Wire YAGSL into your robot code. `SwerveParser` reads your `swerve/base` config folder and builds a YAMS `SwerveDrive` for you. You only write the subsystem (Commands v2) or mechanism (Commands v3) around it, and the controller bindings.

## Create a swerve subsystem

Click an ⓘ in the code for what it means.

{% tabs %}
{% tab title="Commands v2" %}
The complete file:

<pre class="language-java"><code class="lang-java">package first.robot.subsystems.swervedrive;

import java.io.File;
import java.util.function.DoubleSupplier;
import org.wpilib.command2.Command;
import org.wpilib.command2.Commands;
import org.wpilib.command2.SubsystemBase;
import org.wpilib.math.controller.PIDController;
import org.wpilib.math.geometry.Pose2d;
import org.wpilib.math.geometry.Rotation2d;
import org.wpilib.system.Filesystem;
import swervelib.commands2.SwerveParser;
import yams.commands2.config.SwerveDriveConfig;
import yams.commands2.swerve.SwerveDrive;
import yams.commands2.swerve.SwerveInputStream;
import yams.core.telemetry.enums.TelemetryVerbosity;

public class SwerveDriveSubsystem extends SubsystemBase
{

  private final SwerveDrive drive;

  public SwerveDriveSubsystem()
  {
    var cfg = new SwerveDriveConfig()
        .withStartingPose(new Pose2d(<a data-footnote-ref href="#user-content-fn-1" title="note">3, 3, Rotation2d.ZERO</a>))
        .withSubsystem(this)
        // Live tuning (steps 5 and 7) needs both drive-to-pose controllers.
        .withTranslationController(new PIDController(<a data-footnote-ref href="#user-content-fn-2" title="note">4</a>, 0, 0))
        .withRotationController(new PIDController(<a data-footnote-ref href="#user-content-fn-3" title="note">3</a>, 0, 0))
        .withTelemetry(<a data-footnote-ref href="#user-content-fn-4" title="note">"swerve"</a>, <a data-footnote-ref href="#user-content-fn-5" title="note">TelemetryVerbosity.HIGH</a>);

    drive = SwerveParser.createSwerveDrive(new File(Filesystem.getDeployDirectory(), <a data-footnote-ref href="#user-content-fn-6" title="note">"swerve/base"</a>), cfg);
  }

  public SwerveInputStream getAngularVelocityStream(DoubleSupplier x, DoubleSupplier y,
                                                    DoubleSupplier rot)
  {
    return SwerveInputStream.of(drive, x, y, rot);
  }

  /** Drive with a field relative SwerveInputStream. */
  public Command driveFieldRelative(SwerveInputStream stream)
  {
    return run(() -&gt; drive.setFieldRelativeChassisSpeeds(stream.get())).withName("Drive Field Relative");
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

  @Override
  public void simulationPeriodic()
  {
    drive.<a data-footnote-ref href="#user-content-fn-7" title="note">simIterate</a>();
  }
}
</code></pre>
{% endtab %}

{% tab title="Commands v3" %}
<pre class="language-java"><code class="lang-java">package first.robot.mechanisms;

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
import yams.core.telemetry.enums.TelemetryVerbosity;

public class SwerveDriveMechanism implements Mechanism
{

  /** How much time each simIterate() simulates. The robot steps the simulation this often. */
  public static final Time SIMULATION_PERIOD = Milliseconds.of(1);

  private final SwerveDrive drive;

  public SwerveDriveMechanism()
  {
    var cfg = new SwerveDriveConfig()
        .withStartingPose(new Pose2d(<a data-footnote-ref href="#user-content-fn-1" title="note">3, 3, Rotation2d.ZERO</a>))
        .withMechanism(this)
        // Live tuning (steps 5 and 7) needs both drive-to-pose controllers.
        .withTranslationController(new PIDController(<a data-footnote-ref href="#user-content-fn-2" title="note">4</a>, 0, 0))
        .withRotationController(new PIDController(<a data-footnote-ref href="#user-content-fn-3" title="note">3</a>, 0, 0))
        .withTelemetry(<a data-footnote-ref href="#user-content-fn-4" title="note">"swerve"</a>, <a data-footnote-ref href="#user-content-fn-5" title="note">TelemetryVerbosity.HIGH</a>);

    // Every drive and azimuth motor's config starts from a copy of this one, then YAGSL applies the JSON on top.
    var motorConfig = new SmartMotorControllerConfig(this).withSimulationPeriod(SIMULATION_PERIOD);
    drive = SwerveParser.createSwerveDrive(new File(Filesystem.getDeployDirectory(), <a data-footnote-ref href="#user-content-fn-6" title="note">"swerve/base"</a>), cfg,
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
    return run(coroutine -&gt; drive.zeroOdometryHeading()).named("Zero Odometry Heading");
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
</code></pre>

Call `periodic()` from your robot class, before the scheduler runs.

In simulation, a `Notifier` started in `simulationInit()` calls `simIterate()` every millisecond. On the real robot the motor controllers close their loops every millisecond, so this matches them much better than one 20 ms step per loop. The `Notifier` runs on its own thread, and the YAMS `SwerveDrive` holds its own lock, so the robot loop can use the drive at the same time:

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
The complete file:

<pre class="language-java"><code class="lang-java">package first.robot;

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
                () -&gt; -driverXbox.getLeftY(),
                () -&gt; -driverXbox.getLeftX(),
                () -&gt; -driverXbox.getRightX())
            .withDeadband(<a data-footnote-ref href="#user-content-fn-8" title="note">0.05</a>)
            .<a data-footnote-ref href="#user-content-fn-9" title="note">withAllianceRelativeControl</a>();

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
</code></pre>
{% endtab %}

{% tab title="Commands v3" %}
In Commands v3 the bindings live in a teleop opmode:

<pre class="language-java"><code class="lang-java">package first.robot.opmodes.teleop;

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
    driveStream = SwerveInputStream.of(robot.swerve.getDrive(), () -&gt; -hid.getLeftY(), () -&gt; -hid.getLeftX())
        .withControllerRotationAxis(() -&gt; -hid.getRightX())
        .withDeadband(<a data-footnote-ref href="#user-content-fn-8" title="note">0.05</a>)
        .<a data-footnote-ref href="#user-content-fn-9" title="note">withAllianceRelativeControl</a>();

    Command driveCommand = robot.swerve.run(coroutine -&gt; {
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
</code></pre>
{% endtab %}
{% endtabs %}

{% hint style="info" %}
**Why bind `zeroOdometryHeading()` to a button combo?** Gyros can drift, or power on facing the wrong direction. A button combo (Menu + View, or both bumpers) lets the driver instantly re-align field-relative control without touching the Driver Station. Always bind this. It has saved matches. `zeroOdometryHeading()` turns the odometry's heading, which field-relative driving uses, to 0. The gyro itself keeps its reading. It replaces `zeroGyro()`, which YAMS deprecates.
{% endhint %}

Complete projects for both are in the [YAGSL examples](../../../examples).

Build the project, and make sure it compiles.

[^1]: Where the robot starts on the field: `x` and `y` in meters, then its heading as a `Rotation2d`.

    In 2027 the field's origin is its center, +X points toward the blue alliance and +Y toward the scoring table. So here the robot is 3 m toward the blue alliance and 3 m toward the scoring table, facing 0°, toward the blue alliance. Odometry starts from this pose.

[^2]: `kP` of the drive-to-pose translation controller.

    **Units:** meters per second of speed per meter from the target

    Live tuning only shows up when both drive-to-pose controllers are set, even if you only tune the modules. See [Drive to a pose](../tune-and-extend/drive-to-a-pose.md).

[^3]: `kP` of the drive-to-pose rotation controller, which heading control uses too.

    **Units:** radians per second of turn per radian of heading error

[^4]: The drive's telemetry name. The drive publishes under `Mechanisms/swerve` in NetworkTables, where the next steps read it.

[^5]: How much the drive publishes: `LOW` is what a dashboard's swerve widget needs, `MID` adds the field-relative chassis speeds, and `HIGH` adds the live tuning values.

    Live tuning needs `HIGH`. See [Telemetry](../how-it-works/telemetry-and-vision.md).

[^6]: The config folder YAGSL reads, inside `src/main/deploy`. It must match where your JSON files are: `src/main/deploy/swerve/base`.

    See [Directory layout](../reference/json-schema/README.md#directory-layout).

[^7]: Steps the simulated swerve drive. `simulationPeriodic()` only runs in simulation, so this never runs on the real robot.

[^8]: How far a stick has to move before it counts, as a fraction of its full travel.

    `0.05` is 5%, so a stick resting a little off center doesn't creep the robot.

[^9]: On the blue alliance, turns the sticks around 180° so pushing forward still drives away from your driver station. The field's +X points toward the blue alliance, so a blue driver looks toward -X.
