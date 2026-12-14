# Module JSON

One file per swerve module (for example, `frontleft.json`), referenced by name from `swervedrive.json`'s `modules` array. Parsed into `swervelib.core.parser.json.ModuleJson`.

An example `frontleft.json`. Click a field or a value for what it means:

<pre class="language-json"><code class="lang-json">{
  <a data-footnote-ref href="#user-content-fn-1" title="note">"drive"</a>: {
    <a data-footnote-ref href="#user-content-fn-2" title="note">"type"</a>: <a data-footnote-ref href="#user-content-fn-3" title="note">"sparkmax_neo"</a>,
    <a data-footnote-ref href="#user-content-fn-4" title="note">"id"</a>: <a data-footnote-ref href="#user-content-fn-5" title="note">1</a>,
    <a data-footnote-ref href="#user-content-fn-6" title="note">"canbus"</a>: <a data-footnote-ref href="#user-content-fn-7" title="note">""</a>
  },
  <a data-footnote-ref href="#user-content-fn-8" title="note">"angle"</a>: {
    <a data-footnote-ref href="#user-content-fn-2" title="note">"type"</a>: <a data-footnote-ref href="#user-content-fn-3" title="note">"sparkmax_neo"</a>,
    <a data-footnote-ref href="#user-content-fn-4" title="note">"id"</a>: <a data-footnote-ref href="#user-content-fn-5" title="note">2</a>,
    <a data-footnote-ref href="#user-content-fn-6" title="note">"canbus"</a>: <a data-footnote-ref href="#user-content-fn-7" title="note">""</a>
  },
  <a data-footnote-ref href="#user-content-fn-9" title="note">"absoluteEncoder"</a>: {
    <a data-footnote-ref href="#user-content-fn-10" title="note">"type"</a>: <a data-footnote-ref href="#user-content-fn-11" title="note">"revthroughbore_attached"</a>,
    <a data-footnote-ref href="#user-content-fn-12" title="note">"id"</a>: <a data-footnote-ref href="#user-content-fn-13" title="note">0</a>,
    <a data-footnote-ref href="#user-content-fn-14" title="note">"channel"</a>: <a data-footnote-ref href="#user-content-fn-15" title="note">0</a>,
    <a data-footnote-ref href="#user-content-fn-16" title="note">"canbus"</a>: <a data-footnote-ref href="#user-content-fn-17" title="note">""</a>
  },
  <a data-footnote-ref href="#user-content-fn-18" title="note">"inverted"</a>: {
    <a data-footnote-ref href="#user-content-fn-19" title="note">"drive"</a>: false,
    <a data-footnote-ref href="#user-content-fn-20" title="note">"angle"</a>: false
  },
  <a data-footnote-ref href="#user-content-fn-21" title="note">"absoluteEncoderOffset"</a>: <a data-footnote-ref href="#user-content-fn-22" title="note">-45.0</a>,
  <a data-footnote-ref href="#user-content-fn-23" title="note">"absoluteEncoderInverted"</a>: false,
  <a data-footnote-ref href="#user-content-fn-24" title="note">"location"</a>: {
    <a data-footnote-ref href="#user-content-fn-25" title="note">"front"</a>: <a data-footnote-ref href="#user-content-fn-26" title="note">12.0</a>,
    <a data-footnote-ref href="#user-content-fn-27" title="note">"left"</a>: <a data-footnote-ref href="#user-content-fn-28" title="note">12.0</a>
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

[^1]: The drive motor's controller.

    **Type:** object, with `type`, `id` and `canbus`

    See [Device type strings](device-types.md#motor-controllers).

[^2]: The motor controller and motor, as `controller_motor`.

    **Type:** string

    See [Device type strings](device-types.md#motor-controllers) for every value.

[^3]: `sparkmax_neo` is a SparkMAX running a NEO.

    Other common values are `sparkflex_vortex` and `talonfx_krakenx60`.

[^4]: The motor controller's CAN ID.

    **Type:** whole number

[^5]: 1 to 62. Every device on a bus needs its own ID.

[^6]: The CAN bus the controller is on.

    **Type:** string

    CTRE controllers also take a CANivore's name. See [CAN buses](./#control-system-and-can-buses).

[^7]: `""` is the SystemCore bus `can_s0`, where most devices go.

    A bus number such as `"1"` is `can_s1`.

[^8]: The angle (steering) motor's controller.

    **Type:** object, with `type`, `id` and `canbus`

    See [Device type strings](device-types.md#motor-controllers).

[^9]: The module's absolute encoder.

    **Type:** object, with `type`, `id`, `channel` and `canbus`

    All four fields must be there. Set the ones your encoder doesn't use to `0` or `""`.

[^10]: The encoder and how it's connected, as `encoder_connection`.

    **Type:** string

    An `_attached` encoder plugs into a SparkMAX, SparkFlex or Thrifty Nova angle motor controller. See [Device type strings](device-types.md#absolute-encoders).

[^11]: `revthroughbore_attached` is a REV Through Bore Encoder plugged into the angle motor controller.

    Other common values are `cancoder_can` and `canandmag_can`.

[^12]: The encoder's CAN ID, for `_can` encoders.

    **Type:** whole number

[^13]: `0`, because this encoder isn't on CAN. A `_can` encoder uses 1 to 62.

[^14]: The SystemCore SmartIO port, for `_dio` (duty cycle) and `_analog` encoders.

    **Type:** whole number

[^15]: `0`, because this encoder isn't `_dio` or `_analog`. Those use the SmartIO port they're wired to.

[^16]: The CAN bus, for `_can` encoders.

    **Type:** string

    A CANcoder also takes a CANivore's name. See [CAN buses](./#control-system-and-can-buses).

[^17]: `""`, because this encoder isn't on CAN. A `_can` encoder uses `""` for `can_s0`, or a bus number such as `"1"`.

[^18]: Which of the module's motors to invert.

    **Type:** object, with `drive` and `angle`

[^19]: Inverts the drive motor.

    `true` for most SDS, Thrifty and WCP modules, `false` for a REV MAXSwerve.

    See [Standard conversion factors](../standard-conversion-factors.md#inversions).

[^20]: Inverts the angle motor.

    `false` for most modules, `true` for an SDS MK4i or MK4n and a WCP X2i or X2c.

    See [Standard conversion factors](../standard-conversion-factors.md#inversions).

[^21]: The absolute encoder's reading when the wheel points forward, with the bevel gear to the left.

    **Type:** number, in degrees

[^22]: Different for every module. Measure each one in [Verify and calibrate hardware](../../get-started/04-verify-and-calibrate-hardware.md).

[^23]: Optional, default `false`. Inverts the absolute encoder's reading.

    `false` for most modules, `true` for a REV MAXSwerve.

    See [Standard conversion factors](../standard-conversion-factors.md#inversions).

[^24]: Where the module's center is, measured from the robot's center.

    **Type:** object, with `front` and `left`

[^25]: How far the module is toward the front of the robot. Negative for a back module.

    **Type:** number, in inches

[^26]: A little less than half the frame's length.

[^27]: How far the module is toward the left of the robot. Negative for a right module.

    **Type:** number, in inches

[^28]: A little less than half the frame's width.
