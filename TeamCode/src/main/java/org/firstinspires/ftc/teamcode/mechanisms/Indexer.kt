package org.firstinspires.ftc.teamcode.mechanisms

import com.pedropathing.ivy.Command
import dev.nextftc.hardware.actuators.NextMotor
import dev.nextftc.hardware.actuators.NextServo
import dev.nextftc.robot.Mechanism
import org.firstinspires.ftc.teamcode.core.Config
import kotlin.math.abs

class Indexer : Mechanism {
    private val indexer = NextMotor(Config.indexer.deviceName)

    @JvmField var feedPower = 0.5
    @JvmField var reversePower = -0.5



    val isRunning: Boolean
        get() =
            abs(indexer.throttle) > 0.1

    init {
        indexer.direction = NextMotor.Direction.FORWARD
        indexer.zeroPowerBehavior = NextMotor.ZeroPowerBehavior.FLOAT
    }
    fun feed(): Command = infinite {
        indexer.throttle = feedPower
    }.requiring(this)

    fun reverse(): Command = infinite {
        indexer.throttle = reversePower
    }.requiring(this)

    fun stop(): Command = instant {
        indexer.throttle = 0.0
    }.requiring(this)
}