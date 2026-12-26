---
description: >-
  Go beyond the basic ADRC setup: settle loops faster, scale bandwidth, and
  describe the plant with an input gain, delay and observer options.
---

# Tune ADRC further

[Use ADRC instead of PIDF](use-adrc.md) gets both swerve loops running with a settling time and a moment of inertia. Come back here when a loop misbehaves or you want tighter control. The controller's theory is in the YAMS docs: [How do I use ADRC instead of PID?](https://yams.yassrobotics.com/documentation/how-to-tuning/how-do-i-use-adrc).

Try these in order. Stop when the loop settles the way you want.

{% stepper %}
{% step %}
### Settle the loop with `settlingTime`

`settlingTime` is the main knob. It's how quickly the loop settles after a setpoint change, in seconds.

* Modules oscillate, growl or buzz: raise it, in steps of `0.05`.
* The loop feels sluggish or wallows: lower it.

Change one loop at a time, so you know which change did what.

**Check it:** the loop reaches its commanded speed or angle and stays there, without oscillation.
{% endstep %}

{% step %}
### Scale both bandwidths with `bandwidthScale`

`bandwidthScale` scales the closed-loop bandwidth and the observer bandwidth together, as one number. Default `1.0`.

* Below `1.0`: more conservative. Smoother and slower, tolerant of a noisy plant.
* Above `1.0`: more aggressive. Faster, but it wants an accurate plant and clean signals.

Leave it at `1.0` until the settling time feels right.

**Check it:** the loop is faster or smoother than `bandwidthScale: 1.0` gave, without new oscillation.
{% endstep %}

{% step %}
### Describe the plant more precisely

Three optional fields in `adrcproperties.json`, for when the defaults still fight you. Each goes in `drive`, `angle` or both.

* **`b0`**: set the input gain directly, instead of deriving it from `momentOfInertia`. It's how strongly one volt moves the measured quantity, in the loop's units: for a velocity loop, a velocity change per second per volt. It must be positive. Being 20 to 50 percent off usually still works. A `POSITION` loop still needs `momentOfInertia`, to choose its order. A drive loop tuned on the floor can oscillate with the wheels in the air; an explicit mid-range `b0` is the compromise, as in [Standard inertias](../reference/standard-inertias.md).
* **`inputDelay`**: a known delay between commanding the output and seeing its effect, in seconds. Default `0`, which disables the compensation.
* **`cascaded`**: `true` runs the observer in cascaded form, which some higher-order plants track more accurately. Default `false`.

**Check it:** the loop tracks more closely, or the startup error is gone.
{% endstep %}
{% endstepper %}

## One loop at a time

A loop with no section in `adrcproperties.json` keeps its PID and feedforward gains. Convert the angle loop first and drive later, or the other way round, to compare them on the same robot.

## If it did not work

* The robot refuses to start: the error names the loop and the missing value, usually a `momentOfInertia` or a `b0`.
* A loop still oscillates after you raise `settlingTime`: check its moment of inertia is in the right ballpark, on [Standard inertias](../reference/standard-inertias.md).
* A `POSITION` loop picks the wrong order: it reads the motor's back-EMF time constant at the mechanism, so the inertia value matters. See [adrcproperties.json](../reference/json-schema/adrcproperties-json.md).

## Read more

* [adrcproperties.json](../reference/json-schema/adrcproperties-json.md): every field, with types and defaults.
* [Standard inertias](../reference/standard-inertias.md): moments of inertia for common wheels and modules.
* [How do I use ADRC instead of PID?](https://yams.yassrobotics.com/documentation/how-to-tuning/how-do-i-use-adrc) in the YAMS docs: the observer, the tracking differentiator, and ADRC on mechanisms beyond swerve.
