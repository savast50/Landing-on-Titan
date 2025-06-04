package project1_2.Physics;

/**
  PIDController is a feedback controller that calculates control input based on
  the error between a desired setpoint and a measured value.
  It uses three components:
   - Proportional: reacts to the current error.
   - Integral: reacts to the accumulation of past errors.
   - Derivative: reacts to the rate of change of error (predicts future errors).
 */
public class PIDController {
    private double kp, ki, kd;      // PID gain constants
    private double prevError = 0;   // previous error (for derivative calculation)
    private double integral = 0;    // accumulated error (for integral calculation)

    /**
     * Constructor for PID controller.
     * @param kp Proportional gain
     * @param ki Integral gain
     * @param kd Derivative gain
     */
    public PIDController(double kp, double ki, double kd) {
        this.kp = kp;
        this.ki = ki;
        this.kd = kd;
    }

    /**
     * ipdate the control output based on the setpoint and measured value.
     * param setpoint The desired value
     * param measured The current value
     * param dt Time step since last update (in seconds)
     * return The control output (e.g. thrust or torque)
     */
    public double update(double setpoint, double measured, double dt) {
        // calculate the current error
        double error = setpoint - measured;

        // accumulate the integral term (sum of past errors)
        integral += error * dt;

        // calculate the derivative term (rate of change of error)
        double derivative = (error - prevError) / dt;

        // save current error for next derivative calculation
        prevError = error;

        // compute PID output: weighted sum of all three components
        return kp * error + ki * integral + kd * derivative;
    }
}
