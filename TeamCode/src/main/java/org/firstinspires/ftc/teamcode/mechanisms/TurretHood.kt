package org.firstinspires.ftc.teamcode.mechanisms

import com.pedropathing.ivy.Command
import com.pedropathing.ivy.commands.Commands.instant
import dev.nextftc.hardware.actuators.NextServo
import dev.nextftc.robot.Mechanism
import org.firstinspires.ftc.teamcode.core.Config

class TurretHood : Mechanism {
    val hoodServo = NextServo(Config.hood.deviceName)

    companion object {
        const val SERVO_POS_0_DEG = 0.8   // Servo position for 0° (Lowest angle)
        const val SERVO_POS_35_DEG = 0.0  // Servo position for 35° (Highest angle)

        const val MIN_ANGLE_DEG = 0.0
        const val MAX_ANGLE_DEG = 35.0

        fun degreesToServoPos(angleDegrees: Double): Double {
            val clampedAngle = angleDegrees.coerceIn(MIN_ANGLE_DEG, MAX_ANGLE_DEG)
            return SERVO_POS_0_DEG - (clampedAngle / MAX_ANGLE_DEG) * (SERVO_POS_0_DEG - SERVO_POS_35_DEG)
        }

        fun servoPosToDegrees(servoPos: Double): Double {
            val clampedPos = servoPos.coerceIn(SERVO_POS_35_DEG, SERVO_POS_0_DEG)
            return (SERVO_POS_0_DEG - clampedPos) / (SERVO_POS_0_DEG - SERVO_POS_35_DEG) * MAX_ANGLE_DEG
        }
    }

    val ANGLE_MAX = SERVO_POS_35_DEG // 0.0
    val ANGLE_MIN = SERVO_POS_0_DEG  // 0.8

    @JvmField var targetPosition: Double = SERVO_POS_35_DEG
    @JvmField var manualOffset: Double = 0.0

    init {
        applyPosition()
    }

    val effectiveServoPosition: Double
        get() = (targetPosition + manualOffset).coerceIn(SERVO_POS_35_DEG, SERVO_POS_0_DEG)

    val effectiveAngleDegrees: Double
        get() = servoPosToDegrees(effectiveServoPosition)

    private fun clampServoPos(pos: Double): Double = pos.coerceIn(SERVO_POS_35_DEG, SERVO_POS_0_DEG)

    fun applyPosition() {
        hoodServo.position = effectiveServoPosition
    }

    fun setTargetPosition(position: Double) {
        targetPosition = clampServoPos(position)
        applyPosition()
    }

    fun setTargetAngle(angleDegrees: Double) {
        setTargetPosition(degreesToServoPos(angleDegrees))
    }

    fun update(): Command = instant {
        applyPosition()
    }

    fun toPos(pos: Double): Command = instant {
        setTargetPosition(pos)
    }

    fun toAngle(degrees: Double): Command = instant {
        setTargetAngle(degrees)
    }

    fun adjustAngleDegrees(deltaDegrees: Double) {
        val currentAngle = servoPosToDegrees(targetPosition)
        setTargetAngle(currentAngle + deltaDegrees)
    }

    fun adjustAngle(adj: Double) {
        setTargetPosition(targetPosition + adj)
    }

    fun adjustManualOffset(change: Double) {
        manualOffset = (manualOffset + change).coerceIn(-0.15, 0.15)
        applyPosition()
    }
}