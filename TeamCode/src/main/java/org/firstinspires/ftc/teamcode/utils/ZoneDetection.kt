package org.firstinspires.ftc.teamcode.utils

import com.pedropathing.math.Pose
import kotlin.math.abs
import kotlin.math.sqrt

class ZoneDetection {
    private val radius = 10.0

    // Full Field Blue Shooting Zone
    val blueShootingZone = Quadrilateral(
        Point(30.0, 141.5),
        Point(141.5, 141.5),
        Point(141.5, 60.0),
        Point(30.0, 60.0)
    )

    // Full Field Red Shooting Zone (mirrored out of 141.5)
    val redShootingZone = Quadrilateral(
        Point(0.0, 81.5),
        Point(111.5, 81.5),
        Point(111.5, 0.0),
        Point(0.0, 0.0)
    )

    // 4 Auto Shooting Poses (Blue Side)
    val blueAutoShootingZone = Quadrilateral(
        Point(84.0, 136.0),
        Point(84.0, 130.0),
        Point(82.0, 32.0),
        Point(82.0, 8.0)
    )

    // 4 Auto Shooting Poses (Red Side - mirrored out of 141.5)
    val redAutoShootingZone = Quadrilateral(
        Point(57.5, 5.5),
        Point(57.5, 11.5),
        Point(59.5, 109.5),
        Point(59.5, 133.5)
    )

    /**
     * Point-in-Polygon check (Ray Casting algorithm).
     * Works for any 4-point quadrilateral or polygon zone.
     */
    fun poseInPolygon(pose: Pose, polygon: List<Point>): Boolean {
        val px = pose.x()
        val py = pose.y()
        var inside = false
        var j = polygon.size - 1
        for (i in polygon.indices) {
            val xi = polygon[i].x
            val yi = polygon[i].y
            val xj = polygon[j].x
            val yj = polygon[j].y

            val intersect = ((yi > py) != (yj > py)) &&
                    (px < (xj - xi) * (py - yi) / (yj - yi) + xi)
            if (intersect) inside = !inside
            j = i
        }
        return inside
    }

    fun getShootingZonePoints(isRedAlliance: Boolean): List<Point> {
        val zone = if (isRedAlliance) redShootingZone else blueShootingZone
        return listOf(zone.p1, zone.p2, zone.p3, zone.p4)
    }

    fun poseInQuad(pose: Pose, quad: Quadrilateral): Boolean {
        return poseInPolygon(pose, listOf(quad.p1, quad.p2, quad.p3, quad.p4))
    }

    /**
     * Checks if the robot is inside the shooting zone for the active alliance.
     */
    fun isPoseInShootingZone(pose: Pose, isRedAlliance: Boolean): Boolean {
        return poseInPolygon(pose, getShootingZonePoints(isRedAlliance))
    }

    /**
     * Checks if the robot is inside the 4-pose auto shooting zone for the active alliance.
     */
    fun isPoseInAutoShootingZone(pose: Pose, isRedAlliance: Boolean): Boolean {
        val zone = if (isRedAlliance) redAutoShootingZone else blueAutoShootingZone
        return poseInQuad(pose, zone)
    }
}

data class Quadrilateral(val p1: Point, val p2: Point, val p3: Point, val p4: Point)
data class Triangle(val pointA: Point, val pointB: Point, val pointC: Point)
data class Point(val x: Double, val y: Double)