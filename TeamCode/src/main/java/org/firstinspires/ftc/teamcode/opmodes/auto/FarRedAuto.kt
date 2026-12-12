package org.firstinspires.ftc.teamcode.opmodes.auto

import com.pedropathing.api.Paths.*
import com.pedropathing.api.PoseFactory
import com.pedropathing.follower.Follower
import com.pedropathing.paths.Path
import com.pedropathing.ivy.Command
import com.pedropathing.ivy.Scheduler
import com.pedropathing.ivy.Scheduler.schedule
import com.pedropathing.ivy.commands.Commands.instant
import com.pedropathing.ivy.commands.Commands.waitMs
import com.pedropathing.ivy.groups.Groups.parallel
import com.pedropathing.ivy.groups.Groups.sequential
import com.pedropathing.ivy.pedro.PedroCommands.follow
import dev.nextftc.robot.opmode.NextAutonomous
import dev.nextftc.robot.opmode.NextOpMode
import org.firstinspires.ftc.teamcode.MyRobot
import org.firstinspires.ftc.teamcode.opmodes.OpModeStorage
import org.firstinspires.ftc.teamcode.pedro.Constants
import dev.nextftc.robot.coroutine.command

@NextAutonomous("FarRedAuto","Auto","MainTeleOp")
class FarRedAuto(val robot: MyRobot) : NextOpMode(robot) {

    private lateinit var follower: Follower

    private val poseFactory = PoseFactory.degrees()

    private val start = poseFactory.of(56.0, 8.0, 90.0)
    private val path1 = poseFactory.of(55.7468, 32.5812, 90.0)
    private val park = poseFactory.of(13.0, 92.0, 90.0)
    private val point2Control1 = poseFactory.of(13.3069, 36.4624, 0.0)

    val shootRoutine = sequential(
        robot.shooter.shoot(),
        waitMs(500.0),
        parallel(robot.intake.intake(), robot.intake.intake(), robot.gate.open())
    )

    // Autonomous routine
    fun autoRoutine(): Command = sequential(
        shootRoutine,
        follow(follower, path1()),
        follow(follower, path2()))

    override fun disabledPeriodic() {
        Scheduler.reset()
        follower = Constants.create(hardwareMap)
        follower.setPose(start)
        follower.update()
    }

    override fun start() {
        schedule(autoRoutine())
    }

    override fun periodic() {
        follower.update()
        Scheduler.execute()

        telemetry.addData("x", follower.pose().x())
        telemetry.addData("y", follower.pose().y())
        telemetry.addData("heading", follower.pose().heading())

        if (follower.currentPath() != null) {
            telemetry.addData("Current path distance remaining", follower.distanceToEndpoint())
            telemetry.addData("Path number", follower.pathIndex())
        }

        telemetry.update()
    }

    fun path1(): Path = line(start, path1).linear(start, path1)

    fun path2(): Path = curve(path1, point2Control1, park).constant(park)

    override fun end(){
        OpModeStorage.autonomousEndPose = follower.pose()
    }
}
