# Module JSON

One file per swerve module (for example, `frontleft.json`), referenced by name from `swervedrive.json`'s `modules` array. Parsed into `swervelib.core.parser.json.ModuleJson`.

An example `frontleft.json`. Click a field or a value for what it means:

<pre class="language-json"><code class="lang-json">{
  <a data-footnote-ref href="#user-content-fn-1">"drive"</a>: {
    <a data-footnote-ref href="#user-content-fn-2">"type"</a>: <a data-footnote-ref href="#user-content-fn-3" title="note">"sparkmax_neo"</a>,
    "id": 1,
    "canbus": ""
  },
  <a data-footnote-ref href="#user-content-fn-4">"angle"</a>: {
    "type": "sparkmax_neo",
    "id": 2,
    "canbus": ""
  },
  <a data-footnote-ref href="#user-content-fn-5">"absoluteEncoder"</a>: {
    <a data-footnote-ref href="#user-content-fn-6">"type"</a>: <a data-footnote-ref href="#user-content-fn-7" title="note">"revthroughbore_attached"</a>,
    <a data-footnote-ref href="#user-content-fn-8">"id"</a>: 0,
    <a data-footnote-ref href="#user-content-fn-9">"channel"</a>: 0,
    <a data-footnote-ref href="#user-content-fn-10">"canbus"</a>: ""
  },
  "inverted": {
    <a data-footnote-ref href="#user-content-fn-11">"drive"</a>: false,
    <a data-footnote-ref href="#user-content-fn-12">"angle"</a>: false
  },
  <a data-footnote-ref href="#user-content-fn-13">"absoluteEncoderOffset"</a>: -45.0,
  <a data-footnote-ref href="#user-content-fn-14">"absoluteEncoderInverted"</a>: false,
  "location": {
    <a data-footnote-ref href="#user-content-fn-15">"front"</a>: <a data-footnote-ref href="#user-content-fn-16" title="note">12.0</a>,
    <a data-footnote-ref href="#user-content-fn-17">"left"</a>: 12.0
  }
}
</code></pre>

## Optional fields

These aren't in the example:

* **`gearing`** (object): This module's own drive and angle gearing, in place of [physicalproperties.json's `gearing`](physicalproperties-json.md), in the same shape. A drive override with only a `gearRatio` keeps the shared wheel diameter.
* **`absoluteEncoderGearRatio`** (number, default `1`): How many times the absolute encoder turns for each turn of the module, as the `X` in `X:1`. It must be above 0 and at most 1. Leave it out when the encoder turns with the module. In the config generator, it's in a module's **Advanced** section.

{% hint style="info" %}
There is no per-module `useCosineCompensator` toggle anymore. Cosine compensation is on for every module unless [`swervedrive.json`](swervedrive-json.md) sets `cosineCompensation` to `false`. See [Module behaviors](../../how-it-works/module-behaviors.md#cosine-compensation) for what it does.
{% endhint %}

[^1]: The drive motor's controller. **Type:** object

[^2]: The controller and motor, as `controller_motor`. **Type:** string

[^3]: A SparkMAX with a NEO. Also common: `talonfx_krakenx60`.

[^4]: The angle motor's controller, like `drive`. **Type:** object

[^5]: The absolute encoder. **Type:** object, all four fields required

[^6]: The encoder and how it connects, as `encoder_connection`. **Type:** string

[^7]: A Through Bore plugged into the angle motor controller.

[^8]: The CAN ID, 1 to 62, for `_can` devices. **Type:** whole number

[^9]: The SmartIO port, for `_dio` and `_analog` encoders. **Type:** whole number

[^10]: The CAN bus. `""` is `can_s0`, `"1"` is `can_s1`. **Type:** string

[^11]: Inverts the drive motor.

    | Module | `drive` |
    | ------ | ------- |
    | SDS MK4, MK4i, MK4n | `true` |
    | Thrifty Swerve | `true` |
    | WCP X2 | `true` |
    | REV MAXSwerve | `false` |

[^12]: Inverts the angle motor.

    | Module | `angle` |
    | ------ | ------- |
    | SDS MK4 | `false` |
    | SDS MK4i, MK4n | `true` |
    | WCP X2i, X2c | `true` |
    | REV MAXSwerve | `false` |

[^13]: The encoder's reading with the wheel forward. **Type:** number, in degrees

[^14]: Optional. Inverts the encoder.

    | Module | Value |
    | ------ | ----- |
    | Most modules | `false` |
    | REV MAXSwerve, WCP X2S, WCP XS | `true` |

[^15]: Inches toward the front from the robot's center. **Type:** number

[^16]: 12in

[^17]: Inches toward the left from the robot's center. **Type:** number
