package project1_2.Physics;
import java.io.IOException;

//chimper was here
public class HeuristicControllerWithWind {

 public static void main(String[] args) {

        // WIND SETTINGS
        final double WIND_CLAMP = 5.0;  // Options: 0.0, 5.0, 10.0, Double.POSITIVE_INFINITY

        final double WIND_DESENSITIZATION = 0.4; // 40% of wind used for controller input
        // initial conditions
        double x = 3000;    // horizontal position (m)
        double y = 300000;     // vertical posiiton (m) aka altitude
        double vx = 5;       // horizontal speed (m/s)
        double vy = -40;        // vertical speed (m/s)
        double theta = 0.0;  // rotation (rad)
        double omega = 0.0;   // angular velocity (rad/s)

        LandingModule module = new LandingModule(x, y, vx, vy, theta, omega);

        double dt = 0.1;       // time step (s)
        double maxTime = 30000;
        double time = 0;
        int steps = 0;
        int maxSteps = (int)(maxTime / dt);

        Wind windModel;
        try {
            windModel = new Wind(System.currentTimeMillis());
            System.out.println("Wind model loaded successfully.");
        } catch (IOException e) {
            System.out.println("Could not load wind model: " + e.getMessage());
            return;
        }
        
        while (module.y > 0 && steps < maxSteps) {
            // wind applied to horizontal motion
            double z_km = module.y / 1000.0;
            double rawWind = windModel.getWind(Math.min(z_km, 300.0), dt);
            double wind = Math.max(-WIND_CLAMP, Math.min(WIND_CLAMP, rawWind));  // apply clamping
            
            // clamp altitude
            double perceivedWind = WIND_DESENSITIZATION * wind; // desensitize wind input for the controller

            // wind application — adaptive drag effect
            double windEffect = (wind - module.vx);
            double windDragGain = 0.01 + 0.00002 * (300000 - module.y) / 1000.0;  // smooth drag gain increase
            module.vx += windEffect * windDragGain;

            double vxClamp = 50.0 - Math.min(40.0, wind / 5.0);  // more wind, tighter clamp
            if (module.y < 1000) {
                module.vx = Math.max(-2, Math.min(2, module.vx));
            } else {
                module.vx = Math.max(-vxClamp, Math.min(vxClamp, module.vx));
            }

            // titan constants
            double gravity = 1.352;
            double maxThrust = 13.52;

            // adaptive target speed, slow down as you get closer to the surface
            double desiredVY;
            if (module.y > 10000) {
                desiredVY = -Math.max(5.0, module.y / 1400.0);
            } else if (module.y > 2000) {
                desiredVY = -1.2;
            } else if (module.y > 300) {
                desiredVY = -0.4;
            } else {
                desiredVY = -0.1;
            }

            double altitude = module.y;
            double windInfluence = Math.abs(wind) / 300.0;
            double thrustGain = 1.0 + 12.0 * Math.pow(1.0 - altitude / 300000.0, 1.2) + 3.0 * windInfluence;

            // add a bump in thrust gain between ranges
            if (altitude < 40000 && altitude > 7500) {
                thrustGain *= 1.8;  // even stronger early authority this is mega needed
            } else if (altitude <= 7500 && altitude > 3000) {
                thrustGain *= 1.5;
            }

            double velocityError = desiredVY - module.vy;
            double lateralPenalty = 0.005 * Math.abs(module.vx); 
            double thrust = gravity + thrustGain * velocityError + lateralPenalty;
            thrust = Math.max(0.0, Math.min(thrust, maxThrust));

            if (module.y < 300.0) {
                desiredVY = -0.1;
                double closeKp = 12.0;
                double velocityErrorClose = desiredVY - module.vy;
                thrust = gravity + closeKp * velocityErrorClose;
                thrust = Math.max(0.0, Math.min(thrust, maxThrust));
            }

            if (module.y < 500 && Math.abs(module.vy) < 1.0) {
                thrust += 0.3;  // hold altitude more firmly
                thrust = Math.min(thrust, maxThrust);
            }

            double expectedX = module.y * (3000.0 / 300000.0); // target (0,0) from x=3000 at y=300000 EDIT AS NEEDED INITIAL CONDITION
            double xError = expectedX - module.x;
            double vxError = -module.vx;

            // horizontal correction to actually land on landing pad located at (x,y) = (0,0)
            // reduce horizontal error (x) and lateral velocity (vx) by adjusting desired angle
            
            double horizontalKp = 0.0005 + 0.0008 * (Math.min(300000, module.y) / 100000.0);
            double horizontalKd = 0.03 + 0.012 * (Math.min(300000, module.y) / 100000.0);

            if (Math.abs(module.x) > 1000) {
                horizontalKp *= 5.0;
                horizontalKd *= 4.0;
            }

            if (wind > 150) {
                horizontalKp *= 2.5;
                horizontalKd *= 2.5;
            }

            if (module.y < 10000) {
                horizontalKp *= 2.0;
                horizontalKd *= 2.0;
            }
        
            // aggressive early correction
            double earlyBoostFactor = Math.pow((300000 - module.y) / 300000.0, 1.5);  // exponent 
            double windFactor = Math.min(2.5, Math.abs(wind) / 80.0);  // wind factor
            double correctionBoost = 1.0 + 8.0 * earlyBoostFactor + 2.0 * windFactor;  // early boost

            double desiredHorizontalAccel = correctionBoost * (horizontalKp * xError + horizontalKd * vxError);

            if (module.y < 3000 && Math.abs(module.vx) > 0.4) {
                desiredHorizontalAccel += -0.4 * module.vx;
            }

            if (module.y > 100000 && Math.abs(xError) > 1500) {
                desiredHorizontalAccel += -0.002 * module.x - 0.04 * module.vx;
            }

            // aggressive final descent corrections 
            if (module.y < 500) {
                // extreme correction in final 500m - lock onto target
                desiredHorizontalAccel += -0.08 * module.x - 2.0 * module.vx;
            } else if (module.y < 1000) {
                // very aggressive correction in final 1000m
                desiredHorizontalAccel += -0.04 * module.x - 1.2 * module.vx;
            } else if (module.y < 3000) {
                // strong correction below 3000m
                desiredHorizontalAccel += -0.01 * module.x - 0.6 * module.vx;
            } else if (module.y < 7000) {
                // moderate correction below 7000m
                desiredHorizontalAccel += -0.005 * module.x - 0.3 * module.vx;
            }

            if (Math.abs(xError) > 15000) {
                desiredHorizontalAccel += Math.signum(xError) * 15.0;
            } else if (Math.abs(xError) > 10000) {
                desiredHorizontalAccel += Math.signum(xError) * 10.0;
            } else if (Math.abs(xError) > 3000) {
                desiredHorizontalAccel += Math.signum(xError) * 4.0;
            }

            // early stage correction for very high altitudes
            if (module.y > 100000 && Math.abs(xError) > 1500) {
                desiredHorizontalAccel += -0.002 * module.x - 0.04 * module.vx;
            }

            // correction for high velocity at low altitude
            if (module.y < 10000 && Math.abs(module.vx) > 1.5) {
                desiredHorizontalAccel += -0.3 * module.vx;
            }

            // high altitude early correction
            if (module.y > 150000 && Math.abs(xError) > 5000) {
                desiredHorizontalAccel += -0.0008 * module.x;
            }

            double desiredTheta;

            if (module.y < 500) {
                if (Math.abs(module.vx) < 0.3 && Math.abs(module.x) < 20 && Math.abs(module.theta) < 0.05) {
                    desiredTheta = 0.0;  // safe to stabilize upright
                } else {
                    // extreme final try to go to center behavior near ground
                    desiredHorizontalAccel += -0.15 * module.x - 3.0 * module.vx;

                    // calculate tilt
                    double windTilt = Math.max(-0.2, Math.min(0.2, -0.0012 * wind));
                    double rawTilt = Math.asin(Math.max(-1.0, Math.min(1.0, desiredHorizontalAccel / Math.max(thrust, 1e-3))));
                    desiredTheta = rawTilt + windTilt;
                }
            } else {
                // regular tilt calculation above 500m
                double windTilt = Math.max(-0.2, Math.min(0.2, -0.0012 * wind));
                double rawTilt = Math.asin(Math.max(-1.0, Math.min(1.0, desiredHorizontalAccel / Math.max(thrust, 1e-3))));
                desiredTheta = rawTilt + windTilt;
            }

            // clamp desiredTheta for safety as described in the manual
            final double maxTilt = Math.toRadians(30);  // 0.5236 rad
            desiredTheta = Math.max(-maxTilt, Math.min(maxTilt, desiredTheta));

            double kp_theta = 5.0;
            double kd_omega = 2.5;
            double torque = -kp_theta * (module.theta - desiredTheta) - kd_omega * module.omega;
            torque = Math.max(-1, Math.min(1, torque));

            // update physics
            module.update(thrust, torque, dt);

            // log every x seconds so we can track how the descent is going
            if (steps % 3000 == 0) {
                System.out.printf("t=%.1fs | y: %.2f m | vy: %.2f m/s | x: %.2f m | vx: %.2f m/s | theta: %.4f rad | omega: %.4f rad/s | wind: %.2f\n", time, module.y, module.vy, module.x, module.vx, module.theta, module.omega, wind);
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
