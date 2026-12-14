# Module JSON

One file per swerve module (for example, `frontleft.json`), referenced by name from `swervedrive.json`'s `modules` array. Parsed into `swervelib.core.parser.json.ModuleJson`.

An example `frontleft.json`. Hover over or tap a field name for what it does:

<pre class="language-json"><code class="lang-json">{
  <a data-footnote-ref href="#user-content-fn-1">"drive"</a>: {
    <a data-footnote-ref href="#user-content-fn-3">"type"</a>: "sparkmax_neo",
    <a data-footnote-ref href="#user-content-fn-4">"id"</a>: 1,
    <a data-footnote-ref href="#user-content-fn-5">"canbus"</a>: ""
  },
  <a data-footnote-ref href="#user-content-fn-2">"angle"</a>: {
    <a data-footnote-ref href="#user-content-fn-3">"type"</a>: "sparkmax_neo",
    <a data-footnote-ref href="#user-content-fn-4">"id"</a>: 2,
    <a data-footnote-ref href="#user-content-fn-5">"canbus"</a>: ""
  },
  <a data-footnote-ref href="#user-content-fn-6">"absoluteEncoder"</a>: {
    <a data-footnote-ref href="#user-content-fn-7">"type"</a>: "revthroughbore_attached",
    <a data-footnote-ref href="#user-content-fn-8">"id"</a>: 0,
    <a data-footnote-ref href="#user-content-fn-9">"channel"</a>: 0,
    <a data-footnote-ref href="#user-content-fn-10">"canbus"</a>: ""
  },
  <a data-footnote-ref href="#user-content-fn-11">"inverted"</a>: {
    <a data-footnote-ref href="#user-content-fn-12">"drive"</a>: false,
    <a data-footnote-ref href="#user-content-fn-13">"angle"</a>: false
  },
  <a data-footnote-ref href="#user-content-fn-14">"absoluteEncoderOffset"</a>: -45.0,
  <a data-footnote-ref href="#user-content-fn-15">"absoluteEncoderInverted"</a>: false,
  <a data-footnote-ref href="#user-content-fn-16">"location"</a>: {
    <a data-footnote-ref href="#user-content-fn-17">"front"</a>: 12.0,
    <a data-footnote-ref href="#user-content-fn-18">"left"</a>: 12.0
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

[^1]: **Required.** The drive motor's controller. See [Device type strings](device-types.md#motor-controllers).

[^2]: **Required.** The angle (steering) motor's controller. See [Device type strings](device-types.md#motor-controllers).

[^3]: The motor controller and motor, as `controller_motor`, such as `sparkmax_neo` or `talonfx_krakenx60`. See [Device type strings](device-types.md#motor-controllers).

[^4]: The motor controller's CAN ID.

[^5]: The CAN bus: `""` for the SystemCore bus `can_s0`, or the bus number as a string, such as `"1"` for `can_s1`. CTRE controllers also take a CANivore's name. See [CAN buses](./#control-system-and-can-buses).

[^6]: **Required.** The module's absolute encoder. All four of its fields are required, so set the ones your encoder doesn't use to `0` or `""`.

[^7]: The encoder and how it's connected, such as `cancoder_can` or `revthroughbore_attached`. An `_attached` encoder is read through the angle motor controller, so it needs a SparkMAX, SparkFlex or Thrifty Nova angle motor. See [Device type strings](device-types.md#absolute-encoders).

[^8]: The CAN ID, for `_can` encoders. Set it to `0` for any other encoder.

[^9]: The SystemCore SmartIO channel, for `_dio` (duty cycle) and `_analog` encoders. Set it to `0` for any other encoder.

[^10]: The CAN bus, for `_can` encoders: `""` for `can_s0`, or the bus number. A CANcoder also takes a CANivore's name. Set it to `""` for any other encoder.

[^11]: **Required.** Which of the module's motors to invert.

[^12]: `true` inverts the drive motor.

[^13]: `true` inverts the angle motor.

[^14]: **Required.** In degrees. The raw absolute encoder reading when the wheel points forward, with the bevel gear to the left.

[^15]: **Optional,** default `false`. `true` inverts the absolute encoder's reading.

[^16]: **Required.** Where the module's center is, measured from the robot's center, in inches.

[^17]: In inches, toward the front of the robot. Use a negative number for a back module.

[^18]: In inches, toward the left of the robot. Use a negative number for a right module.
