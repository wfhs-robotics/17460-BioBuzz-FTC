package org.firstinspires.ftc.teamcode.opmodes.teleop

import dev.nextftc.robot.opmode.NextOpMode
import dev.nextftc.robot.opmode.NextTeleop
import org.firstinspires.ftc.teamcode.MyRobot
import org.firstinspires.ftc.teamcode.core.UnloaderSettings
import org.firstinspires.ftc.teamcode.utils.panelFor

/**
 * For zeroing the flower unloader servos. They start limp (no signal), so they can be turned by
 * hand. A sends both to the zero position and holds it, so the arms can be mounted there.
 * B makes them limp again. Works during Init too.
 *
 * Servos can't report where they are, so the screen only shows what is being sent.
 * The zero position is UnloaderSettings.zeroPos, which can be changed on the robot page.
 */
@NextTeleop("Flower Unloader Test")
class FlowerUnloaderTest(val robot: MyRobot) : NextOpMode(robot) {

    private val panel = panelFor(telemetry)
    private val unloader get() = robot.flowerUnloader

    private var holding = false
    private var heldZero = Double.NaN
    private var prevA = false
    private var prevB = false
    private var firstLoop = true

    private fun goLimp() {
        holding = false
        unloader.flowerUnloader1.disable()
        unloader.flowerUnloader2.disable()
    }

    private fun holdZero() {
        holding = true
        val zero = UnloaderSettings.zeroPos.coerceIn(0.0, 1.0)
        heldZero = zero
        // Enable first: a position equal to the last one sent is skipped, which would leave them limp
        unloader.flowerUnloader1.enable()
        unloader.flowerUnloader2.enable()
        unloader.flowerUnloader1.position = zero
        unloader.flowerUnloader2.position = zero
    }

    private fun loop() {
        if (firstLoop) {
            firstLoop = false
            goLimp()
        }

        val a = gamepad1.a
        val b = gamepad1.b
        if (a && !prevA) holdZero()
        if (b && !prevB) goLimp()
        // Follow a new zero value from the robot page while holding
        if (holding && UnloaderSettings.zeroPos.coerceIn(0.0, 1.0) != heldZero) holdZero()
        prevA = a
        prevB = b

        val sent = if (holding) "%.3f".format(UnloaderSettings.zeroPos.coerceIn(0.0, 1.0)) else "limp"
        panel.addData("State", if (holding) "Holding zero" else "Limp (move by hand)")
        panel.addData("Flower Unloader 1", sent)
        panel.addData("Flower Unloader 2", sent)
        panel.addData("Zero Pos (setting)", "%.3f".format(UnloaderSettings.zeroPos))
        panel.addLine("A: hold zero | B: limp")
        panel.update()
    }

    override fun disabledPeriodic() = loop()

    override fun periodic() = loop()

    override fun end() = goLimp()
}
