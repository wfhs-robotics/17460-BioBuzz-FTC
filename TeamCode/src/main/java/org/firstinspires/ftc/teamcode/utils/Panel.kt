package org.firstinspires.ftc.teamcode.utils

import com.acmerobotics.dashboard.FtcDashboard
import com.acmerobotics.dashboard.telemetry.MultipleTelemetry
import com.pedropathing.math.Pose
import org.firstinspires.ftc.robotcore.external.Telemetry

// Sends telemetry to the Driver Station and the robot page
fun panelFor(telemetry: Telemetry): Telemetry {
    val dashboard = FtcDashboard.getInstance() ?: return telemetry
    return MultipleTelemetry(telemetry, dashboard.telemetry)
}

// Position for the page's field map only. Call before panel.update().
fun sendPoseToPanel(pose: Pose) {
    val page = FtcDashboard.getInstance()?.telemetry ?: return
    page.addData("x", pose.x())
    page.addData("y", pose.y())
    page.addData("heading", headingText(pose))
}

// 0 = right, 90 = up (scoring table), 180 = left, 270 = down (audience)
fun headingText(pose: Pose): String {
    val tenths = Math.round(Math.toDegrees(pose.heading()) * 10).mod(3600L)
    return "${tenths / 10.0}°"
}

fun poseText(pose: Pose) = "(%.1f, %.1f, %s)".format(pose.x(), pose.y(), headingText(pose))
