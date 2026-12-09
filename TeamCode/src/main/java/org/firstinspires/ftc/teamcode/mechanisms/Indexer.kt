package org.firstinspires.ftc.teamcode.mechanisms

import com.pedropathing.ivy.Command
import dev.nextftc.hardware.actuators.NextMotor
import dev.nextftc.hardware.actuators.NextServo
import dev.nextftc.robot.Mechanism
import org.firstinspires.ftc.teamcode.core.Config
import kotlin.math.abs

class Indexer : Mechanism {
    private val indexer = NextMotor(Config.indexer.deviceName)
    private val indexerServo = NextServo(Config.indexerServo.deviceName)

    @JvmField var feedPower = 1.0
    @JvmField var reversePower = -1.0



    val isRunning: Boolean
        get() =
            abs(indexer.throttle) > 0.1

    init {
        indexer.direction = NextMotor.Direction.FORWARD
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

    fun indexStop(): Command = instant {
        indexerServo.position = 0.0
    }.requiring(this)

    fun indexGo(): Command = instant {
        indexerServo.position = 0.5
    }.requiring(this)
}