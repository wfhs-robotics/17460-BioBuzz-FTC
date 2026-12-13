package org.firstinspires.ftc.teamcode.mechanisms

import com.pedropathing.ivy.Command
import dev.nextftc.hardware.actuators.NextServo
import dev.nextftc.robot.Mechanism
import org.firstinspires.ftc.teamcode.core.Config

class Gate : Mechanism {
    val gateServo = NextServo(Config.gateServo.deviceName)
    val openPos = 0.7
    val closePos = 0.4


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