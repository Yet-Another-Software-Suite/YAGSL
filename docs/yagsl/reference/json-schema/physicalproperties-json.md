# physicalproperties.json

Default gearing and current limits shared by every module, unless a module's own JSON file overrides `gearing`. Parsed into `swervelib.core.parser.json.PhysicalPropertiesJson`.

An example `physicalproperties.json`. Click a field or a value for what it means:

<pre class="language-json"><code class="lang-json">{
  <a data-footnote-ref href="#user-content-fn-1">"gearing"</a>: {
    "drive": {
      <a data-footnote-ref href="#user-content-fn-2">"gearRatio"</a>: <a data-footnote-ref href="#user-content-fn-3" title="note">6.75</a>,
      <a data-footnote-ref href="#user-content-fn-4">"diameter"</a>: <a data-footnote-ref href="#user-content-fn-5" title="note">4.0</a>
    },
    "angle": {
      <a data-footnote-ref href="#user-content-fn-6">"gearRatio"</a>: <a data-footnote-ref href="#user-content-fn-7" title="note">12.8</a>
    }
  },
  "statorCurrentLimit": {
    <a data-footnote-ref href="#user-content-fn-8">"drive"</a>: <a data-footnote-ref href="#user-content-fn-9" title="note">40</a>,
    <a data-footnote-ref href="#user-content-fn-10">"angle"</a>: <a data-footnote-ref href="#user-content-fn-11" title="note">20</a>
  }
}
</code></pre>

See [Standard conversion factors](../standard-conversion-factors.md) for the gear ratios and wheel diameters of common COTS swerve modules.

{% hint style="warning" %}
Several fields that existed before 2026.8.05 are gone: `friction`, `steerRotationalInertia`, `robotMass`, `rampRate`, `wheelGripCoefficientOfFriction`, `optimalVoltage`. See [Schema Changes](../../upgrading/schema-changes.md) for why.
{% endhint %}

[^1]: The gearing all modules share. **Type:** object

[^2]: The drive reduction, the `X` in `X:1`. **Type:** number

[^3]: An SDS MK4i L2. Other common drive ratios:

    | Module | Ratio |
    | ------ | ----- |
    | SDS L1 | 8.14 |
    | SDS L2 | 6.75 |
    | SDS L3 | 6.12 |
    | REV MAXSwerve High | 4.71 |

[^4]: The wheel diameter. **Type:** number, in inches

[^5]: 4in. A REV MAXSwerve has 3in.

[^6]: The angle reduction, the `X` in `X:1`. **Type:** number

[^7]: An SDS MK4. Other common angle ratios:

    | Module | Ratio |
    | ------ | ----- |
    | SDS MK4 | 12.8 |
    | SDS MK4n | 18.75 |
    | SDS MK4i | 21.43 |
    | Thrifty Swerve | 25 |
    | REV MAXSwerve | 46.42 |

[^8]: Optional, default `40`. The drive's stator limit. **Type:** whole number, in amps

[^9]: Usually 40A to 80A.

[^10]: Optional, default `20`. The angle's stator limit. **Type:** whole number, in amps

[^11]: Usually 20A to 40A, or 40A to 80A for a Kraken.
