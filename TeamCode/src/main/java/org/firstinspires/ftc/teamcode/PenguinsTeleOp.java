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
    static boolean flywheelPressed = false;
    static boolean intakePressed = false;
    static boolean isIntakeBackwards = false;
    static boolean isFlywheelBackwards = false;
    DcMotorEx motorIntake, motorElevator, motorFlywheel;
    @Override
    public void init() {
        // Creates the follower from the motors/servos/sensors in the Control Hub
        follower = Constants.create(hardwareMap);
        follower.setPose(new Pose(20, 20, 90));
        isBlueTeam = false;

        motorIntake = (DcMotorEx) hardwareMap.dcMotor.get("intake");
        motorIntake.setDirection(DcMotorSimple.Direction.FORWARD);
        motorIntake.setZeroPowerBehavior(DcMotorEx.ZeroPowerBehavior.BRAKE);
        motorIntake.setMode(DcMotor.RunMode.STOP_AND_RESET_ENCODER);
        motorIntake.setMode(DcMotor.RunMode.RUN_USING_ENCODER);

        motorElevator = (DcMotorEx) hardwareMap.dcMotor.get("elevate");
        motorElevator.setDirection(DcMotorSimple.Direction.REVERSE);
        motorElevator.setZeroPowerBehavior(DcMotorEx.ZeroPowerBehavior.BRAKE);
        motorElevator.setMode(DcMotor.RunMode.STOP_AND_RESET_ENCODER);
        motorElevator.setMode(DcMotor.RunMode.RUN_USING_ENCODER);

        motorFlywheel = (DcMotorEx) hardwareMap.dcMotor.get("flywheel");
        motorFlywheel.setDirection(DcMotorSimple.Direction.FORWARD);
        motorFlywheel.setZeroPowerBehavior(DcMotorEx.ZeroPowerBehavior.BRAKE);
        motorFlywheel.setMode(DcMotor.RunMode.STOP_AND_RESET_ENCODER);
        motorFlywheel.setMode(DcMotor.RunMode.RUN_USING_ENCODER);




    }

    @Override
    public void loop() {
        // Drive Code
        follower.manual(
                -gamepad1.left_stick_y, // Forward / Backwards
                -gamepad1.left_stick_x, // Lateral Movement
                -gamepad1.right_stick_x // Turn
        );

        //maps controls
        if (gamepad1.right_bumper || gamepad2.right_bumper) {
            intakePressed = true;
            isIntakeBackwards = false;
        }
        else if (gamepad1.left_bumper || gamepad2.left_bumper) {
            isIntakeBackwards = true;
            intakePressed = false;
        }
        else {
            intakePressed = false;
            isIntakeBackwards = false;
        }

        if (gamepad1.right_trigger >= 0.2 || gamepad2.right_trigger >= 0.2){
            flywheelPressed = true;
            isFlywheelBackwards = false;
        }
        else if (gamepad1.left_trigger >= 0.2 || gamepad2.right_trigger >= 0.2) {
            isFlywheelBackwards = true;
            flywheelPressed = false;
        }
        else {
            flywheelPressed = false;
            isFlywheelBackwards = false;
        }


        // UPDATE
        if (intakePressed) {
            motorIntake.setPower(-1.0);
            motorElevator.setPower(-1.0);
        }
        else if (isIntakeBackwards) {
            motorIntake.setPower(1.0);
            motorElevator.setPower(1.0);
        }
        else {
            motorElevator.setPower(0.0);
            motorIntake.setPower(0.0);
        }

        if (flywheelPressed) {
            motorFlywheel.setPower(1.0);
        }
        else if (isFlywheelBackwards) {
            motorFlywheel.setPower(-0.3);
        }
        else {
            motorFlywheel.setPower(0.0);
        }


        telemetry.addData("Robot X", follower.pose().x());
        telemetry.addData("Robot Y", follower.pose().y());
        telemetry.addData("skiba", flywheelPressed);
        telemetry.addData("max", intakePressed);

        // Update the pose object and have the follower update
        robotPose = follower.pose();
        follower.update();
        telemetry.update();


    }
}