package org.firstinspires.ftc.teamcode.opmodes.teleop

import com.pedropathing.ivy.commands.Commands.instant
import dev.nextftc.robot.opmode.NextOpMode
import dev.nextftc.robot.opmode.NextTeleop
import dev.nextftc.robot.triggers.CommandGamepad
import dev.nextftc.units.RotationsPerMinute
import org.firstinspires.ftc.teamcode.MyRobot
import org.firstinspires.ftc.teamcode.core.ShooterSettings
import org.firstinspires.ftc.teamcode.utils.panelFor

@NextTeleop(name = "Shooter Test & Tune")
class ShooterTuner(val myRobot: MyRobot) : NextOpMode(myRobot) {

    private var targetVel = ShooterSettings.shootRpm
    private val panel = panelFor(telemetry)
    private var active = false
    private var lastSetting = targetVel

    override fun start() {
        val driver = CommandGamepad(gamepad1)

        driver.dpadUp.onTrue(instant {
            targetVel += 50.0
            if (active) myRobot.shooter.setTargetSpeed(targetVel)
        })
        driver.dpadDown.onTrue(instant {
            targetVel -= 50.0
            if (active) myRobot.shooter.setTargetSpeed(targetVel)
        })

        driver.a.onTrue(instant {
            active = true
            myRobot.shooter.setTargetSpeed(targetVel)
        })
        driver.b.onTrue(instant {
            active = false
            myRobot.shooter.stop().schedule()
        })
    }

    override fun periodic() {
        // A new speed from the robot page replaces the D-pad speed
        if (ShooterSettings.shootRpm != lastSetting) {
            lastSetting = ShooterSettings.shootRpm
            targetVel = lastSetting
            if (active) myRobot.shooter.setTargetSpeed(targetVel)
        }

        val currentVelocity = myRobot.shooter.shooterMotor.encoderVelocity.into(RotationsPerMinute)
        val power = myRobot.shooter.shooterMotor.throttle

        panel.addData("Active", active)
        panel.addData("Target Velocity (RPM)", targetVel)
        panel.addData("Current Velocity (RPM)", "%.1f".format(currentVelocity))
        panel.addData("Error (RPM)", "%.1f".format(targetVel - currentVelocity))
        panel.addData("Motor Power", "%.3f".format(power))
        panel.update()
    }

    override fun end() {
        myRobot.shooter.stop().schedule()
    }
}