package org.firstinspires.ftc.teamcode.mechanisms

import com.pedropathing.ivy.Command
import dev.nextftc.hardware.actuators.NextServo
import dev.nextftc.robot.Mechanism
import org.firstinspires.ftc.teamcode.core.Config

class TurretHood : Mechanism {
    val hoodServo = NextServo(Config.hood.deviceName)

    @JvmField var targetPosition = 0.0
    @JvmField var manualOffset = 0.0
    val ANGLE_MAX = 0.0 // Highest angle (servo pos 0.0)
    val ANGLE_MIN = 0.8 // Lowest angle (servo pos 0.8)

    private fun clampServoPos(pos: Double): Double = pos.coerceIn(ANGLE_MAX, ANGLE_MIN)

    fun update(): Command = instant {
        hoodServo.position = clampServoPos(targetPosition + manualOffset)
    }

    fun toPos(pos: Double): Command = instant {
        targetPosition = clampServoPos(pos)
        hoodServo.position = clampServoPos(targetPosition + manualOffset)
    }

    fun angleUp() = toPos(ANGLE_MAX)
    fun angleDown() = toPos(ANGLE_MIN)
    fun angleMid() = toPos(0.65)
    fun angleVeryMid() = toPos(0.58)

    fun adjustAngle(adj: Double) {
        targetPosition = clampServoPos(targetPosition + adj)
        hoodServo.position = clampServoPos(targetPosition + manualOffset)
    }

    fun setTargetPosition(position: Double) {
        targetPosition = clampServoPos(position)
        hoodServo.position = clampServoPos(targetPosition + manualOffset)
    }

    fun adjustManualOffset(change: Double) {
        manualOffset = (manualOffset + change).coerceIn(-0.15, 0.15)
        setTargetPosition(targetPosition)
    }
}