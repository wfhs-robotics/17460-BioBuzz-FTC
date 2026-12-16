package org.firstinspires.ftc.teamcode.mechanisms

import com.pedropathing.ivy.Command
import com.pedropathing.ivy.commands.Commands.instant
import dev.nextftc.hardware.actuators.NextMotor
import dev.nextftc.robot.Mechanism
import dev.nextftc.units.rotations
import dev.nextftc.units.rotationsPerMinute
import org.firstinspires.ftc.teamcode.core.Config

class Shooter : Mechanism {
    val shooterMotor = NextMotor(
        name = Config.launcher.deviceName,
        anglePerCount = (1.0 / 28.0).rotations
    )

    // Speed the shooter is being asked to hold, 0 when off.
    var targetRpm = 0.0
        private set

    init {
        shooterMotor.zeroPowerBehavior = NextMotor.ZeroPowerBehavior.FLOAT
        shooterMotor.direction = NextMotor.Direction.REVERSE
        shooterMotor.velocityConstants.apply {
            kV = 0.000167 // 1.0 / 6000 RPM
            kS = 0.06      // +6% power to overcome friction
            kP = 0.0008   // +0.08 power per 100 RPM error
        }
    }

    fun shoot(): Command = instant {
        setTargetSpeed(SHOOT_RPM)
    }

    fun setTargetSpeed(rpm: Double) {
        targetRpm = rpm.coerceAtLeast(0.0)
        if (rpm <= 0.0) {
            shooterMotor.setVelocitySetpoint((0.0).rotationsPerMinute)
            shooterMotor.throttle = 0.0
        } else {
            shooterMotor.setVelocitySetpoint(rpm.rotationsPerMinute)
        }
    }

    fun stop(): Command = instant {
        setTargetSpeed(0.0)
    }

    companion object {
        const val SHOOT_RPM = 3000.0
    }
}