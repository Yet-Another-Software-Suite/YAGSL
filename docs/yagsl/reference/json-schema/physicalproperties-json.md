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

[^1]: **Required.** Gearing shared by every module. A module's own JSON file can override it with a `gearing` object of the same shape.

[^2]: **Required.** The drive motor's gearing and wheel.

[^3]: **Required.** The drive motor's reduction, as the `X` in `X:1`.

[^4]: **Required.** The wheel diameter, in inches.

[^5]: **Required.** The angle (steering) motor's gearing.

[^6]: **Required.** The angle motor's reduction, as the `X` in `X:1`.

[^7]: **Optional.** Stator current limits, in amps.

[^8]: **Optional,** default `40`. The drive motor's stator current limit, in whole amps.

[^9]: **Optional,** default `20`. The angle motor's stator current limit, in whole amps.
