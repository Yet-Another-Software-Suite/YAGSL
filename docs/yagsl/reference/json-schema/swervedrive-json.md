# swervedrive.json

Top-level drive configuration. Parsed into `swervelib.core.parser.json.SwerveDriveJson`.

An example `swervedrive.json`. Click a field or a value for what it means:

<pre class="language-json"><code class="lang-json">{
  "gyro": {
    <a data-footnote-ref href="#user-content-fn-1" title="note">"type"</a>: <a data-footnote-ref href="#user-content-fn-2" title="note">"pigeon2_can"</a>,
    <a data-footnote-ref href="#user-content-fn-3" title="note">"id"</a>: 0,
    <a data-footnote-ref href="#user-content-fn-4" title="note">"canbus"</a>: ""
  },
  <a data-footnote-ref href="#user-content-fn-5" title="note">"gyroAxis"</a>: "yaw",
  <a data-footnote-ref href="#user-content-fn-6" title="note">"gyroInvert"</a>: false,
  <a data-footnote-ref href="#user-content-fn-7" title="note">"cosineCompensation"</a>: true,
  <a data-footnote-ref href="#user-content-fn-8" title="note">"modules"</a>: ["frontleft.json", "frontright.json", "backleft.json", "backright.json"]
}
</code></pre>

## Optional fields

This one isn't in the example:

* **`gyro.channel`** (number, default `0`): `navx3_usb` only. The SystemCore USB port the NavX3 is plugged into, `0` for USB0 to `3` for USB3.

{% hint style="info" %}
When `gyro.type` is `custom`, `gyroAxis` and `gyroInvert` are also ignored. The parser never calls `SwerveDriveConfig.withGyro()`/`withGyroHeadingAxis()`/`withGyroInverted()`, so you must call them yourself.
{% endhint %}

[^1]: The gyro.

    **Type:** string

    Set it to `custom` to set up the gyro yourself; see [Custom gyro](../hardware/gyroscopes.md#custom-gyro). See [Device type strings](device-types.md#gyro) for every value.

[^2]: `pigeon2_can` is a CTRE Pigeon 2 on CAN.

    Other common values are `navx3_usb`, `systemcore_internal` and `canandgyro_can`.

[^3]: The gyro's CAN ID, from 0 to 62.

    **Type:** whole number

    `0` for a gyro that isn't on CAN (`systemcore_internal`, `navx3_usb`, `custom`).

[^4]: The CAN bus the gyro is on. `""` is the SystemCore bus `can_s0`, where most devices go, and a bus number such as `"1"` is `can_s1`. Ignored for gyros that aren't on CAN.

    **Type:** string

    A Pigeon 2 also takes a CANivore's name. See [CAN buses](./#control-system-and-can-buses).

[^5]: Optional, default `"yaw"`. The gyro axis that points up through the robot: `"yaw"` unless the gyro is mounted on its side.

    **Type:** string: `"yaw"`, `"pitch"` or `"roll"`

[^6]: Inverts the gyro's heading. Set it to `true` if the heading goes up when the robot turns clockwise.

[^7]: Optional, default `true`. Slows each wheel while its module is still turning, so it doesn't push the robot the wrong way.

    See [Cosine compensation](../../how-it-works/module-behaviors.md#cosine-compensation).

[^8]: The file name of each module's JSON file, in the `modules/` folder, listed clockwise from front left.

    **Type:** list of strings, at least 3
