package org.firstinspires.ftc.teamcode.mechanisms

import com.pedropathing.ivy.Command
import dev.nextftc.hardware.actuators.NextMotor
import dev.nextftc.hardware.actuators.NextServo
import dev.nextftc.robot.Mechanism
import org.firstinspires.ftc.teamcode.core.Config
import org.firstinspires.ftc.teamcode.core.UnloaderSettings

class FlowerUnloader : Mechanism {
    val flowerUnloader1 = NextServo(Config.flowerUnloader1.deviceName)
    val flowerUnloader2 = NextServo(Config.flowerUnloader2.deviceName)

    private val liftPos get() = UnloaderSettings.liftPos.coerceIn(0.0, 1.0)
    private val lowerPos get() = UnloaderSettings.lowerPos.coerceIn(0.0, 1.0)

    init {
        // Servo 1 is mounted facing the other way, so the same position moves both the same way
        flowerUnloader1.direction = NextMotor.Direction.REVERSE
        flowerUnloader1.setPwmRange(500.0, 2500.0)
        flowerUnloader2.setPwmRange(500.0, 2500.0)
        flowerUnloader1.position = liftPos
        flowerUnloader2.position = liftPos
    }

    fun lower(): Command = instant {
        flowerUnloader1.position = lowerPos
        flowerUnloader2.position = lowerPos
    }.requiring(this)

    fun lift(): Command = instant {
        flowerUnloader1.position = liftPos
        flowerUnloader2.position = liftPos
    }.requiring(this)
}