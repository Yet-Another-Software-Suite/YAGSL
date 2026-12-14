# pidfproperties.json

Default closed-loop PID + feedforward gains shared by every module. Parsed into `swervelib.core.parser.json.PIDFPropertiesJson` (each of `drive`/`angle` is a `swervelib.core.parser.PIDFConfig`).

An example `pidfproperties.json`, with the starting gains for SparkMAX NEO modules. Click a field or a value for what it means:

<pre class="language-json"><code class="lang-json">{
  <a data-footnote-ref href="#user-content-fn-1" title="note">"drive"</a>: {
    <a data-footnote-ref href="#user-content-fn-2" title="note">"p"</a>: <a data-footnote-ref href="#user-content-fn-3" title="note">1</a>,
    <a data-footnote-ref href="#user-content-fn-4" title="note">"i"</a>: <a data-footnote-ref href="#user-content-fn-5" title="note">0</a>,
    <a data-footnote-ref href="#user-content-fn-6" title="note">"d"</a>: <a data-footnote-ref href="#user-content-fn-7" title="note">0</a>
  },
  <a data-footnote-ref href="#user-content-fn-8" title="note">"angle"</a>: {
    <a data-footnote-ref href="#user-content-fn-2" title="note">"p"</a>: <a data-footnote-ref href="#user-content-fn-9" title="note">40</a>,
    <a data-footnote-ref href="#user-content-fn-4" title="note">"i"</a>: <a data-footnote-ref href="#user-content-fn-5" title="note">0</a>,
    <a data-footnote-ref href="#user-content-fn-6" title="note">"d"</a>: <a data-footnote-ref href="#user-content-fn-10" title="note">0.3</a>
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

[^1]: The drive motor's gains, which control wheel speed.

    **Type:** object, with `p`, `i` and `d`

[^2]: The proportional gain.

    **Type:** number. For `drive`, volts per wheel rotation per second of error. For `angle`, volts per rotation of error

[^3]: `1` to `4` for most drive motors.

    See [Starting points](../../tune-and-extend/tune-pidf-gains.md#starting-points) for each motor's.

[^4]: The integral gain.

    **Type:** number

    See [Tune PIDF gains](../../tune-and-extend/tune-pidf-gains.md#the-basic-idea).

[^5]: Leave it at `0`.

[^6]: The derivative gain.

    **Type:** number, in volts per unit of error per second

[^7]: `0` for most drive motors.

[^8]: The angle (steering) motor's gains, which control the module's angle.

    **Type:** object, with `p`, `i` and `d`

[^9]: `40` is the starting point for a SparkMAX with a NEO. Most angle motors use `8` to `40`.

    See [Starting points](../../tune-and-extend/tune-pidf-gains.md#starting-points) for each motor's.

[^10]: `0.3` to `0.6` for most angle motors.
