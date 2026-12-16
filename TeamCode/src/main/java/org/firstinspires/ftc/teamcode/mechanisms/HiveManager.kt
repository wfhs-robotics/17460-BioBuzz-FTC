package org.firstinspires.ftc.teamcode.mechanisms

import com.pedropathing.ivy.Command
import com.pedropathing.ivy.commands.Commands.instant
import com.pedropathing.math.Pose
import com.qualcomm.hardware.dfrobot.HuskyLens
import dev.nextftc.hardware.webcams.NextHuskyLens
import dev.nextftc.robot.Mechanism
import org.firstinspires.ftc.teamcode.core.Config
import org.firstinspires.ftc.teamcode.core.Dimensions
import org.firstinspires.ftc.teamcode.core.PoseManager
import kotlin.math.roundToInt

/** Which side of the hives a tag faces: the audience (low Y) or the scoring table (high Y). */
enum class HiveSide { AUDIENCE, SCORING }

class HiveManager : Mechanism {
    val HIVE_PITCH_TOLERANCE = 5
    var hiveOnRight = true

    /**
     * The four tags on the hive we are shooting at, in left-to-right order as the camera sees them.
     * Right side of the field (low Y) = audience tags, left side (high Y) = scoring tags.
     */
    val targetTagIds: List<Int>
        get() = when {
            PoseManager.redAlliance -> if (hiveOnRight) RED_AUDIENCE_TAGS else RED_SCORING_TAGS
            else -> if (hiveOnRight) BLUE_AUDIENCE_TAGS else BLUE_SCORING_TAGS
        }

    private val huskyLens = NextHuskyLens(Config.Cam.deviceName)

    var targetHorizontalPixelOffset = 0
        private set

    var targetVerticalPixelOffset = 0
        private set

    var targetVisible = false
        private set

    /** Every hive tag in view (either alliance, either side), for telemetry. */
    var visibleTagIds: List<Int> = emptyList()
        private set

    /** IDs exactly as the HuskyLens reports them, for checking how it was trained. */
    var rawHuskyIds: List<Int> = emptyList()
        private set

    // Set on first use, so a missing camera can't crash OpModes that never use vision.
    private var algorithmSelected = false

    /**
     * Reads HuskyLens detections and updates pixel offsets to the center of the target hive's tag row.
     * Works with any number of its four tags in view.
     */
    fun updateVision() {
        if (!algorithmSelected) {
            huskyLens.selectAlgorithm(HuskyLens.Algorithm.TAG_RECOGNITION)
            algorithmSelected = true
        }

        // The SDK leaves empty slots in the array when a reading is garbled
        val blocks = huskyLens.blocks().filterNotNull()
        val targetIds = targetTagIds
        val targetBlocks = blocks.filter { toTagId(it.id) in targetIds }

        rawHuskyIds = blocks.map { it.id }
        visibleTagIds = blocks.mapNotNull { toTagId(it.id) }
        targetVisible = targetBlocks.isNotEmpty()

        if (targetVisible) {
            // Each tag gives its own estimate of the row's center, so a partly visible row still aims true.
            val centerX = targetBlocks.map { block ->
                val pixelsPerInch = block.width / TAG_SIZE_INCHES
                block.x - TAG_OFFSETS_INCHES[targetIds.indexOf(toTagId(block.id))] * pixelsPerInch
            }.average()
            val centerY = targetBlocks.map { it.y }.average()

            targetHorizontalPixelOffset = (centerX - IMAGE_CENTER_X).roundToInt()
            targetVerticalPixelOffset = (centerY - IMAGE_CENTER_Y).roundToInt()
        } else {
            targetHorizontalPixelOffset = 0
            targetVerticalPixelOffset = 0
        }
    }

    /**
     * The side of the hives the camera is looking at, going by every tag in view from either alliance.
     * Null if it sees no tags, or tags from both sides. Call [updateVision] first.
     */
    val visibleSide: HiveSide?
        get() = visibleTagIds
            .map { if (it in RED_AUDIENCE_TAGS || it in BLUE_AUDIENCE_TAGS) HiveSide.AUDIENCE else HiveSide.SCORING }
            .distinct()
            .singleOrNull()

    /**
     * Converts a HuskyLens ID to the real AprilTag ID, or null if it isn't a hive tag.
     *
     * The HuskyLens numbers tags in the order they were learned, not by their printed ID.
     * Teach it tags 30, 31, 32 ... 45 in that order so that learned ID 1 = tag 30 ... ID 16 = tag 45.
     * Real tag IDs (30-45) are passed through unchanged.
     */
    private fun toTagId(huskyId: Int): Int? = when (huskyId) {
        in 1..HIVE_TAG_COUNT -> FIRST_HIVE_TAG + huskyId - 1
        in FIRST_HIVE_TAG until FIRST_HIVE_TAG + HIVE_TAG_COUNT -> huskyId
        else -> null
    }

    /**
     * Automatically updates hive side based on the robot's Y position relative to field center (70.75").
     */
    fun updateSideFromPose(robotY: Double) {
        hiveOnRight = robotY <= Dimensions.fieldCenter
    }

    /**
     * Command to force Hive target to right side.
     */
    fun setHiveRight(): Command = instant {
        hiveOnRight = true
    }

    /**
     * Command to force Hive target to left side.
     */
    fun setHiveLeft(): Command = instant {
        hiveOnRight = false
    }

    /**
     * Command to toggle Hive side.
     */
    fun flipHive(): Command = instant {
        hiveOnRight = !hiveOnRight
    }

    /**
     * Returns the target Pose for shooting based on current hive side assignment.
     */
    fun getTargetPose(): Pose {
        val targetX = 62.0
        val targetY = if (hiveOnRight) 56.0 else (Dimensions.fieldLength - 56.0)
        return Pose(targetX, targetY, 0.0)
    }

    companion object {
        private val RED_SCORING_TAGS = listOf(30, 31, 32, 33)
        private val RED_AUDIENCE_TAGS = listOf(34, 35, 36, 37)
        private val BLUE_AUDIENCE_TAGS = listOf(38, 39, 40, 41)
        private val BLUE_SCORING_TAGS = listOf(42, 43, 44, 45)

        private const val FIRST_HIVE_TAG = 30
        private const val HIVE_TAG_COUNT = 16

        private const val TAG_SIZE_INCHES = 3.25
        private val TAG_OFFSETS_INCHES = listOf(-6.5, -2.75, 2.75, 6.5)

        private const val IMAGE_CENTER_X = 160
        private const val IMAGE_CENTER_Y = 120
    }
}