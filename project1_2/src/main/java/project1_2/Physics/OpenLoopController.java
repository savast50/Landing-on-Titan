package project1_2.Physics;
//chimper was here
public class OpenLoopController {

    public static void main(String[] args) {
        // initial conditions (replace with actual values when we get the probe in orbit)
        // THESE ARE FAKE VALUES
        double x = 0.0;            // horizontal position (m)
        double y = 100.0;          // vertical posiiton (m) aka altitude
        double vx = 0.0;           // horizontal speed (m/s)
        double vy = -5.0;          // vertical speed (m/s)
        double theta = 0.0;        // rotation 0 = facing upright
        double omega = 0.0;        // angular velocity 0 = no rotation

        LandingModule module = new LandingModule(x, y, vx, vy, theta, omega);

        double dt = 0.1;           // time step (s)
        double totalTime = 0.0;
        int steps = 0;
        int maxSteps = 2000;

        while (module.y > 0 && steps < maxSteps) {
            // open loop
            double thrust;
            if (module.vy < -5) {
                thrust = 6.0;
            } else if (module.vy < -2) {
                thrust = 4.0;
            } else if (module.vy < -0.1) {
                thrust = 2.5;
            } else {
                thrust = 2.0;
            }

            double torque = 0.0;   // keep lander upright

            module.update(thrust, torque, dt);
            totalTime += dt;

            // print live status of descent
            System.out.printf("t=%.1fs | y=%.2f m | vy=%.2f m/s | θ=%.2f rad\n",
                    totalTime, module.y, module.vy, module.theta);

            steps++;
        }
        
        // print final state
        System.out.printf("Final state — y: %.2f, vy: %.2f, x: %.2f, vx: %.2f, θ: %.4f, ω: %.4f\n",
        module.y, module.vy, module.x, module.vx, module.theta, module.omega);

        // did we fuck up or nah
        if (steps >= maxSteps) {
            System.out.println("Simulation timed out.");
        } else if (module.hasLandedSafely()) {
            System.out.println("Landed safely.");
        } else {
            System.out.println("Crash landing.");
        }
    }
}
