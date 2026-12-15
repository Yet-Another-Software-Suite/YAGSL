# Module JSON

One file per swerve module (for example, `frontleft.json`), referenced by name from `swervedrive.json`'s `modules` array. Parsed into `swervelib.core.parser.json.ModuleJson`.

An example `frontleft.json`. Click a field or a value for what it means:

<pre class="language-json"><code class="lang-json">{
  <a data-footnote-ref href="#user-content-fn-1" title="note">"drive"</a>: {
    <a data-footnote-ref href="#user-content-fn-2" title="note">"type"</a>: <a data-footnote-ref href="#user-content-fn-3" title="note">"sparkmax_neo"</a>,
    "id": 1,
    "canbus": ""
  },
  <a data-footnote-ref href="#user-content-fn-4" title="note">"angle"</a>: {
    "type": "sparkmax_neo",
    "id": 2,
    "canbus": ""
  },
  <a data-footnote-ref href="#user-content-fn-5" title="note">"absoluteEncoder"</a>: {
    <a data-footnote-ref href="#user-content-fn-6" title="note">"type"</a>: <a data-footnote-ref href="#user-content-fn-7" title="note">"revthroughbore_attached"</a>,
    <a data-footnote-ref href="#user-content-fn-8" title="note">"id"</a>: 0,
    <a data-footnote-ref href="#user-content-fn-9" title="note">"channel"</a>: 0,
    <a data-footnote-ref href="#user-content-fn-10" title="note">"canbus"</a>: ""
  },
  "inverted": {
    <a data-footnote-ref href="#user-content-fn-11" title="note">"drive"</a>: false,
    <a data-footnote-ref href="#user-content-fn-12" title="note">"angle"</a>: false
  },
  <a data-footnote-ref href="#user-content-fn-13" title="note">"absoluteEncoderOffset"</a>: -45.0,
  <a data-footnote-ref href="#user-content-fn-14" title="note">"absoluteEncoderInverted"</a>: false,
  "location": {
    <a data-footnote-ref href="#user-content-fn-15" title="note">"front"</a>: <a data-footnote-ref href="#user-content-fn-16" title="note">12.0</a>,
    <a data-footnote-ref href="#user-content-fn-17" title="note">"left"</a>: 12.0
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

    `id` and `canbus` work as they do for the absolute encoder below.

[^2]: The type name of the motor controller and motor, as `controller_motor`.

    **Type:** string

    See [Device type strings](device-types.md#motor-controllers) for every value.

[^3]: `sparkmax_neo` is a SparkMAX running a NEO.

    Other common values are `sparkflex_vortex` and `talonfx_krakenx60`.

[^4]: The angle (steering) motor's controller, set up the same way as `drive`.

    **Type:** object, with `type`, `id` and `canbus`

[^5]: The module's absolute encoder.

    **Type:** object, with `type`, `id`, `channel` and `canbus`

    All four fields must be there. Set the ones your encoder doesn't use to `0` or `""`, as this one does.

[^6]: The encoder's type name: the encoder and how it's connected, as `encoder_connection`.

    **Type:** string

    An `_attached` encoder plugs into a SparkMAX, SparkFlex or Thrifty Nova angle motor controller. See [Device type strings](device-types.md#absolute-encoders).

[^7]: `revthroughbore_attached` is a REV Through Bore Encoder plugged into the angle motor controller.

    Other common values are `cancoder_can` and `canandmag_can`.

[^8]: The CAN ID, from 1 to 62. Every device on a bus needs its own. The motor controllers' `id` works the same way.

    **Type:** whole number

    Only `_can` encoders use it, so it's `0` here.

[^9]: The SystemCore SmartIO port the encoder is wired to.

    **Type:** whole number

    Only `_dio` (duty cycle) and `_analog` encoders use it, so it's `0` here.

[^10]: The CAN bus. `""` is the SystemCore bus `can_s0`, where most devices go, and a bus number such as `"1"` is `can_s1`. The motor controllers' `canbus` works the same way.

    **Type:** string

    CTRE devices also take a CANivore's name. See [CAN buses](./#control-system-and-can-buses).

[^11]: Inverts the drive motor.

    `true` for most SDS, Thrifty and WCP modules, `false` for a REV MAXSwerve.

    See [Standard conversion factors](../standard-conversion-factors.md#inversions).

[^12]: Inverts the angle motor.

    `false` for most modules, `true` for an SDS MK4i or MK4n and a WCP X2i or X2c.

    See [Standard conversion factors](../standard-conversion-factors.md#inversions).

[^13]: The absolute encoder's reading when the wheel points forward, with the bevel gear to the left. Different for every module.

    **Type:** number, in degrees

    Measure each one in [Verify and calibrate hardware](../../get-started/04-verify-and-calibrate-hardware.md).

[^14]: Optional, default `false`. Inverts the absolute encoder's reading.

    `false` for most modules, `true` for a REV MAXSwerve.

    See [Standard conversion factors](../standard-conversion-factors.md#inversions).

[^15]: How many inches the module's center is toward the front of the robot, from the robot's center. Negative for a back module.

    **Type:** number, in inches

[^16]: `12.0` is 12 inches.

    `front` is a little less than half the frame's length in inches, and `left` a little less than half its width.

[^17]: How many inches the module's center is toward the left of the robot, from the robot's center. Negative for a right module.

    **Type:** number, in inches
