package org.firstinspires.ftc.teamcode.opmodes.auto

import com.pedropathing.api.Paths.*
import com.pedropathing.api.Paths
import com.pedropathing.api.PoseFactory
import com.pedropathing.follower.Follower
import com.pedropathing.math.Pose
import com.pedropathing.paths.Path
import com.pedropathing.ivy.Command
import com.pedropathing.ivy.Scheduler
import com.pedropathing.ivy.Scheduler.schedule
import com.pedropathing.ivy.commands.Commands.*
import com.pedropathing.ivy.groups.Groups.sequential
import com.pedropathing.ivy.pedro.PedroCommands.follow
import com.qualcomm.robotcore.eventloop.opmode.Autonomous
import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode
import com.pedropathing.paths.interpolator.Interpolator
import dev.nextftc.hardware.RobotController
import dev.nextftc.robot.opmode.NextAutonomous
import dev.nextftc.robot.opmode.NextOpMode
import org.firstinspires.ftc.teamcode.MyRobot
import org.firstinspires.ftc.teamcode.core.PoseManager
import org.firstinspires.ftc.teamcode.opmodes.OpModeStorage
import org.firstinspires.ftc.teamcode.pedro.Constants


@NextAutonomous("BlueAuto","Auto","MainTeleOp")
class BlueAuto(val robot: MyRobot) : NextOpMode(robot) {
    private var _follower: Follower? = null
    private val p: PoseFactory = PoseFactory.degrees()

    private val startPose: Pose? = p.of(84.0, 136.0, 270.0)
    val follower: Follower
        get() {
            if (_follower == null) {
                _follower = Constants.create(RobotController.hardwareMap)
            }
            return _follower!!
        }

    fun autoRoutine(): Command = sequential(
    )

    override fun disabledPeriodic() {
        PoseManager.redAlliance = false
        follower.setPose(startPose)
        follower.update()
    }

    override fun start() {
        Scheduler.reset()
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


        override fun end() {
            OpModeStorage.autonomousEndPose = follower.pose() //saves your position in that file
        }

    }