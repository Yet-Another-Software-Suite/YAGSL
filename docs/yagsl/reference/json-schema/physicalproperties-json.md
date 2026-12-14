# physicalproperties.json

Default gearing and current limits shared by every module, unless a module's own JSON file overrides `gearing`. Parsed into `swervelib.core.parser.json.PhysicalPropertiesJson`.

An example `physicalproperties.json`. Hover over or tap a field name for what it does:

<pre class="language-json"><code class="lang-json">{
  <a data-footnote-ref href="#user-content-fn-1">"gearing"</a>: {
    <a data-footnote-ref href="#user-content-fn-2">"drive"</a>: {
      <a data-footnote-ref href="#user-content-fn-3">"gearRatio"</a>: 6.75,
      <a data-footnote-ref href="#user-content-fn-4">"diameter"</a>: 4.0
    },
    <a data-footnote-ref href="#user-content-fn-5">"angle"</a>: {
      <a data-footnote-ref href="#user-content-fn-6">"gearRatio"</a>: 12.8
    }
  },
  <a data-footnote-ref href="#user-content-fn-7">"statorCurrentLimit"</a>: {
    <a data-footnote-ref href="#user-content-fn-8">"drive"</a>: 40,
    <a data-footnote-ref href="#user-content-fn-9">"angle"</a>: 20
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

    **Typical:** `4.4` to `8.1`, such as `6.75` for an SDS MK4i L2

    See [Standard conversion factors](../standard-conversion-factors.md).

[^4]: The wheel diameter. Measure your own wheels for the best odometry.

    **Type:** number, in inches

    **Typical:** `4`, or `3` for a REV MAXSwerve

[^5]: The angle (steering) motor's gear ratio.

    **Type:** object, with `gearRatio`

[^6]: The steering reduction: motor turns per module turn, as the `X` in `X:1`.

    **Type:** number

    **Typical:** `11.3` to `26.1`, such as `12.8` for an SDS MK4 and `21.43` for an MK4i, or `46.42` for a REV MAXSwerve

    See [Standard conversion factors](../standard-conversion-factors.md).

[^7]: Optional. The motors' stator current limits.

    **Type:** object, with `drive` and `angle`

[^8]: Optional, default `40`. The drive motor's stator current limit.

    **Type:** whole number, in amps

    **Typical:** `40` to `80`

[^9]: Optional, default `20`. The angle motor's stator current limit.

    **Type:** whole number, in amps

    **Typical:** `20` to `40`
