<h1 align="center">YAGSL</h1>

<p align="center"><b>Yet Another Generic Swerve Library</b><br>
Describe your swerve drive in a web form. Drive it.</p>

<p align="center">
  <a href="https://github.com/Yet-Another-Software-Suite/YAGSL/actions/workflows/ci.yml"><img src="https://github.com/Yet-Another-Software-Suite/YAGSL/actions/workflows/ci.yml/badge.svg" alt="CI"></a>
  <a href="https://github.com/Yet-Another-Software-Suite/YAGSL/actions/workflows/build-examples.yml"><img src="https://github.com/Yet-Another-Software-Suite/YAGSL/actions/workflows/build-examples.yml/badge.svg" alt="Examples"></a>
  <a href="https://github.com/Yet-Another-Software-Suite/YAGSL/releases"><img src="https://img.shields.io/github/v/release/Yet-Another-Software-Suite/YAGSL?label=release&include_prereleases&sort=date" alt="Latest release"></a>
  <a href="LICENSE"><img src="https://img.shields.io/github/license/Yet-Another-Software-Suite/YAGSL" alt="License"></a>
</p>

<p align="center">
  <a href="https://docs.yagsl.com"><b>Documentation</b></a> ·
  <a href="https://config.yagsl.com"><b>Config Generator</b></a> ·
  <a href="https://javadocs.yassrobotics.com/yagsl/">Javadocs</a> ·
  <a href="examples/">Examples</a> ·
  <a href="MIGRATION.md">Upgrading from 2026</a>
</p>

---

YAGSL is an open-source swerve drive library for FRC, developed by current and former BroncBotz mentors. It reads a JSON description of your swerve drive and builds a [YAMS](https://github.com/Yet-Another-Software-Suite/YAMS) `SwerveDrive` from it. It runs on WPILib 2027 and the SystemCore, with Commands v2 or v3.

## Why YAGSL?

- **No swerve math.** Fill in a [web form](https://config.yagsl.com) with your hardware. YAGSL handles the kinematics, odometry and motor setup.
- **Mix and match hardware.** CTRE, REV, Thrifty, Redux and AndyMark motors, encoders and gyros, in any combination.
- **Drive in simulation first.** Test your driving code before the robot is built.
- **Grows with your team.** Vision, drive to a pose, PathPlanner and live tuning are there when you need them.
- **Same code, any robot.** Swap the config folder, and the same code drives a different robot.

## Get started

1. **Create a WPILib 2027 project**, or upgrade a 2026 one with [MIGRATION.md](MIGRATION.md).
2. **Install one YAGSL vendordep**, for the command framework your robot uses. They conflict, so install only one. In VS Code, run **WPILib: Manage Vendor Libraries** → **Install new libraries (online)**, and paste:
   - Commands v2: `https://cdn.yassrobotics.com/yagsl_commands2.json`
   - Commands v3: `https://cdn.yassrobotics.com/yagsl_commands3.json`

   VS Code then offers to install YAMS, which YAGSL needs. Also install the 2027 vendordep for each hardware vendor you use, such as Phoenix 6 or REVLib.
3. **Generate your config** at [config.yagsl.com](https://config.yagsl.com), and unzip it into `src/main/deploy`.
4. **Add the subsystem below** and drive.

[Your first swerve robot](https://docs.yagsl.com/get-started/tutorial) walks through each step.

### Nightly dev builds

To try changes that aren't released yet, install a dev URL instead. A new dev build is made every night that `main` has changed.

- Commands v2: `https://cdn.yassrobotics.com/dev/yagsl/yagsl_commands2.json`
- Commands v3: `https://cdn.yassrobotics.com/dev/yagsl/yagsl_commands3.json`

Only the newest dev build is kept. Use a release at competitions.

## What it looks like

A Commands v2 subsystem. The [examples](examples/) show both command frameworks.

```java
public class SwerveDriveSubsystem extends SubsystemBase
{
  private final SwerveDrive drive;

  public SwerveDriveSubsystem()
  {
    var cfg = new SwerveDriveConfig()
        .withStartingPose(new Pose2d(3, 3, Rotation2d.ZERO))
        .withSubsystem(this)
        .withTranslationController(new PIDController(4, 0, 0))
        .withRotationController(new PIDController(3, 0, 0))
        .withTelemetry("swerve", TelemetryVerbosity.HIGH);

    // Reads the JSON config in deploy/swerve/base and builds the drive.
    drive = SwerveParser.createSwerveDrive(new File(Filesystem.getDeployDirectory(), "swerve/base"), cfg);
  }

  /** Drive field relative from joystick inputs. */
  public Command driveFieldRelative(SwerveInputStream stream)
  {
    return run(() -> drive.setFieldRelativeChassisSpeeds(stream.get()));
  }

  public SwerveInputStream getAngularVelocityStream(DoubleSupplier x, DoubleSupplier y, DoubleSupplier rot)
  {
    return SwerveInputStream.of(drive, x, y, rot);
  }

  /** Make the way the robot faces "forward". Bind it to a button for field recovery. */
  public Command zeroOdometryHeading()
  {
    return runOnce(drive::zeroOdometryHeading);
  }

  @Override
  public void periodic()
  {
    drive.updateTelemetry(); // Updates the pose, so it must run every loop.
  }

  @Override
  public void simulationPeriodic()
  {
    drive.simIterate();
  }
}
```

Then, in `RobotContainer`:

```java
SwerveInputStream driveInput = swerve.getAngularVelocityStream(
        () -> -driverXbox.getLeftY(), () -> -driverXbox.getLeftX(), () -> -driverXbox.getRightX())
    .withDeadband(0.05)
    .withAllianceRelativeControl();

swerve.setDefaultCommand(swerve.driveFieldRelative(driveInput));
driverXbox.menu().and(driverXbox.view()).onTrue(swerve.zeroOdometryHeading());
```

Set your robot's top speed with `withMaximumChassisSpeed(...)` on the `SwerveDriveConfig`. Without it, the joysticks drive at up to 4 m/s and 1 rotation per second.

## Need help?

- [**Find your problem**](https://docs.yagsl.com/fix-a-problem/fix-a-problem): match what your robot is doing to the fix.
- [**Open an issue**](https://github.com/Yet-Another-Software-Suite/YAGSL/issues) for bugs and feature requests.

## Contributing

Pull requests are welcome. Base them on `main`.

## Maintainers

- [thenetworkgrinch](https://github.com/thenetworkgrinch)

## Thanks

- **Team 7900 Trial N' Terror**, for debugging and stability work
- **Team 1466 Webb Robotics**, for Falcon and TalonFX support
