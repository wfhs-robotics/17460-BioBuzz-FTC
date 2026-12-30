package org.firstinspires.ftc.teamcode.opmodes.auto

import com.pedropathing.api.Paths.line
import com.pedropathing.api.PoseFactory
import com.pedropathing.follower.Follower
import com.pedropathing.paths.Path
import com.pedropathing.ivy.Command
import com.pedropathing.ivy.Scheduler
import com.pedropathing.ivy.Scheduler.schedule
import com.pedropathing.ivy.commands.Commands.waitMs
import com.pedropathing.ivy.commands.Commands.waitUntil
import com.pedropathing.ivy.groups.Groups.parallel
import com.pedropathing.ivy.groups.Groups.race
import com.pedropathing.ivy.groups.Groups.sequential
import com.pedropathing.ivy.pedro.PedroCommands.follow
import dev.nextftc.hardware.RobotController
import dev.nextftc.robot.opmode.NextAutonomous
import dev.nextftc.robot.opmode.NextOpMode
import org.firstinspires.ftc.teamcode.MyRobot
import org.firstinspires.ftc.teamcode.core.AutoSettings
import org.firstinspires.ftc.teamcode.core.HoodSettings
import org.firstinspires.ftc.teamcode.core.PoseManager
import org.firstinspires.ftc.teamcode.opmodes.OpModeStorage
import org.firstinspires.ftc.teamcode.pedro.Constants
import org.firstinspires.ftc.teamcode.utils.headingText
import org.firstinspires.ftc.teamcode.utils.panelFor

@NextAutonomous("FarBlueAuto", "Auto", "MainTeleOp")
class FarBlueAuto(val robot: MyRobot) : NextOpMode(robot) {
    private var _follower: Follower? = null
    private val poseFactory = PoseFactory.degrees()
    private val panel = panelFor(telemetry)

    // Poses
    private val start = poseFactory.of(84.0, 133.5, 270.0)
    private val startShootPose = poseFactory.of(84.0, 130.0, 270.0)
    private val startIntakePose = poseFactory.of(90.0, 133.0, 0.0)
    private val endIntakePose = poseFactory.of(127.5, 133.0, 0.0)
    private val startCrossPose = poseFactory.of(117.0, 127.0, 0.0)
    // Already facing the final shot, so the robot doesn't have to spin around on the way to it
    private val endCrossPose = poseFactory.of(117.0, 32.0, 90.0)
    private val oppositePose = poseFactory.of(82.0, 32.0, 90.0)
    private val endShootPose = poseFactory.of(82.0, 9.0, 90.0)
    private val parkPose = poseFactory.of(127.0, 48.0, 90.0)

    val follower: Follower
        get() {
            if (_follower == null) {
                _follower = Constants.create(RobotController.hardwareMap)
            }
            return _follower!!
        }

    // Path definitions
    fun startShootPath(): Path = line(start, startShootPose).linear(start, startShootPose)
    fun startIntakePath(): Path = line(startShootPose, startIntakePose).constant(startIntakePose)
    fun endIntakePath(): Path = line(startIntakePose, endIntakePose).constant(endIntakePose)
    fun startCrossPath(): Path = line(endIntakePose, startCrossPose).constant(startCrossPose)
    fun endCrossPath(): Path = line(startCrossPose, endCrossPose).constant(endCrossPose)
    fun oppositePath(): Path = line(endCrossPose, oppositePose).constant(oppositePose)
    fun endShootPath(): Path = line(oppositePose, endShootPose).constant(endShootPose)
    fun oppositePath2(): Path = line(endShootPose, oppositePose).tangent()
    fun endCrossPath2(): Path = line(oppositePose, endCrossPose).tangent()
    fun parkPath(): Path = line(endCrossPose, parkPose).constant(parkPose)

    // Shoot Routine
    val shootRoutine: Command = sequential(
        robot.turretHood.toAngle(HoodSettings.autoAngle),
        robot.shooter.shoot(),
        race(waitUntil { robot.shooter.atSpeed }, waitMs(AutoSettings.spinUpTimeoutMs)),

        // Open gate AND run indexer AND run intake together to feed balls
        parallel(
            robot.gate.open(),
            robot.indexer.feed(),
            robot.intake.intake()
        ),
        waitMs(AutoSettings.feedMs),         // Fire balls

        // Stop feeding, intake, gate, and shooter
        parallel(
            robot.indexer.stop(),
            robot.intake.stop(),
            robot.gate.close(),
            robot.shooter.stop()
        )
    )

    // Main Autonomous Sequence
    fun autoRoutine(): Command = sequential(
        // 1. Move to initial shooting pose while prepping shooter & hood
        follow(follower, startShootPath()),
        // 2. Fire initial balls
        shootRoutine,
        // 3. Move to intake start pose
        follow(follower, startIntakePath()),
        // 4. Drive intake path while running intake
        robot.intake.intake(),
        follow(follower, endIntakePath()),
        robot.intake.stop(),
        // 5. Navigate cross paths
        follow(follower, startCrossPath()),
        follow(follower, endCrossPath()),
        follow(follower, oppositePath()),
        // 6. Drive to final shoot position & fire
        parallel(
            follow(follower, endShootPath()),
            robot.shooter.shoot(),
            robot.turretHood.toAngle(HoodSettings.autoAngle)
        ),
        shootRoutine,
        // 7. Drive back out the way we came, then park
        follow(follower, oppositePath2()),
        follow(follower, endCrossPath2()),
        follow(follower, parkPath())
    )

    override fun disabledPeriodic() {
        PoseManager.redAlliance = false
        follower.setPose(start)
        follower.update()
    }

    override fun start() {
        Scheduler.reset()
        OpModeStorage.autonomousEndPose = start
        RobotController.hardwareEventLoop.poll()
        robot.gate.close().schedule()
        robot.flowerUnloader.lift().schedule()
        schedule(autoRoutine())
    }

    override fun periodic() {
        follower.update() // NextFTC runs the command scheduler after each periodic()
        OpModeStorage.saveAutoPose(follower.pose())

        panel.addData("x", follower.pose().x())
        panel.addData("y", follower.pose().y())
        panel.addData("heading", headingText(follower.pose()))

        if (follower.currentPath() != null) {
            panel.addData("Current path distance remaining", follower.distanceToEndpoint())
            panel.addData("Path number", follower.pathIndex())
        }
        panel.update()
    }

    override fun end() {
        // The robot object outlives this OpMode, so without this the shooter still counts as running
        robot.shooter.stop().schedule()
    }
}