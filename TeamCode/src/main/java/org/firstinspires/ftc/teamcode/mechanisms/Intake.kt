package org.firstinspires.ftc.teamcode.mechanisms

import com.pedropathing.ivy.Command
import dev.nextftc.hardware.actuators.NextMotor
import dev.nextftc.robot.Mechanism
import org.firstinspires.ftc.teamcode.core.Config
import org.firstinspires.ftc.teamcode.core.FeedingSettings
import kotlin.math.abs

class Intake : Mechanism {
    val intakeMotor = NextMotor(Config.intake.deviceName)

    val isRunning: Boolean
        get() = abs(intakeMotor.throttle) > 0.1

    private val power get() = FeedingSettings.intakePower.coerceIn(0.0, 1.0)

    init {
        intakeMotor.direction = NextMotor.Direction.REVERSE
        intakeMotor.zeroPowerBehavior = NextMotor.ZeroPowerBehavior.FLOAT
    }

    fun intake(): Command = instant {
        intakeMotor.throttle = power
    }.requiring(this)

    fun outtake(): Command = instant {
        intakeMotor.throttle = -power
    }.requiring(this)

    fun stop(): Command = instant {
        intakeMotor.throttle = 0.0
    }.requiring(this)
}