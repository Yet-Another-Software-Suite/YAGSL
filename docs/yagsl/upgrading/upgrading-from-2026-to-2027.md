---
description: >-
  Move a 2026 YAGSL robot project to YAGSL 2027 and the SystemCore, starting
  with the hardware that has no 2027 support
---

# Upgrading from 2026 to 2027

YAGSL was rewritten for 2027. It used to be a complete swerve library; now it reads your JSON configuration and builds a [YAMS](https://yams.yassrobotics.com) `SwerveDrive`, and YAMS does the driving, odometry, simulation and telemetry. This page takes a project on YAGSL `2026.4.1` (WPILib `2026.2.1`) to YAGSL 2027 on WPILib `2027_alpha7` and the SystemCore. Go through the steps in order.

## Steps

{% stepper %}
{% step %}
### Check your hardware

Some 2026 hardware has no 2027 support, and has to be replaced before anything else works: a Pigeon (gen 1), any NavX or NavX2, an SPI or analog gyro, a Talon SRX, a brushed SPARK MAX, and an absolute encoder read through a Talon SRX or a TalonFXS's analog input. Every module now needs an absolute encoder too: the 2026 `none` encoder is gone.

**Check it:** every device on your robot is supported in [Hardware](#hardware).
{% endstep %}

{% step %}
### Move the project to WPILib 2027

Install WPILib `2027_alpha7`, which comes with Java 25. The easiest way to get a 2027 `build.gradle`, `settings.gradle` and `.wpilib/wpilib_preferences.json` is to start from [`example-commands2.zip`](https://github.com/Yet-Another-Software-Suite/YAGSL/releases/latest/download/example-commands2.zip) or [`example-commands3.zip`](https://github.com/Yet-Another-Software-Suite/YAGSL/releases/latest/download/example-commands3.zip), or to create a new project with WPILib `2027_alpha7`.

|  | 2026 | 2027 |
| --- | --- | --- |
| WPILib | `2026.2.1` | `2027_alpha7` (GradleRIO `2027.0.0-alpha-7`) |
| Robot controller | roboRIO | SystemCore |
| Java | 17 | 25 |
| Gradle | 8.10.2 | 9.4.1 |
| GradleRIO plugin | `edu.wpi.first.GradleRIO` | `org.wpilib.GradleRIO` |
| WPILib packages | `edu.wpi.first.*` | `org.wpilib.*` |
| Deploy directory | `/home/lvuser/deploy` | `/home/systemcore/deploy` |

The 2027 `build.gradle` no longer needs `org.dyn4j:dyn4j`.

**Check it:** the project builds on WPILib 2027.
{% endstep %}

{% step %}
### Swap the vendordeps

1. Delete `vendordeps/yagsl.json` and every Phoenix 5 vendordep. Don't use **Check for updates** on `yagsl.json`: it updates to a 2026 build.
2. Install **one** YAGSL vendordep, for your command framework. It brings in the matching YAMS vendordep:
   * Commands v2: `https://cdn.yassrobotics.com/yagsl_commands2.json`
   * Commands v3: `https://cdn.yassrobotics.com/yagsl_commands3.json`
3. Install the 2027 vendordeps for the hardware in your configuration, such as Phoenix 6 or REVLib. YAGSL only loads a vendor's library when your configuration uses that vendor, and a missing one fails with a message naming it. [Vendordeps and offline install](../reference/vendordep-installation.md) lists them.

**Check it:** `vendordeps/` has one `yagsl_commands*.json` and no `yagsl.json`.
{% endstep %}

{% step %}
### Regenerate your configuration

Make a new `swerve/` directory with the [config generator](https://config.yagsl.com). It's faster and safer than porting the JSON by hand. To read off your CAN IDs, offsets, gearing and module locations, open your old configuration in the [2026 config generator](https://config.yagsl.com/old).

Write down which SystemCore CAN bus (`can_s0` to `can_s4`) each device is wired to: the generator asks for it. Then replace `src/main/deploy/swerve` with the new directory, and delete `controllerproperties.json` if it's still there.

To port the files by hand instead, see [The `swerve/` directory](#the-swerve-directory).

**Check it:** the robot program starts in simulation without a configuration error.
{% endstep %}

{% step %}
### Update the code

1. Fix the imports, as in [Imports moved](#imports-moved) and [WPILib packages and types renamed](#wpilib-packages-and-types-renamed).
2. Create the drive from a `SwerveDriveConfig`, as in [Creating the drive](#creating-the-drive), and set the maximum speed with `withMaximumChassisSpeed`.
3. Call `drive.updateTelemetry()` every loop, as in [Update the drive every loop](#update-the-drive-every-loop).
4. Change the driving, gyro and `SwerveInputStream` calls, as in the sections after it, and look up any other method in [Look up a renamed method](#look-up-a-renamed-method).

**Check it:** the project builds, and the robot drives in simulation.
{% endstep %}

{% step %}
### Retune and check on the robot

Your old PID gains don't carry over, because they were in each vendor's own units and the closed loop now outputs volts. Retune them, as in [Practice in simulation](../get-started/practice-in-simulation.md), then deploy and [check and calibrate your hardware](../get-started/04-verify-and-calibrate-hardware.md): every device shows up, the gyro increases counterclockwise, and every module's offset is right.

**Check it:** the robot drives the right way, on blocks first.
{% endstep %}
{% endstepper %}

## Hardware

YAGSL 2027 runs on the SystemCore, which has five CAN buses, `can_s0` to `can_s4`. Only brushless motors are supported.

| Device | Supported in 2027 | Not supported |
| --- | --- | --- |
| Gyros | Pigeon 2.0 (`pigeon2_can`), Redux Canandgyro (`canandgyro_can`), NavX3 on CAN (`navx3_can`) or a SystemCore USB port (`navx3_usb`), and new: the SystemCore's own IMU (`systemcore_internal`) | Pigeon (gen 1); NavX and NavX2 on any port; ADIS16448, ADIS16470, ADXRS450 and analog gyros |
| Motor controllers | TalonFX (Kraken X44, Kraken X60, Falcon 500), TalonFXS, SPARK MAX, SPARK Flex and Thrifty Nova, with a brushless motor | Talon SRX; SPARK MAX with a brushed motor |
| Absolute encoders | CANcoder and Canandmag on CAN; an encoder in a SPARK MAX, SPARK Flex or Nova's data port, when that controller is the angle motor; a duty cycle or analog encoder in a SystemCore SmartIO port; and new: the Spline encoder on CAN | An SRX Mag Encoder through a Talon SRX; an analog encoder on a TalonFXS; an AndyMark hex bore encoder on CAN, `andymarkhexbore_can` (not yet: its DIO, analog and attached types work) |

* A TalonFX or TalonFXS can't read an attached absolute encoder.
* To keep a gyro YAGSL doesn't support, use the `custom` type and read it in your own code. See [Use a custom gyro](../tune-and-extend/use-a-custom-gyro.md).
* Most of the unsupported devices need a library with no WPILib 2027 release yet: Phoenix 5 (Pigeon gen 1, Talon SRX), the NavX2 library (a NavX3 works through StudicaLib) and the AndyMark library. MapleSim is gone too, so YAMS simulates each motor instead, and vision libraries (PhotonLib, Limelight) wait for 2027 releases: the Commands v2 example's vision subsystems are parked in `disabled-vision/`.

{% hint style="warning" %}
ReduxLib 2027 only opens devices through Linux SocketCAN, so a Canandgyro crashes the robot program in desktop simulation on Windows and macOS. Use a different gyro in simulation there, as the examples do with a Pigeon 2.
{% endhint %}

## The `swerve/` directory

The config generator makes these files for you. This section is for porting them by hand, or for understanding what changed.

The directory keeps its layout, minus `controllerproperties.json` (heading control moved to robot code, in [`SwerveInputStream`](#swerveinputstream)), plus an optional `modules/pidfproperties_sim.json` that replaces `pidfproperties.json` in simulation.

{% hint style="danger" %}
The parser ignores fields it doesn't know. An old file still loads, but every renamed field is silently dropped, and a missing `gyro`, `absoluteEncoder`, `inverted` or `location` fails at startup with a `NullPointerException`. Don't assume an old file works because it parses.
{% endhint %}

<details>

<summary><code>swervedrive.json</code></summary>

| 2026 | 2027 | Notes |
| --- | --- | --- |
| `imu: {type, id, canbus}` | `gyro: {type, id, canbus, channel}` | Renamed, with new [type strings](#device-types). `channel` is the USB port for `navx3_usb`. |
| `invertedIMU` | `gyroInvert` | Renamed. Default `false`. |
|  | `gyroAxis` | New. `"yaw"` (default), `"pitch"` or `"roll"`: the gyro axis used as the robot's heading. |
| `modules` | `modules` | Unchanged. Each module's name is its file name without `.json`. |

```json
{
  "gyro": { "type": "pigeon2_can", "id": 13, "canbus": "" },
  "gyroAxis": "yaw",
  "gyroInvert": false,
  "modules": ["frontleft.json", "frontright.json", "backleft.json", "backright.json"]
}
```

</details>

<details>

<summary>Module files (<code>frontleft.json</code> and the others)</summary>

| 2026 | 2027 | Notes |
| --- | --- | --- |
| `drive`, `angle`: `{type, id, canbus}` | Same | New [type strings](#device-types). |
| `encoder: {type, id, canbus}` | `absoluteEncoder: {type, id, channel, canbus}` | Renamed, and required. New [type strings](#device-types). DIO and analog encoders take their port in `channel`, not `id`. |
| `absoluteEncoderOffset` | Same | Degrees, subtracted from the encoder reading, as before. |
| `absoluteEncoderInverted` | Same | Default `false`. |
|  | `absoluteEncoderGearRatio` | New. Default `1`. A reduction between the absolute encoder and the module, used when the module reads the encoder itself rather than through the angle motor controller. |
| `conversionFactors: {drive: {gearRatio, diameter, factor}, angle: {gearRatio, factor}}` | `gearing: {drive: {gearRatio, diameter}, angle: {gearRatio}}` | Renamed, and `factor` is gone. Optional: it overrides `physicalproperties.json` for this module. `gearing.drive` replaces the shared drive gearing when its `gearRatio` isn't `0`, and a module that sets only `gearRatio` keeps the shared wheel diameter. |
| `inverted: {drive, angle}` | Same |  |
| `location: {front, left}` | Same | Inches from the robot's center. |
| `useCosineCompensator` | Removed | Cosine compensation is always on; see [Behavior changes](#behavior-changes). |

```json
{
  "drive": { "type": "sparkmax_neo", "id": 4, "canbus": "" },
  "angle": { "type": "sparkmax_neo", "id": 3, "canbus": "" },
  "absoluteEncoder": { "type": "cancoder_can", "id": 9, "channel": 0, "canbus": "" },
  "inverted": { "drive": false, "angle": false },
  "absoluteEncoderOffset": -114.609,
  "absoluteEncoderInverted": false,
  "location": { "front": 12, "left": 12 }
}
```

</details>

<details>

<summary><code>modules/physicalproperties.json</code></summary>

| 2026 | 2027 | Notes |
| --- | --- | --- |
| `conversionFactors: {drive: {gearRatio, diameter, factor}, angle: {gearRatio, factor}}` | `gearing: {drive: {gearRatio, diameter}, angle: {gearRatio}}` | Renamed. `factor` is gone: give the gear ratio (X:1) and the wheel diameter in inches. |
| `conversionFactor` (deprecated) | Removed |  |
| `currentLimit: {drive, angle}` | `statorCurrentLimit: {drive, angle}` | Renamed. Default `40` and `20` A, as before, but now a stator limit on every motor controller. |
| `rampRate: {drive, angle}` | Removed | No ramp is applied. The old default was 0.25 s. |
| `optimalVoltage` | Removed | No voltage compensation is applied. The old default was 12 V. |
| `friction`, `steerRotationalInertia`, `robotMass`, `wheelGripCoefficientOfFriction` | Removed | They configured the MapleSim simulation, which is gone. |

```json
{
  "gearing": {
    "drive": { "gearRatio": 8.14, "diameter": 4 },
    "angle": { "gearRatio": 12.8 }
  },
  "statorCurrentLimit": { "drive": 40, "angle": 20 }
}
```

</details>

<details>

<summary><code>modules/pidfproperties.json</code></summary>

| 2026 | 2027 | Notes |
| --- | --- | --- |
| `p`, `i`, `d` | Same | Different units: the closed loop outputs volts, from an error in rotations (meters for the drive). Retune them. |
| `f` | Removed | It was not a general feedforward: SPARKs and the Nova ignored it, and the TalonFX and TalonFXS used it as kS. |
| `iz`, `output: {min, max}` | Removed |  |
|  | `s`, `v`, `a` | New. A `SimpleMotorFeedforward` for each motor, default `0`. When the drive's `v` is `0`, YAGSL works it out from the drive motor's free speed and gearing. |

```json
{
  "drive": { "p": 0, "i": 0, "d": 0, "s": 0, "v": 0, "a": 0 },
  "angle": { "p": 0, "i": 0, "d": 0, "s": 0, "v": 0, "a": 0 }
}
```

</details>

### Device types

Every `type` is now `<device>_<connection>`, or `<controller>_<motor>` for a motor controller, such as `pigeon2_can`, `sparkmax_neo` or `cancoder_can`. [Device Type Strings](../reference/json-schema/device-types.md) lists them all.

<details>

<summary>Old gyro types</summary>

| 2026 | 2027 |
| --- | --- |
| `pigeon2` | `pigeon2_can` |
| `canandgyro` | `canandgyro_can` |
| `navx3` | `navx3_can`. Its `canbus` is now used. |
|  | `navx3_usb`: a NavX3 on a SystemCore USB port, with the port (0 to 3) in `channel` |
|  | `systemcore_internal`: the IMU built into the SystemCore |
|  | `custom`: YAGSL builds no gyro, and you supply it with `SwerveDriveConfig.withGyro(...)` |

</details>

<details>

<summary>Old motor controller types</summary>

Controllers are `talonfx`, `talonfxs`, `sparkmax`, `sparkflex` and `nova`. Motors are `neo`, `neo2`, `neo550`, `vortex`, `minion`, `pulsar`, `krakenx44`, `krakenx60`, `falcon` and `falcon500`. A TalonFX only takes `krakenx44`, `krakenx60`, `falcon` and `falcon500`.

| 2026 | 2027 |
| --- | --- |
| `neo`, `sparkmax`, `sparkmax_neo` | `sparkmax_neo` |
| `neo550`, `sparkmax_neo550` | `sparkmax_neo550` |
| `sparkmax_vortex`, `sparkmax_minion` | Same |
| `sparkflex`, `sparkflex_vortex` | `sparkflex_vortex` |
| `sparkflex_neo`, `sparkflex_neo550`, `sparkflex_minion` | Same |
| `falcon`, `falcon500` | `talonfx_falcon` |
| `talonfx`, `krakenx60` | `talonfx_krakenx60` |
| `krakenx44` | `talonfx_krakenx44` |
| `falcon500foc`, `krakenx60foc` | `talonfx_falcon` or `talonfx_krakenx60` |
| `talonfxs_neo`, `talonfxs_neo550`, `talonfxs_vortex`, `talonfxs_minion` | Same |
| `nova_neo`, `nova_neo550`, `nova_vortex`, `nova_minion` | Same |
|  | `sparkmax_pulsar`, `sparkflex_pulsar`, `talonfxs_pulsar`, `nova_pulsar` |

</details>

<details>

<summary>Old absolute encoder types</summary>

`_attached` encoders plug into the angle motor controller's data port, and `_dio` and `_analog` encoders into a SystemCore SmartIO port, given in `channel`.

| 2026 | 2027 |
| --- | --- |
| `cancoder` | `cancoder_can` |
| `canandmag_can`, `canandcoder_can` | `canandmag_can` |
| `integrated`, `attached`, `sparkflex_integrated`, `sparkflex_attached` | `revthroughbore_attached`, or the attached encoder's own type below |
| `canandmag`, `canandcoder`, `sparkflex_canandmag`, `sparkflex_canandcoder` | `canandmag_attached` |
| `sparkmax_analog` | `analog_attached` |
| `sparkmax_analog5v` | `analog5v_attached` |
| `thrifty_nova_rev` | `revthroughbore_attached` |
| `thrifty_nova_redux` | `canandmag_attached` |
| `thrifty_nova_srx_mag` | `srxmag_attached` |
| `throughbore`, `rev_hex`, `dutycycle` (DIO, port in `id`) | `revthroughbore_dio`, port in `channel` |
| `am_mag` (DIO) | `andymarkhexbore_dio` |
| `ctre_mag` (DIO) | `revthroughbore_dio`: every `_dio` type reads a duty cycle encoder |
| `thrifty`, `ma3`, `analog` (analog input, port in `id`) | `thrifty_analog`, `srxmag_analog` or `andymarkhexbore_analog`, port in `channel` |
|  | `splineencoder_can`, `thrifty_attached`, `srxmag_attached`, `dutycycle_attached`, `canandmag_dio` |

</details>

### CAN buses

In 2026 only CTRE devices read `canbus`. Now every device reads it the same way:

| `canbus` | Bus |
| --- | --- |
| `""`, `null` or missing | SystemCore `can_s0` |
| `"0"` to `"4"` | SystemCore `can_s0` to `can_s4` |
| `"5"` to `"24"` | Motioncore `can_d0` to `can_d19` |
| `"CAN_S0"` to `"CAN_S4"`, `"CAN_D0"` to `"CAN_D19"` | The same buses by name |
| Any other number | An error, for every vendor |
| Any other string | Passed to the vendor: a CANivore's name for CTRE devices, or a ReduxLib bus string |

* CTRE devices with an empty `canbus` are on `can_s0`, not Phoenix 6's SystemCore default `can_s2`. If yours are wired to `can_s2`, set `"canbus": "2"`.
* REV, ThriftyBot and Studica devices only take a bus number or name.
* A CTRE device on a CANivore keeps the CANivore's name.

See [Put devices on a different CAN bus](../tune-and-extend/choose-a-can-bus.md).

## The code

Each change below shows the 2026 code and what it becomes. [Look up a renamed method](#look-up-a-renamed-method) has every other rename.

### Imports moved

`SwerveDrive` and `SwerveInputStream` moved to YAMS, and the parser has one package per command framework. Use `commands2` or `commands3` to match the vendordep you installed.

```java
// Before (2026)
import swervelib.SwerveDrive;
import swervelib.SwerveInputStream;
import swervelib.parser.SwerveParser;
```

```java
// After (2027)
import swervelib.commands2.SwerveParser;
import yams.commands2.swerve.SwerveDrive;
import yams.commands2.swerve.SwerveInputStream;
```

Any other `swervelib.parser.*` import becomes `swervelib.core.parser.*`, and `swervelib.SwerveModule` becomes `yams.core.mechanisms.swerve.SwerveModule`. The rest of `swervelib` is gone: `SwerveController`, `SwerveDriveTest`, `math`, `imu`, `encoders`, `motors`, `simulation` and `telemetry`.

### WPILib packages and types renamed

Replace `edu.wpi.first.wpilibj2.command` with `org.wpilib.command2`, then `edu.wpi.first.` with `org.wpilib.`. The swerve types were renamed too:

```java
// Before (2026)
ChassisSpeeds speeds = new ChassisSpeeds(1.0, 0, 0);
double forward = speeds.vxMetersPerSecond;
SwerveModuleState state = module.getState();
```

```java
// After (2027)
ChassisVelocities speeds = new ChassisVelocities(1.0, 0, 0);
double forward = speeds.vx;
SwerveModuleVelocity state = module.getState();
```

The other renames you are likely to meet: `Pose2d.kZero` and `Rotation2d.kZero` become `Pose2d.ZERO` and `Rotation2d.ZERO`, `SwerveModulePosition.distanceMeters` becomes `distance`, `Translation2d.getAngle()` returns an `Optional<Rotation2d>`, and `DriverStation.getAlliance()` and `Alliance.Red` become `MatchState.getAlliance()` and `Alliance.RED`.

### Creating the drive

The drive is described by a `SwerveDriveConfig`, and the parser fills in the modules, the gyro and the maximum module speed. `parse` and `createSwerveDrive` are static and can't be chained.

```java
// Before (2026)
SwerveDriveTelemetry.verbosity = TelemetryVerbosity.HIGH;
SwerveDrive drive = new SwerveParser(directory).createSwerveDrive(maximumSpeed, startingPose);
```

```java
// After (2027)
SwerveDriveConfig cfg = new SwerveDriveConfig()
    .withSubsystem(this)
    .withStartingPose(startingPose)
    .withMaximumChassisSpeed(MetersPerSecond.of(4.5), RotationsPerSecond.of(1.5))
    .withTranslationController(new PIDController(5, 0, 0))
    .withRotationController(new PIDController(5, 0, 0))
    .withTelemetry("swerve", new SwerveDriveTelemetryConfig(TelemetryVerbosity.HIGH));

SwerveParser.parse(directory);
SwerveDrive drive = SwerveParser.createSwerveDrive(cfg);
```

On Commands v3, use `withMechanism(this)` in place of `withSubsystem(this)`. `SwerveDriveConfig` comes from `yams.commands2.config` (or `commands3`), and the telemetry classes from `yams.core.telemetry`. Don't set the modules, the gyro or the discretization time yourself. `SwerveParser.createSwerveDriveDevices(cfg)` also returns the vendor devices YAGSL created: see [Access raw hardware devices](../tune-and-extend/access-raw-hardware-devices.md). PathPlanner works with Commands v2 only; on Commands v3, use `driveToPose(...)`.

### Update the drive every loop

The 2026 drive updated its odometry on its own thread. Now the pose only updates when you call `updateTelemetry()`.

```java
// Before (2026)
// Nothing: the odometry thread updated the pose.
```

```java
// After (2027), in the drive subsystem
@Override
public void periodic() {
  drive.updateTelemetry();
}

@Override
public void simulationPeriodic() {
  drive.simIterate();
}
```

A Commands v3 `Mechanism` has no `periodic()`: call `updateTelemetry()` from `Robot.robotPeriodic()`, and `simIterate()` from `Robot.simulationPeriodic()`.

### Driving

The driving methods take a `ChassisVelocities`, and open loop driving is gone.

```java
// Before (2026)
drive.drive(new Translation2d(x, y), rotation, true, false); // field relative, closed loop
drive.drive(robotRelativeSpeeds);
```

```java
// After (2027)
drive.setFieldRelativeChassisSpeeds(new ChassisVelocities(x, y, rotation));
drive.setRobotRelativeChassisSpeeds(robotRelativeSpeeds);
```

### The gyro

Read the heading from the gyro's attitude or the pose, and set where the robot faces with the pose instead of a gyro offset.

```java
// Before (2026)
Rotation2d heading = drive.getYaw();
drive.setGyroOffset(new Rotation3d());
```

```java
// After (2027)
Rotation2d heading = drive.getPose().getRotation();
drive.resetOdometry(new Pose2d(drive.getPose().getTranslation(), Rotation2d.ZERO));
```

`getGyroRotation3d()` still returns the gyro's own attitude.

### `SwerveInputStream`

Most of its methods gained a `with` prefix. `SwerveDrive.driveFieldOriented(...)` is gone: drive the stream's field relative speeds yourself.

```java
// Before (2026)
SwerveInputStream input = SwerveInputStream.of(drive, () -> -controller.getLeftY(), () -> -controller.getLeftX())
    .withControllerRotationAxis(() -> -controller.getRightX())
    .deadband(0.1)
    .scaleTranslation(0.8)
    .allianceRelativeControl(true);
setDefaultCommand(driveFieldOriented(input));
```

```java
// After (2027)
SwerveInputStream input = SwerveInputStream.of(drive, () -> -controller.getLeftY(), () -> -controller.getLeftX())
    .withControllerRotationAxis(() -> -controller.getRightX())
    .withDeadband(0.1)
    .withScaleTranslation(0.8)
    .withAllianceRelativeControl();
setDefaultCommand(run(() -> drive.setFieldRelativeChassisSpeeds(input.get())));
```

Heading, aim and translation-only control use the rotation PID from `SwerveDriveConfig.withRotationController(...)`, which replaces `controllerproperties.json`'s `heading` PID, and throw if it isn't set.

### Look up a renamed method

When the build can't find a method, look it up here.

<details>

<summary><code>SwerveDrive</code></summary>

| 2026 | 2027 |
| --- | --- |
| `drive(ChassisSpeeds)`, `setChassisSpeeds(ChassisSpeeds)` | `setRobotRelativeChassisSpeeds(ChassisVelocities)` |
| `driveFieldOriented(ChassisSpeeds)` | `setFieldRelativeChassisSpeeds(ChassisVelocities)` |
| `drive(Translation2d, double, boolean fieldRelative, boolean isOpenLoop)` | Build a `ChassisVelocities` and call one of the two above. Open loop is gone. |
| `drive(ChassisSpeeds, Translation2d centerOfRotation)` | `SwerveDriveConfig.withCenterOfRotation(...)` |
| `driveFieldOrientedAndRobotOriented(...)` | Removed. Add the two with `ChassisVelocities.toRobotRelative(...)` and `plus(...)`. |
| `drive(ChassisSpeeds, SwerveModuleState[], Force[])` (PathPlanner) | `setRobotRelativeChassisSpeeds(ChassisVelocities, Force[])` |
| `setModuleStates(SwerveModuleState[], boolean)` | `setSwerveModuleStates(SwerveModuleVelocity[])` |
| `getPose()`, `resetOdometry(Pose2d)`, `zeroGyro()` | Same. `resetOdometry` also resets the gyro to the pose's heading. |
| `getOdometryHeading()` | `getPose().getRotation()` |
| `getYaw()`, `getPitch()`, `getRoll()`, `getGyroRotation3d()` | `getGyroRotation3d()` |
| `getGyro()` | `createSwerveDriveDevices(cfg).gyro()` |
| `setGyro(Rotation3d)`, `setGyroOffset(Rotation3d)` | `resetOdometry(Pose2d)`: the pose estimator keeps the offset between the gyro and the pose |
| `addVisionMeasurement(...)`, `setVisionMeasurementStdDevs(...)` | Same |
| `getRobotVelocity()`, `getFieldVelocity()` | `getRobotRelativeSpeed()`, `getFieldRelativeSpeed()` |
| `getStates()` | `getModuleStates()`. Also new: `getDesiredModuleStates()`, `getDesiredChassisSpeeds()`. |
| `getModulePositions()`, `getModules()`, `lockPose()` | Same |
| `getModuleMap()` | `getModule(String name)`, which returns an `Optional` |
| `kinematics` | `getKinematics()` |
| `field`, `postTrajectory(Trajectory)` | `getField2d()`, then `getObject(name).setTrajectory(...)` |
| `setMotorIdleMode(boolean)` | Per motor: `module.getDriveMotorController().setZeroPower(MotorMode.BRAKE)` |
| `setMaximumAttainableSpeeds(...)`, `setMaximumAllowableSpeeds(...)` | `SwerveDriveConfig.withMaximumChassisSpeed(...)`, `withMaximumModuleSpeed(...)` |
| `getMaximumChassisVelocity()`, `getMaximumChassisAngularVelocity()` | `getConfig().getMaximumChassisLinearVelocity()`, `getMaximumChassisAngularVelocity()`, both `Optional` |
| `setHeadingCorrection(...)`, `getSwerveController()` | Removed. Use `SwerveInputStream` heading control and `SwerveDriveConfig.withRotationController(...)`. |
| `setChassisDiscretization(...)` | Set by the parser to 20 ms |
| `setAngularVelocityCompensation(...)` | `SwerveDriveConfig.withGyroAngularVelocityScaleFactor(double)` |
| `setCosineCompensator(boolean)` | Per module: `module.getConfig().withCosineCompensation(boolean)` |
| `setModuleStateOptimization(boolean)` | `SwerveDriveConfig.withModuleStateOptimization(boolean)` |
| `replaceSwerveModuleFeedforward(...)` | Per module: `module.getDriveMotorController().setFeedforward(kS, kV, kA, kG)` |
| `pushOffsetsToEncoders()`, `restoreInternalOffset()`, `useExternalFeedbackSensor()`, `useInternalFeedbackSensor()` | Removed. The parser uses an absolute encoder attached to the angle motor controller as its feedback. |
| `setModuleEncoderAutoSynchronize(...)`, `synchronizeModuleEncoders()` | Removed. `module.seedAzimuthEncoder()` reseeds a module's angle from its absolute encoder. |
| `setAutoCenteringModules(boolean)`, `resetDriveEncoders()`, `setAngleMotorConversionFactor(...)`, `setDriveMotorConversionFactor(...)`, `updateCacheValidityPeriods(...)`, `setOdometryPeriod(...)`, `stopOdometryThread()` | Removed |
| `getMapleSimDrive()`, `getSimulationDriveTrainPose()` | `getSimPose()` |

New: the `driveToPose(Pose2d)` and `drive(Supplier<ChassisVelocities>)` commands, `driveToPoseSetpoint(...)`, `isNear(...)`, `setAzimuthAngles(Rotation2d)`, `stop()`, and `SwerveDriveConfig.withAntiTipping(...)`. See [Drive to a pose](../tune-and-extend/drive-to-a-pose.md).

`drive(Supplier<ChassisVelocities>)` drives **robot-relative**, but `SwerveInputStream.get()` gives **field-relative** speeds. Drive a stream with `run(() -> drive.setFieldRelativeChassisSpeeds(stream.get()))`, as the examples do.

</details>

<details>

<summary><code>SwerveModule</code></summary>

| 2026 | 2027 |
| --- | --- |
| `getState()`, `getPosition()` | Same |
| `setDesiredState(...)` | `setSwerveModuleState(SwerveModuleVelocity)` |
| `setAngle(double)` | `setAzimuthAngle(Rotation2d)` |
| `getDriveMotor()`, `getAngleMotor()` | `getDriveMotorController()`, `getAzimuthMotorController()` |
| `getRawAbsolutePosition()` | `getRawAbsoluteEncoderAngle()` |
| `getAbsolutePosition()` | `getConfig().getAbsoluteEncoderAngle()` |
| `queueSynchronizeEncoders()` | `seedAzimuthEncoder()` |
| `moduleNumber`, `configuration` | `getName()`, `getConfig()` |
| `setAntiJitter(...)` | `getConfig().withVelocityDeadband(LinearVelocity)` |

</details>

<details>

<summary><code>SwerveInputStream</code></summary>

`SwerveInputStream` moved to YAMS, and most of its methods gained a `with` prefix.

| 2026 | 2027 |
| --- | --- |
| `of(drive, x, y)` | Same. Also new: `of(drive, x, y, rotation)`. |
| `copy()` | `clone()` |
| `robotRelative(...)`, `allianceRelativeControl(...)` | `withRobotRelative(...)`, `withAllianceRelativeControl(...)` |
| `translationHeadingOffset(...)` | `withTranslationHeadingOffset(Rotation2d[, BooleanSupplier])` |
| `cubeRotationControllerAxis(...)`, `cubeTranslationControllerAxis(...)` | `withCubeRotationControllerAxis(...)`, `withCubeTranslationControllerAxis(...)` |
| `withControllerRotationAxis(...)`, `withControllerHeadingAxis(...)` | Same |
| `deadband(double)` | Same, or `withDeadband(double)` |
| `scaleTranslation(...)`, `scaleRotation(...)` | `withScaleTranslation(...)`, `withScaleRotation(...)` |
| `headingWhile(...)` | `withHeadingControl(BooleanSupplier)` |
| `aim(...)` and `aimWhile(...)` | `withAim(Supplier<Pose2d>, BooleanSupplier)` |
| `aimLookahead(...)`, `aimFeedforward(kS, kV, kA)`, `aimHeadingOffset(...)` | `withAimLookahead(...)`, `withAimFeedforward(SimpleMotorFeedforward)`, `withAimHeadingOffset(...)` |
| `aimLock(Angle)` | Same |
| `translationOnlyWhile(...)` | `withTranslationOnly(BooleanSupplier)` |
| `translationOnlyHeading(...)` | Removed. The heading is captured when translation-only mode starts. |
| `driveToPose(...)`, `driveToPoseEnabled(...)`, `atTargetPose(...)` | Removed. Use the `SwerveDrive.driveToPose(Pose2d)` command and `isNear(...)`. |

Heading, aim and translation-only control use the rotation PID from `SwerveDriveConfig.withRotationController(...)`, which replaces `controllerproperties.json`'s `heading` PID. They throw if it isn't set. There's no replacement for the old `SwerveController`'s slew rate limiters.

</details>

### Behavior changes

* **Closed loop only.** Open loop driving is gone: both motors always run closed loop.
* **No odometry thread.** The pose only updates in `updateTelemetry()`; call it every loop.
* **Maximum speed.** YAGSL works out the maximum module speed from the drive motor's free speed and gearing, but doesn't set a maximum chassis speed. Without `withMaximumChassisSpeed`, `SwerveInputStream` scales the joysticks to 4 m/s and 1 rotation per second.
* **Current limits.** `statorCurrentLimit` is a stator limit on every motor controller. In 2026 `currentLimit` was a supply limit on a TalonFX or TalonFXS, and the smart current limit on a SPARK.
* **No ramp and no voltage compensation.** The old 0.25 s ramp and 12 V compensation are gone.
* **Drive feedforward.** When the drive's `v` is `0`, kV is 12 V divided by the wheel's speed at the motor's free speed. In 2026 it was 12 V divided by the maximum speed you passed in. The angle motor gets no automatic feedforward.
* **Cosine compensation** is always on. Robot code can turn it off per module with `module.getConfig().withCosineCompensation(false)`.
* **Idle modes.** Drive motors coast and angle motors brake.
* **Absolute encoder feedback.** An absolute encoder attached to the angle motor controller, or a CANcoder with a TalonFX or TalonFXS angle motor, becomes the motor controller's feedback sensor. The exception is `analog_attached` or `analog5v_attached` on a SPARK, which YAMS can't use as feedback. Other encoders are read by the module.
* **Gyro.** YAMS applies `gyroAxis` and `gyroInvert` to the gyro's full 3D attitude. Check that the heading increases counterclockwise before driving.
* **Telemetry.** The drive publishes to NetworkTables under `Mechanisms/<telemetry name>` and logs to a DataLog. The verbosity levels are `LOW`, `MID` and `HIGH`, replacing `NONE`, `LOW`, `INFO`, `POSE`, `HIGH` and `MACHINE`.
* **Simulation.** MapleSim is gone. YAMS simulates each motor with its vendor's simulation, and the examples add a simulated battery. `pidfproperties_sim.json` holds simulation gains.
* **Validation.** The old warnings for CAN IDs above 40 and for a module at the robot's center are gone.

## Quick checklist

* [ ] Install WPILib 2027 and the 2027 builds of your vendor libraries, and swap in the 2027 YAGSL vendordep.
* [ ] Regenerate your `deploy/swerve` configuration with the config generator.
* [ ] Change the `swervelib` imports to their `swervelib.commands2` (or `commands3`), `swervelib.core` and `yams` packages.
* [ ] Replace `edu.wpi.first.*` with `org.wpilib.*`, and `ChassisSpeeds`/`SwerveModuleState` with `ChassisVelocities`/`SwerveModuleVelocity`.
* [ ] Create the drive from a `SwerveDriveConfig` with `SwerveParser.parse(directory)` and `SwerveParser.createSwerveDrive(cfg)`, and set `withMaximumChassisSpeed`.
* [ ] Call `drive.updateTelemetry()` every loop, and `drive.simIterate()` in simulation.
* [ ] Replace `drive(...)` and `driveFieldOriented(...)` with `setRobotRelativeChassisSpeeds(...)` and `setFieldRelativeChassisSpeeds(...)`.
* [ ] Read the heading from `getPose().getRotation()`, and replace gyro offsets with `resetOdometry(...)`.
* [ ] Add the `with` prefix to the `SwerveInputStream` methods, and set `withRotationController(...)` if you use heading or aim control.
* [ ] Look up any other method the build can't find in [Look up a renamed method](#look-up-a-renamed-method).
* [ ] Retune the drive and check it on the robot.
