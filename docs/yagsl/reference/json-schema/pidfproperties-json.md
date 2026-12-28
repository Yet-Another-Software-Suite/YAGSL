# pidfproperties.json

Default closed-loop PID + feedforward gains shared by every module. Parsed into `swervelib.core.parser.json.PIDFPropertiesJson` (each of `drive`/`angle` is a `swervelib.core.parser.PIDFConfig`).

An example `pidfproperties.json`, with the starting gains for SparkMAX NEO modules. Click a field or a value for what it means:

<pre class="language-json"><code class="lang-json">{
  "drive": {
    <a data-footnote-ref href="#user-content-fn-1">"p"</a>: <a data-footnote-ref href="#user-content-fn-2" title="note">1</a>,
    <a data-footnote-ref href="#user-content-fn-3">"i"</a>: 0,
    <a data-footnote-ref href="#user-content-fn-4">"d"</a>: 0
  },
  "angle": {
    <a data-footnote-ref href="#user-content-fn-5">"p"</a>: <a data-footnote-ref href="#user-content-fn-6" title="note">40</a>,
    <a data-footnote-ref href="#user-content-fn-7">"i"</a>: 0,
    <a data-footnote-ref href="#user-content-fn-8">"d"</a>: <a data-footnote-ref href="#user-content-fn-9" title="note">0.3</a>
  }
}
</code></pre>

See [Tune PIDF gains](../../tune-and-extend/tune-pidf-gains.md#starting-points) for every motor's starting gains, and for how to tune them.

## Optional fields

These aren't in the example. Each goes in `drive`, `angle` or both:

* **`s`** (number): `kS`, the static friction feedforward (`SimpleMotorFeedforward`).
* **`v`** (number): `kV`, the velocity feedforward. If it's `0` for the **drive** motor, the parser works it out from the motor's free speed.
* **`a`** (number): `kA`, the acceleration feedforward.

YAGSL configures no motion profile by default. The motor controller's standard control still uses `s` and drive `v`, but leave `drive.a`, `angle.v` and `angle.a` at `0`. See [Feedforward and motion profiles](../../tune-and-extend/tune-pidf-gains.md#feedforward-and-motion-profiles) for why, and how to add one.

## `pidfproperties_sim.json`

Optional. If present, `SwerveParser` uses it instead of `pidfproperties.json` whenever `RobotBase.isSimulation()` is `true`. It has the same shape as `pidfproperties.json`. Use it to tune simulation gains separately from your real robot's gains, without needing to swap files by hand.

{% hint style="warning" %}
There is no more `f` (feedforward) or `iz` (integral zone) field, and no more `output` min/max clamp object. Gains are now expressed as plain PID plus a `SimpleMotorFeedforward`-style `s`/`v`/`a`. See [Schema Changes](../../upgrading/schema-changes.md).
{% endhint %}

[^1]: The drive's kP. **Type:** number, in volts per wheel rotation per second of error

[^2]: A starting drive `p` by motor:

    Kraken X60 (TalonFX): 1, NEO (SparkMAX): 1, NEO 550 (SparkMAX): 4.

[^3]: The drive's kI. Leave it at `0`.

[^4]: The drive's kD. Usually `0`.

[^5]: The angle's kP. **Type:** number, in volts per rotation of error

[^6]: The NEO on a SparkMAX. A starting angle `p` by motor:

    Kraken X60 (TalonFX): 15, NEO (SparkMAX): 40, NEO 550 (SparkMAX): 12.

[^7]: The angle's kI. Leave it at `0`.

[^8]: The angle's kD. **Type:** number, in volts per rotation per second

[^9]: A starting angle `d` by motor:

    Most motors: 0.3, NEO 550: 0.6.
