package org.firstinspires.ftc.teamcode.opmodes.teleop

import com.pedropathing.ivy.commands.Commands.instant
import com.pedropathing.ivy.groups.Groups.parallel
import dev.nextftc.robot.opmode.NextOpMode
import dev.nextftc.robot.opmode.NextTeleop
import dev.nextftc.robot.triggers.CommandGamepad
import dev.nextftc.robot.triggers.Trigger
import dev.nextftc.units.RotationsPerMinute
import org.firstinspires.ftc.teamcode.MyRobot
import org.firstinspires.ftc.teamcode.core.CameraSettings
import org.firstinspires.ftc.teamcode.core.HoodSettings
import org.firstinspires.ftc.teamcode.core.ShooterSettings
import org.firstinspires.ftc.teamcode.mechanisms.Shooter
import org.firstinspires.ftc.teamcode.utils.ShotSearch
import org.firstinspires.ftc.teamcode.utils.panelFor
import java.io.File
import java.io.IOException
import java.util.Locale

private const val CAMERA_INTERVAL_MS = 100
private const val CAMERA_READS = 10
private const val SHOTS_FILE = "/sdcard/FIRST/shots.csv"

@NextTeleop("Shot Tuner")
class ShotTuner(val robot: MyRobot) : NextOpMode(robot) {

    private val panel = panelFor(telemetry)
    private val search = ShotSearch(ShooterSettings.shootRpm, Shooter.MAX_RPM)
    private var shooterOn = false
    private var message = "Nothing saved yet"

    private val cameraReads = ArrayDeque<Double>()
    private var lastCameraRead = 0L
    private var cameraError = false

    private val pixelsPerInch: Double?
        get() = if (cameraReads.isEmpty()) null else cameraReads.average()

    private val distance: Double?
        get() = pixelsPerInch?.let { if (CameraSettings.focalPx > 0.0) CameraSettings.focalPx / it else null }

    override fun start() {
        robot.gate.close().schedule()
        robot.turretHood.setTargetAngle(HoodSettings.teleopAngle)

        val driver = CommandGamepad(gamepad1)

        // Same buttons as the operator in MainTeleOp
        driver.a.onTrue(instant {
            shooterOn = true
            robot.shooter.setTargetSpeed(search.rpm)
        })
        driver.b.onTrue(instant {
            shooterOn = false
            robot.shooter.setTargetSpeed(0.0)
        })
        driver.rightBumper.onTrue(parallel(robot.intake.intake(), robot.indexer.feed()))
        driver.rightBumper.onFalse(parallel(robot.intake.stop(), robot.indexer.stop()))
        driver.x.onTrue(parallel(robot.indexer.feed(), robot.intake.intake(), robot.gate.open()))
        driver.x.onFalse(parallel(robot.indexer.stop(), robot.intake.stop(), robot.gate.close()))
        driver.dpadUp.onTrue(instant { changeHood(HoodSettings.stepDegrees) })
        driver.dpadDown.onTrue(instant { changeHood(-HoodSettings.stepDegrees) })

        // How the last shot went
        driver.dpadLeft.onTrue(instant { search.short(); applyRpm() })
        driver.dpadRight.onTrue(instant { search.long(); applyRpm() })
        driver.y.onTrue(instant { search.made() })
        driver.leftBumper.onTrue(instant { save() })

        Trigger { robot.shooter.atSpeed }.debounce(0.15).onTrue(instant { gamepad1.rumble(300) })
    }

    private fun applyRpm() {
        if (shooterOn) robot.shooter.setTargetSpeed(search.rpm)
    }

    private fun changeHood(degrees: Double) {
        robot.turretHood.adjustAngleDegrees(degrees)
        search.restart()
    }

    private fun readCamera() {
        val now = System.currentTimeMillis()
        if (cameraError || now - lastCameraRead < CAMERA_INTERVAL_MS) return
        lastCameraRead = now
        try {
            robot.hiveManager.updateVision()
        } catch (e: Exception) {
            cameraError = true // not plugged in or not configured: shots can still be tuned
            cameraReads.clear()
            return
        }
        val reading = robot.hiveManager.hivePixelsPerInch
        if (reading == null) {
            cameraReads.clear()
        } else {
            cameraReads.addLast(reading)
            if (cameraReads.size > CAMERA_READS) cameraReads.removeFirst()
        }
    }

    private fun save() {
        val inches = distance.text()
        val hood = robot.turretHood.effectiveAngleDegrees
        try {
            // Added to the end, so shots from earlier runs are kept
            val file = File(SHOTS_FILE)
            if (!file.exists()) file.writeText("TimeMs,DistanceIn,PixelsPerInch,RPM,HoodDeg,MadeInARow\n")
            file.appendText(
                "${System.currentTimeMillis()},$inches,${pixelsPerInch.text("%.3f")}," +
                    "${search.rpm},${"%.1f".format(Locale.US, hood)},${search.madeInARow}\n"
            )
        } catch (e: IOException) {
            message = "NOT SAVED: ${e.message}"
            return
        }
        message = "Saved ${search.rpm} RPM, hood %.1f°, ".format(Locale.US, hood) +
            if (inches.isEmpty()) "NO DISTANCE, write it down" else "$inches in"
        search.restart()
    }

    private fun Double?.text(format: String = "%.1f") = this?.let { format.format(Locale.US, it) } ?: ""

    override fun periodic() {
        readCamera()

        panel.addData("Shooter Target RPM", robot.shooter.targetRpm)
        panel.addData("Shooter RPM", robot.shooter.shooterMotor.encoderVelocity.into(RotationsPerMinute))
        panel.addData("Shooter Ready", robot.shooter.atSpeed)
        panel.addData("Testing RPM", search.rpm)
        panel.addData("Step", search.step)
        panel.addData("Made In A Row", search.madeInARow)
        panel.addData("Hood Angle", "%.1f°".format(robot.turretHood.effectiveAngleDegrees))
        panel.addData("Distance (in)", when {
            cameraError -> "Camera error"
            cameraReads.isEmpty() -> "No tags"
            else -> distance.text().ifEmpty { "Set Camera focal length first" }
        })
        panel.addData("Pixels Per Inch", pixelsPerInch.text("%.3f"))
        panel.addData("Last Save", message)
        panel.addLine("A: shooter on | B: off | RB: load | X: shoot")
        panel.addLine("Dpad Left: short | Dpad Right: long | Y: made")
        panel.addLine("Dpad Up/Down: hood | LB: save")
        panel.update()
    }

    override fun end() {
        parallel(
            robot.shooter.stop(), robot.indexer.stop(), robot.intake.stop(), robot.gate.close()
        ).schedule()
    }
}
