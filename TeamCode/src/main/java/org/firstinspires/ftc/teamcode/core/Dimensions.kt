package org.firstinspires.ftc.teamcode.core

object Dimensions {
    // Field (Inches)
    const val fieldLength = 141.5
    const val fieldWidth = fieldLength
    const val fieldCenter = fieldLength / 2.0 // 70.75 inches

    // Robot (Inches)
    const val robotWidth = 13.3
    const val robotLength = 15.0
    const val robotWidthCenter = robotWidth / 2.0
    const val robotLengthCenterBack = robotLength / 2.0
    const val robotLengthCenterIntake = robotLength - robotLengthCenterBack

    // Flower (Inches)
    const val flowerLength = 5.9
    const val distanceFlowerEdgeFieldRightCorner = 44.25
    const val distanceFlowerEdgeFieldLeftCorner = fieldLength - flowerLength - distanceFlowerEdgeFieldRightCorner
}