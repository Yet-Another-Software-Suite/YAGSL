# swervedrive.json

Top-level drive configuration. Parsed into `swervelib.core.parser.json.SwerveDriveJson`.

An example `swervedrive.json`. Hover over or tap a field name for what it does:

<pre class="language-json"><code class="lang-json">{
  <a data-footnote-ref href="#user-content-fn-1">"gyro"</a>: {
    <a data-footnote-ref href="#user-content-fn-2">"type"</a>: "pigeon2_can",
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

[^1]: **Required.** The robot's gyroscope.

[^2]: The gyro type, such as `pigeon2_can`. See [Device type strings](device-types.md#gyro). Set it to `custom` to set up the gyro yourself; see [Custom gyro](../hardware/gyroscopes.md#custom-gyro).

[^3]: The CAN ID. Set it to `0` if the gyro doesn't need one (`systemcore_internal`, `navx3_usb`, `custom`).

[^4]: The CAN bus: `""` for the SystemCore bus `can_s0`, or the bus number as a string, such as `"1"` for `can_s1`. A Pigeon 2 also takes a CANivore's name. See [CAN buses](./#control-system-and-can-buses). Ignored by `systemcore_internal`, `navx3_usb` and `custom`.

[^5]: **Optional,** default `"yaw"`. Which gyro axis points up through the robot and is read as the heading: `yaw`, `pitch` or `roll`. Passed to YAMS as `SwerveDriveConfig.withGyroHeadingAxis(GyroAxis)`.

[^6]: **Required.** `true` inverts the gyro's heading. Passed to YAMS as `SwerveDriveConfig.withGyroInverted(boolean)`.

[^7]: **Optional,** default `true`. Slows each wheel while its module is still turning, so it doesn't push the robot the wrong way. Set it to `false` to turn it off on every module. See [Cosine compensation](../../how-it-works/module-behaviors.md#cosine-compensation).

[^8]: **Required.** The file name of each module's JSON file, in the `modules/` folder. At least 3, listed clockwise from front left by convention.
