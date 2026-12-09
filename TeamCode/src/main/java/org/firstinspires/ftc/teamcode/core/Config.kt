package org.firstinspires.ftc.teamcode.core

enum class Config(val deviceName: String) {
    // Drivetrain
    frontRight("frontRightMotor"),
    backRight("backRightMotor"),
    frontLeft("frontLeftMotor"),
    backLeft("backLeftMotor"),
    // Motors
    indexer("indexerMotor"),
    intake("intakeMotor"),
    // Servo
    flowerUnloader1("flowerUnloader1Servo"),
    flowerUnloader2("flowerUnloader2Servo"),
    indexerServo("indexerServo"),
    // Turret
    launcher("launchMotor"),
    hood("hoodServo"),
    //Odometry
    pinpoint("pinpoint"),
    // Sensor

    // Cam
    Cam("huskylens"),
}