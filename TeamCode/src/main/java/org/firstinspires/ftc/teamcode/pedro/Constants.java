
package org.firstinspires.ftc.teamcode.pedro;

import com.pedropathing.algorithm.Foresight;
import com.pedropathing.algorithm.ForesightConfig;
import com.pedropathing.controllers.Controller;
import com.pedropathing.follower.Follower;
import com.pedropathing.math.Matrix;
import com.pedropathing.math.Vector2D;
import com.pedropathing.revhub.drivetrains.Mecanum;
import com.pedropathing.revhub.drivetrains.MecanumConfig;
import com.pedropathing.revhub.localizers.PinpointConfig;
import com.pedropathing.revhub.localizers.PinpointLocalizer;
import com.qualcomm.hardware.gobilda.GoBildaPinpointDriver;
import com.qualcomm.robotcore.hardware.DcMotorSimple;
import com.qualcomm.robotcore.hardware.HardwareMap;

public class Constants {

    public static MecanumConfig drivetrainConfig =
            new MecanumConfig(c -> {
                c.frontLeftName.set("frontLeftMotor");
                c.frontRightName.set("frontRightMotor");
                c.backLeftName.set("backLeftMotor");
                c.backRightName.set("backRightMotor");

                // Verify these using the Mecanum tuner.
                c.frontLeftDirection.set(DcMotorSimple.Direction.REVERSE);
                c.backLeftDirection.set(DcMotorSimple.Direction.REVERSE);
                c.frontRightDirection.set(DcMotorSimple.Direction.FORWARD);
                c.backRightDirection.set(DcMotorSimple.Direction.FORWARD);

                c.manualBrakeMode.set(true);
            });


    public static PinpointConfig localizerConfig =
            new PinpointConfig(c -> {
                c.name.set("pinpoint");

                // Temporary values: replace with Pinpoint tuner results.
                c.xPodOffset.set(0.5506278961662232);
                c.yPodOffset.set(-6.653840072511688);

                c.xPodDirection.set(
                        GoBildaPinpointDriver.EncoderDirection.REVERSED);
                c.yPodDirection.set(
                        GoBildaPinpointDriver.EncoderDirection.REVERSED);
            });

    public static ForesightConfig foresightConfig = new ForesightConfig(
            c -> {
                Controller primaryTranslationalForward = Controller.proportional(0.2963550619022596);
                Controller secondaryTranslationalForward = Controller.proportional(0.10949527661978914);
                Controller primaryTranslationalLateral = Controller.proportional(0.6522461292337798);
                Controller secondaryTranslationalLateral = Controller.proportional(0.24098751641432625);

                c.forwardTranslational.set(Controller.piecewise(secondaryTranslationalForward).put(2.5, primaryTranslationalForward));
                c.strafeTranslational.set(Controller.piecewise(secondaryTranslationalLateral).put(2.5, primaryTranslationalLateral));

                c.coast.set(Controller.proportionalFeedforward(0.01925113159905298));
                c.brake.set(Controller.proportionalFeedforward(0.01636346185919503));

                c.headingFeedback.set(Controller.proportional(4.3814485014781175));
                c.headingBrakeCoefficients.set(Vector2D.cartesian(0.06903681303703182, 0.004941787499266946));

                c.linearBrakeCoefficients.set(Matrix.diag(0.12577086134869392, 0.06279373796581715));
                c.quadraticBrakeCoefficients.set(Matrix.diag(1.1706257318887341E-4, 0.0017086589936612172));

                c.maxAchievableForwardVelocity.set(59.02881380556433);
                c.maxAchievableStrafeVelocity.set(47.60720438669065);
                c.naturalForwardDeceleration.set(41.59501337130688);
                c.naturalStrafeDeceleration.set(69.65954808152156);
            }
    );
    public static Follower create(HardwareMap h) {
        return new Follower(
                new PinpointLocalizer(h, localizerConfig),
                new Mecanum(h, drivetrainConfig),
                new Foresight(foresightConfig)

        );
    }
}
