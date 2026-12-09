---
description: Point the right stick where the robot should face, with SwerveInputStream heading control.
---

# Use heading control

With heading control, the right stick points the way the robot should face. Push it up and the robot turns to face away from your driver station. Let go and the robot stops turning.

The tutorial's code spins the robot instead: the right stick sets how fast it turns. Both are built with `SwerveInputStream`.

**Before you start:** your robot drives with the code from [Write the swerve code](../get-started/write-the-swerve-code.md).

{% stepper %}
{% step %}
### Give the drive a rotation controller

Heading control turns the robot with a PID controller on `SwerveDriveConfig`. The tutorial's code already sets one:

```java
.withRotationController(new PIDController(3, 0, 0)) // input: radians of heading error
```

`3` is the YAGSL examples' placeholder, not a value tuned for your robot. The same controller is used by [Drive to a pose](drive-to-a-pose.md).

**Check it:** the code builds.
{% endstep %}

{% step %}
### Build the heading stream

Add the heading stick with `withControllerHeadingAxis(x, y)`, and turn heading control on with `withHeadingControl(...)`.

{% tabs %}
{% tab title="Commands v2" %}
In `RobotContainer`:

```java
private final SwerveInputStream driveHeading =
    swerve.getAngularVelocityStream(
              () -> -driverXbox.getLeftY(),
              () -> -driverXbox.getLeftX(),
              () -> -driverXbox.getRightX())
          .withControllerHeadingAxis(
              () -> -driverXbox.getRightX() * allianceSign(),
              () -> -driverXbox.getRightY() * allianceSign())
          .withHeadingControl(() -> true)
          .withDeadband(0.05)
          .withAllianceRelativeControl();
```
{% endtab %}

{% tab title="Commands v3" %}
In a teleop opmode's constructor:

```java
XboxController hid = driverXbox.getController();
driveStream = SwerveInputStream.of(robot.swerve.getDrive(), () -> -hid.getLeftY(), () -> -hid.getLeftX())
    .withControllerHeadingAxis(
        () -> -hid.getRightX() * allianceSign(),
        () -> -hid.getRightY() * allianceSign())
    .withHeadingControl(() -> true)
    .withDeadband(0.05)
    .withAllianceRelativeControl();
```
{% endtab %}
{% endtabs %}

* Every axis is negated, since Xbox sticks read negative when pushed forward or left.
* Keep `withDeadband`. With the heading stick centered, the deadband stops the robot from turning. Without one, a centered stick turns the robot to 0°.

**Check it:** the code builds. The next step adds `allianceSign()`.
{% endstep %}

{% step %}
### Flip the heading on the red alliance

`withAllianceRelativeControl()` flips the left stick on the red alliance, but not the heading stick. A heading is field relative: 0° always faces the red alliance wall, wherever the field's (0, 0) is. Flip the heading stick yourself, so up still faces away from your driver station:

```java
private static double allianceSign()
{
  return MatchState.getAlliance().orElse(Alliance.BLUE) == Alliance.RED ? -1 : 1;
}
```

It needs `org.wpilib.driverstation.Alliance` and `org.wpilib.driverstation.MatchState`.

**Check it:** the code builds.
{% endstep %}

{% step %}
### Drive with it

{% tabs %}
{% tab title="Commands v2" %}
```java
swerve.setDefaultCommand(swerve.driveFieldRelative(driveHeading));
```
{% endtab %}

{% tab title="Commands v3" %}
Drive the stream from the opmode's coroutine, as the tutorial's `AngularVelocityTeleop` does:

```java
Command driveCommand = robot.swerve.run(coroutine -> {
  while (true)
  {
    robot.swerve.drive(driveStream.get());
    coroutine.yield();
  }
}).named("Drive Heading");

RobotModeTriggers.teleop().whileTrue(driveCommand);
```
{% endtab %}
{% endtabs %}

**Check it:** in simulation, or on blocks first, point the robot away from your driver station and reset its heading (Menu + View in the tutorial's code). Then:

* Right stick up: the robot faces away from you.
* Right stick left: it turns counterclockwise to face left.
* Right stick centered: it stops turning.
{% endstep %}
{% endstepper %}

## Switch between heading and spinning

`withHeadingControl` takes a `BooleanSupplier`, so a button can switch modes. With the right stick axis from `getAngularVelocityStream` still on the stream, the robot spins while heading control is off. The YAGSL Commands v2 example toggles it with A:

```java
private boolean headingControlEnabled = false;

// On the stream:  .withHeadingControl(() -> headingControlEnabled)
driverXbox.a().onTrue(Commands.runOnce(() -> headingControlEnabled = !headingControlEnabled));
```

## If it didn't work

* **The robot turns the wrong way, or faces the opposite way:** check `gyroInvert` in [swervedrive.json](../reference/json-schema/swervedrive-json.md), then reset the heading while facing away from your driver station.
* **Wrong only on the red alliance:** the heading stick isn't flipped. See [Flip the heading on the red alliance](#flip-the-heading-on-the-red-alliance).
* **It overshoots or wobbles around the heading:** lower the rotation controller's kP.
* **It stops a few degrees short:** raise kP. YAMS stops modules below 0.1 m/s, so a low kP can't close a small gap.
* **"Attempting to enter HEADING mode without a heading":** the stream has `withHeadingControl` but no `withControllerHeadingAxis` or `withHeading`.

## Read more

* [SwerveInputStream reference](https://yams.yassrobotics.com/api-reference/java-reference/swerve/swerve-input-stream), including `withHeading(...)` to face a heading from code and `withAim(...)` to face a point on the field.
* [Heading correction](../how-it-works/module-behaviors.md#heading-correction-heading-snap-control), how heading control works.
