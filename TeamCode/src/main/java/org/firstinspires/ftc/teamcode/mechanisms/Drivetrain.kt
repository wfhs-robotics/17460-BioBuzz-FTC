package org.firstinspires.ftc.teamcode.mechanisms

import com.pedropathing.ivy.commands.Commands
import com.qualcomm.robotcore.hardware.Gamepad
import dev.nextftc.hardware.actuators.NextMotor
import dev.nextftc.robot.Mechanism
import dev.nextftc.robot.drive.mecanumDrive
import org.firstinspires.ftc.teamcode.core.Config


class Drivetrain : Mechanism {

    val frontLeft = NextMotor(Config.frontLeft.deviceName)
    val frontRight = NextMotor(Config.frontRight.deviceName)
    val backLeft = NextMotor(Config.backLeft.deviceName)
    val backRight = NextMotor(Config.backRight.deviceName)

    init {
        frontRight.direction = NextMotor.Direction.FORWARD
        frontLeft.direction = NextMotor.Direction.REVERSE
        backRight.direction = NextMotor.Direction.FORWARD
        backLeft.direction = NextMotor.Direction.REVERSE
    }

    /** Drives from the sticks, except while [paused] is true (Pedro has the motors). */
    fun startDrive(gamepad: Gamepad, paused: () -> Boolean = { false }) {
        val drive = mecanumDrive(frontLeft, frontRight, backLeft, backRight, gamepad)
        Commands.infinite {
            if (paused()) {
                listOf(frontLeft, frontRight, backLeft, backRight).forEach { it.throttle = 0.0 }
            } else {
                drive.execute()
            }
        }.schedule()
    }
}
