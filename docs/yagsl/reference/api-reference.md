# API Reference

YAGSL's own Java surface is intentionally small: `SwerveParser` reads your [JSON config](json-schema/) and hands you back a fully-built **YAMS** `SwerveDrive`. From that point on, you're driving and configuring a YAMS object, not a YAGSL-specific one, so the authoritative API reference lives in the YAMS docs, not here.

## YAGSL packages

YAGSL 2027 is split into a command framework agnostic core and one small package per WPILib command framework. Which packages you have depends on the [vendordep you installed](vendordep-installation.md).

* **`swervelib.commands2`** (artifact `YAGSL-commands2`): `SwerveParser` for Commands v2. Returns a `yams.commands2.swerve.SwerveDrive` bound to your `Subsystem`.
* **`swervelib.commands3`** (artifact `YAGSL-commands3`): `SwerveParser` for Commands v3. Returns a `yams.commands3.swerve.SwerveDrive` bound to your `Mechanism`.
* **`swervelib.core.parser`** (artifact `YAGSL-core`): the base `SwerveParser` (JSON reading, the `SwerveDriveDevices` and `SwerveModuleDevices` records), `CANBuses` and `PIDFConfig`.
* **`swervelib.core.parser.json`** and **`.json.modules`** (artifact `YAGSL-core`): the classes each JSON file is read into: `SwerveDriveJson`, `ModuleJson`, `DeviceJson`, `PhysicalPropertiesJson` and `PIDFPropertiesJson`.
* **`swervelib.core.parser.deserializer`** and **`.reflections`** (artifact `YAGSL-core`): `ReflectionsManager` and the per-vendor device classes, loaded by reflection.
* **`swervelib.core.telemetry`** (artifact `YAGSL-core`): `SwerveDriveTelemetry`.

The pre-2027 `swervelib.parser.*` and `swervelib.telemetry.*` packages are now `swervelib.core.parser.*` and `swervelib.core.telemetry.*`. Robot code should import `SwerveParser` from `swervelib.commands2` or `swervelib.commands3`, not from `swervelib.core.parser`.

## SwerveParser entry points

Every method is `static`. Create the drive straight from its config folder:

{% tabs %}
{% tab title="Commands v2" %}
```java
import swervelib.commands2.SwerveParser;
import yams.commands2.config.SwerveDriveConfig;
import yams.commands2.swerve.SwerveDrive;

var cfg = new SwerveDriveConfig().withSubsystem(this);

SwerveDrive drive = SwerveParser.createSwerveDrive(
    new File(Filesystem.getDeployDirectory(), "swerve/base"), cfg);
```
{% endtab %}

{% tab title="Commands v3" %}
```java
import swervelib.commands3.SwerveParser;
import yams.commands3.config.SwerveDriveConfig;
import yams.commands3.swerve.SwerveDrive;

var cfg = new SwerveDriveConfig().withMechanism(this);

SwerveDrive drive = SwerveParser.createSwerveDrive(
    new File(Filesystem.getDeployDirectory(), "swerve/base"), cfg);
```
{% endtab %}
{% endtabs %}

The `createSwerveDrive` and `createSwerveDriveDevices` methods are in `swervelib.commands2.SwerveParser` and `swervelib.commands3.SwerveParser`. `readJson` is in `swervelib.core.parser.SwerveParser`.

### `createSwerveDrive(directory, config)`

```java
SwerveDrive createSwerveDrive(File directory, SwerveDriveConfig config)
```

Reads the JSON in `directory`, builds the modules and gyro from it, applies them to your `SwerveDriveConfig`, and returns the framework's `SwerveDrive`. Throws `UncheckedIOException` if a file can't be read.

### `createSwerveDrive(directory, config, motorConfig)`

```java
SwerveDrive createSwerveDrive(File directory, SwerveDriveConfig config,
                              SmartMotorControllerConfig motorConfig)
```

Same as `createSwerveDrive(directory, config)`, but every drive and azimuth motor's config starts from a copy of `motorConfig`, with the JSON's settings applied on top. Use it for settings the JSON doesn't cover, such as `withSimulationPeriod(...)`.

### `createSwerveDrive(directory, config, driveMotorConfig, azimuthMotorConfig)`

```java
SwerveDrive createSwerveDrive(File directory, SwerveDriveConfig config,
                              SmartMotorControllerConfig driveMotorConfig,
                              SmartMotorControllerConfig azimuthMotorConfig)
```

Same, but each drive motor's config starts from a copy of `driveMotorConfig` and each azimuth motor's from a copy of `azimuthMotorConfig`, for when they need different settings.

### `createSwerveDriveDevices(directory, config)`

```java
SwerveDriveDevices<SwerveDrive> createSwerveDriveDevices(File directory, SwerveDriveConfig config)
```

Same as `createSwerveDrive`, but returns a `SwerveDriveDevices<SwerveDrive>` record: `swerveDrive()`, `gyro()` and `modules()`, with one `SwerveModuleDevices` per module holding its `drive()`, `azimuth()` and `absoluteEncoder()`. It has the same two overloads with base motor configs as `createSwerveDrive`.

This is the one place YAGSL hands back something other than YAMS objects: alongside the `SwerveDrive`, it returns the raw vendor motor controller, encoder and gyro objects it built, for the rare case where you need a vendor-specific method `SmartMotorController` doesn't expose. `gyro()` is `null` for a `custom` gyro. See [How to access raw hardware devices](../tune-and-extend/access-raw-hardware-devices.md).

### `readJson(file, type)`

```java
<T> T readJson(File file, Class<T> type) throws IOException
```

Reads one JSON file into one of the `swervelib.core.parser.json` classes.

{% hint style="warning" %}
`createSwerveDrive(directory, config)` reads the directory itself: there is no `SwerveParser.parse(dir)` to call first. The 2026 style chain `SwerveParser.parse(dir).createSwerveDrive(cfg)` and the older `new SwerveParser(dir).createSwerveDrive(cfg)` no longer compile.
{% endhint %}

## YAMS classes you get back

* **`SwerveDrive`:** `yams.commands2.swerve.SwerveDrive` (Commands v2) or `yams.commands3.swerve.SwerveDrive` (Commands v3). See [SwerveDrive](https://yams.yassrobotics.com/api-reference/java-reference/swerve/swerve-drive).
* **`SwerveDriveConfig`:** `yams.commands2.config.SwerveDriveConfig` or `yams.commands3.config.SwerveDriveConfig`. See [SwerveDriveConfig](https://yams.yassrobotics.com/api-reference/java-reference/swerve/swerve-drive-config).
* **`SwerveInputStream`:** `yams.commands2.swerve.SwerveInputStream` or `yams.commands3.swerve.SwerveInputStream`. See [SwerveInputStream](https://yams.yassrobotics.com/api-reference/java-reference/swerve/swerve-input-stream).
* **`SwerveModule`** (one per module): `yams.core.mechanisms.swerve.SwerveModule`, for both frameworks. See [SwerveModule](https://yams.yassrobotics.com/api-reference/java-reference/swerve/swerve-module).
* **`SwerveModuleConfig`** (built from your module JSON): `yams.core.mechanisms.config.SwerveModuleConfig`, for both frameworks. See [SwerveModuleConfig](https://yams.yassrobotics.com/api-reference/java-reference/swerve/swerve-module-config).

The framework specific `SwerveDrive` and `SwerveDriveConfig` extend the shared `yams.core.mechanisms.swerve.SwerveDrive` and `yams.core.mechanisms.config.SwerveDriveConfig`, which is where most of their methods are documented.

The full YAMS API reference (all mechanisms, motor controllers, units, and math helpers, not just swerve) is at [yams.yassrobotics.com](https://yams.yassrobotics.com/api-reference/java-reference).

## Javadoc

* **YAGSL:** [javadocs.yassrobotics.com/yagsl](https://javadocs.yassrobotics.com/yagsl/)
  * `SwerveParser`: [Commands v2](https://javadocs.yassrobotics.com/yagsl/swervelib/commands2/SwerveParser.html), [Commands v3](https://javadocs.yassrobotics.com/yagsl/swervelib/commands3/SwerveParser.html), [core](https://javadocs.yassrobotics.com/yagsl/swervelib/core/parser/SwerveParser.html)
  * [`CANBuses`](https://javadocs.yassrobotics.com/yagsl/swervelib/core/parser/CANBuses.html)
  * [The JSON classes](https://javadocs.yassrobotics.com/yagsl/swervelib/core/parser/json/package-summary.html) (`swervelib.core.parser.json`)
* **YAMS:** [javadocs.yassrobotics.com/yams](https://javadocs.yassrobotics.com/yams/)
  * `SwerveDrive`: [Commands v2](https://javadocs.yassrobotics.com/yams/yams/commands2/swerve/SwerveDrive.html), [Commands v3](https://javadocs.yassrobotics.com/yams/yams/commands3/swerve/SwerveDrive.html), [core](https://javadocs.yassrobotics.com/yams/yams/core/mechanisms/swerve/SwerveDrive.html)
  * `SwerveDriveConfig`: [Commands v2](https://javadocs.yassrobotics.com/yams/yams/commands2/config/SwerveDriveConfig.html), [Commands v3](https://javadocs.yassrobotics.com/yams/yams/commands3/config/SwerveDriveConfig.html), [core](https://javadocs.yassrobotics.com/yams/yams/core/mechanisms/config/SwerveDriveConfig.html)

{% hint style="info" %}
Only `SwerveParser` and the JSON-file classes under `swervelib.core.parser.json` are YAGSL-specific. If you find yourself calling a method on `SwerveDrive`, `SwerveModule`, `SwerveDriveConfig`, `SwerveModuleConfig`, or `SwerveInputStream`, you're looking at YAMS API. Go to the links above, not the YAGSL source, for the authoritative docs and Javadoc.
{% endhint %}

## Where to look for what

* **"What JSON fields exist?"** → [JSON Schema Reference](json-schema/) (this site).
* **"What does `SwerveDrive.drive(...)` do, what are all its methods?"** → [YAMS SwerveDrive reference](https://yams.yassrobotics.com/api-reference/java-reference/swerve/swerve-drive).
* **"How do I build a `SwerveDriveConfig` by hand instead of from JSON?"** → [YAMS SwerveDriveConfig reference](https://yams.yassrobotics.com/api-reference/java-reference/swerve/swerve-drive-config).
* **"How do I wire joystick input into field/robot-relative chassis velocities?"** → [YAMS SwerveInputStream reference](https://yams.yassrobotics.com/api-reference/java-reference/swerve/swerve-input-stream).
* **"Which CAN bus does a `canbus` value mean?"** → [Control system and CAN buses](json-schema/#control-system-and-can-buses).
* **"What changed in the JSON schema or the API recently?"** → [Schema Changes](../upgrading/schema-changes.md).
