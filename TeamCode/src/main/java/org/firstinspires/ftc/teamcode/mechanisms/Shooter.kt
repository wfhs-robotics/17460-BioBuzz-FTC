package org.firstinspires.ftc.teamcode.mechanisms

import com.pedropathing.ivy.Command
import com.qualcomm.robotcore.util.ElapsedTime
import dev.nextftc.hardware.actuators.NextMotor
import dev.nextftc.robot.Mechanism
import dev.nextftc.units.degreesPerSecond
import dev.nextftc.units.radiansPerSecond
import dev.nextftc.units.rotationsPerMinute
import org.firstinspires.ftc.teamcode.core.Config
import kotlin.math.abs

class Shooter : Mechanism {
    val motor = NextMotor(Config.launcher.deviceName)
    init {
        motor.zeroPowerBehavior = NextMotor.ZeroPowerBehavior.FLOAT
        motor.direction = NextMotor.Direction.REVERSE
        motor.velocityConstants.apply {
            kV = 0.00048
            kS = 0.0001
            kP = 0.00
        }
    }
    fun shoot(): Command = instant{
        motor.setVelocitySetpoint((1600.0).rotationsPerMinute)
    }

    fun stop(): Command = instant{
        motor.throttle = 0.0
    }
}