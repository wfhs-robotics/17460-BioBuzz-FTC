package org.firstinspires.ftc.teamcode.opmodes.teleop

import com.pedropathing.api.PoseFactory
import com.pedropathing.ivy.Command
import com.pedropathing.ivy.commands.Commands
import com.pedropathing.ivy.commands.Commands.instant
import com.pedropathing.ivy.groups.Groups.parallel
import com.pedropathing.math.Pose
import com.pedropathing.paths.Path
import dev.nextftc.robot.drive.scalar
import dev.nextftc.robot.opmode.NextOpMode
import dev.nextftc.robot.opmode.NextTeleop
import dev.nextftc.robot.triggers.CommandGamepad
import dev.nextftc.robot.triggers.Trigger
import dev.nextftc.units.RotationsPerMinute
import org.firstinspires.ftc.teamcode.MyRobot
import org.firstinspires.ftc.teamcode.core.AimSettings
import org.firstinspires.ftc.teamcode.core.HoodSettings
import org.firstinspires.ftc.teamcode.core.PoseManager
import org.firstinspires.ftc.teamcode.mechanisms.HiveSide
import org.firstinspires.ftc.teamcode.opmodes.OpModeStorage
import org.firstinspires.ftc.teamcode.utils.RobotLogger
import org.firstinspires.ftc.teamcode.utils.hivePaths
import org.firstinspires.ftc.teamcode.utils.hivePose
import org.firstinspires.ftc.teamcode.utils.panelFor
import org.firstinspires.ftc.teamcode.utils.poseText
import org.firstinspires.ftc.teamcode.utils.sendPoseToPanel
import kotlin.math.abs
import kotlin.math.sign

private const val TELEMETRY_INTERVAL: Int = 250
private const val CAMERA_READS_TO_CONFIRM = 10
private var firstOnUpdate = true
private var lastLoopTime = 0.0
private var maxLoopTime = 0.0
private var minLoopTime = Double.MAX_VALUE
private var lastTelemetryTime = 0.0
private var startSystemTime = 0.toLong()
private var heldPose: Pose? = null

@NextTeleop("MainTeleOp", "TeleOp")
class MainTeleOp(val robot: MyRobot) : NextOpMode(robot) {

    private enum class StartPoseChoice(val label: String) {
        DEFAULT("Automatic"),
        FAR_BLUE("FarBlueAuto Start"),
        FAR_RED("FarRedAuto Start")
    }

    private val poseFactory = PoseFactory.degrees()
    private val farBlueStartPose = poseFactory.of(84.0, 132.5, 270.0)
    private val farRedStartPose = poseFactory.of(57.5, 9.0, 90.0)
    private var awayFromDriver = 0.0

    private var drivingToHive = false
    private var hiveTarget: Pose? = null
    private var hiveSteps: List<Path> = emptyList()
    private var hiveLoops = 0
    private var sticksReleased = false
    private var aimStatus = "Off"

    private var startPoseChoice = StartPoseChoice.DEFAULT
    private var startPoseKnown = false
    private var prevX = false
    private var prevB = false
    private var prevY = false
    private var prevA = false
    private var cameraStart: StartPoseChoice? = null
    private var lastSeenSide: HiveSide? = null
    private var sameSideReads = 0
    private var cameraError = false

    private val panel = panelFor(telemetry)
    private var logger: RobotLogger? = null

    init {
        robot.resetFollower()
    }

    private fun getSelectedStartPose(): Pose {
        return when (startPoseChoice) {
            StartPoseChoice.DEFAULT -> OpModeStorage.autonomousEndPose ?: when (cameraStart) {
                StartPoseChoice.FAR_BLUE -> farBlueStartPose
                StartPoseChoice.FAR_RED -> farRedStartPose
                else -> PoseManager.masterResetPose
            }
            StartPoseChoice.FAR_BLUE -> farBlueStartPose
            StartPoseChoice.FAR_RED -> farRedStartPose
        }
    }

    private fun startPoseSource(): String = when {
        startPoseChoice != StartPoseChoice.DEFAULT -> "${startPoseChoice.label} (button)"
        OpModeStorage.autonomousEndPose != null -> "Auto End"
        cameraStart != null -> "${cameraStart?.label} (camera)"
        cameraError -> "NOT FOUND, camera error - press X or B"
        else -> "NOT FOUND, no tags yet - press X or B"
    }

    private fun detectStartFromCamera() {
        if (cameraError) return
        try {
            robot.hiveManager.updateVision()
        } catch (e: Exception) {
            cameraError = true // not plugged in or not configured: use the buttons instead
            return
        }

        val side = robot.hiveManager.visibleSide
        sameSideReads = if (side != null && side == lastSeenSide) sameSideReads + 1 else 1
        lastSeenSide = side
        if (side == null || sameSideReads < CAMERA_READS_TO_CONFIRM) return

        val detected = if (side == HiveSide.AUDIENCE) StartPoseChoice.FAR_RED else StartPoseChoice.FAR_BLUE
        if (detected != cameraStart) {
            cameraStart = detected
            PoseManager.redAlliance = detected == StartPoseChoice.FAR_RED
        }
    }

    override fun disabledPeriodic() {
        val xPressed = gamepad1.x
        val bPressed = gamepad1.b
        val yPressed = gamepad1.y
        val aPressed = gamepad1.a

        if (xPressed && !prevX) {
            startPoseChoice = StartPoseChoice.FAR_BLUE
            PoseManager.redAlliance = false
        }
        if (bPressed && !prevB) {
            startPoseChoice = StartPoseChoice.FAR_RED
            PoseManager.redAlliance = true
        }
        if (yPressed && !prevY) {
            startPoseChoice = StartPoseChoice.DEFAULT
            cameraStart = null
            cameraError = false
        }
        if (aPressed && !prevA) {
            PoseManager.redAlliance = !PoseManager.redAlliance
        }

        prevX = xPressed
        prevB = bPressed
        prevY = yPressed
        prevA = aPressed

        if (startPoseChoice == StartPoseChoice.DEFAULT && OpModeStorage.autonomousEndPose == null) {
            detectStartFromCamera()
        }

        val selectedPose = getSelectedStartPose()
        robot.follower.setPose(selectedPose)
        robot.updateFollower()

        panel.addData("Alliance (A to toggle)", if (PoseManager.redAlliance) "RED" else "BLUE")
        panel.addData("Start Pose", startPoseSource())
        panel.addData("Selected Pose", poseText(selectedPose))
        sendPoseToPanel(selectedPose)
        panel.addLine("X: FarBlue Start | B: FarRed Start | Y: Automatic")
        panel.update()
    }

    override fun start() {
        robot.updateFollower()
        firstOnUpdate = true
        lastLoopTime = 0.0
        maxLoopTime = 0.0
        minLoopTime = Double.MAX_VALUE
        lastTelemetryTime = 0.0

        robot.follower.setPose(getSelectedStartPose())
        startPoseKnown = startPoseChoice != StartPoseChoice.DEFAULT ||
            OpModeStorage.autonomousEndPose != null || cameraStart != null
        OpModeStorage.autonomousEndPose = null
        buildDriverControls()
        logger = RobotLogger()
        startSystemTime = System.currentTimeMillis()
        scalar = 1.0
        awayFromDriver = if (PoseManager.redAlliance) 0.0 else Math.PI
        robot.drivetrain.startDrive(
            gamepad1,
            { robot.follower.pose().heading() - awayFromDriver + Math.PI / 2 },
            ::aimTurn
        ) { gamepad1.right_bumper || drivingToHive }
        robot.gate.close().schedule()
        robot.flowerUnloader.lift().schedule()
        robot.turretHood.setTargetAngle(HoodSettings.teleopAngle)
    }

    override fun periodic() {
        val now = System.nanoTime() / 1_000_000.0

        if (firstOnUpdate) {
            lastTelemetryTime = now
            lastLoopTime = now
            firstOnUpdate = false
            return
        }

        val loopTime = now - lastLoopTime
        lastLoopTime = now
        if (loopTime > maxLoopTime) maxLoopTime = loopTime
        if (loopTime < minLoopTime) minLoopTime = loopTime

        robot.updateFollower()

        val pose = robot.follower.pose()

        if (now - lastTelemetryTime > TELEMETRY_INTERVAL) {
            lastTelemetryTime = now
            val rpm = robot.shooter.shooterMotor.encoderVelocity.into(RotationsPerMinute)

            panel.addData("Alliance", if (PoseManager.redAlliance) "RED" else "BLUE")
            sendPoseToPanel(pose)
            panel.addData("Robot Pos", poseText(pose))
            panel.addData("Shooter Target RPM", robot.shooter.targetRpm)
            panel.addData("Shooter RPM", rpm)
            panel.addData("Shooter Ready", robot.shooter.atSpeed)
            panel.addData("Aim (hold B)", aimStatus)
            panel.addData("Loop Time", "%.2f ms".format(loopTime))
            //panel.addData("Target Pos", robot.hiveManager.getTargetPose())
            panel.addData("Hood Angle", "%.1f°".format(robot.turretHood.effectiveAngleDegrees))
            panel.addData("Hood Servo Pos", "%.3f".format(robot.turretHood.effectiveServoPosition))
            panel.addData("Flower Unloader 1", "%.3f".format(robot.flowerUnloader.flowerUnloader1.position))
            panel.addData("Flower Unloader 2", "%.3f".format(robot.flowerUnloader.flowerUnloader2.position))
            panel.addData("Hood Trim","%.3f".format(robot.turretHood.manualOffset))
            panel.addData("Loop Hz", "%.2f".format(1000.0 / loopTime))
            panel.update()

            logger?.log(
                System.currentTimeMillis() - startSystemTime,
                robot.follower.pose().x(),
                robot.follower.pose().y(),
                robot.follower.pose().heading(),
                robot.shooter.targetRpm,
                rpm,
                robot.shooter.shooterMotor.throttle
            )
        }
    }

    override fun end() {
        PoseManager.EndPose = robot.follower.pose()
        logger?.close()
        robot.shooter.stop().schedule()
        robot.follower.stop()
    }

    private fun sticksMoved() = maxOf(
        abs(gamepad1.left_stick_x), abs(gamepad1.left_stick_y), abs(gamepad1.right_stick_x)
    ) > 0.1

    /** Turn power towards our hive's tags while B is held, or null to leave turning to the driver. */
    private fun aimTurn(): Double? {
        if (!gamepad1.b) {
            aimStatus = "Off"
            return null
        }
        val hive = robot.hiveManager
        hive.updateSideFromPose(robot.follower.pose().y())
        try {
            hive.updateVision()
        } catch (e: Exception) {
            aimStatus = "Camera error"
            return null
        }
        if (!hive.targetVisible) {
            aimStatus = "No tags"
            return null
        }
        val offset = hive.targetHorizontalPixelOffset.toDouble()
        if (abs(offset) <= AimSettings.tolerancePx) {
            aimStatus = "On target"
            return 0.0
        }
        aimStatus = "Turning"
        val power = (AimSettings.minPower + AimSettings.gain * abs(offset))
            .coerceAtMost(AimSettings.maxPower.coerceIn(0.0, 1.0))
        return sign(offset) * power / scalar // the drive multiplies by scalar, slow mode shouldn't weaken aiming
    }

    private fun driveToHive(): Command = Command.build()
        .requiring("driveToHive") // pressing again restarts it
        .setStart {
            drivingToHive = true
            hiveLoops = 0
            sticksReleased = false
            hiveTarget = hivePose(robot.follower.pose(), PoseManager.redAlliance)
            hiveSteps = hivePaths(robot.follower.pose(), PoseManager.redAlliance)
        }
        .setExecute {
            hiveLoops++
            if (!sticksMoved()) sticksReleased = true
            if (hiveLoops >= 3 && robot.follower.atParametricEnd()) {
                if (hiveSteps.isNotEmpty()) {
                    robot.follower.follow(hiveSteps.first())
                    hiveSteps = hiveSteps.drop(1)
                } else if (!robot.follower.holding()) {
                    hiveTarget?.let { robot.follower.hold(it) }
                }
            }
        }
        .setDone { gamepad1.right_bumper || (sticksReleased && sticksMoved()) }
        .setEnd {
            drivingToHive = false
            robot.follower.stop()
            robot.updateFollower()
        }

    fun buildDriverControls() {
        val driver = CommandGamepad(gamepad1)
        val operator = CommandGamepad(gamepad2)

        // Driver Controls
        driver.leftBumper.whileTrue(
            Commands.infinite { scalar = 0.3 }.setEnd { scalar = 1.0 }
        )

        driver.rightBumper.onTrue(
            instant { heldPose = robot.follower.pose() }
        )

        driver.rightBumper.whileTrue(
            Commands.infinite {
                heldPose?.let { robot.follower.hold(it) }
            }.setEnd {
                robot.follower.stop()
                robot.updateFollower()
                heldPose = null
            }
        )

        driver.y.onTrue(instant { awayFromDriver = robot.follower.pose().heading() })
        
        if (startPoseKnown) driver.a.onTrue(driveToHive())

        // Operator Controls
        operator.rightBumper.onTrue(parallel(robot.intake.intake(), robot.indexer.feed()))
        operator.rightBumper.onFalse(parallel(robot.intake.stop(), robot.indexer.stop()))

        operator.leftBumper.onTrue(parallel(robot.intake.outtake(), robot.indexer.reverse()))
        operator.leftBumper.onFalse(parallel(robot.intake.stop(), robot.indexer.stop()))

        operator.dpadLeft.onTrue(robot.flowerUnloader.lift())
        operator.dpadRight.onTrue(robot.flowerUnloader.lower())

        operator.dpadUp.onTrue(instant { robot.turretHood.adjustAngleDegrees(HoodSettings.stepDegrees) })
        operator.dpadDown.onTrue(instant { robot.turretHood.adjustAngleDegrees(-HoodSettings.stepDegrees) })

        operator.x.onTrue(parallel(robot.indexer.feed(), robot.intake.intake(), robot.gate.open()))
        operator.x.onFalse(parallel(robot.indexer.stop(), robot.intake.stop(), robot.gate.close()))

        operator.a.onTrue(robot.shooter.shoot())
        operator.b.onTrue(robot.shooter.stop())
        Trigger { robot.shooter.atSpeed }.debounce(0.15).onTrue(instant { gamepad2.rumble(300) })
    }
}