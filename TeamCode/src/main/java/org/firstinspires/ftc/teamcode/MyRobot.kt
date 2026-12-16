package org.firstinspires.ftc.teamcode

import com.pedropathing.follower.Follower
import dev.nextftc.hardware.RobotController
import dev.nextftc.robot.NextRobot
import org.firstinspires.ftc.teamcode.pedro.Constants
import org.firstinspires.ftc.teamcode.mechanisms.Drivetrain
import org.firstinspires.ftc.teamcode.mechanisms.HiveManager
import org.firstinspires.ftc.teamcode.mechanisms.Intake
import org.firstinspires.ftc.teamcode.mechanisms.Shooter
import org.firstinspires.ftc.teamcode.mechanisms.TurretHood
import org.firstinspires.ftc.teamcode.mechanisms.Indexer
import org.firstinspires.ftc.teamcode.mechanisms.FlowerUnloader
import org.firstinspires.ftc.teamcode.mechanisms.Gate

class MyRobot : NextRobot {
    val hiveManager by lazy { HiveManager() }
    val drivetrain by lazy { Drivetrain() }
    val intake by lazy { Intake() }
    val indexer by lazy { Indexer() }
    val turretHood by lazy { TurretHood() }
    val shooter by lazy { Shooter() }
    val flowerUnloader by lazy { FlowerUnloader() }
    val gate by lazy { Gate() }

    override val mechanisms by lazy {
        setOf(hiveManager, intake, indexer, shooter, turretHood, drivetrain, flowerUnloader, gate)
    }

    private var _follower: Follower? = null

    val follower: Follower
        get() {
            if (_follower == null) {
                _follower = Constants.create(RobotController.hardwareMap)
            }
            return _follower!!
        }

    /** Forces a fresh follower. This object outlives OpModes, but Pedro's motor setup and caches don't. */
    fun resetFollower() {
        _follower = null
    }

    fun updateFollower() {
        follower.update()
    }
}
