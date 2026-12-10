---
description: >-
  Get the actual vendor motor controller, encoder and gyro objects YAGSL
  built, for settings that SmartMotorController doesn't cover.
---

# Access raw hardware devices

{% hint style="info" %}
Most robot code never needs this page. `SwerveDrive`, `SwerveModule` and YAMS's `SmartMotorController` cover driving, telemetry and almost all motor settings. Reach for the raw objects when you need:

* a vendor-specific method that `SmartMotorController` doesn't have, such as a CTRE `TalonFXConfigurator` option, a REV `SparkMax` signal, or a `CANcoder` setting
* the real hardware object instead of a wrapper, for something like the gyro's turning rate (see [Example: gyro angular rates for vision](#example-gyro-angular-rates-for-vision))
{% endhint %}

`SwerveParser.createSwerveDrive(directory, config)` builds every motor controller, absolute encoder and gyro. The `SwerveDrive` it returns keeps them, so you ask the drive for the one you need.

{% stepper %}
{% step %}
### Ask the drive for the device

* **Gyro:** `drive.getGyro()`
* **Drive motor:** `drive.getModule(name).orElseThrow().getDriveMotorController().getMotorController()`
* **Azimuth motor:** `drive.getModule(name).orElseThrow().getAzimuthMotorController().getMotorController()`
* **Absolute encoder:** `drive.getModule(name).orElseThrow().getAbsoluteEncoder()`

`name` is the module's JSON file name without `.json`, such as `"frontleft"`.

`getGyro()` and `getAbsoluteEncoder()` return an `Optional<Object>`. The motor controllers return an `Object`.
{% endstep %}

{% step %}
### Cast it to the vendor's class

Cast each object to the class you know it is from your JSON `type` strings (see [Device type strings](../reference/json-schema/device-types.md)):

```java
import com.ctre.phoenix6.hardware.CANcoder;
import com.ctre.phoenix6.hardware.TalonFX;
import yams.core.mechanisms.swerve.SwerveModule;

SwerveModule frontLeft = drive.getModule("frontleft").orElseThrow();

TalonFX driveMotor = (TalonFX) frontLeft.getDriveMotorController().getMotorController();
CANcoder absoluteEncoder = (CANcoder) frontLeft.getAbsoluteEncoder().orElseThrow();

driveMotor.getConfigurator().apply(myCustomTalonConfig);
```

The gyro is one of these, by `gyro.type`:

* **`pigeon2_can`**: CTRE `com.ctre.phoenix6.hardware.Pigeon2`
* **`canandgyro_can`**: Redux `com.reduxrobotics.canandgyro.Canandgyro`
* **`navx3_can`**: Studica `com.studica.frc.Navx`
* **`systemcore_internal`**: WPILib `org.wpilib.hardware.imu.OnboardIMU`
* **`custom`**: none, so `getGyro()` is empty

The absolute encoder is:

* For a separate device, that device: a `CANcoder`, `Canandmag`, WPILib `AnalogEncoder` or `DutyCycleEncoder`, and so on.
* For an `_attached` encoder, the vendor's handle for it, not a second device. On a SPARK that's its absolute encoder or analog sensor object. On a Nova it's just the `FeedbackSensorType.ABS` marker: read the encoder through the azimuth `Nova`.

{% hint style="warning" %}
YAGSL lets you mix vendors, such as a CTRE drive motor with a REV angle motor. So casting every module the same way in a loop can throw a `ClassCastException`. Cast each module based on what its own JSON says.
{% endhint %}

{% hint style="info" %}
YAGSL only loads a vendor's classes when your JSON uses that vendor's devices. But your cast is normal Java, so the vendor library you cast to (Phoenix 6, REVLib, ReduxLib, ThriftyLib and so on) must be installed as a vendordep in your project.
{% endhint %}
{% endstep %}

{% step %}
### Example: gyro angular rates for vision

`SwerveDrive.getGyroRotation3d()` already gives you the robot's full attitude (roll, pitch and yaw, with `gyroAxis` and `gyroInvert` applied), so you don't need the raw device for orientation. What YAMS doesn't expose is the gyro's angular _rates_. To feed a vision coprocessor real roll, pitch and yaw rates (for example for MegaTag2), use the raw device:

```java
import com.ctre.phoenix6.StatusSignal;
import com.ctre.phoenix6.hardware.Pigeon2;
import org.wpilib.units.measure.AngularVelocity;

private Pigeon2 gyro;
private StatusSignal<AngularVelocity> gyroX;
private StatusSignal<AngularVelocity> gyroY;
private StatusSignal<AngularVelocity> gyroZ;

public SwerveDriveSubsystem() {
  // ... build cfg as usual ...
  drive = SwerveParser.createSwerveDrive(new File(Filesystem.getDeployDirectory(), "swerve/base"), cfg);

  gyro = (Pigeon2) drive.getGyro().orElseThrow();
  gyroX = gyro.getAngularVelocityXDevice();
  gyroY = gyro.getAngularVelocityYDevice();
  gyroZ = gyro.getAngularVelocityZDevice();
}
```

Then hand the attitude and rates to your vision coprocessor's orientation input. Extra roll and pitch data isn't automatically better than yaw only. It depends on your camera mount and how noisy the IMU is.

{% hint style="info" %}
Per-axis `StatusSignal`s are CTRE Pigeon2 methods. Another gyro exposes its rates differently, or not at all. Then the attitude from `drive.getGyroRotation3d()` is what you have, and that's fine: yaw is all MegaTag2 requires.
{% endhint %}

{% hint style="warning" %}
The raw device's own readings (`gyro.getRotation3d()`, `gyro.getYaw()`, ...) are **not** corrected for `gyroAxis`, `gyroInvert` or a zeroed heading, and they don't follow the simulated robot in simulation. Use `drive.getGyroRotation3d()` for orientation, and the raw device only for what only it can give you.
{% endhint %}
{% endstep %}

{% step %}
### Handle a `custom` gyro

If `swervedrive.json`'s `gyro.type` is `"custom"`, YAGSL never builds a gyro (see [How to use a custom gyro](use-a-custom-gyro.md)), so `drive.getGyro()` is empty. You built that gyro yourself, so you already have it. To get it back from the drive too, give it to YAMS with `cfg.withGyro(myGyro, myGyro::getRotation3d)`.
{% endstep %}
{% endstepper %}

## Why it returns `Object`

YAGSL lets you mix CTRE, REV, ThriftyBot, AndyMark and Redux hardware across modules (see [Supported hardware](../reference/hardware/)). It loads each vendor's library only when your JSON uses it. So there's no shared type to return instead of `Object`, and the cast is the price of that flexibility.
