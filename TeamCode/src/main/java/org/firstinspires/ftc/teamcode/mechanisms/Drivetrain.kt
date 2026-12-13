package org.firstinspires.ftc.teamcode.mechanisms

import com.pedropathing.follower.Follower
import com.qualcomm.robotcore.hardware.Gamepad
import dev.nextftc.robot.Mechanism
import dev.nextftc.robot.drive.scalar

class Drivetrain(private val followerProvider: () -> Follower) : Mechanism {
    private val follower: Follower
        get() = followerProvider()

    fun startDrive(gamepad: Gamepad) {
        infinite {
            if (!follower.holding()) {
                follower.manual(
                    -gamepad.left_stick_y.toDouble() * scalar,
                    -gamepad.left_stick_x.toDouble() * scalar,
                    -gamepad.right_stick_x.toDouble() * scalar
                )
            }
        }.schedule()
    }

    fun stop() = instant {
        follower.stop()
    }
}