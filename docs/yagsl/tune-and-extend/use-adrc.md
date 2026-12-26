---
description: >-
  Run a swerve motor's loop with ADRC, which works its own gains out from
  the plant you describe and the settling time you ask for, instead of
  tuning PID and feedforward by hand.
---

# Use ADRC instead of PIDF

{% hint style="info" %}
ADRC, Active Disturbance Rejection Control, comes from YAMS, written by FRC team 8331. [How do I use ADRC instead of PID?](https://yams.yassrobotics.com/documentation/how-to-tuning/how-do-i-use-adrc) in the YAMS docs explains the controller itself. This page is the short YAGSL setup. The extra knobs are on [Tune ADRC further](tune-adrc.md).
{% endhint %}

A PID loop asks for six gains per motor: kP, kI, kD, and the kS, kV, kA feedforward. ADRC asks for none of them. It estimates everything the model misses, like friction, battery sag and a game piece pressing on a wheel, and cancels it out of the control law. You describe the plant and the response you want instead:

* the **system order**: what sits between the motor voltage and the measurement
* the **settling time**: how fast you want the loop to settle after a setpoint change
* a **moment of inertia**: how heavy the moving part is, so YAMS can work out the input gain

This page sets both loops up with just those three. Every field is on [adrcproperties.json](../reference/json-schema/adrcproperties-json.md).

{% stepper %}
{% step %}
### Add `adrcproperties.json`

The config generator at [config.yagsl.com](https://config.yagsl.com) doesn't write this file. In your swerve config directory, `src/main/deploy/swerve/base` by default, create `modules/adrcproperties.json` next to `pidfproperties.json`:

```json
{
  "drive": {
    "systemOrder": "FIRST",
    "settlingTime": 0.2,
    "momentOfInertia": 0.0003
  },
  "angle": {
    "systemOrder": "POSITION",
    "settlingTime": 0.15,
    "momentOfInertia": 0.005
  }
}
```

`FIRST` is the drive motor's velocity loop and `POSITION` is the angle motor's position loop, which is what a swerve module needs. The two inertia numbers are placeholders; the next step replaces them.

**Check it:** the file is in `modules/`, next to `pidfproperties.json`, and it's valid JSON: no trailing commas, every string in double quotes.
{% endstep %}

{% step %}
### Replace the two placeholder inertias

Put a real moment of inertia in each section. [Standard inertias](../reference/standard-inertias.md) lists common wheels and modules:

* **drive:** the wheel's inertia plus the robot's mass the wheel pushes, `J_wheel + (robot mass / 4) * radius^2`, mass in kg and radius in meters. The wheel pushes the whole robot, so the wheel alone is far too light: its drive loop settles in seconds instead of fractions of a second.
* **angle:** the whole module, about the azimuth axis, estimated as `0.5 * mass * radius^2`.

**Check it:** both `momentOfInertia` values are positive numbers, and the drive one includes your robot's mass.
{% endstep %}

{% step %}
### Test in simulation

Run **WPILib: Simulate Robot Code** and drive as you would any YAGSL robot. The modules should point where you push and follow the drive without the oscillation a stiff PID gain can leave behind.

**Check it:** the robot drives straight and the modules track in the simulation window.
{% endstep %}

{% step %}
### Test on the robot

Check it with the wheels off the ground first. The modules should point where you command and hold there. The drive wheels may hunt or oscillate in the air: with the wheels up, the drive loop sees close to the wheel alone, while its inertia includes the robot's mass. That is expected; judge the drive on the floor.

**Check it:** a module holds a commanded angle against a hand on the tire.
{% endstep %}
{% endstepper %}

## What still applies

* `pidfproperties.json` stays. A loop with no section in `adrcproperties.json` keeps running its PID and feedforward, so you can convert one loop at a time.
* The `p`, `i`, `d`, `s`, `v` and `a` of a loop with an ADRC section are ignored, and YAGSL skips its automatic drive feedforward for that loop.
* Inversion, gearing, current limits, encoder offsets and module locations all still come from the module files and `physicalproperties.json`.

## If it did not work

* The robot refuses to start: the error names the loop and what it's missing, usually a `momentOfInertia`.
* A loop oscillates or growls: raise its `settlingTime`, as in [Tune ADRC further](tune-adrc.md).

## Read more

* [Tune ADRC further](tune-adrc.md): bandwidth, input gain and observer options once the basics run.
* [adrcproperties.json](../reference/json-schema/adrcproperties-json.md): every field, with types and defaults.
* [Standard inertias](../reference/standard-inertias.md): moments of inertia for common wheels and modules.
* [How do I use ADRC instead of PID?](https://yams.yassrobotics.com/documentation/how-to-tuning/how-do-i-use-adrc) in the YAMS docs: the controller and the theory behind it.
