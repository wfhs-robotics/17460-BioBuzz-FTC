# FTC Team 17460: BIOBUZZ Robot Code

This is the code that runs our robot for the 2026-2027 *FIRST* Tech Challenge season, **BIOBUZZ**. It's written mostly in Kotlin.

The robot picks up balls, stores them behind a gate, and shoots them into the hive. It can score on its own in autonomous, and it helps the drivers line up during TeleOp.

> **Status:** in development. Path following still uses some placeholder values, and our newest features haven't been tested on the robot yet. See [NOTES.md](TeamCode/src/main/java/org/firstinspires/ftc/teamcode/NOTES.md) for our to-do list and test log.

## What it can do

- **Autonomous:** shoots, picks up more balls, crosses the field, shoots again and parks.
- **Field-centric driving:** pushing the stick forward drives away from the driver, whichever way the robot is facing.
- **Drive to hive:** one button drives the robot to its shooting spot, going around the hives.
- **Aim assist:** turns the robot toward our hive using AprilTags.
- **Shooter speed control:** holds a set RPM and vibrates the operator's controller when it's ready.
- **Start position detection:** if no auto ran first, the camera works out our alliance and starting spot from the tags it sees.
- **Custom dashboard:** our own web page for watching the robot and changing settings live.

## How the robot works

| Part | What it does | Code |
|---|---|---|
| Drivetrain | Four mecanum wheels, so it can drive in any direction | [Drivetrain.kt](TeamCode/src/main/java/org/firstinspires/ftc/teamcode/mechanisms/Drivetrain.kt) |
| Intake | Pulls balls in, or pushes them back out | [Intake.kt](TeamCode/src/main/java/org/firstinspires/ftc/teamcode/mechanisms/Intake.kt) |
| Indexer | Moves balls through the robot to the shooter | [Indexer.kt](TeamCode/src/main/java/org/firstinspires/ftc/teamcode/mechanisms/Indexer.kt) |
| Gate | Holds balls back until we're ready to shoot | [Gate.kt](TeamCode/src/main/java/org/firstinspires/ftc/teamcode/mechanisms/Gate.kt) |
| Shooter | Launches the balls at a controlled speed | [Shooter.kt](TeamCode/src/main/java/org/firstinspires/ftc/teamcode/mechanisms/Shooter.kt) |
| Hood | Changes the shot angle, from 0° to 35° | [TurretHood.kt](TeamCode/src/main/java/org/firstinspires/ftc/teamcode/mechanisms/TurretHood.kt) |
| Flower unloader | Two servos that lift and lower together | [FlowerUnloader.kt](TeamCode/src/main/java/org/firstinspires/ftc/teamcode/mechanisms/FlowerUnloader.kt) |
| Camera | A HuskyLens that finds the AprilTags on the hives | [HiveManager.kt](TeamCode/src/main/java/org/firstinspires/ftc/teamcode/mechanisms/HiveManager.kt) |

A goBILDA Pinpoint odometry computer tracks where the robot is on the field.

## Programs

| Name on the Driver Station | What it's for |
|---|---|
| `FarBlueAuto`, `FarRedAuto` | Autonomous for each alliance |
| `MainTeleOp` | Driving in matches |
| `Shooter Test & Tune` | Tuning the shooter speed |
| `Flower Unloader Test` | Zeroing the flower unloader servos |
| `Shot Tuner` | Finding the shooter speed for each distance from short, long and made shots |
| `VisionTest` | Checking which tags the camera sees |

Both autos follow the same plan:

1. Shoot the starting balls.
2. Drive to the next balls and pick them up.
3. Cross to the other side of the field and shoot again.
4. Park.

Before each shot, the robot waits for the shooter to get up to speed. If that takes more than 2 seconds, it shoots anyway.

## Controls

### Before pressing Start (gamepad 1)

| Button | Action |
|---|---|
| X | Use the FarBlueAuto starting spot |
| B | Use the FarRedAuto starting spot |
| Y | Automatic: use where auto ended, or the camera if no auto ran |
| A | Switch alliance |

### Driver (gamepad 1)

| Button | Action |
|---|---|
| Left stick | Drive |
| Right stick | Turn |
| Left bumper (hold) | Slow mode, 30% power |
| Right bumper (hold) | Hold position |
| A | Drive to our hive. Let go of the sticks, then move one to cancel. Only works if the starting position is known |
| B (hold) | Aim at our hive |
| Y | Make the way the robot is facing the new "forward" |

### Operator (gamepad 2)

| Button | Action |
|---|---|
| Right bumper (hold) | Intake |
| Left bumper (hold) | Reverse the intake |
| A | Start the shooter |
| B | Stop the shooter |
| X (hold) | Open the gate and shoot |
| D-pad up / down | Change the hood angle by 5° |
| D-pad left / right | Lift / lower the flower unloader |

## Where things are

Our code is in [`TeamCode/src/main/java/org/firstinspires/ftc/teamcode`](TeamCode/src/main/java/org/firstinspires/ftc/teamcode):

| Folder or file | What's inside |
|---|---|
| `MyRobot.kt` | Puts all the parts of the robot together |
| `core/` | Hardware names, field measurements and tuning settings |
| `mechanisms/` | One file for each part of the robot |
| `opmodes/auto/` | Autonomous programs |
| `opmodes/teleop/` | TeleOp and test programs |
| `pedro/` | Path following setup and tuners |
| `utils/` | Hive paths, telemetry and match logging |

The `FtcRobotController` folder is the official FTC SDK, not our code.

## Custom dashboard

We built our own web page for watching and adjusting the robot from a laptop. It runs on the robot itself, so it doesn't need internet. It has:

- A live graph of the shooter's actual speed and target speed
- A map showing where the robot is on the field
- Live telemetry, battery voltage and flower unloader servo positions
- Settings for the shooter, hood, gate, flower unloader, feeding, aim assist, autos and camera, which we can change without uploading code again
- Buttons to choose, start and stop programs

The page checks each number before sending it, and the robot also limits speeds, powers and servo positions to safe ranges. Changes are lost when the Robot Controller app restarts, so we copy the good values into [Settings.kt](TeamCode/src/main/java/org/firstinspires/ftc/teamcode/core/Settings.kt).

To open it, connect to the robot's Wi-Fi and go to `http://192.168.43.1:8080/dash/robot.html`. The code is in [robot.html](TeamCode/src/main/assets/dash/robot.html).

## Built with

- [FTC SDK](https://github.com/FIRST-Tech-Challenge/FtcRobotController) 12.0
- [Pedro Pathing](https://pedropathing.com) 3 and Ivy: path following and commands
- [NextFTC](https://nextftc.dev) v2: robot structure, hardware and controls
- [Sloth](https://github.com/Dairy-Foundation/Sloth): fast code uploads
- [FTC Dashboard](https://github.com/acmerobotics/ftc-dashboard) (Sloth version): the connection behind our custom dashboard
