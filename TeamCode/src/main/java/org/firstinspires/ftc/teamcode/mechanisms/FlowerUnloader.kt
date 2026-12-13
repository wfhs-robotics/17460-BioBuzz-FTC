package org.firstinspires.ftc.teamcode.mechanisms

import com.pedropathing.ivy.Command
import dev.nextftc.hardware.actuators.NextMotor
import dev.nextftc.hardware.actuators.NextServo
import dev.nextftc.robot.Mechanism
import org.firstinspires.ftc.teamcode.core.Config

class FlowerUnloader : Mechanism {
    val flowerUnloader1 = NextServo(Config.flowerUnloader1.deviceName)
    val flowerUnloader2 = NextServo(Config.flowerUnloader2.deviceName)

    init {
        flowerUnloader1.setPwmRange(500.0, 2500.0)
        flowerUnloader2.setPwmRange(500.0, 2500.0)
        flowerUnloader2.direction = NextMotor.Direction.REVERSE
        flowerUnloader1.position = 0.0
        flowerUnloader2.position = 0.0
    }

    fun lower(): Command = instant {
        flowerUnloader1.position = 0.3
        flowerUnloader2.position = 0.3
    }.requiring(this)

    fun lift(): Command = instant {
        flowerUnloader1.position = 0.0
        flowerUnloader2.position = 0.0
    }.requiring(this)
}