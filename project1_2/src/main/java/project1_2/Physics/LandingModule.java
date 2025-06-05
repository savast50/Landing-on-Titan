package project1_2.Physics;
//chimper was here
public class LandingModule {
    // variables
    public double x, y;      // position (m)
    public double vx, vy;    // velocity (m/s)
    public double theta;     // rotation (rad)
    public double omega;     // angular velocity (rad/s)

    // constants
    private static final double GRAVITY = 1.352;   // titan gravity (m/s^2)
    private static final double MAX_THRUST = 10 * GRAVITY;  // max acceleration

    public LandingModule(double x, double y, double vx, double vy, double theta, double omega) {
        this.x = x;
        this.y = y;
        this.vx = vx;
        this.vy = vy;
        this.theta = theta;
        this.omega = omega;
    }

    public void update(double thrust, double torque, double dt) {
    thrust = Math.min(thrust, MAX_THRUST);

    // motion eqs
    double ax = thrust * Math.sin(theta);
    double ay = thrust * Math.cos(theta) - GRAVITY;
    double alpha = torque;  // angular acceleration

    // integration
    vx += ax * dt;
    vy += ay * dt;
    x += vx * dt;
    y += vy * dt;

    omega += alpha * dt;
    theta += omega * dt;

    // clamp to ground if below surface
    if (y < 0.0) {
        y = 0.0;

        // cancel vertical velocity if its within safe range
        if (Math.abs(vy) <= 0.1) {
            vy = 0.0;
        }
    }
}

    // is lander within safety tolerances as per the manual
    public boolean hasLandedSafely() {
        return Math.abs(x) <= 0.1 &&
           Math.abs(theta % (2 * Math.PI)) <= 0.02 &&
           Math.abs(vx) <= 0.1 &&
           Math.abs(vy) <= 0.1 &&
           Math.abs(omega) <= 0.01 &&
           y == 0.0;
}

}