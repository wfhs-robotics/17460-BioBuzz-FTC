package org.firstinspires.ftc.teamcode.mechanisms

import com.pedropathing.ivy.Command
import dev.nextftc.hardware.actuators.NextServo
import dev.nextftc.robot.Mechanism
import org.firstinspires.ftc.teamcode.core.Config
import org.firstinspires.ftc.teamcode.core.GateSettings

class Gate : Mechanism {
    val gateServo = NextServo(Config.gateServo.deviceName)
    val openPos get() = GateSettings.openPos.coerceIn(0.0, 1.0)
    val closePos get() = GateSettings.closePos.coerceIn(0.0, 1.0)


    init {
        gateServo.setPwmRange(500.0, 2500.0)
        gateServo.position = closePos
    }

    fun open(): Command = instant{
        gateServo.position = openPos
    }

    fun close(): Command = instant {
        gateServo.position = closePos
    }
}