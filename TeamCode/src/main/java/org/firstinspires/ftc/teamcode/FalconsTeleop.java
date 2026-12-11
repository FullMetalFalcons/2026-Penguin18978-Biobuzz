package org.firstinspires.ftc.teamcode;
import org.firstinspires.ftc.teamcode.pedro.Constants;

import com.pedropathing.follower.Follower;
import com.pedropathing.math.Pose;
import com.qualcomm.robotcore.eventloop.opmode.OpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;
import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.DcMotorEx;
import com.qualcomm.robotcore.hardware.DcMotorSimple;
import com.qualcomm.robotcore.hardware.Servo;

@TeleOp
public class FalconsTeleop extends OpMode {
    //declares variables
    Follower follower;
    Pose robotPose;
    boolean isBlueTeam;
    //Initialize motors, servos, sensors, imus, etc.
    DcMotorEx motorLF, motorRF, motorLB, motorRB, motorIntake, motorElevator, motorFlywheel;
    // TODO: Uncomment the following line if you are using servos
    //Servo claw;
    Servo servoR, servoL;
    // The following code will run as soon as "INIT" is pressed on the Driver Station

    @Override
    public void init() {
        // Creates the follower from the motors/servos/sensors in the Control Hub
        follower = Constants.create(hardwareMap);
        follower.setPose(new Pose(20, 20, 90));
        boolean isBlueTeam = false;
        // Set up drive motors
        // The names for each motor are taken from the driveConstants in the Constants file
        // TODO: Update "Constants" with the names of your drive motors from the driver station configuration file
        motorLF = (DcMotorEx) hardwareMap.dcMotor.get( "leftFront" );
        motorLB = (DcMotorEx) hardwareMap.dcMotor.get( "leftBack" );
        motorRF = (DcMotorEx) hardwareMap.dcMotor.get( "rightFront" );
        motorRB = (DcMotorEx) hardwareMap.dcMotor.get( "rightBack" );
        motorIntake = (DcMotorEx) hardwareMap.dcMotor.get ("intake");
        motorElevator = (DcMotorEx) hardwareMap.dcMotor.get ("elevate");
        motorFlywheel = (DcMotorEx) hardwareMap.dcMotor.get ("flywheel");
        // Use the following line as a template for defining new servos
        //claw = (Servo) hardwareMap.servo.get("claw");
        servoR = (Servo) hardwareMap.servo.get("rightServo");
        servoL = (Servo) hardwareMap.servo.get("leftServo");

        // Reverse certain drive motors so that positive power to all motors makes the robot move forwards
        // TODO: Update "Constants" with the proper directions of your drive motors
        motorLF.setDirection( DcMotorSimple.Direction.REVERSE);
        motorLB.setDirection(DcMotorSimple.Direction.REVERSE);
        motorRF.setDirection( DcMotorSimple.Direction.FORWARD );
        motorRB.setDirection( DcMotorSimple.Direction.FORWARD );

        // This resets the encoder values when the code is initialized
        motorLF.setMode(DcMotorEx.RunMode.STOP_AND_RESET_ENCODER);
        motorLB.setMode(DcMotorEx.RunMode.STOP_AND_RESET_ENCODER);
        motorRF.setMode(DcMotorEx.RunMode.STOP_AND_RESET_ENCODER);
        motorRB.setMode(DcMotorEx.RunMode.STOP_AND_RESET_ENCODER);
        motorIntake.setMode(DcMotorEx.RunMode.STOP_AND_RESET_ENCODER);
        motorElevator.setMode(DcMotorEx.RunMode.STOP_AND_RESET_ENCODER);
        motorFlywheel.setMode(DcMotorEx.RunMode.STOP_AND_RESET_ENCODER);

        // This makes the wheels tense up and stay in position when it is not moving, opposite is FLOAT
        motorLF.setZeroPowerBehavior(DcMotorEx.ZeroPowerBehavior.BRAKE);
        motorLB.setZeroPowerBehavior(DcMotorEx.ZeroPowerBehavior.BRAKE);
        motorRF.setZeroPowerBehavior(DcMotorEx.ZeroPowerBehavior.BRAKE);
        motorRB.setZeroPowerBehavior(DcMotorEx.ZeroPowerBehavior.BRAKE);
        motorIntake.setZeroPowerBehavior(DcMotorEx.ZeroPowerBehavior.BRAKE);
        motorElevator.setZeroPowerBehavior(DcMotorEx.ZeroPowerBehavior.BRAKE);
        motorFlywheel.setZeroPowerBehavior(DcMotorEx.ZeroPowerBehavior.BRAKE);

        // This lets you look at encoder values while the OpMode is active
        // If you have a STOP_AND_RESET_ENCODER, make sure to put this below it
        motorLF.setMode(DcMotor.RunMode.RUN_USING_ENCODER);
        motorLB.setMode(DcMotor.RunMode.RUN_USING_ENCODER);
        motorRF.setMode(DcMotor.RunMode.RUN_USING_ENCODER);
        motorRB.setMode(DcMotor.RunMode.RUN_USING_ENCODER);
        motorIntake.setMode(DcMotorEx.RunMode.STOP_AND_RESET_ENCODER);
        motorElevator.setMode(DcMotorEx.RunMode.STOP_AND_RESET_ENCODER);
        motorFlywheel.setMode(DcMotorEx.RunMode.STOP_AND_RESET_ENCODER);


    }
    //makes toggle variables
    boolean elevatorPressed = false;
    boolean intakePressed = false;
    // This code runs repeatedly until the Stop button is pressed on the Driver Station
    // Replaces the old  while(OpModeIsActive())  loop
    @Override
    public void loop() {

        // Mecanum drive code
        double powerX = 0.0;  // Desired power for strafing           (-1 to 1)
        double powerY = 0.0;  // Desired power for forward/backward   (-1 to 1)
        double powerAng = 0.0;  // Desired power for turning          (-1 to 1)

        // Set the desired powers based on joystick inputs (-1 to 1)
        powerX = gamepad1.left_stick_x;
        powerY = -gamepad1.left_stick_y;
        powerAng = -gamepad1.right_stick_x;

        // Perform vector math to determine the desired powers for each wheel
        double powerLF = powerX + powerY - powerAng;
        double powerLB = -powerX + powerY - powerAng;
        double powerRF = -powerX + powerY + powerAng;
        double powerRB = powerX + powerY + powerAng;
        double trevis = 0.0;

        // Determine the greatest wheel power and set it to max
        double max = Math.max(1.0, Math.abs(powerLF));
        max = Math.max(max, Math.abs(powerRF));
        max = Math.max(max, Math.abs(powerLB));
        max = Math.max(max, Math.abs(powerRB));

        // Scale all power variables down to a number between 0 and 1 (so that setPower will accept them)
        powerLF /= max;
        powerLB /= max;
        powerRF /= max;
        powerRB /= max;

        motorLF.setPower(powerLF);
        motorLB.setPower(powerLB);
        motorRF.setPower(powerRF);
        motorRB.setPower(powerRB);
        motorIntake.setPower(0.0);
        motorElevator.setPower(0.0);
        if(gamepad2.right_trigger >= 0.2){
            trevis = gamepad2.right_trigger;
        }
        motorFlywheel.setPower(trevis);

        //sets positions for the servos
        servoR.setPosition(1.0);
        servoL.setPosition(1.0);

        //maps controls
        if(gamepad2.right_bumper && !intakePressed){
            motorIntake.setPower(1.0);
        } else if (gamepad2.right_bumper && intakePressed) {
            motorIntake.setPower(0.0);
        }

        if(gamepad2.aWasPressed() && !elevatorPressed){
            motorElevator.setPower(1.0);
            elevatorPressed = true;
        } else if (gamepad2.aWasPressed() && elevatorPressed)
        {
            motorElevator.setPower(0.0);
            elevatorPressed = false;
        }





        // This type of boolean is a new addition to the FTC SDK
        // It will be true ONLY when the specified button changes state from not being pressed to being pressed
        //   Useful for toggle systems and as a replacement for the old (button && !lastButton) approach

        //if (gamepad1.rightBumperWasPressed()) { /* CODE */ }
        // Change Team
        if (gamepad1.backWasPressed()) {
            isBlueTeam = !isBlueTeam;
        }

        // If you want to print information to the Driver Station, use telemetry
        //telemetry
        telemetry.addData("Robot X", follower.pose().x());
        telemetry.addData("Robot Y", follower.pose().y());
        // addData() lets you give a string which is automatically followed by a ":" when printed
        //     the variable that you list after the comma will be displayed next to the label
        // update() only needs to be run once and will "push" all of the added data

        //telemetry.addData("Label", "Information");
        //update methods
        robotPose = follower.pose();
        follower.update();
        telemetry.update();


    }

    // Any additional methods go here

}