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
    page.addData("heading", pose.heading())
}
