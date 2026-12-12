package org.firstinspires.ftc.teamcode;

import com.qualcomm.robotcore.eventloop.opmode.OpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;

import com.pedropathing.follower.Follower;
import com.pedropathing.math.Pose;
import com.qualcomm.robotcore.eventloop.opmode.OpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;
import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.DcMotorEx;
import com.qualcomm.robotcore.hardware.DcMotorSimple;

import org.firstinspires.ftc.teamcode.pedro.Constants;


@TeleOp(name="TeleOp")
public class PenguinsTeleOp extends OpMode {
    Follower follower;
    Pose robotPose;
    boolean isBlueTeam;
    double trevis;
    static boolean flywheelPressed = false;
    static boolean intakePressed = false;
    DcMotorEx motorIntake, motorElevator, motorFlywheel;
    @Override
    public void init() {
        // Creates the follower from the motors/servos/sensors in the Control Hub
        follower = Constants.create(hardwareMap);
        follower.setPose(new Pose(20, 20, 90));
        isBlueTeam = false;
        trevis = 0.0;
        motorIntake = (DcMotorEx) hardwareMap.dcMotor.get ("intake");
        motorElevator = (DcMotorEx) hardwareMap.dcMotor.get ("elevate");
        motorFlywheel = (DcMotorEx) hardwareMap.dcMotor.get ("flywheel");

        motorIntake.setDirection( DcMotorSimple.Direction.FORWARD );
        motorElevator.setDirection( DcMotorSimple.Direction.FORWARD );
        motorFlywheel.setDirection( DcMotorSimple.Direction.FORWARD );

        motorIntake.setZeroPowerBehavior(DcMotorEx.ZeroPowerBehavior.BRAKE);
        motorElevator.setZeroPowerBehavior(DcMotorEx.ZeroPowerBehavior.BRAKE);
        motorFlywheel.setZeroPowerBehavior(DcMotorEx.ZeroPowerBehavior.BRAKE);

        motorIntake.setMode(DcMotor.RunMode.RUN_USING_ENCODER);
        motorElevator.setMode(DcMotor.RunMode.RUN_USING_ENCODER);
        motorFlywheel.setMode(DcMotor.RunMode.RUN_USING_ENCODER);

        motorIntake.setMode(DcMotorEx.RunMode.STOP_AND_RESET_ENCODER);
        motorElevator.setMode(DcMotorEx.RunMode.STOP_AND_RESET_ENCODER);
        motorFlywheel.setMode(DcMotorEx.RunMode.STOP_AND_RESET_ENCODER);


    }

    @Override
    public void loop() {
        // Drive Code
        follower.manual(
                -gamepad1.left_stick_y, // Forward / Backwards
                gamepad1.left_stick_x, // Lateral Movement
                gamepad1.right_stick_x // Turn
        );

        // Change Team
        if (gamepad1.backWasPressed()) {
            isBlueTeam = !isBlueTeam;
        }

        motorIntake.setPower(0.0);
        motorElevator.setPower(0.0);

        //maps controls
        if (gamepad2.right_bumper) {
            intakePressed = true;
        }
        else {
            intakePressed = false;
        }

        if(gamepad2.right_trigger >= 0.2){
            flywheelPressed = true;
        }
        else {
            flywheelPressed = false;
        }

        if(flywheelPressed) {
            trevis = gamepad2.right_trigger;
            motorFlywheel.setPower(trevis);
        }
        else {
            motorFlywheel.setPower(0.0);
        }

        // UPDATE
        if (intakePressed) {
            motorIntake.setPower(1.0);
            motorElevator.setPower(1.0);
        }
        else {
            motorElevator.setPower(0.0);
            motorIntake.setPower(0.0);
        }


        telemetry.addData("Robot X", follower.pose().x());
        telemetry.addData("Robot Y", follower.pose().y());

        // Update the pose object and have the follower update
        robotPose = follower.pose();
        follower.update();
        telemetry.update();


    }
}