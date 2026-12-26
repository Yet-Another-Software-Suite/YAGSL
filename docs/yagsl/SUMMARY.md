# Table of contents

* [Welcome to YAGSL](README.md)
* [Example robots](example-robots.md)
* [Upgrading from 2026 to 2027](upgrading/upgrading-from-2026-to-2027.md)

## Get started

* [Your first swerve robot](get-started/tutorial.md)
* [1. Gather your robot information](get-started/01-gather-your-robot-information.md)
* [2. Generate your configuration](get-started/03-generate-your-configuration.md)
* [3. Install YAGSL](get-started/02-install-yagsl.md)
* [4. Write the swerve code](get-started/write-the-swerve-code.md)
* [5. Practice in simulation](get-started/practice-in-simulation.md)
* [6. Check and calibrate your hardware](get-started/04-verify-and-calibrate-hardware.md)
* [7. Tune and drive](get-started/05-deploy-and-drive.md)

## Fix a problem

* [Find your problem](fix-a-problem/fix-a-problem.md)
* [Troubleshooting](fix-a-problem/troubleshooting.md)
* [Determine inversion](fix-a-problem/determine-inversion.md)
* [Verify your module locations](fix-a-problem/verify-module-locations.md)
* [The 8 steps](fix-a-problem/the-8-steps.md)
* [Fix swerve drive drift](fix-a-problem/swerve-drift-causes.md)
* [Common build issues](fix-a-problem/common-build-issues.md)
* [Common configuration issues](fix-a-problem/common-configuration-issues.md)
* [Fix common SparkMAX/SparkFlex problems](fix-a-problem/fix-sparkmax-common-problems.md)

## Tune and extend

* [All guides](tune-and-extend/how-to.md)
* [Tune PIDF gains](tune-and-extend/tune-pidf-gains.md)
* [Use ADRC instead of PIDF](tune-and-extend/use-adrc.md)
* [Tune ADRC further](tune-and-extend/tune-adrc.md)
* [Use heading control](tune-and-extend/use-heading-control.md)
* [Drive to a pose](tune-and-extend/drive-to-a-pose.md)
* [Set up PathPlanner](tune-and-extend/setup-pathplanner.md)
* [Use a custom gyro](tune-and-extend/use-a-custom-gyro.md)
* [Put devices on a different CAN bus](tune-and-extend/choose-a-can-bus.md)
* [Access raw hardware devices](tune-and-extend/access-raw-hardware-devices.md)
* [Set up AdvantageScope](tune-and-extend/set-up-advantagescope.md)
* [View your DataLog in AdvantageScope](tune-and-extend/view-your-datalog-in-advantagescope.md)

## Reference

* [All reference pages](reference/reference.md)
* [JSON configuration schema](reference/json-schema/README.md)
  * [swervedrive.json](reference/json-schema/swervedrive-json.md)
  * [Module JSON](reference/json-schema/module-json.md)
  * [physicalproperties.json](reference/json-schema/physicalproperties-json.md)
  * [pidfproperties.json](reference/json-schema/pidfproperties-json.md)
  * [adrcproperties.json](reference/json-schema/adrcproperties-json.md)
  * [Device type strings](reference/json-schema/device-types.md)
* [Supported hardware](reference/hardware/README.md)
  * [Gyroscopes](reference/hardware/gyroscopes.md)
  * [Motor controllers](reference/hardware/motor-controllers.md)
  * [Absolute encoders](reference/hardware/absolute-encoders.md)
* [Standard conversion factors](reference/standard-conversion-factors.md)
* [Standard inertias](reference/standard-inertias.md)
* [Vendordeps and offline install](reference/vendordep-installation.md)
* [API reference](reference/api-reference.md)

## Upgrading

* [Schema changes](upgrading/schema-changes.md)
* [Changelog](upgrading/changelog.md)

## How it works

* [All explanations](how-it-works/explanation.md)
* [What is YAGSL?](how-it-works/what-is-yagsl.md)
* [Swerve drive kinematics](how-it-works/swerve-drive-kinematics.md)
* [Swerve modules](how-it-works/swerve-modules.md)
* [Module behaviors](how-it-works/module-behaviors.md)
* [Chassis control](how-it-works/chassis-control.md)
* [Telemetry, simulation and vision](how-it-works/telemetry-and-vision.md)

## Links and community

* [Config Generator](https://config.yagsl.com)
* [YAMS API Reference](https://yams.yassrobotics.com/api-reference/java-reference)
* [Discord](https://discord.gg/yass)
* [Turkish Translation by 9024](https://callister.gitbook.io/yagsl-turkish)
* [YASS (Yet Another Software Suite)](links-and-community/yass-yet-another-software-suite/README.md)
  * [YAMS](https://yams.yamgen.com/)
  * [YAMG](https://yamgen.com/)
  * [YALL](https://github.com/Yet-Another-Software-Suite/YALL)
* [Resources](links-and-community/resources.md)
