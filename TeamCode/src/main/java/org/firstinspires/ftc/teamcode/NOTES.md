# BioBuzz notes

## To do
- [ ] Test aim direction (hold B: should turn toward the tags)
- [ ] Check "Shooter Ready" vibrates at speed
- [ ] Watch the auto's cross-field drive, it now goes backward
- [ ] Run Pinpoint Tuner, then Foresight Tuner
- [ ] Set Camera focal length: in Shot Tuner, measured camera-to-tags distance (in) x Pixels Per Inch
- [ ] Measure shot settings at 4-5 distances with Shot Tuner (saves to /sdcard/FIRST/shots.csv)
- [ ] Position reset button
- [ ] Stop after 4 balls (needs a sensor)

## Set up fast upload (once on each computer)
- [ ] Pull (Ctrl+T), then File > Sync Project with Gradle Files
- [ ] Run > Edit Configurations > + > Gradle: Run box `deploySloth`, Gradle project `:TeamCode`
- [ ] Edit the normal TeamCode configuration: Before launch > + > Run Gradle task, project `:TeamCode`, task `removeSlothRemote`, move it to the top

Before the first `deploySloth` on a robot: remove any OnBotJava files and External Libraries from the Control Hub, then do one normal Run.

Use `deploySloth` for Kotlin/Java changes in `teamcode`. Use normal Run for Gradle, library or `robot.html` changes, and before competitions.

## Shot settings
| Date     | Distance (in) | RPM | Hood (deg) | Made / 20 |
|----------|---------------|-----|------------|-----------|
| 12/25/26 | 0             | 0   | 0          | 0         |

## Log (newest first)
### 12-25-2026
- Changed: autos wait for shooter speed, aim assist on B, rumble when shooter is ready
- Result: not tested on the robot yet
- Next: test on robot, tune shooter and tune pedropathing even more