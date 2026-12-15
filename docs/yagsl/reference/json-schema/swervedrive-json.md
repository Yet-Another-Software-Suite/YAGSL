# swervedrive.json

Top-level drive configuration. Parsed into `swervelib.core.parser.json.SwerveDriveJson`.

An example `swervedrive.json`. Click a field or a value for what it means:

<pre class="language-json"><code class="lang-json">{
  "gyro": {
    <a data-footnote-ref href="#user-content-fn-1">"type"</a>: <a data-footnote-ref href="#user-content-fn-2" title="note">"pigeon2_can"</a>,
    <a data-footnote-ref href="#user-content-fn-3">"id"</a>: 0,
    <a data-footnote-ref href="#user-content-fn-4">"canbus"</a>: ""
  },
  <a data-footnote-ref href="#user-content-fn-5">"gyroAxis"</a>: "yaw",
  <a data-footnote-ref href="#user-content-fn-6">"gyroInvert"</a>: false,
  <a data-footnote-ref href="#user-content-fn-7">"cosineCompensation"</a>: true,
  <a data-footnote-ref href="#user-content-fn-8">"modules"</a>: ["frontleft.json", "frontright.json", "backleft.json", "backright.json"]
}
</code></pre>

## Optional fields

This one isn't in the example:

* **`gyro.channel`** (number, default `0`): `navx3_usb` only. The SystemCore USB port the NavX3 is plugged into, `0` for USB0 to `3` for USB3.

{% hint style="info" %}
When `gyro.type` is `custom`, `gyroAxis` and `gyroInvert` are also ignored. The parser never calls `SwerveDriveConfig.withGyro()`/`withGyroHeadingAxis()`/`withGyroInverted()`, so you must call them yourself.
{% endhint %}

[^1]: The gyro, as `vendor_connection`. **Type:** string

[^2]: A Pigeon 2 on CAN. Also common: `systemcore_internal`.

[^3]: The gyro's CAN ID, 0 to 62. **Type:** whole number

[^4]: The CAN bus. `""` is `can_s0`. **Type:** string

[^5]: Optional, default `"yaw"`. The axis read as the heading. **Type:** string

[^6]: `true` if the heading goes up when the robot turns clockwise.

[^7]: Optional, default `true`. Slows wheels that are still turning.

[^8]: Each module's JSON file, clockwise from front left. **Type:** list of strings
