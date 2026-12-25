package org.firstinspires.ftc.teamcode.mechanisms

import com.pedropathing.ivy.commands.Commands
import com.qualcomm.robotcore.hardware.Gamepad
import dev.nextftc.hardware.actuators.NextMotor
import dev.nextftc.robot.Mechanism
import dev.nextftc.robot.drive.mecanumDrive
import dev.nextftc.robot.drive.mecanumDriveFieldCentric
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

    /** [aimTurn] replaces the right stick while it returns a value (positive turns right). */
    fun startDrive(
        gamepad: Gamepad,
        heading: () -> Double,
        aimTurn: () -> Double? = { null },
        paused: () -> Boolean = { false }
    ) {
        val sticks = Gamepad()
        val drive = mecanumDriveFieldCentric(frontLeft, frontRight, backLeft, backRight, sticks, { heading() })
        Commands.infinite {
            if (paused()) {
                listOf(frontLeft, frontRight, backLeft, backRight).forEach { it.throttle = 0.0 }
            } else {
                sticks.left_stick_x = gamepad.left_stick_x
                sticks.left_stick_y = gamepad.left_stick_y
                sticks.right_stick_x = aimTurn()?.toFloat() ?: gamepad.right_stick_x
                drive.execute()
            }
        }.schedule()
    }
}
