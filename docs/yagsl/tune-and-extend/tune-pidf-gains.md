---
description: Starting points and a tuning procedure for your drive and angle motor gains.
---

# Tune PIDF gains

{% hint style="warning" %}
Swerve steering/angle/azimuth motors have PID wrapping enabled at the topmost and bottommost point (for example, "front" and "back"). When tuning angle PID you may want to test with left or right translation so the module doesn't cross the wrap point.
{% endhint %}

## The basic idea

YAGSL reads PIDF values from [`pidfproperties.json`](../reference/json-schema/pidfproperties-json.md) in your module folder. Generate or edit it with [**config.yagsl.com**](https://config.yagsl.com).

This has been hashed and boiled down to the simplest form like this before:

* **P**: if you're not where you want to be, get there.
* **I**: if you haven't been where you want to be for a long time, get there faster.
* **D**: if you're getting close to where you want to be, slow down.
  * [Video](https://www.youtube.com/watch?v=qKy98Cbcltw) found by 78, found by [this CD post](https://www.chiefdelphi.com/t/finally-i-understand-pid/450811)

**Leave `i` at `0`** for both the drive and the angle motor. I keeps pushing after the wheel reaches its target, so it overshoots, and a swerve module doesn't need it: the angle motor needs only P and D, and the drive's feedforward `v` closes the gap I would.

<figure><img src="../.gitbook/assets/pid_explainer.png" alt="A table of how raising each gain changes the response. Raising kP shortens the rise time, adds overshoot, has no clear effect on the settling time and reduces the steady-state error. Raising kI shortens the rise time, adds overshoot, lengthens the settling time and removes the steady-state error. Raising kD has no clear effect on the rise time, reduces overshoot, shortens the settling time and has no clear effect on the steady-state error."><figcaption><p>How raising each gain changes the response.</p></figcaption></figure>

Raising each gain does this:

* **kP:** a faster rise, more overshoot and less steady-state error.
* **kI:** a faster rise, more overshoot, a longer settling time, and no steady-state error.
* **kD:** less overshoot and a shorter settling time.

## Tuning procedure

Tune the angle motor first, so the wheels point where they're told while you tune the drive.

**Angle motor:**

1. Set `p`, `i` and `d` to `0`.
2. Raise `p` until the wheels overshoot the angle and swing back.
3. Add `d` until the overshoot is gone. If the wheels buzz, `d` is too high: lower `p` a little and try again.

<figure><img src="../.gitbook/assets/yagsl-azimuth-kp-kd.gif" alt="A recording of AdvantageScope live tuning an MK4i L3 module's azimuth in simulation, with a SparkMax and a CANCoder, stepping the angle between 0 and 60 degrees. With kD at 0: kP 100000 oscillates about 10 degrees each way and never settles, kP 300 overshoots about 12 degrees then settles, kP 2 crawls and falls short, kP 1000 oscillates about 8 degrees each way, and kP 100 is fast with no overshoot. Then, with kP raised to 200: kD 15 wobbles about 8 degrees, kD 2.5 buzzes slightly, kD 0 overshoots about 6 degrees, and kD 1 is fast with no overshoot."><figcaption><p>Tuning kP, then kD, on an MK4i L3 azimuth in simulation. Sometimes kP is all you need. Optimal solutions (including power optimization) can involve feedforward, however.</p></figcaption></figure>

In this recording, kP 100 alone is fast with no overshoot, so it needs no kD. Too much kD does not make it slow: it wobbles or buzzes.

**Drive motor:** PID first, then feedforward for a closer fit.

1. Leave `v` at `0`, so YAGSL works out a `v` from the motor's free speed and your gearing. Leave `i` and `d` at `0`.
2. Raise `p` until the speed gets to the setpoint quickly and holds.
3. For a closer fit, tune the feedforward: with `p` at `0`, raise `v` until the speed lands on the setpoint, then add `p` back. `s` is optional, and `a` needs a [motion profile](#feedforward-and-motion-profiles).

If the speed stops short of the setpoint, raise `v`, not `i`.

## WPILib walkthrough

WPILib has lots of great documentation on PID, so it's worth reading directly:

{% embed url="https://docs.wpilib.org/en/stable/docs/software/advanced-controls/introduction/introduction-to-pid.html" %}
Basics of PID
{% endembed %}

{% embed url="https://docs.wpilib.org/en/stable/docs/software/advanced-controls/introduction/tuning-flywheel.html" %}
Tuning velocity, like the drive motors!
{% endembed %}

{% embed url="https://docs.wpilib.org/en/stable/docs/software/advanced-controls/introduction/tuning-turret.html" %}
Tuning position, like the steering/angle/azimuth motors!
{% endembed %}

## Feedforward and motion profiles

**By default, YAGSL configures no motion profile**, on the drive or the angle motor. Each motor controller keeps its factory motion profile settings and runs its standard control: velocity for the drive, position for the angle.

That way, the feedforward works without a motion profile:

* **`s`** works on both motors.
* **Drive `v`** works. It uses the wheel speed you ask for. At `0`, YAGSL fills it in for you.
* **Drive `a`** needs a planned acceleration. Leave it at `0`.
* **Angle `v` and `a`** need a planned speed and acceleration. Leave them at `0`.

A motion profile is what plans those: how fast to go at each moment, and how quickly to speed up.

A Nova only applies a feedforward inside a motion profile. So on a Nova, the SystemCore runs the control and the feedforward instead.

### Example: SPARK MAX and SPARK Flex

REV's motion profile is called MAXMotion. This is when a SPARK uses each gain:

| Gain | Drive (velocity) | Angle (position) | With MAXMotion |
| ---- | ---------------- | ---------------- | -------------- |
| `s`  | ✅               | ✅               | ✅             |
| `v`  | ✅               | ❌               | ✅             |
| `a`  | ❌               | ❌               | ✅             |

YAGSL doesn't use MAXMotion unless you [add a motion profile](#add-a-motion-profile). So a SPARK ignores the gains marked ❌, whatever number you give them. See [REV's feedforward page](https://docs.revrobotics.com/revlib/spark/closed-loop/feed-forward-control#feed-forward-constant-terms).

{% hint style="success" %}
**Most robots drive well with the default.** A profile makes the wheels speed up more gently, so they also answer the driver more slowly. Tune your PID and `v` first.
{% endhint %}

### Add a motion profile

The profile isn't in `pidfproperties.json` or live tuning. Set it in your swerve subsystem, on the motor configs you give `createSwerveDrive`. YAGSL adds your JSON on top.

Pick the motor controller on your **drive** motors:

{% tabs %}
{% tab title="TalonFX / TalonFXS / SPARK" %}
```java
var driveMotor = new SmartMotorControllerConfig(this)
    // Max speed, max acceleration
    .withTrapezoidalProfile(RotationsPerSecond.of(15), RotationsPerSecondPerSecond.of(10));
var angleMotor = new SmartMotorControllerConfig(this); // No profile

drive = SwerveParser.createSwerveDrive(directory, cfg, driveMotor, angleMotor);
```

Only the acceleration limits the drive. Set the speed to at least your wheels' top speed.
{% endtab %}

{% tab title="Nova" %}
```java
var driveMotor = new SmartMotorControllerConfig(this)
    // Max acceleration, max jerk (how fast the acceleration changes)
    .withTrapezoidalProfile(RotationsPerSecondPerSecond.of(10),
                            RotationsPerSecondPerSecond.per(Second).of(100));
var angleMotor = new SmartMotorControllerConfig(this); // No profile

drive = SwerveParser.createSwerveDrive(directory, cfg, driveMotor, angleMotor);
```
{% endtab %}
{% endtabs %}

{% hint style="warning" %}
**Use the tab for your controller.** The two forms aren't interchangeable. In simulation, the Nova form does nothing on a SPARK, and the other form stops a Nova short of its speed.
{% endhint %}

**Which number to use?** The limits are in **wheel** rotations. Divide the acceleration you want, in m/s², by your wheel's circumference in meters. A 4in wheel is 0.319m around, so `10` is about 3.2m/s². In simulation, that takes the wheels to 3m/s in about 1s, instead of 0.3s.

**To profile the angle motor**, use max speed and max acceleration on every controller:

```java
var angleMotor = new SmartMotorControllerConfig(this)
    .withTrapezoidalProfile(RotationsPerSecond.of(1), RotationsPerSecondPerSecond.of(4));
```

Keep these limits high. A slow angle motor points the wheels the wrong way for longer.

**To go back to the default**, remove `withTrapezoidalProfile(...)`.

## The current `pidfproperties.json` shape

{% hint style="info" %}
The schema changed in YAGSL 2026.8.05; `f` and `iz` (integral zone) and the old `output` clamp are gone. Feedforward is now expressed as `s`/`v`/`a` (`kS`/`kV`/`kA`, matching WPILib's `SimpleMotorFeedforward`). See the [schema changes reference](../upgrading/schema-changes.md) if you're migrating an older config by hand.
{% endhint %}

For example, with the generator's starting gains for SparkMAX NEO modules. Click a field for what it means:

<pre class="language-json"><code class="lang-json">{
  "drive": {
    <a data-footnote-ref href="#user-content-fn-1">"p"</a>: 1,
    "i": 0,
    "d": 0,
    "s": 0,
    <a data-footnote-ref href="#user-content-fn-2">"v"</a>: 0,
    "a": 0
  },
  "angle": {
    <a data-footnote-ref href="#user-content-fn-3">"p"</a>: 40,
    "i": 0,
    <a data-footnote-ref href="#user-content-fn-4">"d"</a>: 0.3,
    "s": 0,
    "v": 0,
    "a": 0
  }
}
</code></pre>

You can also add a `pidfproperties_sim.json` alongside it. YAGSL loads that one instead when running in simulation (`RobotBase.isSimulation()`), so you can use looser gains in sim without touching your competition robot's config.

## Starting points

The config generator fills these in when you pick a motor type, so a generated `pidfproperties.json` already has them. They were checked in YAGSL's simulation on 5.36:1 and 6.75:1 drive gearing, and 12.8:1, 18.75:1 and 21.43:1 azimuth gearing. Your robot still needs tuning, but they're close enough to drive.

* They're P and D only. `i` and the feedforward (`s`, `v`, `a`) start at `0`. With drive `v` at `0`, YAGSL works out the drive's kV from the motor's free speed and your gearing.
* Drive gains are in volts per wheel rotation per second of error. Angle gains are in volts per rotation of error. The gains no longer depend on the motor controller's own units, so old SparkMAX values like `0.0020645` are far too small.

{% tabs %}
{% tab title="TalonFX" %}
| Motor                              | Drive `p` | Angle `p` | Angle `d` |
| ---------------------------------- | --------- | --------- | --------- |
| Kraken X60, Kraken X44, Falcon 500 | 1         | 15        | 0.3       |
{% endtab %}

{% tab title="TalonFXS" %}
The Pulsar gains are the NEO gains, unchecked: the TalonFXS simulation of the Pulsar does not drive.

| Motor                        | Drive `p` | Angle `p` | Angle `d` |
| ---------------------------- | --------- | --------- | --------- |
| NEO, NEO 2.0, Vortex, Minion | 1         | 15        | 0.3       |
| NEO 550                      | 1         | 8         | 0.6       |
| Pulsar                       | 1         | 15        | 0.3       |
{% endtab %}

{% tab title="SparkMax / SparkFlex" %}
| Motor                | Drive `p` | Angle `p` | Angle `d` |
| -------------------- | --------- | --------- | --------- |
| NEO, NEO 2.0, Vortex | 1         | 40        | 0.3       |
| Minion, Pulsar       | 1         | 30        | 0.3       |
| NEO 550              | 4         | 12        | 0.6       |
{% endtab %}

{% tab title="Nova" %}
| Motor                | Drive `p` | Angle `p` | Angle `d` |
| -------------------- | --------- | --------- | --------- |
| NEO, NEO 2.0, Vortex | 2         | 40        | 0.3       |
| Minion, Pulsar       | 2         | 30        | 0.3       |
| NEO 550              | 4         | 12        | 0.6       |
{% endtab %}
{% endtabs %}

Once you have a reasonable starting point, use [**config.yagsl.com**](https://config.yagsl.com) to regenerate `pidfproperties.json` with your updated numbers, or hand-edit the file directly. Both work, since the parser only cares about the final JSON.

## Live tuning

You don't have to redeploy for every gain change. YAMS publishes the drive's gains and setpoints to NetworkTables, so you can change them from a dashboard (Elastic, AdvantageScope) while the robot runs. The **Tuning Guide** at [config.yagsl.com](https://config.yagsl.com) walks through the full process; these are the pieces it uses.

Live tuning needs `TelemetryVerbosity.HIGH` on the drive and both drive-to-pose controllers. YAMS only publishes the tuning command when both controllers are configured, even if you only want to tune the modules:

```java
var cfg = new SwerveDriveConfig()
    .withSubsystem(this) // withMechanism(this) on Commands v3
    .withTranslationController(new PIDController(4, 0, 0))
    .withRotationController(new PIDController(3, 0, 0))
    .withTelemetry("swerve", TelemetryVerbosity.HIGH);
```

1. **Start in simulation**, or with the robot on blocks. Tuning moves the robot.
2.  **Enable Utility mode** (formerly Test) and make sure nothing else is commanding the drive. The Commands v2 example holds the drive with an idle command so the default drive command can't fight the tuning command:

    ```java
    RobotModeTriggers.utility().whileTrue(Commands.idle(swerve).withName("Live Tuning"));
    ```
3. **Start the tuning command** YAMS publishes as `Tuning/swerve/Live Tuning` (click it in your dashboard, or set its `running` entry to `true`). YAMS releases before 2026.11.03 published it under `Mechanisms/swerve/tuning`. Values under `Tuning/swerve/` only take effect while it runs.
4. **Turn on one tuning mode** below and adjust its values. Only one mode drives at a time; if you enable more than one, auto-align wins over drive tuning, and drive tuning wins over azimuth tuning.
5. **Copy the gains you settle on back** into `pidfproperties.json` (module gains) or your `SwerveDriveConfig` (drive-to-pose controllers). Live values are not saved and are gone on the next code restart.

`swerve` in these paths is the telemetry name from `withTelemetry("swerve", ...)`.

<figure><img src="../.gitbook/assets/yagsl-sim-utility-mode.png" alt="The Robot State panel of the WPILib simulation GUI with two numbered markers: 1 on Utility and 2 on Enable. The OpMode dropdown is left at NONE."><figcaption><p>In simulation: in the sim GUI's Robot State panel, pick Utility (1), then Enable (2). Leave the OpMode at NONE, because a teleop op mode would drive the modules and fight the tuning.</p></figcaption></figure>

<figure><img src="../.gitbook/assets/yagsl-ascope-live-tuning.gif" alt="A recording of AdvantageScope connected to the YAGSL example in simulation, in Utility mode. 1: the tuning mode button beside the sidebar search is clicked, and the values under Tuning become editable. 2: running under Tuning/swerve/Live Tuning is clicked and turns green. 3: enabled under Tuning/swerve/modules/azimuth is clicked and turns green. 4: 15 is typed into angle, then an empty part of the sidebar is clicked to apply it. 5: in the Swerve tab every module turns to 15 degrees."><figcaption><p>Starting live tuning in AdvantageScope, recorded in simulation.</p></figcaption></figure>

<figure><img src="../.gitbook/assets/yagsl-ascope-enable-tuning.png" alt="AdvantageScope connected to the simulation with four numbered markers. 1 is the tuning mode button beside the sidebar search, which makes the values editable. 2 is the running switch under Tuning/swerve/Live Tuning, which starts the tuning command. 3 is the enabled switch under Tuning/swerve/modules/azimuth, which turns azimuth tuning on. 4 is the angle field under Tuning/swerve/modules/azimuth, where you type the setpoint."><figcaption><p>In AdvantageScope: turn on tuning mode (1), click <code>running</code> to start the tuning command (2), turn one tuning mode on (3), then type the setpoint (4).</p></figcaption></figure>

Then tune the azimuth, then the drive. [Practice in simulation](../get-started/practice-in-simulation.md) walks through both with recordings: PID first, then the feedforward by hand or with the config generator's live tuner.

<figure><img src="../.gitbook/assets/yagsl-live-tuning-save.png" alt="The tuning values map to the JSON: azimuth/feedback/p to angle.p, azimuth/feedback/d to angle.d, drive/feedforward/v to drive.v and drive/feedback/p to drive.p. In simulation they go into pidfproperties_sim.json, on the real robot into pidfproperties.json."><figcaption><p>Where the live values belong.</p></figcaption></figure>

[Tune a swerve drive](https://yams.yassrobotics.com/documentation/how-to-tuning/live-tuning/swerve-drive) in the YAMS docs walks through each swerve tuning mode step by step.

* **`modules/drive/enabled`** (boolean): Drive tuning: drive every module at `modules/drive/velocity`.
* **`modules/drive/velocity`** (meters per second): Drive velocity setpoint.
* **`modules/drive/inplace`** (boolean): Point the modules tangent to the robot, so a positive velocity spins it in place (counter-clockwise) instead of driving straight.
* **`modules/drive/feedback/p`, `/i`, `/d`** (same as the JSON): Drive motor PID (`drive.p`/`i`/`d` in `pidfproperties.json`).
* **`modules/drive/feedforward/s`, `/v`, `/a`** (same as the JSON): Drive motor feedforward (`drive.s`/`v`/`a`).
* **`modules/azimuth/enabled`** (boolean): Azimuth tuning: point every module at `modules/azimuth/angle`.
* **`modules/azimuth/angle`** (degrees): Azimuth angle setpoint.
* **`modules/azimuth/feedback/p`, `/i`, `/d`** (same as the JSON): Azimuth motor PID (`angle.p`/`i`/`d`).
* **`modules/azimuth/feedforward/s`, `/v`, `/a`** (same as the JSON): Azimuth motor feedforward (`angle.s`/`v`/`a`).
* **`autoalign/enabled`** (boolean): Auto-align tuning: drive to `autoalign/setpoint/*` with the drive-to-pose controllers.
* **`autoalign/setpoint/x`, `/y`, `/rot`** (meters, meters, degrees): Auto-align target pose (field relative, origin at the center of the field).
* **`autoalign/translation/p`, `/i`, `/d`** (per meter of error): Translation controller (see [drive to a pose](drive-to-a-pose.md)).
* **`autoalign/rotation/p`, `/i`, `/d`** (per radian of error): Rotation controller.

{% hint style="warning" %}
**The units you type aren't the units you read back.**

* **Tunable fields** use the units people think in: **degrees** and **RPM** for turning things, **meters** and **meters per second** for linear ones. A swerve wheel is linear, so its velocity setpoint is in m/s.
* **Read-only telemetry** next to them, under `Mechanisms/swerve/...`, is in **rotations** and **rotations per second** (meters and m/s for linear values).
* So an azimuth setpoint of `90` (degrees) shows up as a `mechanism/position` of `0.25` (rotations). Check which list you're looking at before deciding a loop is "off by 360".
{% endhint %}

| Quantity                       | Tunable (under `Tuning/`) | Read-only telemetry (under `Mechanisms/`) |
| ------------------------------ | ------------------------- | ----------------------------------------- |
| Angular position               | degrees                   | rotations                                 |
| Angular velocity               | RPM                       | rotations per second                      |
| Linear position                | meters                    | meters                                    |
| Linear velocity                | meters per second         | meters per second                         |
| Gyro heading, absolute encoder | n/a                       | degrees                                   |

{% hint style="info" %}
The example README lists one known issue for this release: dashboard auto-align only drives correctly while the robot faces 0° (toward the blue alliance). Zero the heading facing 0° before enabling `autoalign/enabled`. The `driveToPose` commands themselves are not affected.
{% endhint %}

[^1]: The drive's kP, in volts per wheel rotation per second of error.

[^2]: The drive's kV. At `0`, YAGSL works it out from the motor and gearing.

[^3]: The angle's kP, in volts per rotation of error.

[^4]: The angle's kD. Damps overshoot.
