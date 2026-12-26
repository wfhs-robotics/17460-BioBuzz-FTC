package org.firstinspires.ftc.teamcode.utils

/**
 * Finds the RPM for one distance from "short" and "long" answers.
 * The step is cut in half each time the answer flips, so it closes in on the right speed.
 */
class ShotSearch(startRpm: Double, private val maxRpm: Double) {
    var rpm = startRpm.coerceIn(0.0, maxRpm)
        private set
    var step = FIRST_STEP
        private set
    var madeInARow = 0
        private set
    private var lastDirection = 0

    fun short() = move(1)

    fun long() = move(-1)

    fun made() {
        madeInARow++
    }

    /** Goes back to big steps from the current RPM, for a new distance or hood angle. */
    fun restart() {
        step = FIRST_STEP
        lastDirection = 0
        madeInARow = 0
    }

    private fun move(direction: Int) {
        if (lastDirection == -direction) step = (step / 2).coerceAtLeast(MIN_STEP)
        lastDirection = direction
        madeInARow = 0
        rpm = (rpm + direction * step).coerceIn(0.0, maxRpm)
    }

    companion object {
        const val FIRST_STEP = 200.0
        const val MIN_STEP = 25.0
    }
}
