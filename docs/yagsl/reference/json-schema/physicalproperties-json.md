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

[^1]: An object: the gearing every module shares. A module's own JSON file can override it with a `gearing` object of the same shape.

[^2]: An object: the drive motor's gear ratio and the wheel diameter.

[^3]: A number: the drive reduction, as the `X` in `X:1`, so motor turns per wheel turn. Typical: `4.4` to `8.1`, such as `6.75` for an SDS MK4i L2. See [Standard conversion factors](../standard-conversion-factors.md).

[^4]: A number, in inches: the wheel diameter. Typical: `4`, or `3` for a REV MAXSwerve. Measure your own wheels for the best odometry.

[^5]: An object: the angle (steering) motor's gear ratio.

[^6]: A number: the steering reduction, as the `X` in `X:1`, so motor turns per module turn. Typical: `11.3` to `26.1`, such as `12.8` for an SDS MK4 and `21.43` for an MK4i, or `46.42` for a REV MAXSwerve. See [Standard conversion factors](../standard-conversion-factors.md).

[^7]: Optional. An object: the motors' stator current limits.

[^8]: Optional, default `40`. A whole number, in amps: the drive motor's stator current limit. Typical: `40` to `80`.

[^9]: Optional, default `20`. A whole number, in amps: the angle motor's stator current limit. Typical: `20` to `40`.
