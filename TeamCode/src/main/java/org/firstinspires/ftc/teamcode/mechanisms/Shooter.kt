package org.firstinspires.ftc.teamcode.mechanisms

import com.pedropathing.ivy.Command
import com.pedropathing.ivy.commands.Commands.instant
import dev.nextftc.hardware.actuators.NextMotor
import dev.nextftc.robot.Mechanism
import dev.nextftc.units.RotationsPerMinute
import dev.nextftc.units.rotations
import dev.nextftc.units.rotationsPerMinute
import org.firstinspires.ftc.teamcode.core.Config
import org.firstinspires.ftc.teamcode.core.ShooterSettings
import kotlin.math.abs

class Shooter : Mechanism {
    val shooterMotor = NextMotor(
        name = Config.launcher.deviceName,
        anglePerCount = (1.0 / 28.0).rotations
    )

    // Speed the shooter is being asked to hold, 0 when off.
    var targetRpm = 0.0
        private set

    val atSpeed: Boolean
        get() = targetRpm > 0.0 &&
            abs(shooterMotor.encoderVelocity.into(RotationsPerMinute) - targetRpm) <= ShooterSettings.readyRpm

    init {
        shooterMotor.zeroPowerBehavior = NextMotor.ZeroPowerBehavior.FLOAT
        shooterMotor.direction = NextMotor.Direction.REVERSE
        applyGains()
    }

    private fun applyGains() {
        shooterMotor.velocityConstants.apply {
            kV = ShooterSettings.kV
            kS = ShooterSettings.kS
            kP = ShooterSettings.kP
        }
    }

    // True while running at ShooterSettings.shootRpm, so a change on the robot page acts right away
    private var followingSetting = false

    override fun periodic() {
        applyGains()
        if (followingSetting && targetRpm != settingRpm()) runAt(settingRpm())
    }

    private fun settingRpm() = ShooterSettings.shootRpm.coerceIn(0.0, MAX_RPM)

    fun shoot(): Command = instant {
        followingSetting = true
        runAt(settingRpm())
    }

    fun setTargetSpeed(rpm: Double) {
        followingSetting = false
        runAt(rpm)
    }

    private fun runAt(rpm: Double) {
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
        const val MAX_RPM = 6000.0
    }
}