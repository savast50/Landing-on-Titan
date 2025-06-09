package project1_2.Physics;
//chimper was here
public class HeuristicController {
/* ok so this shit started as an open controller but i wanted to 
make it work for any entry point like hanno said, but as i was 
trying to do that i made it a closed loop without realising, i 
realised only when i was done because i was so focused on fixing 
every fucking bug that arose.

i dont think its a problem since project requirement says achieve 
successful landing with at least one controller, and now we have 
two (closed loop) controllers that achieve successful landing, 
this one being a heuristic controller and other one being a 
proper PID one.

we can rename this controller after we talk about it in meeting
 */ 
    public static void main(String[] args) {
        // initial conditions, works for any value tested and working
        double x = -9800.0;    // horizontal position (m)
        double y = 500000;     // vertical posiiton (m) aka altitude
        double vx = -20;       // horizontal speed (m/s)
        double vy = 50;        // vertical speed (m/s)
        double theta = -10.0;  // rotation (rad)
        double omega = 20.0;   // angular velocity (rad/s)

        LandingModule module = new LandingModule(x, y, vx, vy, theta, omega);

        double dt = 0.1;       // time step (s)
        double maxTime = 30000;
        double time = 0;
        int steps = 0;
        int maxSteps = (int)(maxTime / dt);
        
        while (module.y > 0 && steps < maxSteps) {

            // titan constants
            double gravity = 1.352;
            double maxThrust = 13.52;

            // adaptive target speed, slow down as you get closer to the surface
            double desiredVY = -1.0 * Math.max(0.1, module.y / 2000.0); // descent faster

            // start slowing down if below 10000 m
            double startSlowHeight = 10000.0;

            // stronger corrections as we get closer
            double altitudeRatio = Math.max(0.05, Math.min(1.0, module.y / startSlowHeight));

            // gain scales with height, less aggressive higher up
            double kP = 2.0 / altitudeRatio;

            // thrust
            double velocityError = desiredVY - module.vy;
            double thrust = gravity + kP * velocityError;

            // clamp thrust
            thrust = Math.max(0.0, Math.min(thrust, maxThrust));

            // final descent thrust handling
            double minThrustAltitude = 300.0;
            if (module.y < minThrustAltitude) {
                // smooth descent near the surface
                desiredVY = -0.1; // target velocity according to the manual

                double closeKp = 8.0;
                double velocityErrorClose = desiredVY - module.vy;
                thrust = gravity + closeKp * velocityErrorClose;

                // clamp thrust as per manual
                thrust = Math.max(0.0, Math.min(thrust, maxThrust));
            }

            // horizontal correction to actually land on landing pad located at (x,y) = (0,0)
            // reduce horizontal error (x) and lateral velocity (vx) by adjusting desired angle

            double horizontalKp = 0.0005;   // proportional gain for position (x)
            double horizontalKd = 0.02;     // derivative gain for velocity (vx)

            // reduce both position and velocity errors
            double xError = -module.x;           // want x as close as possible to zero
            double vxError = -module.vx;         // want vx as close as possible to zero

            double desiredHorizontalAccel = horizontalKp * xError + horizontalKd * vxError;

            // turn desired horizontal acceleration into desired tilt
            double desiredTheta = Math.asin(Math.max(-1.0, Math.min(1.0, desiredHorizontalAccel / Math.max(thrust, 1e-3))));

            // clamp desiredTheta for safety
            desiredTheta = Math.max(-0.2, Math.min(0.2, desiredTheta));

            double kp_theta = 5.0;
            double kd_omega = 2.5;
            double torque = -kp_theta * (module.theta - desiredTheta) - kd_omega * module.omega;
            torque = Math.max(-1, Math.min(1, torque));

            // update physics
            module.update(thrust, torque, dt);

            // log every 5 seconds so we can track how the descent is going
            if (steps % 50 == 0) {
                System.out.printf("t=%.1fs | y: %.2f m | vy: %.2f m/s| x: %.2f m | vx: %.2f m/s | theta: %.4f rad | omega: %.4f rad/s\n",
                    time, module.y, module.vy, module.x, module.vx, module.theta, module.omega);
            }
            steps++;
            time += dt;
        }
        
        // print final state
        System.out.printf("Final state: \ntotal time: %.1fs | y: %.2f m | vy: %.2f m/s| x: %.2f m | vx: %.2f m/s | theta: %.4f rad | omega: %.4f rad/s\n",
        time, module.y, module.vy, module.x, module.vx, module.theta, module.omega);

        // did we fuck up or nah
        if (time >= maxTime) {
            System.out.println("Simulation timed out.");
        } else if (module.hasLandedSafely()) {
            System.out.println("Landed safely.");
        } else {
            System.out.println("Crash landing.");
        }
    }
}
