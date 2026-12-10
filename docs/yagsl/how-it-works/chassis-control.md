---
description: Chassis-level speed limiting, discretization, and lock pose
---

# Chassis control

Beyond each module, `SwerveDrive` and `SwerveDriveConfig` control a few things for the whole robot:

* how fast the robot may go
* a small correction to commanded velocities, so the robot drives the path you asked for
* how to make the robot as hard to push as possible

## Max speed

YAMS stores a maximum module speed, plus an optional maximum chassis speed and turning speed. It uses them with `SwerveDriveKinematics.desaturateWheelVelocities`: if any module would have to go faster than it can, every module's speed is scaled down by the same amount.

`SwerveParser` works out the maximum module speed for you, from each drive motor's free speed, gear ratio and wheel diameter. It uses the slowest module's value, with `SwerveDriveConfig.withMaximumModuleSpeed(...)`, so every module can reach what it's asked for. The same number sets the drive motors' default feedforward `kV` when `pidfproperties.json` leaves the drive `v` at `0`.

The maximum speed represents the physical maximum speed of the robot. It is not a "slow mode" throttle (use `SwerveInputStream.withScaleTranslation`/`withScaleRotation`, or scale your controller input directly, for that).

To also cap the chassis as a whole, set it once through `SwerveDriveConfig.withMaximumChassisSpeed(LinearVelocity, AngularVelocity)`:

```java
var cfg = new SwerveDriveConfig()
    .withMaximumChassisSpeed(MetersPerSecond.of(4.5), DegreesPerSecond.of(360));
```

{% hint style="info" %}
This is a setting on `SwerveDriveConfig`, not a JSON field. Set it in the code that builds your `SwerveDriveConfig` before passing it to `SwerveParser.createSwerveDrive(...)`.
{% endhint %}

## Chassis speed discretization

When you command a `ChassisVelocities` (WPILib 2027's name for `ChassisSpeeds`) with both translation and rotation, WPILib's `SwerveDriveKinematics` computes module states assuming that velocity is held constant for the whole next timestep. In reality your loop runs at a discrete rate (typically 20ms), and the true path curves slightly within that window. This shows up as unwanted skew/drift, especially at higher rotation rates.

<figure><img src="../.gitbook/assets/yagsl-discretization.gif" alt="An animation of a robot driving straight while spinning, with the loop period exaggerated to 100 milliseconds. Without discretization the path bows to one side and ends about 50 centimeters off the commanded line. With discretization it ends on the line."><figcaption><p>Driving straight while spinning, without and with discretization.</p></figcaption></figure>

`ChassisVelocities.discretize(dt)` corrects for this by working out what constant-velocity command over `dt` would actually produce the desired end pose. YAMS applies this automatically once a discretization time is set:

```java
var cfg = new SwerveDriveConfig()
    .withDiscretizationTime(Seconds.of(0.02))
    .withSimDiscretizationTime(Seconds.of(0.02)); // optionally different for simulation
```

You don't need to write this when you use YAGSL. `SwerveParser.createSwerveDrive(...)` sets both the real and the simulation discretization time to 20 ms, the default robot loop period, on the `SwerveDriveConfig` you give it. It replaces any value you set before. The builder calls above only matter if you build a `SwerveDriveConfig` without `SwerveParser`: then no correction is applied unless you set a time.

## Lock pose

Lock Pose is a special stance where all the wheels point inward into an X formation, making the robot extremely difficult to push. It's most useful for holding position during defense, or at the end of a match.

<figure><img src="../.gitbook/assets/yagsl-lock-pose.png" alt="A robot seen from above with its four wheels turned into an X, each pointing along the line to the center. Arrows push it from the side and from behind. A wheel only rolls along its own direction, so a push from any side runs across at least two wheels and the tires have to slide before the robot moves."><figcaption><p>Lock pose: every wheel points at the center.</p></figcaption></figure>

For example:

```java
drive.lockPose();
```

{% hint style="warning" %}
Lock Pose should only be used when no other drive input is given, or you may get undefined/fighting behavior between the lock and your normal drive command.
{% endhint %}

A typical binding calls it repeatedly while a button is held:

{% tabs %}
{% tab title="Commands v2" %}
```java
driverXbox.x().whileTrue(Commands.run(drive::lockPose, driveSubsystem).withName("Lock Pose"));
```
{% endtab %}

{% tab title="Commands v3" %}
```java
// In your swerve Mechanism:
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

// In your teleop opmode:
driverXbox.x().whileTrue(robot.swerve.lockPose());
```
{% endtab %}
{% endtabs %}
