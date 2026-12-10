---
description: Your front may not be what you think it is on a robot.
---

# Verify your module locations

After you have initially configured the robot with YAGSL, test it on blocks to make sure the modules are facing the correct directions while in the air. You may need to [swap the module configurations](the-8-steps.md#how-to-swap-module-configurations) around to ensure they're doing what the robot program tells them to do.

## Drive straight

The first test is to command the robot to drive straight. The modules should look like this both in real life and in Elastic or [AdvantageScope](../tune-and-extend/set-up-advantagescope.md).

<figure><img src="../.gitbook/assets/devilbots_cropped_swerve_orientation.png" alt="Top view of a swerve robot with its front at the top, +X forward and +Y to the left. Every wheel points forward, with its bevel gear facing left. Turning the robot counterclockwise increases the gyro's yaw, and turning a module counterclockwise increases its angle motor and absolute encoder readings. In the side view, the drive motor turning counterclockwise, seen from the robot's left side, rolls the wheel forward and increases its drive encoder."><figcaption></figcaption></figure>

If it doesn't look like this in real life, change the offending modules' `location` (and, if needed, CAN IDs) to match this layout.

## Rotate the robot

Your robot should rotate CCW+. For this verification step, as long as the robot appears to be doing either of the following while attempting to rotate, you should be fine.

{% hint style="warning" %}
The depiction on the left requires you to run through [The 8 steps](the-8-steps.md), since your translational axis changes based on your robot's heading.
{% endhint %}

<figure><img src="../.gitbook/assets/image-48.png" alt="Left: four modules numbered 1 to 4, from front left to back right, each with an arrow for its wheel direction. Right: the same robot turned 180 degrees, so module 4 is at the front left, 3 at the front right, 2 at the back left and 1 at the back right, with every arrow turned with it."><figcaption></figcaption></figure>
