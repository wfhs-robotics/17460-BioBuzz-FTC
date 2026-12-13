package org.firstinspires.ftc.teamcode.utils

import com.pedropathing.math.Vector
import org.firstinspires.ftc.teamcode.MyRobot
import org.firstinspires.ftc.teamcode.core.PoseManager
import kotlin.math.pow
import kotlin.math.sqrt

object BiLinearShooter {
    var projectedX = 0.0
    var projectedY = 0.0
    var zoneProjectionLookahead = 0.4

    private const val DEFAULT_VELOCITY = 1800.0
    private const val DEFAULT_ANGLE = 0.0

    private val zoneDetection = ZoneDetection()

    data class ShotParameters(val velocity: Double, val angle: Double)

    private data class DataPoint(
        val x: Double,
        val y: Double,
        val velocity: Double,
        val angle: Double
    )

    private fun getShotData(isRedAlliance: Boolean): List<DataPoint> {
        return zoneDetection.getShootingZonePoints(isRedAlliance).map { point ->
            DataPoint(
                x = point.x,
                y = point.y,
                velocity = DEFAULT_VELOCITY,
                angle = DEFAULT_ANGLE
            )
        }
    }

    private const val IDW_POWER = 2.0
    private const val EPSILON = 1e-6

    fun getShot(
        x: Double,
        y: Double,
        velocity: Vector,
        isRedAlliance: Boolean = PoseManager.redAlliance
    ): ShotParameters {
        val velocityOffset = if (velocity.magnitude() > EPSILON) {
            velocity.normalized().times(velocity.magnitude() * zoneProjectionLookahead)
        } else {
            Vector(0.0, 0.0)
        }

        projectedX = x + velocityOffset.elements[0]
        projectedY = y + velocityOffset.elements[1]

        val shotData = getShotData(isRedAlliance)

        val distances = shotData.map { point ->
            val dx = projectedX - point.x
            val dy = projectedY - point.y
            sqrt(dx * dx + dy * dy)
        }

        val minDistance = distances.minOrNull() ?: 0.0
        if (minDistance < EPSILON) {
            val exactPoint = shotData[distances.indexOf(minDistance)]
            return ShotParameters(exactPoint.velocity, exactPoint.angle)
        }

        val weights = distances.map { 1.0 / it.pow(IDW_POWER) }
        val totalWeight = weights.sum()

        return ShotParameters(
            velocity = shotData.zip(weights).sumOf { it.first.velocity * it.second } / totalWeight,
            angle = shotData.zip(weights).sumOf { it.first.angle * it.second } / totalWeight
        )
    }

    fun applyShot(params: ShotParameters, robot: MyRobot) {
        robot.turretHood.setTargetPosition(params.angle)
        robot.shooter.setTargetSpeed(params.velocity)
    }
}