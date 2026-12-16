package org.firstinspires.ftc.teamcode.mechanisms

import com.pedropathing.ivy.Command
import dev.nextftc.hardware.actuators.NextMotor
import dev.nextftc.hardware.actuators.NextServo
import dev.nextftc.robot.Mechanism
import org.firstinspires.ftc.teamcode.core.Config
import org.firstinspires.ftc.teamcode.core.FeedingSettings
import kotlin.math.abs

class Indexer : Mechanism {
    private val indexer = NextMotor(Config.indexer.deviceName)

    private val power get() = FeedingSettings.indexerPower.coerceIn(0.0, 1.0)



    val isRunning: Boolean
        get() =
            abs(indexer.throttle) > 0.1

    init {
        indexer.direction = NextMotor.Direction.FORWARD
        indexer.zeroPowerBehavior = NextMotor.ZeroPowerBehavior.FLOAT
    }
    fun feed(): Command = instant {
        indexer.throttle = power
    }.requiring(this)

    fun reverse(): Command = instant {
        indexer.throttle = -power
    }.requiring(this)

    fun stop(): Command = instant {
        indexer.throttle = 0.0
    }.requiring(this)
}