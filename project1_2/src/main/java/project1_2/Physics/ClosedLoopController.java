package project1_2.Physics;

public class ClosedLoopController {

    private PIDController pidPosX;    // PID for horizontal position (x)
    private PIDController pidVx;      // PID for horizontal velocity (vx)
    private PIDController pidVy;      // PID for vertical velocity (vy)
    private PIDController pidTheta;   // PID for angle theta

    // Titan constants
    private static final double g = 1.352;       // gravity m/s^2
    private static final double umax = 10 * g;   // max thrust acceleration
    private static final double vmax = 1.0;      // max torque (rad/s^2)

    public ClosedLoopController() {
        // Tune these PID gains as needed
        pidPosX = new PIDController(0.01, 0.0, 0.02);    // horizontal position control
        pidVx = new PIDController(0.5, 0.0, 0.1);        // horizontal velocity control
        pidVy = new PIDController(2.0, 0.005, 0.5);    // vertical velocity control

        pidTheta = new PIDController(20.0, 0.5, 5.0); // angle control
    }

    /**
     * Update the landing module control inputs based on current state.
     */
    public void update(LandingModule module, double dt) {
        // targets for safe landing
        double targetX = 0.0;
        double targetVy = -0.05;

        // target horizontal velocity comes from position PID to reduce horizontal error
        double targetVx = pidPosX.update(targetX, module.x, dt);
        targetVx = clamp(targetVx, -1.0, 1.0);  // optional clamp to reasonable range

        // compute desired accelerations from velocity PID loops
        double accX = pidVx.update(targetVx, module.vx, dt);
        double accY = pidVy.update(targetVy, module.vy, dt) + g;  // add gravity compensation

        // compute total thrust magnitude needed
        double u = Math.sqrt(accX * accX + accY * accY);
        u = clamp(u, 0, umax);

        // compute desired thrust angle from accX and accY (arcsin safely)
        double thetaDesired = 0.0;
        if (u > 1e-6) {
            thetaDesired = Math.asin(clamp(accX / u, -1.0, 1.0));
        }

        // compute torque command from angle error
        double torque = clamp(pidTheta.update(thetaDesired, module.theta, dt), -vmax, vmax);

        // apply controls
        module.update(u, torque, dt);
    }

    // clamps it, ensures value is within [min, max]
    private static double clamp(double val, double min, double max) {
        return Math.max(min, Math.min(max, val));
    }

   //TESTING METHOD
    public static void main(String[] args) {
        // Example initial state - replace with actual orbital entry data
        double x = 50.0;              // horizontal position (m)
        double y = 130.0;            // vertical position (m)
        double vx = 0.5;             // horizontal velocity (m/s)
        double vy = 0;            // vertical velocity (m/s)
        double theta = 0.20;          // rotation (rad)
        double omega = 0.02;         // angular velocity (rad/s)

        LandingModule module = new LandingModule(x, y, vx, vy, theta, omega);
        ClosedLoopController controller = new ClosedLoopController();

        double dt = 0.1;             // timestep (s)
        double time = 0.0;
        double maxTime = 7000;      // max simulation time (s)

        // run simulation loop until module lands or time runs out
        while (module.y > 0 && time < maxTime) {
            controller.update(module, dt);

            System.out.printf("t=%.1fs | y=%.2f | vy=%.2f | x=%.2f | vx=%.2f | θ=%.3f | ω=%.3f\n",
                    time, module.y, module.vy, module.x, module.vx, module.theta, module.omega);

            time += dt;
        }

        // print final status
        System.out.printf("Final state — y: %.2f, vy: %.2f, x: %.2f, vx: %.2f, θ: %.4f, ω: %.4f\n",
                module.y, module.vy, module.x, module.vx, module.theta, module.omega);

        if (module.hasLandedSafely()) {
            System.out.println("Landed safely.");
        } else {
            System.out.println("Landing failed or timed out.");
        }
    }
}
    