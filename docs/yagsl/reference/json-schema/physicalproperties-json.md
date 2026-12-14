# physicalproperties.json

Default gearing and current limits shared by every module, unless a module's own JSON file overrides `gearing`. Parsed into `swervelib.core.parser.json.PhysicalPropertiesJson`.

An example `physicalproperties.json`. Click a field or a value for what it means:

<pre class="language-json"><code class="lang-json">{
  <a data-footnote-ref href="#user-content-fn-1" title="note">"gearing"</a>: {
    <a data-footnote-ref href="#user-content-fn-2" title="note">"drive"</a>: {
      <a data-footnote-ref href="#user-content-fn-3" title="note">"gearRatio"</a>: <a data-footnote-ref href="#user-content-fn-4" title="note">6.75</a>,
      <a data-footnote-ref href="#user-content-fn-5" title="note">"diameter"</a>: <a data-footnote-ref href="#user-content-fn-6" title="note">4.0</a>
    },
    <a data-footnote-ref href="#user-content-fn-7" title="note">"angle"</a>: {
      <a data-footnote-ref href="#user-content-fn-8" title="note">"gearRatio"</a>: <a data-footnote-ref href="#user-content-fn-9" title="note">12.8</a>
    }
  },
  <a data-footnote-ref href="#user-content-fn-10" title="note">"statorCurrentLimit"</a>: {
    <a data-footnote-ref href="#user-content-fn-11" title="note">"drive"</a>: <a data-footnote-ref href="#user-content-fn-12" title="note">40</a>,
    <a data-footnote-ref href="#user-content-fn-13" title="note">"angle"</a>: <a data-footnote-ref href="#user-content-fn-14" title="note">20</a>
  }
}
</code></pre>

See [Standard conversion factors](../standard-conversion-factors.md) for the gear ratios and wheel diameters of common COTS swerve modules.

{% hint style="warning" %}
Several fields that existed before 2026.8.05 are gone: `friction`, `steerRotationalInertia`, `robotMass`, `rampRate`, `wheelGripCoefficientOfFriction`, `optimalVoltage`. See [Schema Changes](../../upgrading/schema-changes.md) for why.
{% endhint %}

[^1]: The gearing every module shares.

    **Type:** object, with `drive` and `angle`

    A module's own JSON file can override it with a `gearing` object of the same shape.

[^2]: The drive motor's gear ratio and the wheel diameter.

    **Type:** object, with `gearRatio` and `diameter`

[^3]: The drive reduction: motor turns per wheel turn, as the `X` in `X:1`.

    **Type:** number

[^4]: `6.75` is an SDS MK4i L2. Most modules are between `4.4` and `8.1`.

    See [Standard conversion factors](../standard-conversion-factors.md).

[^5]: The wheel diameter.

    **Type:** number, in inches

[^6]: `4` for most modules, `3` for a REV MAXSwerve. Measure your own wheels for the best odometry.

[^7]: The angle (steering) motor's gear ratio.

    **Type:** object, with `gearRatio`

[^8]: The steering reduction: motor turns per module turn, as the `X` in `X:1`.

    **Type:** number

[^9]: `12.8` is an SDS MK4. Most modules are between `11.3` and `26.1`, such as `21.43` for an MK4i. A REV MAXSwerve is `46.42`.

    See [Standard conversion factors](../standard-conversion-factors.md).

[^10]: Optional. The motors' stator current limits.

    **Type:** object, with `drive` and `angle`

[^11]: Optional, default `40`. The drive motor's stator current limit.

    **Type:** whole number, in amps

[^12]: Usually `40` to `80`.

[^13]: Optional, default `20`. The angle motor's stator current limit.

    **Type:** whole number, in amps

[^14]: Usually `20` to `40`.
