---
description: Module-level control behaviors and why they exist
---

# Module behaviors

YAMS's `SwerveModule`/`SwerveModuleConfig` provide a handful of behaviors beyond "go to this angle at this speed." This page explains what each one does and why it matters. Where a behavior is configurable, it's noted below. Several of these are currently hardcoded on by `SwerveParser` and are not yet exposed as JSON fields.

## Cosine compensation

Cosine compensation scales the speed of your wheel by the cosine of the angle delta between the module's current angle and its commanded angle. While a module is still rotating to its target angle, driving it at full commanded speed wastes power and skids the wheel. Scaling speed down by how far off-angle the module still is keeps the wheel's actual velocity vector closer to what was commanded.

<figure><img src="../.gitbook/assets/yagsl-cosine-compensation.gif" alt="An animation of a module turning from 0 to 100 degrees. Without cosine compensation the wheel drives at full speed while it is still turning, so much of its velocity is sideways skid. With cosine compensation its speed is scaled by the cosine of how far off it is, slow while far off and full speed once it points the right way."><figcaption><p>Cosine compensation slows a module that is still turning.</p></figcaption></figure>

{% hint style="warning" %}
Cosine compensation is tuned for real hardware and can behave oddly in simulation, where the physics model doesn't reproduce the same wheel-slip behavior.
{% endhint %}

YAGSL turns cosine compensation on for every module. To turn it off, set `cosineCompensation` to `false` in [`swervedrive.json`](../reference/json-schema/swervedrive-json.md), or uncheck **Use cosine compensation** under **Advanced** on the config generator's Properties tab:

```json
{
  "gyroInvert": false,
  "cosineCompensation": false,
  "modules": ["frontleft.json", "frontright.json", "backleft.json", "backright.json"]
}
```

To change it while the robot runs, or for one module only, set it on the module's YAMS config, `SwerveModuleConfig.withCosineCompensation(boolean)`. The module reads it every loop:

```java
for (SwerveModule module : drive.getModules()) {
  module.getConfig().withCosineCompensation(false);
}
```

## Heading correction and heading-snap control

Heading correction keeps the robot facing a fixed heading while translating with no rotation input, or snaps to a heading chosen by a second controller axis. The drive doesn't do either on its own anymore (2026's `setHeadingCorrection(...)` is gone).

To hold the heading while the rotation stick is at rest, turn on translation-only control while the stick is inside the deadband:

```java
SwerveInputStream holdingStream = angularVelocityStream.clone()
    .withTranslationOnly(() -> Math.abs(driver.getRightX()) < 0.1);
```

Heading control lives in your robot code via `SwerveInputStream` (`yams.commands2.swerve.SwerveInputStream` for Commands v2, `yams.commands3.swerve.SwerveInputStream` for Commands v3), and the PID gains for it are supplied directly in Java through `SwerveDriveConfig.withRotationController(PIDController)`:

```java
var cfg = new SwerveDriveConfig()
    .withRotationController(new PIDController(1.0, 0, 0))
    .withTranslationController(new PIDController(1.0, 0, 0));

// headingControlEnabled is a boolean your code toggles, for example from a button binding.
SwerveInputStream headingStream = angularVelocityStream.clone()
    .withControllerHeadingAxis(() -> -driver.getRightX(), () -> -driver.getRightY())
    .withHeadingControl(() -> headingControlEnabled);
```

{% hint style="info" %}
YAMS stops any module asked for less than its velocity deadband (0.1 m/s by default), so a weak rotation gain leaves a small heading error the controller can never close. The YAGSL examples use a rotation `kP` of `3` and a translation `kP` of `4` for that reason.
{% endhint %}

Heading control is composed per `SwerveInputStream`, so you can have several drive modes with different heading behavior.

## Module auto-synchronization

Absolute encoders and the motor controller's internal relative encoder can drift apart over a match (belt slip, CAN dropouts, etc). Auto-synchronization periodically re-zeros the internal encoder against the absolute encoder when the module has been at rest and the two disagree by more than a threshold.

It is configured **per motor controller**, via `SmartMotorControllerConfig.withFeedbackSynchronizationThreshold(Angle)`:

```java
driveConfig.withFeedbackSynchronizationThreshold(Degrees.of(2));
```

Note this is currently only supported on REV SPARK-family controllers in YAMS. CTRE TalonFX/TalonFXS wrappers throw if you set this option, since those controllers handle absolute/relative fusion differently.

## Offset offloading (external or internal feedback sensor)

Offset offloading means the motor controller uses the absolute encoder directly as its feedback sensor. The other way is for the SystemCore to read the absolute encoder and reset a separate relative encoder in software. Offloading usually gives a faster, more direct control loop. The cost is a little less resilience if that sensor's connection drops during a match.

YAGSL always uses offset offloading when the absolute encoder and the azimuth motor controller come from the same vendor. (`SwerveDriveConfig.useExternalFeedbackSensor()` always returns `true` in the current YAMS release.)

* **Same vendor:** an encoder plugged straight into the motor controller's data port (including a Thrifty Nova's), or a same-vendor CAN pair such as a CANcoder with a TalonFX. `SwerveParser` gives the encoder to the motor controller as its external encoder, with `absoluteEncoderOffset` as the zero offset.
* **The one exception:** an analog encoder on a SPARK's data port (`analog_attached`, `analog5v_attached`). YAMS can't use a SPARK's analog input as its feedback sensor, so the module reads it instead.
* **Different vendors** (such as a CANcoder with a SparkMAX): the absolute encoder goes to the YAMS `SwerveModule`, which reads it in robot code.

There's no JSON field or builder setting to turn this off yet.

## Angular velocity compensation

When a swerve drive drives and turns at the same time, its real path bows away from the one you commanded. Jack-in-the-bot pioneered the fix.

* YAMS corrects it with `SwerveDriveConfig.withGyroAngularVelocityScaleFactor(double scaleFactor)`, and `withSimGyroAngularVelocityScaleFactor(double)` to use a different value in simulation.
* Both take a scale factor from `0` to `1`, applied to the gyro's turning speed.
* Both need `SwerveDriveConfig.withGyroVelocity(Supplier<AngularVelocity>)` to be set.

See [Swerve Drive Drift: Causes and Tuning Order](../fix-a-problem/swerve-drift-causes.md) for when to tune it. [Chassis Speed Discretization](chassis-control.md) fixes a related, but different, skew problem.
