package org.firstinspires.ftc.teamcode.core

import com.acmerobotics.dashboard.config.Config

// Every number here can be changed live from http://192.168.43.1:8080/dash/robot.html
// Changes are lost when the Robot Controller app restarts, so paste the good ones back here.

@Config("Shooter")
object ShooterSettings {
    @Volatile @JvmField var shootRpm = 3400.0
    @Volatile @JvmField var kS = 0.06
    @Volatile @JvmField var kV = 0.000167
    @Volatile @JvmField var kP = 0.0008
    @Volatile @JvmField var readyRpm = 100.0 // counts as up to speed when within this many RPM
}

@Config("Hood")
object HoodSettings {
    @Volatile @JvmField var teleopAngle = 15.0
    @Volatile @JvmField var autoAngle = 15.0
    @Volatile @JvmField var stepDegrees = 5.0
}

@Config("Gate")
object GateSettings {
    @Volatile @JvmField var openPos = 0.7
    @Volatile @JvmField var closePos = 0.4
}

@Config("Unloader")
object UnloaderSettings {
    @Volatile @JvmField var liftPos = 0.5
    @Volatile @JvmField var lowerPos = 0.0
    @Volatile @JvmField var zeroPos = 0.0 // Flower Unloader Test only: where A holds the servos
}

@Config("Feeding")
object FeedingSettings {
    @Volatile @JvmField var intakePower = 0.5
    @Volatile @JvmField var indexerPower = 0.5
}

@Config("Aim")
object AimSettings {
    @Volatile @JvmField var gain = 0.003 // turn power per pixel off target
    @Volatile @JvmField var minPower = 0.06 // just enough to start the robot turning
    @Volatile @JvmField var maxPower = 0.4
    @Volatile @JvmField var tolerancePx = 6.0
}

@Config("Auto")
object AutoSettings {
    @Volatile @JvmField var spinUpTimeoutMs = 2000.0 // shoots anyway after this long
    @Volatile @JvmField var feedMs = 3200.0
}

@Config("Camera")
object CameraSettings {
    @Volatile @JvmField var focalPx = 0.0 // measured distance (in) x Pixels Per Inch from Shot Tuner, 0 = not set
}
