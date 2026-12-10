# Schema changes

{% hint style="info" %}
Upgrading a robot project from the 2026 season? Follow [Upgrading from 2026 to 2027](upgrading-from-2026-to-2027.md) instead. This page is for configurations made with the early builds of the rewritten YAGSL.
{% endhint %}

This page covers the two breaking changes to YAGSL's configuration and entry point:

* [Migrating a 2026 project to YAGSL 2027](schema-changes.md#migrate-to-yagsl-2027): WPILib 2027, the SystemCore, new packages, two vendordeps and new `canbus` values. The JSON **shape** did not change.
* [Migrating from pre-2026.8.05](schema-changes.md#migrating-from-pre-2026.8.05): the rewrite on top of YAMS, which changed nearly every JSON field.

If you are coming from a pre-2026.8.05 config, do both, starting with the older one.

## Migrate to YAGSL 2027

YAGSL `2026.10.08` and newer target WPILib 2027 (Java 25) and run on the SystemCore. Your `swerve/` directory keeps the same files and fields, so most of the work is in the build setup and your Java imports.

### Vendordep

* **Vendordep:** one vendordep, `https://yet-another-software-suite.github.io/YAGSL/yagsl.json`, became two. Install exactly one:
  * `https://cdn.yassrobotics.com/yagsl_commands2.json` for Commands v2
  * `https://cdn.yassrobotics.com/yagsl_commands3.json` for Commands v3
* **Artifacts:** `YAGSL-java` became `YAGSL-core` plus `YAGSL-commands2` or `YAGSL-commands3`.
* **Required libraries:** REVLib, Phoenix 5, Phoenix 6, StudicaLib and ThriftyLib were required. Now only the matching YAMS vendordep is. Install the hardware vendor libraries for the devices in your config.

Delete the old `vendordeps/yagsl.json` and install the new vendordep for your command framework. See [Vendordep Installation](../reference/vendordep-installation.md).

### Packages and entry point

* `swervelib.parser.SwerveParser` → `swervelib.commands2.SwerveParser` or `swervelib.commands3.SwerveParser`
* `swervelib.parser.*` (JSON classes, `PIDFConfig`, deserializer) → `swervelib.core.parser.*`
* `swervelib.telemetry.*` → `swervelib.core.telemetry.*`
* `yams.mechanisms.swerve.SwerveDrive` → `yams.commands2.swerve.SwerveDrive` or `yams.commands3.swerve.SwerveDrive`
* `yams.mechanisms.config.SwerveDriveConfig` → `yams.commands2.config.SwerveDriveConfig` or `yams.commands3.config.SwerveDriveConfig`
* `yams.mechanisms.swerve.utility.SwerveInputStream` → `yams.commands2.swerve.SwerveInputStream` or `yams.commands3.swerve.SwerveInputStream`
* `yams.mechanisms.swerve.SwerveModule` → `yams.core.mechanisms.swerve.SwerveModule`
* `SwerveParser.parse(dir).createSwerveDrive(cfg)` → `SwerveParser.createSwerveDrive(dir, cfg)`
* WPILib `edu.wpi.first.*` → WPILib `org.wpilib.*`

`parse(...)` now returns the command framework agnostic `swervelib.core.parser.SwerveParser`, which has no `createSwerveDrive`, so the two calls can no longer be chained:

{% tabs %}
{% tab title="Commands v2" %}
```java
import swervelib.commands2.SwerveParser;
import yams.commands2.config.SwerveDriveConfig;
import yams.commands2.swerve.SwerveDrive;

var cfg = new SwerveDriveConfig().withSubsystem(this);

SwerveDrive drive = SwerveParser.createSwerveDrive(new File(Filesystem.getDeployDirectory(), "swerve/base"), cfg);
```
{% endtab %}

{% tab title="Commands v3" %}
```java
import swervelib.commands3.SwerveParser;
import yams.commands3.config.SwerveDriveConfig;
import yams.commands3.swerve.SwerveDrive;

var cfg = new SwerveDriveConfig().withMechanism(this);

SwerveDrive drive = SwerveParser.createSwerveDrive(new File(Filesystem.getDeployDirectory(), "swerve/base"), cfg);
```
{% endtab %}
{% endtabs %}

The rest of the YAMS API also moved (`yams.core.*`, `yams.commands2.*`, `yams.commands3.*`) and WPILib renamed some classes (for example `ChassisSpeeds` to `ChassisVelocities` and `SwerveModuleState` to `SwerveModuleVelocity`). See the [API reference](../reference/api-reference.md) for where the swerve classes live now.

### `canbus` values

`canbus` is still a string on every device, but it is now read the same way for every vendor (`swervelib.core.parser.CANBuses`), and it names a SystemCore or Motioncore bus by **number**:

| `canbus`                | Bus                                                              |
| ----------------------- | ---------------------------------------------------------------- |
| `""` (empty or missing) | SystemCore `can_s0`                                              |
| `"0"` to `"4"`          | SystemCore `can_s0` to `can_s4`                                  |
| `"5"` to `"24"`         | Motioncore `can_d0` to `can_d19`                                 |
| anything else           | Passed to the vendor, such as a CANivore's name for CTRE devices |

What to change in an existing config:

* **CTRE** (`talonfx_*`, `talonfxs_*`, `pigeon2_can`, `cancoder_can`) with `""`, wired to `can_s0`: keep `""`, but see the following warning.
* **CTRE** with `""`, wired to `can_s2`: change to `"2"`.
* **CTRE on a CANivore:** keep the CANivore's name.
* **REV** (`sparkmax_*`, `sparkflex_*`, `splineencoder_can`): change a port name such as `"can_s1"` to the bus number, `"1"`.
* **ThriftyBot** (`nova_*`): change anything non-numeric to `""` or the bus number.
* **Redux** (`canandgyro_can`, `canandmag_can`): a ReduxLib bus string such as `"socketcan:can_s1"` still works, but the bus number `"1"` is preferred.

{% hint style="danger" %}
**The CTRE default bus changed.** In the first 2027 release (`2026.10.08`), a CTRE device with an empty `canbus` was on Phoenix 6's SystemCore default bus, `can_s2`. Since `2026.10.09` it is on `can_s0`, like every other vendor's devices. If your CTRE devices are wired to `can_s2`, set `"canbus": "2"` or they aren't found.
{% endhint %}

{% hint style="warning" %}
**REV and Thrifty devices only accept `""`, a bus number or its `CANPort` name.** Port names such as `"can_s1"` that REV devices used to take now throw `REV devices only use the Systemcore and Motioncore CAN buses`; use `"1"` or `"CAN_S1"`. A bus number that doesn't exist (such as `"25"`) throws for every vendor.
{% endhint %}

See [Control system and CAN buses](../reference/json-schema/#control-system-and-can-buses) for the full rules.

### Devices

* **Thrifty Nova** (`nova_*`) is supported again, through YAMS's `NovaWrapper`, including absolute encoders plugged into the Nova (`thrifty_attached` and the other `_attached` types). New type strings: `thrifty_attached` and `thrifty_analog`. See [Motor controllers](../reference/hardware/motor-controllers.md#thrifty-nova).
* **`systemcore_internal`** now works: it is the IMU built into the SystemCore. See [Gyroscopes](../reference/hardware/gyroscopes.md#systemcore-imu).
* **`navx3_usb`** is new: a NavX3 plugged into a SystemCore USB port. See [Gyroscopes](../reference/hardware/gyroscopes.md#navx3-over-usb).
* **`andymarkhexbore_can` is not available yet**, because AndyMark's library has no 2027 release yet. Use a different encoder connection until it does.
* **`channel`** on `_dio` and `_analog` absolute encoders is a SystemCore SmartIO channel.

### Gyro API

* The parser now hands YAMS the gyro's full attitude and lets YAMS apply `gyroAxis` and `gyroInvert` in one place. If you had flipped `gyroInvert` to work around a **Canandgyro** being inverted twice, re-check your heading direction.
* `SwerveDrive.getGyroAngle()` is removed. Use `SwerveDrive.getGyroRotation3d()` (for example `drive.getGyroRotation3d().toRotation2d()` for the heading).
* `SwerveDriveConfig.withGyro(...)` takes a `Supplier<Rotation3d>` instead of a `Supplier<Angle>`. This only affects you if you use a [`custom` gyro](../reference/hardware/gyroscopes.md#custom-gyro).

### JSON parsing

The JSON files are now read with WPILib's JSON library (avaje-jsonb) instead of Jackson. Nothing changes in the files themselves: unknown fields are still ignored, and missing optional fields still get their defaults.

### 2027 migration checklist

1. Install the latest WPILib 2027 release and move the project to it.
2. Remove `vendordeps/yagsl.json`. Install `yagsl_commands2.json` **or** `yagsl_commands3.json`, the matching YAMS vendordep, and the 2027 vendor libraries for the hardware you use.
3. Update imports: `swervelib.parser.SwerveParser` to `swervelib.commands2.SwerveParser` (or `commands3`), and the YAMS classes to their `yams.commands2.*` / `yams.commands3.*` / `yams.core.*` packages.
4. Replace `SwerveParser.parse(dir).createSwerveDrive(cfg)` with the static `SwerveParser.createSwerveDrive(dir, cfg)`.
5. Check every `canbus`: CTRE devices on `can_s2` need `"2"`, and REV/Thrifty devices need `""` or a number.
6. Replace `getGyroAngle()` with `getGyroRotation3d()`, and re-check the gyro direction.
7. Deploy and confirm every device shows up before enabling.

## Migrate from pre-2026.8.05

Between the `2026.4.1` and `2026.8.05` releases, YAGSL was rewritten. It used to be its own swerve library. Now it's a JSON parser that builds a **YAMS** `SwerveDrive`, and the JSON changed to match.

* If your `src/main/deploy/swerve/` folder is older than that, none of its JSON files read correctly.
* This section lists every field change, to help you port them by hand.
* For a fresh config, it's easier to regenerate everything at [config.yagsl.com](https://config.yagsl.com).

{% hint style="warning" %}
This is a breaking change, not an additive one. The parser silently ignores unknown fields, so an old file "parses" without errors but silently drop every renamed/restructured field, leaving you with defaults you didn't intend. Don't assume an old config "still works" just because it loads without an exception. Diff it against this page.
{% endhint %}

### `swervedrive.json`

* **`imu: {type, id, canbus}`** → **`gyro: {type, id, canbus}`.** Renamed. The `type` strings changed too, and some gyros were removed: see [Gyroscopes](../reference/hardware/gyroscopes.md).
* **`invertedIMU`** → **`gyroInvert`.** Renamed.
* **`gyroAxis`** (new, optional): `"yaw"`, `"pitch"` or `"roll"`, default `"yaw"`.
* **`modules`:** unchanged.

**Old:**

For example:

```json
{
  "imu": { "type": "pigeon2", "id": 13, "canbus": "canivore" },
  "invertedIMU": true,
  "modules": ["frontleft.json", "frontright.json", "backleft.json", "backright.json"]
}
```

**New:**

For example:

```json
{
  "gyro": { "type": "pigeon2_can", "id": 13, "canbus": "canivore" },
  "gyroAxis": "yaw",
  "gyroInvert": true,
  "cosineCompensation": true,
  "modules": ["frontleft.json", "frontright.json", "backleft.json", "backright.json"]
}
```

The `type` strings changed too. Old bare names became `<device>_<connection>` strings, such as `"pigeon2"` to `"pigeon2_can"`. The original Pigeon (`"pigeon"`) and every NavX or NavX2 type (`"navx"` and its variants) have no new type; see [Hardware support that was dropped](schema-changes.md#hardware-support-that-was-dropped-not-just-renamed). See [Device type strings](../reference/json-schema/device-types.md) for the current, complete list.

### Module JSON (for example, `frontleft.json`)

* **`encoder: {type, id, canbus}`** → **`absoluteEncoder: {type, id, channel, canbus}`.** Renamed, with a new `channel` field for analog and DIO encoders. The `type` strings changed, such as `"cancoder"` to `"cancoder_can"`. See [Device type strings](../reference/json-schema/device-types.md).
* **`absoluteEncoderOffset`:** unchanged (degrees).
* **`absoluteEncoderInverted`:** unchanged, defaults to `false`.
* **`drive` / `angle`: `{type, id, canbus}`:** same shape, but `type` is now `<controller>_<motor>`, with the motor as part of the string. `"sparkmax_neo"` is unchanged, but `"talonfx"` alone became `"talonfx_krakenx60"`, and so on. See [Device type strings](../reference/json-schema/device-types.md).
* **`conversionFactors: {drive: {gearRatio, diameter, factor}, angle: {gearRatio, factor}}`** → **`gearing: {drive: {gearRatio, diameter}, angle: {gearRatio}}`**, both an optional per-module override. Renamed, and `factor` is gone. A module's `gearing.drive` replaces the shared drive gearing when its `gearRatio` isn't `0`. A module that sets only `gearRatio` keeps the shared wheel diameter, as before.
* **`inverted: {drive, angle}`:** unchanged.
* **`location: {front, left}`:** unchanged (inches).

**Old:**

For example:

```json
{
  "drive": { "type": "sparkmax_neo", "id": 4, "canbus": null },
  "angle": { "type": "sparkmax_neo", "id": 3, "canbus": null },
  "encoder": { "type": "cancoder", "id": 9, "canbus": null },
  "inverted": { "drive": false, "angle": false },
  "absoluteEncoderOffset": -114.609,
  "location": { "front": 12, "left": 12 }
}
```

**New:**

For example:

```json
{
  "drive": { "type": "sparkmax_neo", "id": 4, "canbus": "" },
  "angle": { "type": "sparkmax_neo", "id": 3, "canbus": "" },
  "absoluteEncoder": { "type": "cancoder_can", "id": 9, "channel": 0, "canbus": "" },
  "inverted": { "drive": false, "angle": false },
  "absoluteEncoderOffset": -114.609,
  "absoluteEncoderInverted": false,
  "location": { "front": 12, "left": 12 }
}
```

### `modules/physicalproperties.json`

* **`conversionFactors: {drive: {gearRatio, diameter, factor}, angle: {gearRatio, factor}}`** → **`gearing: {drive: {gearRatio, diameter}, angle: {gearRatio}}`.** Renamed and simplified. The precomputed `factor` override is gone: YAMS works out the conversion from `gearRatio` and `diameter`.
* **`currentLimit: {drive, angle}`** → **`statorCurrentLimit: {drive, angle}`.** Renamed. The defaults are still `40` and `20` A, but it's now a stator limit on every motor controller. It used to be a supply limit on a TalonFX or TalonFXS, and the smart current limit on a SPARK.
* **`rampRate: {drive, angle}`:** removed. No ramp is applied. The old default was 0.25 s.
* **`optimalVoltage`:** removed. No voltage compensation is applied. The old default was 12 V, which was also used for the default drive feedforward.
* **`friction: {drive, angle}`, `steerRotationalInertia`, `robotMass` and `wheelGripCoefficientOfFriction`:** removed. They configured the MapleSim simulation, which is gone.

**Old:**

For example:

```json
{
  "conversionFactors": {
    "angle": { "gearRatio": 12.8, "factor": 0 },
    "drive": { "gearRatio": 8.14, "diameter": 4, "factor": 0 }
  },
  "currentLimit": { "drive": 40, "angle": 20 },
  "rampRate": { "drive": 0.25, "angle": 0.25 },
  "wheelGripCoefficientOfFriction": 1.19,
  "optimalVoltage": 12
}
```

**New:**

For example:

```json
{
  "gearing": {
    "drive": { "gearRatio": 8.14, "diameter": 4.0 },
    "angle": { "gearRatio": 12.8 }
  },
  "statorCurrentLimit": { "drive": 40, "angle": 20 }
}
```

`friction`, `robotMass`, `steerRotationalInertia` and `wheelGripCoefficientOfFriction` configured the MapleSim physics simulation. MapleSim is gone: YAMS simulates each motor with its vendor's simulation instead, and nothing in this file replaces them.

### `modules/pidfproperties.json`

* **`p`, `i`, `d`:** unchanged.
* **`f`:** removed, replaced by `s`, `v` and `a`. The old `f` wasn't a general feedforward: SPARKs and the Nova ignored it, and the TalonFX and TalonFXS used it as kS.
* **`s`, `v`, `a` (new, all optional):** a `SimpleMotorFeedforward` (`kS`, `kV`, `kA`). If `drive.v` is `0` or left out, the parser works out `kV` from the drive motor's free speed.
* **`iz` (integral zone):** removed. No longer configurable.
* **`output: {min, max}` (clamp):** removed. No longer configurable from the JSON.

**Old:**

For example:

```json
{
  "drive": { "p": 0.00023, "i": 0.0000002, "d": 1, "f": 0, "iz": 0 },
  "angle": { "p": 0.01, "i": 0, "d": 0, "f": 0, "iz": 0 }
}
```

**New:**

For example:

```json
{
  "drive": { "p": 0.5, "i": 0.0, "d": 0.01 },
  "angle": { "p": 2.0, "i": 0.0, "d": 0.1 }
}
```

You'll need to re-tune from scratch rather than porting old `p`/`i`/`d` values. The old gains were in each vendor's own units, such as duty cycle per degree on a SPARK. YAMS's closed loop outputs volts, from an error in rotations, or meters for the drive motor. See [How to Tune PIDF Gains](../tune-and-extend/tune-pidf-gains.md).

### `controllerproperties.json`: removed entirely

Pre-2026.8.05 YAGSL read a `controllerproperties.json` with an `angleJoystickRadiusDeadband` and a `heading: {p, i, d}` heading-hold PID, used internally by a `swervelib.SwerveController` class to build field-relative driving with heading lock. **Both the file and the class are gone.**

For example:

```json
// This file no longer does anything. Delete it.
{
  "angleJoystickRadiusDeadband": 0.5,
  "heading": { "p": 0.4, "i": 0, "d": 0.01 }
}
```

Field-relative/heading-based driving is now built in your own robot code using YAMS's `SwerveInputStream` (`yams.commands2.swerve.SwerveInputStream` or `yams.commands3.swerve.SwerveInputStream`), not a JSON-configured heading PID. See [SwerveInputStream reference](https://yams.yassrobotics.com/api-reference/java-reference/swerve/swerve-input-stream) and the [tutorial's driving step](../get-started/05-deploy-and-drive.md) for the current pattern.

### Hardware support that was dropped, not just renamed

This isn't just a field-rename. Some previously-supported gyro and motor-controller hardware has **no equivalent type string at all** in the current parser (`swervelib.core.parser.deserializer.reflections`). If your old config used one of these, there's no direct migration; you need different hardware or a custom fork:

* **Gyros:** these types are all gone:
  * every NavX and NavX2 type (`navx`, `navx_spi`, `navx_i2c`, `navx_mxp_serial`, `navx_usb`). There's no NavX2 library for WPILib 2027 yet.
  * the original Pigeon (gen 1: `pigeon`, `pigeon_via_talonsrx`). It needs Phoenix 5, which has no 2027 release.
  * the SPI and analog gyros (`adxrs450`, `adis16448`, `adis16470`, `analog`)

  The gyro types now are `pigeon2_can`, `canandgyro_can`, `navx3_can`, `systemcore_internal` (2027) and `custom`. See [Gyroscopes](../reference/hardware/gyroscopes.md) for which are available in the current release.
* **Motor controllers:** `talonsrx` and brushed `sparkmax_brushed` are gone. Only the five brushless controller families (`talonfx`, `talonfxs`, `sparkmax`, `sparkflex`, `nova`) are supported now, each paired with a brushless motor. See [Device type strings](../reference/json-schema/device-types.md).

If you're on old gyro/motor hardware that's no longer supported, budget time to swap hardware, not just JSON. This is a real capability change, not a documentation gap. For a gyro, the [`custom` gyro type](../reference/hardware/gyroscopes.md#custom-gyro) lets you keep supplying it yourself.

### Behavior changes that aren't JSON fields

* **Cosine compensation** used to be toggleable per-module (`useCosineCompensator`, default `true`). It's now one setting for the whole drive: `cosineCompensation` in `swervedrive.json`, default `true`. Robot code can still turn it off for one module with `module.getConfig().withCosineCompensation(false)`.
* **Creating the drive** changed from `new SwerveParser(dir).createSwerveDrive(maximumSpeed)` to `SwerveParser.createSwerveDrive(dir, new SwerveDriveConfig()...)`. See [Deploy and Drive](../get-started/05-deploy-and-drive.md).
* **No odometry thread.** The old drive updated its odometry on its own thread. Now the pose only updates when you call `drive.updateTelemetry()`, so call it every loop.
* **Maximum speed.** The old `maximumSpeed` argument is gone. YAGSL works out the maximum module speed from the drive motor's free speed and gearing, but doesn't set a maximum chassis speed. Without `SwerveDriveConfig.withMaximumChassisSpeed(...)`, `SwerveInputStream` scales the joysticks to 4 m/s and 1 rotation per second.
* **Heading correction** was a JSON-configured PID run inside `SwerveDrive.drive()`. It's removed, and the drive no longer holds its heading on its own. To hold it while the rotation stick is at rest, use `SwerveInputStream.withTranslationOnly(...)`, with gains from `SwerveDriveConfig.withRotationController(PIDController)`. See [Heading correction](upgrading-from-2026-to-2027.md#heading-correction).
* **Module encoder auto-synchronization**, `SwerveDrive.setModuleEncoderAutoSynchronize(boolean, double)`, is now set per motor controller with `SmartMotorControllerConfig.withFeedbackSynchronizationThreshold(Angle)`.
* **`SwerveDrive.pushOffsetsToEncoders()` and `SwerveDrive.restoreInternalOffset()`** are removed. The parser picks external or internal feedback for you. See [Module behaviors](../how-it-works/module-behaviors.md#offset-offloading-external-vs.-internal-feedback-sensor).
* **Auto-centering modules** (`SwerveDrive.setAutoCenteringModules`, `SwerveModule.setAntiJitter`), which snapped idle modules back to `0°`, was not carried over. Open an issue if you need it back.
* **Angular velocity compensation**, `SwerveDrive.setAngularVelocityCompensation(boolean, boolean, double)`, is now `SwerveDriveConfig.withGyroAngularVelocityScaleFactor(double)`. See [Module behaviors](../how-it-works/module-behaviors.md#angular-velocity-compensation).
* **Telemetry verbosity** levels `NONE`/`LOW`/`INFO`/`POSE`/`HIGH`/`MACHINE` are now `LOW`, `MID` and `HIGH`. Pick the nearest one.

### Pre-2026.8.05 migration checklist

1. Regenerate from [config.yagsl.com](https://config.yagsl.com) if at all possible. It's faster and less error-prone than hand-porting every field on this page.
2. If hand-porting: rename `imu`→`gyro`, `invertedIMU`→`gyroInvert` in `swervedrive.json`; add `gyroAxis: "yaw"`.
3. Rename `encoder`→`absoluteEncoder` in every module file, add a `channel` (usually `0` if CAN), add `absoluteEncoderInverted: false`.
4. Update every `type` string to the new `<device>_<connection>` convention. See [Device type strings](../reference/json-schema/device-types.md).
5. Replace `conversionFactors`→`gearing` in `physicalproperties.json`, dropping any `factor` override. Replace `currentLimit`→`statorCurrentLimit`.
6. Delete `controllerproperties.json`; move any heading-lock behavior into robot code through `SwerveInputStream` (see [Heading correction](upgrading-from-2026-to-2027.md#heading-correction)).
7. Re-tune PIDF from scratch using the new `p`/`i`/`d`/`s`/`v`/`a` shape; old gains don't transfer.
8. Delete any `rampRate`/`friction`/`robotMass`/`steerRotationalInertia`/ `wheelGripCoefficientOfFriction`/`optimalVoltage` fields. They're ignored now.
9. Continue with the [2027 migration checklist](schema-changes.md#id-2027-migration-checklist).
