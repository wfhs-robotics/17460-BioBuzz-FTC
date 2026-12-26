package org.firstinspires.ftc.teamcode.mechanisms

import com.pedropathing.ivy.Command
import com.pedropathing.math.Pose
import com.qualcomm.hardware.dfrobot.HuskyLens
import dev.nextftc.hardware.webcams.NextHuskyLens
import dev.nextftc.robot.Mechanism
import org.firstinspires.ftc.teamcode.core.Config
import org.firstinspires.ftc.teamcode.core.Dimensions
import org.firstinspires.ftc.teamcode.core.PoseManager
import kotlin.math.abs
import kotlin.math.roundToInt

enum class HiveSide { AUDIENCE, SCORING }

class HiveManager : Mechanism {
    var hiveOnRight = true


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

    var visibleTagIds: List<Int> = emptyList()
        private set

    var rawHuskyIds: List<Int> = emptyList()
        private set

    /** How big the hive looks: bigger is closer. Uses whichever hive side shows the most tags, null if none. */
    var hivePixelsPerInch: Double? = null
        private set

    private var algorithmSelected = false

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
        hivePixelsPerInch = measurePixelsPerInch(blocks)

        if (targetVisible) {

            val centerX = targetBlocks.map { block ->
                val pixelsPerInch = block.width / TAG_SIZE_INCHES
                block.x - TAG_OFFSETS_INCHES[targetIds.indexOf(toTagId(block.id))] * pixelsPerInch
            }.average()
            val centerY = targetBlocks.map { it.y }.average()
            val pixelsPerInch = targetBlocks.map { it.width / TAG_SIZE_INCHES }.average()
            val robotCenterX = IMAGE_CENTER_X + CAMERA_LEFT_OF_CENTER_INCHES * pixelsPerInch

            targetHorizontalPixelOffset = (centerX - robotCenterX).roundToInt()
            targetVerticalPixelOffset = (centerY - IMAGE_CENTER_Y).roundToInt()
        } else {
            targetHorizontalPixelOffset = 0
            targetVerticalPixelOffset = 0
        }
    }

    private fun measurePixelsPerInch(blocks: List<HuskyLens.Block>): Double? {
        val tags = blocks.mapNotNull { block -> toTagId(block.id)?.let { it - FIRST_HIVE_TAG to block } }
        val side = tags.groupBy { (index, _) -> index / TAG_OFFSETS_INCHES.size }.values.maxByOrNull { it.size }
            ?: return null
        val (leftIndex, left) = side.minByOrNull { it.first }!!
        val (rightIndex, right) = side.maxByOrNull { it.first }!!
        val inches = TAG_OFFSETS_INCHES[rightIndex % TAG_OFFSETS_INCHES.size] -
            TAG_OFFSETS_INCHES[leftIndex % TAG_OFFSETS_INCHES.size]
        // The gap between tags is wider than one tag, so it is more accurate when two or more are visible
        val measured = if (inches > 0.0) abs(right.x - left.x) / inches
            else side.map { it.second.width }.average() / TAG_SIZE_INCHES
        return measured.takeIf { it > 0.0 }
    }

    val visibleSide: HiveSide?
        get() = visibleTagIds
            .map { if (it in RED_AUDIENCE_TAGS || it in BLUE_AUDIENCE_TAGS) HiveSide.AUDIENCE else HiveSide.SCORING }
            .distinct()
            .singleOrNull()

    private fun toTagId(huskyId: Int): Int? = when (huskyId) {
        in 1..HIVE_TAG_COUNT -> FIRST_HIVE_TAG + huskyId - 1
        in FIRST_HIVE_TAG until FIRST_HIVE_TAG + HIVE_TAG_COUNT -> huskyId
        else -> null
    }

    fun updateSideFromPose(robotY: Double) {
        hiveOnRight = robotY <= Dimensions.fieldCenter
    }

    fun setHiveRight(): Command = instant {
        hiveOnRight = true
    }

    fun setHiveLeft(): Command = instant {
        hiveOnRight = false
    }

    fun flipHive(): Command = instant {
        hiveOnRight = !hiveOnRight
    }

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
        private const val CAMERA_LEFT_OF_CENTER_INCHES = 1.0
    }
}