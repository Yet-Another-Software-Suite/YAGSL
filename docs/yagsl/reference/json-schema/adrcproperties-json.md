# adrcproperties.json

Optional. Active Disturbance Rejection Controller (ADRC) settings for the drive motor and the angle motor, shared by every module. Parsed into `swervelib.core.parser.json.ADRCPropertiesJson` (each of `drive`/`angle` is a `swervelib.core.parser.json.ADRCLoopJson`).

A loop running ADRC has no kP, kI, kD, kS, kV or kA to tune. ADRC estimates the disturbance a mechanism faces, such as friction, battery sag and a pushed module, and cancels it out of the control law. You describe the plant and the response you want, and YAMS works the gains out. [Use ADRC instead of PIDF](../../tune-and-extend/use-adrc.md) is the short setup, and [Tune ADRC further](../../tune-and-extend/tune-adrc.md) covers the advanced fields below.

An example `adrcproperties.json` for a Kraken X60 drive and a NEO angle motor. Both inertia values are placeholders: see [Standard inertias](../standard-inertias.md) for real ones. Click a field or a value for what it means:

<pre class="language-json"><code class="lang-json">{
  "drive": {
    <a data-footnote-ref href="#user-content-fn-1">"systemOrder"</a>: "FIRST",
    <a data-footnote-ref href="#user-content-fn-2">"settlingTime"</a>: <a data-footnote-ref href="#user-content-fn-3" title="note">0.2</a>,
    <a data-footnote-ref href="#user-content-fn-4">"momentOfInertia"</a>: <a data-footnote-ref href="#user-content-fn-5" title="note">0.0003</a>
  },
  "angle": {
    <a data-footnote-ref href="#user-content-fn-6">"systemOrder"</a>: "POSITION",
    <a data-footnote-ref href="#user-content-fn-7">"settlingTime"</a>: <a data-footnote-ref href="#user-content-fn-8" title="note">0.15</a>,
    <a data-footnote-ref href="#user-content-fn-9">"momentOfInertia"</a>: <a data-footnote-ref href="#user-content-fn-10" title="note">0.005</a>
  }
}
</code></pre>

A loop with no `drive` or `angle` section here keeps the PID and feedforward gains from [pidfproperties.json](pidfproperties-json.md). The file itself is optional: with no `adrcproperties.json`, every module runs PID and feedforward, exactly as before.

Unlike the other config files, a field this file doesn't know is refused when the robot starts, not ignored: a misspelling like `settlngTime` would leave the loop at its default settling time with no error. The `$schema` key is allowed, and YAGSL never fetches it. A `b0` or `momentOfInertia` that is not a positive number is refused too, naming the field and the value.

## `systemOrder`, required in each section

The plant the loop commands and measures: the number of integrators between the motor voltage and the measurement. Matched case-insensitively, so `"first"` and `"FIRST"` both work. The values are YAMS's `ADRCConfig.SystemOrder`:

* **`FIRST`** (alias `FLYWHEEL`): the loop commands and measures velocity. The common case for a swerve **drive** motor: wheel speed responds to voltage directly.
* **`SECOND`**: the loop commands and measures position, and the mechanism's inertia sets how fast it moves.
* **`POSITION`** (aliases `ARM` and `PIVOT`): a position loop whose order is chosen when the controller is built, from the motor's back-EMF time constant at the mechanism. A heavily geared module, such as a swerve **angle** motor, is usually first order here. Needs `momentOfInertia`, with or without `b0`.
* **`THIRD`** and **`FOURTH`**: rare. Use when the measurement sits two or more integrations behind the voltage.
* **`ELEVATOR`**: a position loop in a linear closed loop, meters instead of rotations. Swerve modules don't need it: `FIRST` for drive, `POSITION` for angle.

## Optional fields

Each goes in `drive`, `angle` or both, and every one has a default. The basic setup uses `settlingTime` and `momentOfInertia`; [Tune ADRC further](../../tune-and-extend/tune-adrc.md) covers the rest:

* **`settlingTime`** (number): how quickly the closed loop settles after a setpoint change, in seconds. Default `0.2`. Lower is faster and more aggressive, higher is gentler.
* **`momentOfInertia`** (number): the mechanism's moment of inertia in kg*m^2, about the axis the loop controls. The **drive** loop wants the wheel's inertia plus the robot's mass the wheel pushes, reflected to the wheel; the **angle** loop wants the module's inertia about the azimuth axis. Must be positive. [Standard inertias](../standard-inertias.md) lists starting values.
* **`b0`** (number): the approximate input gain, how strongly one volt moves the measured quantity, in the loop's own units: a velocity change per second per volt for a velocity loop. Must be positive: a zero or negative gain would drive the loop the wrong way or not at all. Being off by 20 to 50 percent usually still works.
* **`bandwidthScale`** (number): scales the closed-loop bandwidth and the observer bandwidth together. Default `1.0`. Above `1.0` is more aggressive, below `1.0` is more conservative. Leave it alone until the settling time is dialed in.
* **`inputDelay`** (number): a known delay between commanding the output and seeing its effect, in seconds. Default `0`, which disables the compensation.
* **`cascaded`** (boolean): runs the observer in cascaded form, which some higher-order plants track more accurately. Default `false`.

## The input gain: `b0` or `momentOfInertia`

Each ADRC loop needs an input gain, `b0`, the approximate strength of one volt. Supply it one of two ways:

* Set **`momentOfInertia`** and let YAMS derive `b0` from the motor, the gearing and the inertia. A `POSITION` loop needs the inertia anyway, to choose its order.
* Set **`b0`** yourself, in the loop's units. For a `SECOND` loop this works without an inertia; for a `POSITION` loop it does not, since the order choice needs the inertia.

With neither, YAMS refuses to build the controller when `SwerveParser.createSwerveDrive(...)` runs, and says which loop is missing what. [Standard inertias](../standard-inertias.md) gets you a starting inertia for a wheel or a module, with the estimate `I = 0.5 * mass * radius^2`; the drive loop's starting value adds the robot's reflected mass, `(robot mass / 4) * radius^2`. Measure it if you can, start with it if you can't, and tune the settling time from there.

## What ADRC replaces

For a loop with an ADRC section, these settings from [pidfproperties.json](pidfproperties-json.md) no longer apply: `p`, `i`, `d`, `s`, `v` and `a`. The parser also skips its automatic drive feedforward, since ADRC's observer estimates the same disturbance.

Everything else still applies to an ADRC loop: the motor's inversion, gearing and current limits from the module and `physicalproperties.json` files, the absolute encoder and its offset, telemetry, and the angle motor's continuous wrapping. `pidfproperties.json` itself is still required, for the loops without an ADRC section.

[^1]: The drive's system order. **Type:** string. `FIRST`: the drive motor's velocity loop commands and measures wheel speed.

[^2]: The drive's settling time. **Type:** number, in seconds.

[^3]: A starting settling time. **Type:** number, in seconds. `0.2` is YAMS's default and a good first try for both loops. Lower, such as `0.1`, settles faster and asks more of the motors. Higher, such as `0.4`, is gentler.

[^4]: The drive's moment of inertia. **Type:** number, in kg*m^2, the wheel about its drive axis plus the robot's mass reflected to the wheel. Must be positive.

[^5]: A placeholder drive inertia: about `0.0003` kg*m^2 for a 4 inch swerve wheel near a quarter kilogram, the wheel alone. The drive loop wants the wheel plus the robot's mass reflected to the wheel, which is far more for a full robot. Replace it with your value from [Standard inertias](../standard-inertias.md). The drive loop needs this or a `b0`.

[^6]: The angle's system order. **Type:** string. `POSITION` chooses first or second order from the motor's back-EMF time constant, which suits a heavily geared azimuth motor.

[^7]: The angle's settling time. **Type:** number, in seconds.

[^8]: A starting angle settling time. **Type:** number, in seconds. `0.15` settles the module a little faster than the default `0.2`. Raise it if the module oscillates.

[^9]: The angle's moment of inertia. **Type:** number, in kg*m^2, the module about the azimuth axis.

[^10]: A placeholder angle inertia: about `0.005` kg*m^2 for a module. Replace it with a measured value, or get one from [Standard inertias](../standard-inertias.md). A `POSITION` loop needs this even with a `b0`, to choose its order.
