package org.firstinspires.ftc.teamcode.utils

import com.pedropathing.api.Paths.line
import com.pedropathing.math.Pose
import com.pedropathing.paths.Path
import org.firstinspires.ftc.teamcode.core.Dimensions

private const val HIVE_X = 57.5 // red, blue is mirrored
private const val HIVE_Y = 33.0 // audience side, scoring side is mirrored
private const val CLEAR_Y = 33.5 // closer to the middle than this, the hives are in the way
private const val HIVES_LEFT = 47.0
private const val LANE_X = 24.5 // open lane between the side wall and the hives

/** The spot in front of this alliance's hive, on whichever half of the field the robot is on. */
fun hivePose(robot: Pose, red: Boolean): Pose {
    val audience = robot.y() <= Dimensions.fieldCenter
    return Pose(
        if (red) HIVE_X else Dimensions.fieldLength - HIVE_X,
        if (audience) HIVE_Y else Dimensions.fieldLength - HIVE_Y,
        Math.toRadians(if (audience) 90.0 else 270.0)
    )
}

/** Paths from the robot to its hive, going around the hives. Empty if it is already there. */
fun hivePaths(robot: Pose, red: Boolean): List<Path> {
    val target = hivePose(robot, red)
    val field = Dimensions.fieldLength
    val stops = mutableListOf(robot)

    if (minOf(robot.y(), field - robot.y()) > CLEAR_Y) {
        var x = robot.x()
        if (x < HIVES_LEFT || x > field - HIVES_LEFT) {
            x = if (x < Dimensions.fieldCenter) LANE_X else field - LANE_X
            stops += Pose(x, robot.y(), robot.heading())
        }
        stops += Pose(x, target.y(), robot.heading())
    }
    stops += target

    // Keeps its heading until the last path, then turns on the way to the hive
    return stops.zipWithNext()
        .filter { (a, b) -> a.distance(b) > 1.0 }
        .map { (a, b) -> line(a, b).linear(a, b) }
}
