# pidfproperties.json

Default closed-loop PID + feedforward gains shared by every module. Parsed into `swervelib.core.parser.json.PIDFPropertiesJson` (each of `drive`/`angle` is a `swervelib.core.parser.PIDFConfig`).

An example `pidfproperties.json`, with the starting gains for SparkMAX NEO modules. Click a field or a value for what it means:

<pre class="language-json"><code class="lang-json">{
  "drive": {
    <a data-footnote-ref href="#user-content-fn-1" title="note">"p"</a>: <a data-footnote-ref href="#user-content-fn-2" title="note">1</a>,
    <a data-footnote-ref href="#user-content-fn-3" title="note">"i"</a>: 0,
    <a data-footnote-ref href="#user-content-fn-4" title="note">"d"</a>: 0
  },
  "angle": {
    <a data-footnote-ref href="#user-content-fn-5" title="note">"p"</a>: <a data-footnote-ref href="#user-content-fn-6" title="note">40</a>,
    <a data-footnote-ref href="#user-content-fn-7" title="note">"i"</a>: 0,
    <a data-footnote-ref href="#user-content-fn-8" title="note">"d"</a>: <a data-footnote-ref href="#user-content-fn-9" title="note">0.3</a>
  }
}
</code></pre>

See [Tune PIDF gains](../../tune-and-extend/tune-pidf-gains.md#starting-points) for every motor's starting gains, and for how to tune them.

## Optional fields

These aren't in the example. Each goes in `drive`, `angle` or both:

* **`s`** (number): `kS`, the static friction feedforward (`SimpleMotorFeedforward`).
* **`v`** (number): `kV`, the velocity feedforward. If it's `0` for the **drive** motor, the parser works it out from the motor's free speed.
* **`a`** (number): `kA`, the acceleration feedforward.

## `pidfproperties_sim.json`

Optional. If present, `SwerveParser` uses it instead of `pidfproperties.json` whenever `RobotBase.isSimulation()` is `true`. It has the same shape as `pidfproperties.json`. Use it to tune simulation gains separately from your real robot's gains, without needing to swap files by hand.

{% hint style="warning" %}
There is no more `f` (feedforward) or `iz` (integral zone) field, and no more `output` min/max clamp object. Gains are now expressed as plain PID plus a `SimpleMotorFeedforward`-style `s`/`v`/`a`. See [Schema Changes](../../upgrading/schema-changes.md).
{% endhint %}

[^1]: The drive motor's proportional gain.

    **Type:** number, in volts per wheel rotation per second of error

[^2]: `1` to `4` for most drive motors.

    See [Starting points](../../tune-and-extend/tune-pidf-gains.md#starting-points) for each motor's.

[^3]: The drive motor's integral gain. Leave it at `0`.

    **Type:** number, in volts per wheel rotation of summed error

    See [Tune PIDF gains](../../tune-and-extend/tune-pidf-gains.md#the-basic-idea).

[^4]: The drive motor's derivative gain. Usually `0`.

    **Type:** number, in volts per wheel rotation per second², the rate the error changes

[^5]: The angle motor's proportional gain.

    **Type:** number, in volts per rotation of angle error

[^6]: `40` is the starting point for a SparkMAX with a NEO. Most angle motors use `8` to `40`.

    See [Starting points](../../tune-and-extend/tune-pidf-gains.md#starting-points) for each motor's.

[^7]: The angle motor's integral gain. Leave it at `0`.

    **Type:** number, in volts per rotation-second of summed error

    See [Tune PIDF gains](../../tune-and-extend/tune-pidf-gains.md#the-basic-idea).

[^8]: The angle motor's derivative gain.

    **Type:** number, in volts per rotation per second, the rate the error changes

[^9]: `0.3` to `0.6` for most angle motors.
