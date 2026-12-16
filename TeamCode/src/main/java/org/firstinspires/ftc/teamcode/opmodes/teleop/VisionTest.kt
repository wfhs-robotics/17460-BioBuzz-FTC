package org.firstinspires.ftc.teamcode.opmodes.teleop

import dev.nextftc.robot.opmode.NextOpMode
import dev.nextftc.robot.opmode.NextTeleop
import org.firstinspires.ftc.teamcode.MyRobot
import org.firstinspires.ftc.teamcode.core.PoseManager
import org.firstinspires.ftc.teamcode.utils.panelFor

@NextTeleop("VisionTest")
class VisionTest(val robot: MyRobot) : NextOpMode(robot) {
    private val hiveManager get() = robot.hiveManager
    private val panel = panelFor(telemetry)

    override fun start() {
        panel.addLine("HuskyLens initialized")
        panel.addData("Alliance", if (PoseManager.redAlliance) "RED" else "BLUE")
        panel.addData("Hive Side", if (hiveManager.hiveOnRight) "RIGHT" else "LEFT")
        panel.addLine("Press START to read detections")
        panel.update()
    }

    override fun periodic() {
        if (gamepad1.x) PoseManager.redAlliance = false
        if (gamepad1.b) PoseManager.redAlliance = true
        if (gamepad1.dpad_right) hiveManager.hiveOnRight = true
        if (gamepad1.dpad_left) hiveManager.hiveOnRight = false

        hiveManager.updateVision()

            panel.addLine("X: Blue | B: Red | Dpad Left/Right: Hive Side")
            panel.addData("Alliance", if (PoseManager.redAlliance) "RED" else "BLUE")
            panel.addData("Looking For Tags", hiveManager.targetTagIds)
            panel.addData("Visible Tags", hiveManager.visibleTagIds)
            panel.addData("Raw HuskyLens IDs", hiveManager.rawHuskyIds)
            panel.addData("Target Visible", hiveManager.targetVisible)
            panel.addData("Hive Side", if (hiveManager.hiveOnRight) "RIGHT" else "LEFT")
            panel.addData(
                "Horizontal Offset (px)",
                hiveManager.targetHorizontalPixelOffset
            )
            panel.addData(
                "Vertical Offset (px)",
                hiveManager.targetVerticalPixelOffset
            )
            panel.update()
    }
}