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

[^1]: The drive motor's controller.

    **Type:** object, with `type`, `id` and `canbus`

    See [Device type strings](device-types.md#motor-controllers).

[^2]: The angle (steering) motor's controller.

    **Type:** object, with `type`, `id` and `canbus`

    See [Device type strings](device-types.md#motor-controllers).

[^3]: The motor controller and motor, as `controller_motor`.

    **Type:** string

    **Typical:** `sparkmax_neo`, `sparkflex_vortex`, `talonfx_krakenx60`

    See [Device type strings](device-types.md#motor-controllers) for every value.

[^4]: The motor controller's CAN ID. Every device on a bus needs its own.

    **Type:** whole number

    **Typical:** 1 to 62

[^5]: The CAN bus the controller is on. `""` is the SystemCore bus `can_s0`, and a bus number such as `"1"` is `can_s1`.

    **Type:** string

    **Typical:** `""`

    CTRE controllers also take a CANivore's name. See [CAN buses](./#control-system-and-can-buses).

[^6]: The module's absolute encoder.

    **Type:** object, with `type`, `id`, `channel` and `canbus`

    All four fields must be there. Set the ones your encoder doesn't use to `0` or `""`.

[^7]: The encoder and how it's connected, as `encoder_connection`.

    **Type:** string

    **Typical:** `cancoder_can`, `revthroughbore_attached`, `canandmag_can`

    An `_attached` encoder plugs into a SparkMAX, SparkFlex or Thrifty Nova angle motor controller. See [Device type strings](device-types.md#absolute-encoders).

[^8]: The encoder's CAN ID, for `_can` encoders.

    **Type:** whole number

    **Typical:** 1 to 62, or `0` for an encoder that isn't on CAN

[^9]: The SystemCore SmartIO port, for `_dio` (duty cycle) and `_analog` encoders.

    **Type:** whole number

    **Typical:** `0` for an encoder that isn't `_dio` or `_analog`

[^10]: The CAN bus, for `_can` encoders. `""` is `can_s0`, and a bus number such as `"1"` is `can_s1`.

    **Type:** string

    **Typical:** `""`

    A CANcoder also takes a CANivore's name. See [CAN buses](./#control-system-and-can-buses).

[^11]: Which of the module's motors to invert.

    **Type:** object, with `drive` and `angle`

[^12]: Inverts the drive motor.

    **Type:** `true` or `false`

    **Typical:** `true` for most SDS, Thrifty and WCP modules, `false` for a REV MAXSwerve

    See [Standard conversion factors](../standard-conversion-factors.md#inversions).

[^13]: Inverts the angle motor.

    **Type:** `true` or `false`

    **Typical:** `false`, but `true` for an SDS MK4i or MK4n and a WCP X2i or X2c

    See [Standard conversion factors](../standard-conversion-factors.md#inversions).

[^14]: The absolute encoder's reading when the wheel points forward, with the bevel gear to the left.

    **Type:** number, in degrees

    Measure it in [Verify and calibrate hardware](../../get-started/04-verify-and-calibrate-hardware.md).

[^15]: Optional, default `false`. Inverts the absolute encoder's reading.

    **Type:** `true` or `false`

    **Typical:** `false`, but `true` for a REV MAXSwerve

    See [Standard conversion factors](../standard-conversion-factors.md#inversions).

[^16]: Where the module's center is, measured from the robot's center.

    **Type:** object, with `front` and `left`

[^17]: How far the module is toward the front of the robot. Negative for a back module.

    **Type:** number, in inches

    **Typical:** a little less than half the frame's length

[^18]: How far the module is toward the left of the robot. Negative for a right module.

    **Type:** number, in inches

    **Typical:** a little less than half the frame's width
