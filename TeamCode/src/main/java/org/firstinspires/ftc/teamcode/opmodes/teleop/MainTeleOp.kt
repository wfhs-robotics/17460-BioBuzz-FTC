package org.firstinspires.ftc.teamcode.opmodes.teleop

import com.pedropathing.ivy.commands.Commands
import com.pedropathing.ivy.commands.Commands.instant
import com.pedropathing.ivy.groups.Groups.parallel
import com.pedropathing.math.Pose
import dev.nextftc.robot.drive.scalar
import dev.nextftc.robot.opmode.NextOpMode
import dev.nextftc.robot.opmode.NextTeleop
import dev.nextftc.robot.triggers.CommandGamepad
import dev.nextftc.units.degreesPerSecond
import dev.nextftc.units.rotationsPerMinute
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


@NextTeleop("MainTeleOp")
class MainTeleOp(val robot: MyRobot) : NextOpMode(robot) {

    private var logger: RobotLogger? = null

    override fun start() {
        robot.updateFollower()
        firstOnUpdate = true
        lastLoopTime = 0.0
        maxLoopTime = 0.0
        minLoopTime = Double.MAX_VALUE
        lastTelemetryTime = 0.0

        robot.follower.setPose(
            OpModeStorage.autonomousEndPose ?: PoseManager.masterResetPose
        )
        buildDriverControls()
        logger = RobotLogger()
        startSystemTime = System.currentTimeMillis()
        robot.drivetrain.startDrive(gamepad1)
        robot.turretHood.setTargetPosition(0.0)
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

        robot.hiveManager.hiveOnRight = robot.follower.pose().y() <= 72.0

        val pose = robot.follower.pose()
        //val inShootingZone =
        //zoneDetection.poseInTriangle(pose, zoneDetection.scaledCloseShootingZone) ||
        //            zoneDetection.poseInTriangle(pose, zoneDetection.scaledFarShootingZone)

        //if (inShootingZone) {
        //    val shot = BiLinearShooter.getShot(
        //        pose.x(),
        //        pose.y(),
        //        robot.follower.velocity().toVector(),
        //        robot.hiveManager.hiveOnRight
        //    )
        //    BiLinearShooter.applyShot(shot, robot)
    //}
        if (now - lastTelemetryTime > TELEMETRY_INTERVAL) {
            lastTelemetryTime = now
            val RPM = robot.shooter.motor.encoderVelocity.magnitude.rotationsPerMinute

            telemetry.addData("Robot Pos", robot.follower.pose())

            telemetry.addData("Shooter RPM", RPM)

            telemetry.addData("Loop Time", "%.2f ms".format(loopTime))
            telemetry.addData("Min Loop Time", "%.2f ms".format(minLoopTime))
            telemetry.addData("Max Loop Time", "%.2f ms".format(maxLoopTime))
            telemetry.addData("Target Pos", robot.hiveManager.getTargetPose())

            telemetry.addData("Shooter target", RPM)
            telemetry.addData("Hood target", robot.turretHood.targetPosition)

            telemetry.addData("Loop Hz", "%.2f".format(1000.0 / loopTime))
            telemetry.update()

            logger?.log(
                System.currentTimeMillis() - startSystemTime,
                robot.follower.pose().x(),
                robot.follower.pose().y(),
                robot.follower.pose().heading(),
                BiLinearShooter.projectedX,
                BiLinearShooter.projectedY,
                robot.shooter.motor.encoderVelocity.magnitude,
                robot.shooter.motor.encoderVelocity.magnitude,
                robot.shooter.motor.throttle
            )
        }
    }

    override fun end() {
        PoseManager.EndPose = robot.follower.pose()
        logger?.close()
        robot.shooter.stop().schedule()
    }

    fun buildDriverControls(){
        val driver = CommandGamepad(gamepad1)
        val operator = CommandGamepad(gamepad2)

        // Driver Controls
        driver.leftBumper.whileTrue(
            Commands.infinite { scalar = 0.3 }.setEnd { scalar = 1.0 },
        )

        driver.rightBumper.onTrue(
            instant {
                heldPose = robot.follower.pose()
            }
        )

        driver.rightBumper.whileTrue(
            Commands.infinite {
                heldPose?.let { robot.follower.hold(it) }
            }.setEnd {
                robot.follower.stop()
                heldPose = null
            }
        )

        //driver.rightTrigger.isOver(0.5).and(driver.leftTrigger.isOver(0.5))
        //    .toggleOnTrue(instant { robot.follower.setPose(PoseManager.masterResetPose) })
        //
        //driver.rightTrigger.isOver(0.5).and(driver.leftTrigger.isUnder(0.5))
        //   .toggleOnTrue(instant { robot.follower.setPose(PoseManager.getResetPose(robot.follower.pose())) })

        // Operator Controls

        operator.rightBumper.onTrue(parallel(robot.intake.intake(), robot.indexer.feed()))
        operator.rightBumper.onFalse(parallel(robot.intake.stop(), robot.indexer.stop()))

        operator.leftBumper.onTrue(parallel(robot.intake.outtake(), robot.indexer.reverse()))
        operator.leftBumper.onFalse(parallel(robot.intake.stop(), robot.indexer.stop()))

        operator.dpadDown.onTrue(instant { robot.flowerUnloader.lower() })
        operator.dpadUp.onTrue(instant { robot.flowerUnloader.lift() })

        operator.x.onTrue(parallel(robot.indexer.feed(), robot.intake.intake(), robot.gate.open()))
        operator.x.onFalse(parallel(robot.indexer.stop(), robot.intake.stop(), robot.gate.close()))

        operator.a.onTrue(robot.shooter.shoot())
        operator.b.onTrue(robot.shooter.stop())

        operator.dpadRight.onTrue(instant { robot.turretHood.adjustManualOffset(0.05) })
        operator.dpadLeft.onTrue(instant { robot.turretHood.adjustManualOffset(-0.05) })
    }
}