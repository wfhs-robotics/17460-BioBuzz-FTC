package org.firstinspires.ftc.teamcode.opmodes

import com.pedropathing.math.Pose

object OpModeStorage {
    var autonomousEndPose: Pose? = null

    fun saveAutoPose(pose: Pose) {
        if (Thread.currentThread().isInterrupted) return
        if (pose.x().isNaN() || pose.y().isNaN() || pose.heading().isNaN()) return
        autonomousEndPose = pose
    }
}
