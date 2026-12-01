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

1. Fix the imports with the [import rules](#import-rules), and rename the [WPILib types](#wpilib-types-renamed).
2. Create the drive from a `SwerveDriveConfig`, as in [Creating the drive](#creating-the-drive), and set the maximum speed with `withMaximumChassisSpeed`.
3. Call `drive.updateTelemetry()` every loop, as in [Update the drive every loop](#update-the-drive-every-loop).
4. Change the driving, gyro and `SwerveInputStream` calls, as in the sections after it, and any other method from [Renamed methods](#renamed-methods) and [Removed methods](#removed-methods).

**Check it:** the project builds, and the robot drives in simulation.
{% endstep %}

{% step %}
### Retune and check on the robot

Your old PID gains don't carry over, because they were in each vendor's own units and the closed loop now outputs volts. Retune them, as in [Practice in simulation](../get-started/practice-in-simulation.md), then deploy and [check and calibrate your hardware](../get-started/04-verify-and-calibrate-hardware.md): every device shows up, the gyro increases counterclockwise, and every module's offset is right.

**Check it:** the robot drives the right way, on blocks first.
{% endstep %}
{% endstepper %}

## Hardware

YAGSL 2027 runs on the SystemCore, which has five CAN buses, `can_s0` to `can_s4`. Only brushless motors are supported. Each device below shows its 2027 `type`, and the 2026 types it replaces.

<table><thead><tr><th width="160">Device</th><th>Supported in 2027</th><th>Not supported</th></tr></thead><tbody>
<tr><td>Gyros</td><td><ul>
<li>Pigeon 2.0: <code>pigeon2_can</code> (was <code>pigeon2</code>)</li>
<li>Redux Canandgyro: <code>canandgyro_can</code> (was <code>canandgyro</code>)</li>
<li>NavX3 on CAN: <code>navx3_can</code> (was <code>navx3</code>). Its <code>canbus</code> is now used.</li>
<li>NavX3 on a SystemCore USB port: <code>navx3_usb</code>, with the port (0 to 3) in <code>channel</code>. New.</li>
<li>The SystemCore's own IMU: <code>systemcore_internal</code>. New.</li>
<li>A gyro you read yourself: <code>custom</code>, given to <code>SwerveDriveConfig.withGyro(...)</code>. New.</li>
</ul></td><td><ul>
<li>Pigeon (gen 1): <code>pigeon</code>, and <code>pigeon_via_talonsrx</code> for one on a Talon SRX</li>
<li>NavX and NavX2 on any port: <code>navx</code>, <code>navx_spi</code>, <code>navx_i2c</code>, <code>navx_usb</code>, <code>navx_mxp_serial</code></li>
<li>ADIS16448, ADIS16470 and ADXRS450: <code>adis16448</code>, <code>adis16470</code>, <code>adxrs450</code></li>
<li>Analog gyros: <code>analog</code></li>
</ul></td></tr>
<tr><td>Motor controllers</td><td><ul>
<li>TalonFX with a Kraken X60: <code>talonfx_krakenx60</code> (was <code>talonfx</code>, <code>krakenx60</code>, <code>krakenx60foc</code>)</li>
<li>TalonFX with a Kraken X44: <code>talonfx_krakenx44</code> (was <code>krakenx44</code>)</li>
<li>TalonFX with a Falcon 500: <code>talonfx_falcon</code> (was <code>falcon</code>, <code>falcon500</code>, <code>falcon500foc</code>)</li>
<li>SPARK MAX: <code>sparkmax_neo</code> (was <code>neo</code>, <code>sparkmax</code>, <code>sparkmax_neo</code>), <code>sparkmax_neo550</code> (was <code>neo550</code>), <code>sparkmax_vortex</code>, <code>sparkmax_minion</code>, <code>sparkmax_pulsar</code></li>
<li>SPARK Flex: <code>sparkflex_vortex</code> (was <code>sparkflex</code>, <code>sparkflex_vortex</code>), <code>sparkflex_neo</code>, <code>sparkflex_neo550</code>, <code>sparkflex_minion</code>, <code>sparkflex_pulsar</code></li>
<li>TalonFXS: <code>talonfxs_neo</code>, <code>talonfxs_neo550</code>, <code>talonfxs_vortex</code>, <code>talonfxs_minion</code>, <code>talonfxs_pulsar</code></li>
<li>Thrifty Nova: <code>nova_neo</code>, <code>nova_neo550</code>, <code>nova_vortex</code>, <code>nova_minion</code>, <code>nova_pulsar</code></li>
</ul></td><td><ul>
<li>Talon SRX: <code>talonsrx</code></li>
<li>SPARK MAX with a brushed motor: <code>sparkmax_brushed</code></li>
</ul></td></tr>
<tr><td>Absolute encoders</td><td><ul>
<li>CANcoder: <code>cancoder_can</code> (was <code>cancoder</code>)</li>
<li>Canandmag on CAN: <code>canandmag_can</code> (was <code>canandmag_can</code>, <code>canandcoder_can</code>)</li>
<li>Spline encoder on CAN: <code>splineencoder_can</code>. New.</li>
<li>In the angle motor's data port (SPARK MAX, SPARK Flex or Nova):
<ul>
<li>REV Through Bore: <code>revthroughbore_attached</code> (was <code>integrated</code>, <code>attached</code>, <code>sparkflex_integrated</code>, <code>sparkflex_attached</code>, <code>thrifty_nova_rev</code>)</li>
<li>Canandmag: <code>canandmag_attached</code> (was <code>canandmag</code>, <code>canandcoder</code>, <code>sparkflex_canandmag</code>, <code>sparkflex_canandcoder</code>, <code>thrifty_nova_redux</code>)</li>
<li>Analog: <code>analog_attached</code> and <code>analog5v_attached</code> (was <code>sparkmax_analog</code>, <code>sparkmax_analog5v</code>)</li>
<li>SRX Mag Encoder: <code>srxmag_attached</code> (was <code>thrifty_nova_srx_mag</code>)</li>
<li>New: <code>thrifty_attached</code>, <code>dutycycle_attached</code></li>
</ul></li>
<li>In a SystemCore SmartIO port, with the port in <code>channel</code> (it was <code>id</code>):
<ul>
<li>Duty cycle: <code>revthroughbore_dio</code> (was <code>throughbore</code>, <code>rev_hex</code>, <code>dutycycle</code>, <code>ctre_mag</code>), <code>andymarkhexbore_dio</code> (was <code>am_mag</code>), and new: <code>canandmag_dio</code></li>
<li>Analog: <code>thrifty_analog</code>, <code>srxmag_analog</code> or <code>andymarkhexbore_analog</code> (was <code>thrifty</code>, <code>ma3</code>, <code>analog</code>)</li>
</ul></li>
</ul></td><td><ul>
<li>No encoder: <code>none</code>. Every module needs one.</li>
<li>An SRX Mag Encoder through a Talon SRX: <code>srxmag_standalone</code>, <code>talonsrx_pwm</code>, <code>talonsrx_analog</code></li>
<li>An analog encoder on a TalonFXS: <code>talonfxs_analog</code></li>
<li>An AndyMark hex bore encoder on CAN, <code>andymarkhexbore_can</code>, not yet. Its DIO, analog and attached types work.</li>
</ul></td></tr>
</tbody></table>

* A TalonFX or TalonFXS can't read an attached absolute encoder.
* To keep a gyro YAGSL doesn't support, use the `custom` type and read it in your own code. See [Use a custom gyro](../tune-and-extend/use-a-custom-gyro.md).
* Most of the unsupported devices need a library with no WPILib 2027 release yet: Phoenix 5 (Pigeon gen 1, Talon SRX), the NavX2 library (a NavX3 works through StudicaLib) and the AndyMark library. MapleSim is gone too, so YAMS simulates each motor instead, and vision libraries (PhotonLib, Limelight) wait for 2027 releases: the Commands v2 example's vision subsystems are parked in `disabled-vision/`.

{% hint style="warning" %}
ReduxLib 2027 only opens devices through Linux SocketCAN, so a Canandgyro crashes the robot program in desktop simulation on Windows and macOS. Use a different gyro in simulation there, as the examples do with a Pigeon 2.
{% endhint %}

## The `swerve/` directory

The config generator makes these files for you. This section is for porting them by hand, or for understanding what changed. The directory keeps its layout, minus `controllerproperties.json` (heading control moved to [`SwerveInputStream`](#swerveinputstream) and `withRotationController`), plus an optional `modules/pidfproperties_sim.json`.

{% hint style="danger" %}
The parser ignores fields it doesn't know. An old file still loads, but every renamed field is silently dropped, and a missing `gyro`, `absoluteEncoder`, `inverted` or `location` fails at startup with a `NullPointerException`. Don't assume an old file works because it parses.
{% endhint %}

### `swervedrive.json`

* `imu` is now `gyro`, with the new [type strings](#hardware). `channel` is the USB port for `navx3_usb`.
* `invertedIMU` is now `gyroInvert`.
* New: `gyroAxis`, `"yaw"` (the default), `"pitch"` or `"roll"`, the gyro axis that points up through the robot, for a gyro mounted on its side.

```json
{
  "gyro": { "type": "pigeon2_can", "id": 13, "canbus": "" },
  "gyroAxis": "yaw",
  "gyroInvert": false,
  "modules": ["frontleft.json", "frontright.json", "backleft.json", "backright.json"]
}
```

### Module files

* `encoder` is now `absoluteEncoder`, and it's required. DIO and analog encoders take their port in `channel`, not `id`.
* `conversionFactors` is now `gearing`, and `factor` is gone: give the gear ratio (X:1) and the wheel diameter in inches. It's optional, and overrides `physicalproperties.json` for this module.
* New: `absoluteEncoderGearRatio`, default `1`, a reduction between the absolute encoder and the module, for an encoder the module reads itself.
* `useCosineCompensator` is gone: see [Cosine compensation](#cosine-compensation).
* `drive`, `angle`, `absoluteEncoderOffset` (degrees), `absoluteEncoderInverted`, `inverted` and `location` (inches) are unchanged, apart from the new type strings.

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

### `modules/physicalproperties.json`

* `conversionFactors` is now `gearing`, as in the module files. The deprecated `conversionFactor` is gone.
* `currentLimit` is now `statorCurrentLimit`. The defaults are still `40` and `20` A, but it's now a stator limit on every motor controller. In 2026 it was a supply limit on a TalonFX or TalonFXS.
* `rampRate` and `optimalVoltage` are gone: no ramp or voltage compensation is applied.
* `friction`, `steerRotationalInertia`, `robotMass` and `wheelGripCoefficientOfFriction` are gone, with the MapleSim simulation they configured.

```json
{
  "gearing": {
    "drive": { "gearRatio": 8.14, "diameter": 4 },
    "angle": { "gearRatio": 12.8 }
  },
  "statorCurrentLimit": { "drive": 40, "angle": 20 }
}
```

### `modules/pidfproperties.json`

* `p`, `i` and `d` stay, in new units: the closed loop outputs volts, from an error in rotations (meters for the drive). Retune them.
* `f` is gone: SPARKs and the Nova ignored it, and the TalonFX and TalonFXS used it as kS. So are `iz` and `output`.
* New: `s`, `v` and `a`, a `SimpleMotorFeedforward` for each motor. When the drive's `v` is `0`, YAGSL works it out from the drive motor's free speed and gearing.
* New: `pidfproperties_sim.json`, in the same format, replaces this file in simulation.

```json
{
  "drive": { "p": 0, "i": 0, "d": 0, "s": 0, "v": 0, "a": 0 },
  "angle": { "p": 0, "i": 0, "d": 0, "s": 0, "v": 0, "a": 0 }
}
```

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

See [Put devices on a different CAN bus](../tune-and-extend/choose-a-can-bus.md).

## The code

### Import rules

`SwerveDrive` and `SwerveInputStream` moved to YAMS, and the parser has one package per command framework. Apply these rules in order, using `commands2` or `commands3` to match the vendordep you installed:

1. `swervelib.parser.SwerveParser` becomes `swervelib.commands2.SwerveParser`.
2. Every other `swervelib.parser.*` becomes `swervelib.core.parser.*`.
3. `swervelib.SwerveDrive` and `swervelib.SwerveInputStream` become `yams.commands2.swerve.SwerveDrive` and `yams.commands2.swerve.SwerveInputStream`.
4. `swervelib.SwerveModule` becomes `yams.core.mechanisms.swerve.SwerveModule`.
5. The new `SwerveDriveConfig` comes from `yams.commands2.config`, `SwerveDriveTelemetryConfig` from `yams.core.telemetry`, and `TelemetryVerbosity` from `yams.core.telemetry.enums`.
6. For WPILib, replace `edu.wpi.first.wpilibj2.command` with `org.wpilib.command2`, then `edu.wpi.first.` with `org.wpilib.`.

Everything else in `swervelib` is gone: `SwerveController`, `SwerveDriveTest`, `math`, `imu`, `encoders`, `motors`, `simulation` and `telemetry`.

```java
// Before (2026)
import edu.wpi.first.math.kinematics.ChassisSpeeds;
import swervelib.SwerveDrive;
import swervelib.SwerveInputStream;
import swervelib.parser.SwerveParser;
```

```java
// After (2027)
import org.wpilib.math.kinematics.ChassisVelocities;
import swervelib.commands2.SwerveParser;
import yams.commands2.config.SwerveDriveConfig;
import yams.commands2.swerve.SwerveDrive;
import yams.commands2.swerve.SwerveInputStream;
```

### WPILib types renamed

WPILib 2027 renamed the swerve types and their fields:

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

The others you are likely to meet: `Pose2d.kZero` and `Rotation2d.kZero` become `Pose2d.ZERO` and `Rotation2d.ZERO`, `SwerveModulePosition.distanceMeters` becomes `distance`, `ChassisSpeeds.fromFieldRelativeSpeeds(...)` becomes `chassisVelocities.toRobotRelative(rotation)`, `Translation2d.getAngle()` returns an `Optional<Rotation2d>`, and `DriverStation.getAlliance()` and `Alliance.Red` become `MatchState.getAlliance()` and `Alliance.RED`.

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
    .withSubsystem(this) // Commands v3: .withMechanism(this)
    .withStartingPose(startingPose)
    .withMaximumChassisSpeed(MetersPerSecond.of(4.5), RotationsPerSecond.of(1.5))
    .withTranslationController(new PIDController(5, 0, 0))
    .withRotationController(new PIDController(5, 0, 0))
    .withTelemetry("swerve", new SwerveDriveTelemetryConfig(TelemetryVerbosity.HIGH));

SwerveParser.parse(directory);
SwerveDrive drive = SwerveParser.createSwerveDrive(cfg);
```

* Set the maximum chassis speed yourself. YAGSL works out the maximum module speed, but without `withMaximumChassisSpeed`, `SwerveInputStream` scales the joysticks to 4 m/s and 1 rotation per second.
* Don't set the modules, the gyro or the discretization time: the parser does.
* Telemetry is set on the config. `SwerveDriveTelemetry.verbosity` still compiles, but does nothing. The levels are `LOW`, `MID` and `HIGH`, replacing `NONE`, `LOW`, `INFO`, `POSE`, `HIGH` and `MACHINE`, and the drive publishes under `Mechanisms/<telemetry name>`.
* PathPlanner works with Commands v2 only. On Commands v3, use [`driveToPose(...)`](#driving-to-a-pose).

### Update the drive every loop

The 2026 drive updated its odometry on its own thread. Now the pose only updates when you call `updateTelemetry()`, so call it every loop, and `simIterate()` in simulation.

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

### Driving is closed loop, with a `ChassisVelocities`

The driving methods take a `ChassisVelocities`, and open loop driving is gone: both motors always run closed loop.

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

Read the heading from the pose, and set which way the robot faces with the pose instead of a gyro offset. The pose estimator keeps the offset between the gyro and the pose.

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

`getGyroRotation3d()` returns the gyro's own attitude: its yaw is the heading, and its roll and pitch are the tilt. YAMS applies `gyroAxis` and `gyroInvert` to it, so check the heading increases counterclockwise before driving.

### `SwerveInputStream`

Its configuration methods gained a `with` prefix, and `SwerveDrive.driveFieldOriented(...)` is gone: drive the stream's field relative speeds yourself.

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

Heading, aim and translation-only control use the rotation PID from `SwerveDriveConfig.withRotationController(...)`, which replaces `controllerproperties.json`'s `heading` PID, and throw if it isn't set. There's no replacement for the old `SwerveController`'s slew rate limiters.

### Cosine compensation

Cosine compensation slows a module's wheel while the module is still turning toward its angle, by the cosine of how far it has left to turn, so it doesn't push the robot the wrong way. YAGSL turns it on for every module, and the module files' `useCosineCompensator` is gone. To turn it off, set it on each module's config after creating the drive:

```java
SwerveDrive drive = SwerveParser.createSwerveDrive(cfg);

// Turn cosine compensation off on every module.
for (SwerveModule module : drive.getModules()) {
  module.getConfig().withCosineCompensation(false);
}
```

`SwerveModule` comes from `yams.core.mechanisms.swerve`. The module reads the setting every loop, so it takes effect at once, and `true` turns it back on.

### Other behavior changes

* **Current limits.** `statorCurrentLimit` is a stator limit on every motor controller. In 2026 `currentLimit` was a supply limit on a TalonFX or TalonFXS, and the smart current limit on a SPARK.
* **No ramp and no voltage compensation.** The old 0.25 s ramp and 12 V compensation are gone.
* **Drive feedforward.** When the drive's `v` is `0`, kV is 12 V divided by the wheel's speed at the motor's free speed. In 2026 it was 12 V divided by the maximum speed you passed in. The angle motor gets no automatic feedforward.
* **Idle modes.** Drive motors coast and angle motors brake.
* **Absolute encoder feedback.** An absolute encoder attached to the angle motor controller, or a CANcoder with a TalonFX or TalonFXS angle motor, becomes the motor controller's feedback sensor. The exception is `analog_attached` or `analog5v_attached` on a SPARK, which YAMS can't use as feedback. Other encoders are read by the module.
* **Simulation.** MapleSim is gone. YAMS simulates each motor with its vendor's simulation, and the examples add a simulated battery.
* **Validation.** The old warnings for CAN IDs above 40 and for a module at the robot's center are gone.

### Renamed methods

| 2026 | 2027 |
| --- | --- |
| `drive(ChassisSpeeds)`, `setChassisSpeeds(...)`, `driveFieldOriented(...)` | `setRobotRelativeChassisSpeeds(...)`, `setFieldRelativeChassisSpeeds(...)` |
| `setModuleStates(...)`, `getStates()` | `setSwerveModuleStates(...)`, `getModuleStates()` |
| `getRobotVelocity()`, `getFieldVelocity()` | `getRobotRelativeSpeed()`, `getFieldRelativeSpeed()` |
| `getYaw()`, `getPitch()`, `getRoll()`, `getOdometryHeading()` | `getGyroRotation3d()`, and `getPose().getRotation()` for the heading |
| `kinematics`, `field`, `getModuleMap()` | `getKinematics()`, `getField2d()`, `getModule(String)` |
| `getMapleSimDrive()`, `getSimulationDriveTrainPose()` | `getSimPose()` |
| `SwerveModule`: `setDesiredState(...)`, `setAngle(double)` | `setSwerveModuleState(...)`, `setAzimuthAngle(Rotation2d)` |
| `SwerveModule`: `getDriveMotor()`, `getAngleMotor()`, `moduleNumber`, `configuration` | `getDriveMotorController()`, `getAzimuthMotorController()`, `getName()`, `getConfig()` |
| `SwerveModule`: `getRawAbsolutePosition()`, `queueSynchronizeEncoders()` | `getRawAbsoluteEncoderAngle()`, `seedAzimuthEncoder()` |
| `SwerveInputStream`: `deadband`, `scaleTranslation`, `allianceRelativeControl` and the other settings | The same names with `with` in front: `withDeadband`, `withScaleTranslation`, `withAllianceRelativeControl` |
| `SwerveInputStream`: `copy()`, `headingWhile(...)`, `aim(...)`/`aimWhile(...)`, `translationOnlyWhile(...)` | `clone()`, `withHeadingControl(...)`, `withAim(...)`, `withTranslationOnly(...)` |

### Removed methods

* **Settings that moved to `SwerveDriveConfig`:** `setMaximumAttainableSpeeds(...)` and `setMaximumAllowableSpeeds(...)` (`withMaximumChassisSpeed`, `withMaximumModuleSpeed`), `drive(ChassisSpeeds, Translation2d)` (`withCenterOfRotation`), `setAngularVelocityCompensation(...)` (`withGyroAngularVelocityScaleFactor`), `setModuleStateOptimization(...)` (`withModuleStateOptimization`), and `setHeadingCorrection(...)` (`SwerveInputStream` heading control with `withRotationController`). `setChassisDiscretization(...)` is set by the parser to 20 ms.
* **Per motor now:** `setMotorIdleMode(boolean)` and `replaceSwerveModuleFeedforward(...)`. Use `module.getDriveMotorController().setZeroPower(MotorMode.BRAKE)` and `setFeedforward(kS, kV, kA, kG)`.
* **Gyro:** `setGyro(...)` and `setGyroOffset(...)`, replaced by `resetOdometry(Pose2d)`, and `getGyro()`, replaced by [`createSwerveDriveDevices(cfg).gyro()`](#the-vendor-devices-yagsl-created).
* **Encoders:** `pushOffsetsToEncoders()`, `restoreInternalOffset()`, `useExternalFeedbackSensor()`, `useInternalFeedbackSensor()`, `setModuleEncoderAutoSynchronize(...)` and `synchronizeModuleEncoders()`. The parser chooses the feedback sensor, and `module.seedAzimuthEncoder()` reseeds a module from its absolute encoder.
* **Gone with no replacement:** `driveFieldOrientedAndRobotOriented(...)` (add the two with `ChassisVelocities.toRobotRelative(...)` and `plus(...)`), `postTrajectory(...)` (use `getField2d().getObject(name).setTrajectory(...)`), `setCosineCompensator(...)` (see [Cosine compensation](#cosine-compensation)), `getSwerveController()`, `setAutoCenteringModules(...)`, `resetDriveEncoders()`, the conversion factor setters, `updateCacheValidityPeriods(...)`, `setOdometryPeriod(...)` and `stopOdometryThread()`.
* **`SwerveInputStream`:** `translationOnlyHeading(...)` (the heading is captured when translation-only mode starts), `aimLock(...)`, and `driveToPose(...)`, `driveToPoseEnabled(...)` and `atTargetPose(...)` (use [`driveToPose(...)`](#driving-to-a-pose) on the drive).

## New methods

### Driving to a pose

`driveToPose(Pose2d)` is a command that drives to a pose with the translation and rotation controllers until it's interrupted. `driveToPose(Pose2d, Distance, Angle)` ends once the robot is within the tolerances, so it can be part of a sequence. `isNear(Pose2d, Distance, Angle)` checks the same tolerances, and `driveToPoseSetpoint(Pose2d)` returns the speeds toward the pose for your own command.

```java
driver.a().whileTrue(drive.driveToPose(new Pose2d(2, 4, Rotation2d.ZERO)));
driver.b().onTrue(drive.driveToPose(new Pose2d(2, 4, Rotation2d.ZERO), Centimeters.of(5), Degrees.of(3)));
```

See [Drive to a pose](../tune-and-extend/drive-to-a-pose.md).

### The `drive(...)` command

`drive(Supplier<ChassisVelocities>)` is a command that drives with **robot relative** speeds until it's interrupted. `SwerveInputStream.get()` gives **field relative** speeds, so drive a stream with `run(() -> drive.setFieldRelativeChassisSpeeds(stream.get()))`, as the examples do.

```java
autoCommand = drive.drive(() -> new ChassisVelocities(1.0, 0, 0)).withTimeout(2); // forward for 2 s
```

### Stopping, and pointing the wheels

`stop()` commands zero speed with the closed loop, so the wheels hold still. `lockPose()` still turns the wheels into an X. New: `setAzimuthAngles(Rotation2d)` turns every module to one angle without driving.

```java
drive.setAzimuthAngles(Rotation2d.ZERO); // every wheel pointing forward
```

### What the drive was asked to do

`getDesiredChassisSpeeds()` and `getDesiredModuleStates()` return the last speeds and module states asked for, next to the measured `getRobotRelativeSpeed()` and `getModuleStates()`. Graph them together to see how closely the drive follows.

### The vendor devices YAGSL created

`SwerveParser.createSwerveDriveDevices(cfg)` builds the drive like `createSwerveDrive(cfg)`, and also returns the vendor objects YAGSL created: the gyro, and each module's drive motor, angle motor and absolute encoder.

```java
var devices = SwerveParser.createSwerveDriveDevices(cfg);
SwerveDrive drive = devices.swerveDrive();
Pigeon2 pigeon = (Pigeon2) devices.gyro();
```

See [Access raw hardware devices](../tune-and-extend/access-raw-hardware-devices.md).

### Anti-tipping

`SwerveDriveConfig.withAntiTipping(kP, threshold, maxCorrectionSpeed)` drives the robot back under itself when its pitch or roll, from the gyro, passes the threshold.

```java
cfg.withAntiTipping(MetersPerSecond.of(2), Degrees.of(8), MetersPerSecond.of(1));
```

### Heading from a supplier

`SwerveInputStream.withHeading(Supplier<Angle>)` turns the robot to a heading you supply, such as toward a game piece, using the rotation controller. `SwerveInputStream.of(drive, x, y, rotation)` takes the rotation axis in the same call as the translation axes.

```java
SwerveInputStream input = SwerveInputStream.of(drive, () -> -controller.getLeftY(), () -> -controller.getLeftX(), () -> -controller.getRightX())
    .withHeading(() -> Degrees.of(90))
    .withHeadingControl(controller.y());
```

## Quick checklist

* [ ] Replace any unsupported hardware, and give every module an absolute encoder.
* [ ] Install WPILib 2027 and the 2027 builds of your vendor libraries, and swap in the 2027 YAGSL vendordep.
* [ ] Regenerate your `deploy/swerve` configuration with the config generator.
* [ ] Apply the [import rules](#import-rules), and rename the WPILib swerve types.
* [ ] Create the drive from a `SwerveDriveConfig` with `SwerveParser.parse(directory)` and `SwerveParser.createSwerveDrive(cfg)`, and set `withMaximumChassisSpeed`.
* [ ] Call `drive.updateTelemetry()` every loop, and `drive.simIterate()` in simulation.
* [ ] Replace `drive(...)` and `driveFieldOriented(...)` with `setRobotRelativeChassisSpeeds(...)` and `setFieldRelativeChassisSpeeds(...)`.
* [ ] Read the heading from `getPose().getRotation()`, and replace gyro offsets with `resetOdometry(...)`.
* [ ] Add the `with` prefix to the `SwerveInputStream` methods, and set `withRotationController(...)` if you use heading or aim control.
* [ ] Change any other method the build can't find, from [Renamed methods](#renamed-methods) and [Removed methods](#removed-methods).
* [ ] Retune the drive and check it on the robot.
