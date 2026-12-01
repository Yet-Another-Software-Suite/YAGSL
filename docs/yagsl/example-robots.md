---
icon: folder-open
---

# Example Robots

YAGSL's repository has two complete robot projects under [`examples/`](https://github.com/Yet-Another-Software-Suite/YAGSL/tree/main/examples), one for each command framework. Each one runs in simulation, so you can drive a swerve robot and try live tuning without a robot.

| Example | Robot | Teleop and autonomous | Framework | Download |
| --- | --- | --- | --- | --- |
| [`commands2`](https://github.com/Yet-Another-Software-Suite/YAGSL/tree/main/examples/commands2) | A swerve robot built from YAGSL's JSON configuration: Kraken X60s on TalonFXs, CANcoders and a Pigeon 2 | Field-relative driving, drive to a pose, PathPlanner autos and on-the-fly pathfinding | Commands v2 | [`example-commands2.zip`](https://github.com/Yet-Another-Software-Suite/YAGSL/releases/latest/download/example-commands2.zip) |
| [`commands3`](https://github.com/Yet-Another-Software-Suite/YAGSL/tree/main/examples/commands3) | The same swerve robot, as a YAMS `SwerveDrive` mechanism | Three teleop opmodes (Heading Control, Angular Velocity Control, Demo Mode) and three autos built from drive to a pose | Commands v3 | [`example-commands3.zip`](https://github.com/Yet-Another-Software-Suite/YAGSL/releases/latest/download/example-commands3.zip) |

<figure><img src=".gitbook/assets/datalog-1-2d-field.gif" alt="AdvantageScope's 2D Field tab replaying a YAGSL swerve robot's recorded run on the 2026 field: the robot's path is traced as a thin line as the timeline is scrubbed."><figcaption><p>A YAGSL swerve robot's recorded run, replayed in AdvantageScope.</p></figcaption></figure>

## What each one shows

* **`commands2`**: a Command-based robot with a `SwerveDriveSubsystem` built from the configuration in `src/main/deploy/swerve/base`. It drives field relative for your alliance, drives to a point two ways (PathPlanner's pathfinding and YAMS's `driveToPose`), and runs PathPlanner autos. Its test builds the robot and runs it in simulation. [Set up PathPlanner](tune-and-extend/setup-pathplanner.md) and [Drive to a pose](tune-and-extend/drive-to-a-pose.md) explain the parts it uses.
* **`commands3`**: an `OpModeRobot` whose swerve drive is a Commands v3 mechanism. Pick a teleop opmode on the Driver Station: Heading Control points the robot where the right stick points, Angular Velocity Control turns it with the right stick, and Demo Mode drives robot relative at 30% speed, for visitors at outreach events. Its autos (Leave Starting Area, Out And Back, Drive To Pose Square) drive to waypoints relative to where the robot starts, since Commands v3 has no PathPlanner support. Its test builds the robot and runs it in simulation.

Both use a Pigeon 2, which simulates on every computer, and both have [live tuning](tune-and-extend/tune-pidf-gains.md#live-tuning) built in. Both record a [DataLog](tune-and-extend/view-your-datalog-in-advantagescope.md) every time they run, on the robot and in simulation, with the swerve drive under `Swerve/`.

## Run one

{% stepper %}
{% step %}
### Get the code

{% tabs %}
{% tab title="Download a release" %}
1. Download [`example-commands2.zip`](https://github.com/Yet-Another-Software-Suite/YAGSL/releases/latest/download/example-commands2.zip) for Commands v2, or [`example-commands3.zip`](https://github.com/Yet-Another-Software-Suite/YAGSL/releases/latest/download/example-commands3.zip) for Commands v3.
2. Extract the zip.
3. Open the extracted folder in WPILib VS Code.

It's ready to run, with the YAGSL and YAMS vendordeps already installed.
{% endtab %}

{% tab title="From the repository" %}
1. Clone [YAGSL's repository](https://github.com/Yet-Another-Software-Suite/YAGSL).
2. Clone [YAMS's repository](https://github.com/Yet-Another-Software-Suite/YAMS) into the same parent folder, next to it.
3. Open `examples/commands2` or `examples/commands3` in WPILib VS Code.

The examples build YAGSL and YAMS from those two clones.
{% endtab %}
{% endtabs %}

**Check it:** **WPILib: Build Robot Code** succeeds.
{% endstep %}

{% step %}
### Simulate it

Run **WPILib: Simulate Robot Code**.

**Check it:** the simulation GUI opens, and `Mechanisms/swerve/pose` appears in NetworkTables.
{% endstep %}

{% step %}
### Drive it

1. Connect a gamepad on port 0.
2. Enable teleop. On Commands v3, pick a teleop opmode first.
3. Watch the robot on AdvantageScope's 2D Field tab, from `Mechanisms/swerve/pose`, as in [Set up AdvantageScope](tune-and-extend/set-up-advantagescope.md).

The example's README lists its controls.

**Check it:** pushing the left stick away from you drives the robot away from your driver station.
{% endstep %}
{% endstepper %}

## Start your own robot from one

The [config generator](https://config.yagsl.com)'s Quick Start Guide walks through this with your own configuration. In short:

1. Download [`example-commands2.zip`](https://github.com/Yet-Another-Software-Suite/YAGSL/releases/latest/download/example-commands2.zip) for Commands v2, or [`example-commands3.zip`](https://github.com/Yet-Another-Software-Suite/YAGSL/releases/latest/download/example-commands3.zip) for Commands v3. It is ready to use.
2. Set your team number (**WPILib: Set Team Number**).
3. Replace `src/main/deploy/swerve` with the configuration you generated at [config.yagsl.com](https://config.yagsl.com).
4. Keep the hardware vendordeps in `vendordeps/` for the devices in your configuration, and remove the rest.

<details>

<summary>Starting from the repository instead</summary>

Copy the example's folder out of the repository and open its `build.gradle`. Delete the block between `// YAGSL_TESTING` and `// END_YAGSL_TESTING`, which builds YAGSL and YAMS from source. Then install YAGSL as in [Install YAGSL](get-started/02-install-yagsl.md), and carry on from step 2.

</details>

Each example's README covers the rest, such as what to customize before you drive. Then continue from [Practice in simulation](get-started/practice-in-simulation.md).
