package org.firstinspires.ftc.teamcode.opmodes.teleop

import com.pedropathing.api.PoseFactory
import com.pedropathing.ivy.commands.Commands
import com.pedropathing.ivy.commands.Commands.instant
import com.pedropathing.ivy.groups.Groups.parallel
import com.pedropathing.math.Pose
import dev.nextftc.robot.drive.scalar
import dev.nextftc.robot.opmode.NextOpMode
import dev.nextftc.robot.opmode.NextTeleop
import dev.nextftc.robot.triggers.CommandGamepad
import dev.nextftc.units.RotationsPerMinute
import org.firstinspires.ftc.teamcode.MyRobot
import org.firstinspires.ftc.teamcode.core.PoseManager
import org.firstinspires.ftc.teamcode.opmodes.OpModeStorage
import org.firstinspires.ftc.teamcode.utils.BiLinearShooter
import org.firstinspires.ftc.teamcode.utils.RobotLogger
import org.firstinspires.ftc.teamcode.utils.ZoneDetection

private const val TELEMETRY_INTERVAL: Int = 250
private var firstOnUpdate = true
private var lastLoopTime = 0.0
private var maxLoopTime = 0.0
private var minLoopTime = Double.MAX_VALUE
private var lastTelemetryTime = 0.0
private var startSystemTime = 0.toLong()
private val zoneDetection = ZoneDetection()
private var heldPose: Pose? = null

@NextTeleop("MainTeleOp", "TeleOp")
class MainTeleOp(val robot: MyRobot) : NextOpMode(robot) {

    private enum class StartPoseChoice(val label: String) {
        DEFAULT("Auto End / Default"),
        FAR_BLUE("FarBlueAuto Start"),
        FAR_RED("FarRedAuto Start")
    }

    private val poseFactory = PoseFactory.degrees()
    private val farBlueStartPose = poseFactory.of(84.0, 136.0, 270.0)
    private val farRedStartPose = poseFactory.of(57.5, 5.5, 90.0)

    private var startPoseChoice = StartPoseChoice.DEFAULT
    private var prevX = false
    private var prevB = false
    private var prevY = false
    private var prevA = false

    private var logger: RobotLogger? = null

    private fun getSelectedStartPose(): Pose {
        return when (startPoseChoice) {
            StartPoseChoice.DEFAULT -> OpModeStorage.autonomousEndPose ?: PoseManager.masterResetPose
            StartPoseChoice.FAR_BLUE -> farBlueStartPose
            StartPoseChoice.FAR_RED -> farRedStartPose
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
        }
        if (aPressed && !prevA) {
            PoseManager.redAlliance = !PoseManager.redAlliance
        }

        prevX = xPressed
        prevB = bPressed
        prevY = yPressed
        prevA = aPressed

        val selectedPose = getSelectedStartPose()
        robot.follower.setPose(selectedPose)
        robot.updateFollower()

        telemetry.addData("Alliance (BACK to toggle)", if (PoseManager.redAlliance) "RED" else "BLUE")
        telemetry.addData("Start Pose Choice", startPoseChoice.label)
        telemetry.addData("Selected Pose", selectedPose)
        telemetry.addLine("X: FarBlue Start | B: FarRed Start | Y: Auto End/Default")
        telemetry.update()
    }

    override fun start() {
        robot.updateFollower()
        firstOnUpdate = true
        lastLoopTime = 0.0
        maxLoopTime = 0.0
        minLoopTime = Double.MAX_VALUE
        lastTelemetryTime = 0.0

        robot.follower.setPose(getSelectedStartPose())
        buildDriverControls()
        logger = RobotLogger()
        startSystemTime = System.currentTimeMillis()
        robot.drivetrain.startDrive(gamepad1)
        robot.turretHood.setTargetPosition(35.0)
    }

    private var wasInShootingZone = false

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

        //robot.hiveManager.hiveOnRight = robot.follower.pose().y() <= 70.75

        val pose = robot.follower.pose()
        val inShootingZone = zoneDetection.isPoseInShootingZone(pose, PoseManager.redAlliance)

        if (inShootingZone) {
            val shot = BiLinearShooter.getShot(
                pose.x(),
                pose.y(),
                robot.follower.velocity().toVector(),
                PoseManager.redAlliance
            )
            BiLinearShooter.applyShot(shot, robot)
            wasInShootingZone = true
        } else if (wasInShootingZone) {
            robot.shooter.stop().schedule()
            wasInShootingZone = false
        }

        if (now - lastTelemetryTime > TELEMETRY_INTERVAL) {
            lastTelemetryTime = now
            val rpm = robot.shooter.shooterMotor.encoderVelocity.into(RotationsPerMinute)

            telemetry.addData("Alliance", if (PoseManager.redAlliance) "RED" else "BLUE")
            telemetry.addData("In Shooting Zone", inShootingZone)
            telemetry.addData("Robot Pos", robot.follower.pose())
            telemetry.addData("Shooter RPM", rpm)
            telemetry.addData("Loop Time", "%.2f ms".format(loopTime))
            //telemetry.addData("Target Pos", robot.hiveManager.getTargetPose())
            telemetry.addData("Hood Angle", "%.1f°".format(robot.turretHood.effectiveAngleDegrees))
            telemetry.addData("Hood Servo Pos", "%.3f".format(robot.turretHood.effectiveServoPosition))
            telemetry.addData("Hood Trim", "%.3f".format(robot.turretHood.manualOffset))
            telemetry.addData("Loop Hz", "%.2f".format(1000.0 / loopTime))
            telemetry.update()

            logger?.log(
                System.currentTimeMillis() - startSystemTime,
                robot.follower.pose().x(),
                robot.follower.pose().y(),
                robot.follower.pose().heading(),
                BiLinearShooter.projectedX,
                BiLinearShooter.projectedY,
                robot.shooter.shooterMotor.encoderVelocity.magnitude,
                robot.shooter.shooterMotor.encoderVelocity.magnitude,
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
                heldPose = null
            }
        )

        // Operator Controls
        operator.rightBumper.onTrue(parallel(robot.intake.intake(), robot.indexer.feed()))
        operator.rightBumper.onFalse(parallel(robot.intake.stop(), robot.indexer.stop()))

        operator.leftBumper.onTrue(parallel(robot.intake.outtake(), robot.indexer.reverse()))
        operator.leftBumper.onFalse(parallel(robot.intake.stop(), robot.indexer.stop()))

        operator.dpadLeft.onTrue(robot.flowerUnloader.lift())
        operator.dpadRight.onTrue(robot.flowerUnloader.lower())

        operator.dpadUp.onTrue(instant { robot.turretHood.adjustAngleDegrees(5.0) })
        operator.dpadDown.onTrue(instant { robot.turretHood.adjustAngleDegrees(-5.0) })

        operator.x.onTrue(parallel(robot.indexer.feed(), robot.intake.intake(), robot.gate.open()))
        operator.x.onFalse(parallel(robot.indexer.stop(), robot.intake.stop(), robot.gate.close()))

        operator.a.onTrue(robot.shooter.shoot())
        operator.b.onTrue(robot.shooter.stop())
    }
}