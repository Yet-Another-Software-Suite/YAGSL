---
description: >-
  Moments of inertia for common swerve wheels and modules, to put in the
  momentOfInertia field of adrcproperties.json for ADRC.
---

# Standard inertias

ADRC needs a moment of inertia for each loop, in the `momentOfInertia` field of [adrcproperties.json](json-schema/adrcproperties-json.md). These are starting values for common swerve wheels and modules, worked out from vendor-published masses. Set them up with [Use ADRC instead of PIDF](../tune-and-extend/use-adrc.md).

There are two different values, one per loop:

* **`drive.momentOfInertia`**: the wheel's inertia about its drive axis, plus the robot's mass the wheel pushes, reflected to the wheel. See [Drive wheels](#drive-wheels).
* **`angle.momentOfInertia`**: the whole module's inertia about the azimuth axis.

The wheel's own inertia and the module's both use the same estimate, a solid cylinder: `I = 0.5 * mass * radius^2`, mass in kg, radius in meters.

{% hint style="info" %}
These are starting points, not measurements. Vendors publish wheel and module weights differently, some module weights leave the motors out, and the module inertia estimate uses the footprint as the radius. Weigh your parts and measure them for a better number, as in [Measure your own](#measure-your-own). ADRC tolerates an input gain that's 20 to 50 percent off, so a rough value still works.
{% endhint %}

## Drive wheels

The drive wheel pushes the whole robot, not just itself: it grips the floor, and the motor accelerates the robot's mass through it. The inertia the drive loop sees is the wheel's own, plus the robot's mass reflected to the wheel:

    J = J_wheel + (robot mass / 4) * radius^2

Each of the four wheels pushes about a quarter of the robot, so each drive loop adds `(robot mass / 4) * radius^2` to its wheel, mass in kg and radius in meters. The radius is half the wheel diameter. A 40 kg robot on 4 in wheels needs `0.00032 + (40 / 4) * 0.0508^2 ≈ 0.026 kg*m^2`, about eighty times the wheel alone.

The table below lists each wheel's own inertia. Add your robot's reflected mass to it for the `momentOfInertia` of `adrcproperties.json`.

| Wheel    | Diameter (in) | Radius (m) | Mass (kg) | Wheel inertia (kg*m^2) |
| -------- | ------------- | ---------- | --------- | ---------------------- |
| 4 in     | 4             | 0.0508     | 0.25      | 0.00032                |
| 3.66 in  | 3.66          | 0.0465     | 0.30      | 0.00032                |
| 3.5 in   | 3.5           | 0.0445     | 0.25      | 0.00025                |
| 3 in     | 3             | 0.0381     | 0.08      | 0.000058               |
| 2.5 in   | 2.5           | 0.0318     | 0.12      | 0.000061               |

Which modules use which wheel:

* **4 in**: SDS, Thrifty Swerve, WCP X2/X2i/X2t/X2c, WCP X/X Flipped, EasySwerve Traction Wheel
* **3.66 in**: EasySwerve Spiky Wheel
* **3.5 in**: WCP X2S/X2St
* **3 in**: MAXSwerve, WCP XS
* **2.5 in**: Plummer Swerve

Wheel masses vary by vendor and construction. A 4 in wheel runs about 0.21 to 0.33 kg, and the table shows a typical 0.25 kg, an SDS billet wheel with tread. The MAXSwerve 3 in wheel is light at 0.08 kg. A hub and bevel gears add mass close to the axis; weigh your wheel for a better number.

The robot's mass matters more than the wheel's. In a 50 Hz simulation of a 30 to 60 kg robot on 6.75:1 Kraken X60s with 4 in wheels, the wheel's own inertia settled the drive loop in 5.7 to 7.4 s, and the reflected mass settled it in 0.22 to 0.32 s. The wheel-alone value tells the controller one volt spins the wheel up fast, so it drives gently, and settling takes seconds instead of fractions of a second.

{% hint style="warning" %}
**The reflected mass assumes the wheels are on the ground.** With the wheels in the air, as on a cart or in the pit, the drive loop sees close to the wheel alone, and the floor value's input gain is far too small for it: the wheels can hunt or oscillate in the air. Two ways to handle it:

* Raise the drive's `settlingTime` while the wheels are up, as in [Tune ADRC further](../tune-and-extend/tune-adrc.md).
* Set an explicit mid-range `b0` that works both ways. In simulation, a `b0` of 60 to 100 settled the Kraken X60 setup above both on the floor and in the air.

A mid-range `b0` is a simulation number. Confirm it on your hardware before a match.
{% endhint %}

## Angle modules

The angle loop's inertia is the whole module, about the azimuth axis. The estimate treats the module as a solid cylinder, with the module's mass and a radius of half its footprint width. That's rough: the real mass distribution isn't a cylinder. Treat these as a starting point; [Measure your own](#measure-your-own) is better.

| Module                             | Mass (kg) | `momentOfInertia` (kg*m^2) |
| ---------------------------------- | --------- | -------------------------- |
| SDS MK4                            | 2.2       | 0.0059                     |
| REV MAXSwerve                      | 1.7       | 0.0022                     |
| REV EasySwerve                     | 2.1       | 0.0080                     |
| Thrifty Swerve                     | 2.5       | 0.010                      |
| WCP Swerve X2, X2i, X2t, X2c       | 1.7       | 0.0035                     |
| WCP Swerve X2S, X2St               | 1.4       | 0.0022                     |
| WCP Swerve X, X Flipped            | 1.5       | 0.0036                     |
| WCP Swerve XS                      | 1.3       | 0.0017                     |
| Plummer Swerve                     | 1.2       | 0.0015                     |

Masses are as published, and vendors don't all measure the same way. The SDS, MAXSwerve and Thrifty figures include the drive motor; the WCP and Plummer figures don't. Add your drive motor's mass, about 0.5 kg for a NEO, to those modules, or weigh your assembled module, before trusting their inertia. The SDS MK4i, MK4n, MK4c and MK5 run 2.5 to 2.7 kg, with inertia a little over the MK4 shown.

## Measure your own

If your part isn't listed, or you'd rather use a measured number:

1. Weigh the wheel on its own for the drive value, or the whole assembled module for the angle value, on a scale. Weigh the robot too, for the drive value.
2. Measure the radius: half the wheel diameter for drive, or half the module's footprint width for angle.
3. Work out `I = 0.5 * mass * radius^2`, mass in kg, radius in meters. For drive, add the robot's reflected mass, `(robot mass / 4) * radius^2`, and put the result in `momentOfInertia`.

Replace an estimate with a measured value when you have one. The wheel diameters match [Standard conversion factors](standard-conversion-factors.md).
