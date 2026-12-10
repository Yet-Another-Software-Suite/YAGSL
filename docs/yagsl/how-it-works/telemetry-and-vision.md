---
description: Telemetry verbosity, simulation, and fusing vision pose estimates
---

# Telemetry, simulation and vision

The swerve drive YAGSL builds publishes its state for dashboards, simulates itself when the code runs on your computer, and takes vision measurements to correct its pose. This page explains each.

## Telemetry

YAMS publishes swerve drive and module data to NetworkTables under `Mechanisms/<name>`.

* `<name>` is the telemetry name you pass to `SwerveDriveConfig.withTelemetry(name, ...)`. These docs and the YAGSL examples use `swerve`, so the paths below start with `Mechanisms/swerve`.
* Dashboards (Shuffleboard, Elastic, AdvantageScope) read this data to draw swerve widgets. See the [AdvantageScope guide](../tune-and-extend/set-up-advantagescope.md).
* Every field is also saved to a WPILib DataLog. See [How to view your DataLog in AdvantageScope](../tune-and-extend/view-your-datalog-in-advantagescope.md) to look at a run afterwards.

<figure><img src="../.gitbook/assets/yagsl-telemetry.png" alt="AdvantageScope with Mechanisms/swerve expanded: .type reads SwerveDrive, then chassis, field, gyro (a Rotation2d) with its value, loopTime, maxModuleVelocity, modules, pose, rotation (a Rotation2d) with its value, and states. gyro/value is graphed on the left axis, rising as the robot turns counterclockwise and wrapping at plus or minus pi radians."><figcaption><p>The Mechanisms/swerve NetworkTables tree as seen in AdvantageScope.</p></figcaption></figure>

For example:

```
Mechanisms/swerve/
├── .type                   ("SwerveDrive", so a dashboard can recognize the table)
├── loopTime                (seconds)
├── maxModuleVelocity       (meters per second, the fastest a module can drive)
├── pose                    (Pose2d struct)
├── rotation                (Rotation2d struct, the robot's rotation from odometry, used for the module states)
├── gyro                    (Rotation2d struct, the gyro's rotation)
├── chassis/
│   ├── current             (ChassisVelocities struct, robot-relative, measured)
│   ├── desired              (ChassisVelocities struct, robot-relative, commanded)
│   └── field                (ChassisVelocities struct, field-relative)
├── states/
│   ├── current              (SwerveModuleVelocity[] struct array, measured)
│   └── desired               (SwerveModuleVelocity[] struct array, commanded)
└── modules/<name>/
    ├── encoder              (degrees, the module's raw absolute encoder reading)
    ├── drive/                (that module's drive SmartMotorController telemetry)
    │   ├── current/{stator, supply}            (amps)
    │   └── measurement/{position, velocity}    (meters, meters per second)
    └── azimuth/              (that module's angle/steering SmartMotorController telemetry)
        ├── current/{stator, supply}            (amps)
        ├── mechanism/{position, velocity}      (rotations, rotations per second)
        └── externalencoder/{position, velocity} (rotations, rotations per second)
```

{% hint style="info" %}
Units follow one rule in YAMS:

* **Read-only values** are in rotations and rotations per second.
* **Values you edit for live tuning** are in degrees and RPM.
* **Linear values**, such as the drive wheel's, are in meters and meters per second either way.
{% endhint %}

{% hint style="warning" %}
`modules/<name>/encoder` is the raw absolute encoder reading, in degrees. This is the value you read to determine `absoluteEncoderOffset` for that module. It sits directly under the module's table, as a sibling of `drive` and `azimuth`, not nested inside either of them.
{% endhint %}

How much gets published is controlled by `yams.core.telemetry.enums.TelemetryVerbosity`:

```java
public enum TelemetryVerbosity {
  LOW,   // everything a dashboard's swerve widget needs
  MID,   // adds the field-relative chassis speeds
  HIGH   // adds the live tuning values
}
```

| Verbosity | Swerve drive fields                                                                                                          |
| --------- | ---------------------------------------------------------------------------------------------------------------------------- |
| `LOW`     | `pose`, `rotation`, `gyro`, `states/current`, `states/desired`, `chassis/current`, `chassis/desired` and `maxModuleVelocity` |
| `MID`     | `LOW`'s, and `chassis/field`                                                                                                 |
| `HIGH`    | `MID`'s, and the gains and setpoints for [live tuning](../tune-and-extend/tune-pidf-gains.md)                                |

`.type` is published at every verbosity. `maxModuleVelocity` is the maximum module speed YAGSL works out from your motors, gearing and wheel size.

For example:

```java
var cfg = new SwerveDriveConfig()
    .withSubsystem(this) // .withMechanism(this) for Commands v3
    .withTelemetry("swerve", TelemetryVerbosity.HIGH);

drive = SwerveParser.createSwerveDrive(directory, cfg);
```

The verbosity applies to the drive and its modules, and YAGSL logs the drive, every module and every motor to the DataLog under `Swerve`. To choose the DataLog name, or which fields are published, pass a `SwerveDriveTelemetryConfig` (`yams.core.telemetry.SwerveDriveTelemetryConfig`) instead, with `.withDataLogName(...)`; its modules publish at `LOW`. The DataLog is on by default, so every run is recorded; see [View your DataLog in AdvantageScope](../tune-and-extend/view-your-datalog-in-advantagescope.md).

Telemetry is only published while your code calls `drive.updateTelemetry()` every loop: from the subsystem's `periodic()` in Commands v2, or from `robotPeriodic()` in Commands v3, where a `Mechanism` has no `periodic()` of its own.

{% hint style="warning" %}
Higher telemetry verbosity can induce some lag on the robot and slow down loop cycle times. Be deliberate about what you choose, especially in competition.
{% endhint %}

### Read module telemetry while bringing up a robot

The most useful pair of values while bringing up a new robot are `modules/<name>/encoder` (the raw absolute encoder, in degrees) and `modules/<name>/azimuth/mechanism/position` (the angle mechanism's position as the motor controller reads it, in rotations):

* If the absolute encoder decreases while the module is rotated counter-clockwise (should be CCW+), set `absoluteEncoderInverted` for that module.
* If the drive or angle motor's telemetry decreases when it should be increasing (or vice versa), invert that motor in `inverted.drive`/`inverted.angle`.

See [Determine Motor/Encoder Inversion](../fix-a-problem/determine-inversion.md) for the full procedure.

## Simulation

YAMS simulates the whole swerve drive using the same vendor simulation models as the real hardware, to varying degrees of fidelity per vendor. All you need to do is call `simIterate()` from your subsystem's `simulationPeriodic()` (in Commands v3, from your robot class's `simulationPeriodic()`, or from a `Notifier` as below):

```java
@Override
public void simulationPeriodic()
{
  drive.simIterate();
}
```

Each `simIterate()` simulates 20 ms by default, so the motors only move once per robot loop. On the real robot the motor controllers close their loops every millisecond. So a high gain that works on the robot can ring or buzz in a 20 ms simulation.

To simulate in 1 ms steps:

1. Give the parser a base motor config with `withSimulationPeriod(...)`. Every drive and azimuth motor starts from it.
2. Call `simIterate()` that often from a `Notifier`.

The Commands v3 example does this:

```java
var motorConfig = new SmartMotorControllerConfig(this).withSimulationPeriod(Milliseconds.of(1));
drive = SwerveParser.createSwerveDrive(new File(Filesystem.getDeployDirectory(), "swerve/base"), cfg,
                                       motorConfig);
```

The Commands v3 example starts it in `simulationInit()` with `new Notifier(swerve::simIterate)`. The `Notifier` runs on its own thread. The YAMS `SwerveDrive` holds its own lock, so the robot loop can use the drive at the same time. See the Commands v3 tab of [Write the swerve code](../get-started/write-the-swerve-code.md).

{% hint style="info" %}
[Cosine compensation](module-behaviors.md#cosine-compensation) is tuned for real hardware behavior and can look wrong in simulation. This is expected, not a bug in your config. To compare without it, set `cosineCompensation` to `false` in `swervedrive.json`.
{% endhint %}

If `modules/pidfproperties_sim.json` exists in your config directory, YAGSL reads it in place of `modules/pidfproperties.json` while running in simulation, so simulation gains can differ from the real robot's. The config generator includes one in every download.

For more on WPILib's simulation framework generally:

{% embed url="https://docs.wpilib.org/en/stable/docs/software/wpilib-tools/robot-simulation/introduction.html" %}

## Vision odometry

YAMS's `SwerveDrive` maintains a `SwerveDrivePoseEstimator` internally, and extends its vision-fusion API directly onto `SwerveDrive` so you don't need to construct or manage your own estimator:

```java
drive.addVisionMeasurement(visionPose, timestampSeconds);

// Or with per-measurement standard deviations:
drive.addVisionMeasurement(visionPose, timestampSeconds, visionStdDevs);

// Or set a persistent default:
drive.setVisionMeasurementStdDevs(visionStdDevs);
```

Call this from your vision subsystem (PhotonVision, Limelight, and so on) every time it has a new pose estimate.

* **Drawing vision on the dashboard:** add poses or targets to the drive's own field with `drive.getField2d()`, instead of creating a second `Field2d`.
* **Standard deviations** set how much the pose estimator trusts each vision measurement compared to odometry. Smaller values pull the estimate toward vision harder. Larger values let odometry win.
* Tune them by testing. If the pose drifts or jumps, see [Swerve Drive Drift Causes](../fix-a-problem/swerve-drift-causes.md).
