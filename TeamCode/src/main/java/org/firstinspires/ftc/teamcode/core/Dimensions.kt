package org.firstinspires.ftc.teamcode.core

object Dimensions {
    // Field (Inches)
    const val fieldLength = 141.5
    const val fieldWidth = fieldLength
    const val fieldCenter = fieldLength / 2.0 // 70.75 inches

    // Robot (Inches)
    const val robotWidth = 13.5
    const val robotLength = 17.0 // before the front extends
    const val robotLengthExtended = 20.0 // the front stays extended all match
    const val robotWidthCenter = robotWidth / 2.0
    const val robotLengthCenterBack = 2.75 + 10.5 / 2.0 // back edge to back axle + half the axle spacing
    const val robotLengthCenterIntake = robotLengthExtended - robotLengthCenterBack

    // Flower (Inches)
    const val flowerLength = 5.9
    const val distanceFlowerEdgeFieldRightCorner = 44.25
    const val distanceFlowerEdgeFieldLeftCorner = fieldLength - flowerLength - distanceFlowerEdgeFieldRightCorner
}