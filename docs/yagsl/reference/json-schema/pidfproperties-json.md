# pidfproperties.json

Default closed-loop PID + feedforward gains shared by every module. Parsed into `swervelib.core.parser.json.PIDFPropertiesJson` (each of `drive`/`angle` is a `swervelib.core.parser.PIDFConfig`).

An example `pidfproperties.json`, with the starting gains for SparkMAX NEO modules. Hover over or tap a field name for what it does:

<pre class="language-json"><code class="lang-json">{
  <a data-footnote-ref href="#user-content-fn-1">"drive"</a>: {
    <a data-footnote-ref href="#user-content-fn-3">"p"</a>: 1,
    <a data-footnote-ref href="#user-content-fn-4">"i"</a>: 0,
    <a data-footnote-ref href="#user-content-fn-5">"d"</a>: 0
  },
  <a data-footnote-ref href="#user-content-fn-2">"angle"</a>: {
    <a data-footnote-ref href="#user-content-fn-3">"p"</a>: 40,
    <a data-footnote-ref href="#user-content-fn-4">"i"</a>: 0,
    <a data-footnote-ref href="#user-content-fn-5">"d"</a>: 0.3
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

[^2]: The angle (steering) motor's gains, which control the module's angle.

    **Type:** object, with `p`, `i` and `d`

[^3]: The proportional gain.

    **Type:** number. For `drive`, volts per wheel rotation per second of error. For `angle`, volts per rotation of error

    **Typical:** `1` to `4` for `drive`, `8` to `40` for `angle`

    See [Starting points](../../tune-and-extend/tune-pidf-gains.md#starting-points) for each motor's.

[^4]: The integral gain.

    **Type:** number

    **Typical:** `0`. Leave it there

    See [Tune PIDF gains](../../tune-and-extend/tune-pidf-gains.md#the-basic-idea).

[^5]: The derivative gain.

    **Type:** number, in volts per unit of error per second

    **Typical:** `0` for `drive`, `0.3` to `0.6` for `angle`
