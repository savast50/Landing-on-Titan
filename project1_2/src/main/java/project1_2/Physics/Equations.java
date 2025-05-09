package project1_2.Physics;

import java.util.*;
import org.joml.Vector3d;
import project1_2.odesolver.RK4Solver;

public class Equations {
    private ArrayList<Planet> planets;

    public static void main(String[] args) {
        // 1) Load initial conditions
        String FileName = "project1_2/src/main/java/project1_2/Physics/IC.csv";
        ICReader file = new ICReader();
        file.parser(FileName);

        ArrayList<String> names               = file.getName();
        ArrayList<ArrayList<Double>> position = file.getCoord();
        ArrayList<ArrayList<Double>> speed    = file.getspeed();
        ArrayList<Double> mass                = file.getmass();

        // 2) Build state vector with space for the probe
        int N     = names.size();
        int block = 6;  // 3 pos + 3 vel
        double[] state = new double[(N+1) * block];
        ArrayList<Planet> bodies = new ArrayList<>();

        // 2a) add planets and moons
        for (int i = 0; i < N; i++) {
            bodies.add(new Planet(names.get(i), position.get(i), speed.get(i), mass.get(i)));
            for (int j = 0; j < block/2; j++) {
                state[block*i + j]           = position.get(i).get(j);
                state[block*i + block/2 + j] = speed   .get(i).get(j);
            }
        }

        // 2b) compute Earth→Titan geometry
        int earthIdx = names.indexOf("Earth");
        int titanIdx = names.indexOf("Titan");
        Vector3d re  = new Vector3d(position.get(earthIdx).get(0),
                position.get(earthIdx).get(1),
                position.get(earthIdx).get(2));
        Vector3d ve0 = new Vector3d(speed.get(earthIdx).get(0),
                speed.get(earthIdx).get(1),
                speed.get(earthIdx).get(2));
        Vector3d rt  = new Vector3d(position.get(titanIdx).get(0),
                position.get(titanIdx).get(1),
                position.get(titanIdx).get(2));

        // unit vector Earth→Titan
        Vector3d dir0 = rt.sub(re, new Vector3d()).normalize();

        // 2c) place probe on Earth's surface (6370 km)
        Vector3d rp0 = new Vector3d(re).add(new Vector3d(dir0).mul(6370));

        // 2d) initial velocity = Earth vel + 49.710 km/s along dir0 → intercept Titan
        double injectionSpeed = 49.710;
        Vector3d vp0 = new Vector3d(ve0).add(new Vector3d(dir0).mul(injectionSpeed));

        // 2e) pack the probe into state + bodies
        bodies.add(new Planet("Probe",
                new ArrayList<>(List.of(rp0.x, rp0.y, rp0.z)),
                new ArrayList<>(List.of(vp0.x, vp0.y, vp0.z)),
                1e-10
        ));
        names.add("Probe");
        for (int j = 0; j < block/2; j++) {
            state[block*N + j]           = (j==0 ? rp0.x : j==1 ? rp0.y : rp0.z);
            state[block*N + block/2 + j] = (j==0 ? vp0.x : j==1 ? vp0.y : vp0.z);
        }

        // 3) manual integration with smooth periapsis insertion burn
        double twoYears      = 3600 * 24 * 365 * 2;
        double dt            = 3600;   // 1 h timestep
        double t             = 0.0;
        boolean burned       = false;
        double prevRadialVel = Double.POSITIVE_INFINITY;

        Equations eq     = new Equations(bodies);
        int vars         = state.length;
        int titanBase    = titanIdx * block;
        int probeBase    = N * block;

        @SuppressWarnings("unchecked")
        ArrayList<Double>[] traj = new ArrayList[vars + 1];
        for (int i = 0; i < traj.length; i++) {
            traj[i] = new ArrayList<>();
        }

        int burnSteps = 20;  // smoother burn

        while (t <= twoYears) {
            // record time + state
            traj[0].add(t);
            for (int i = 0; i < vars; i++) {
                traj[i+1].add(state[i]);
            }

            // relative pos & vel to Titan
            double rx = state[probeBase]   - state[titanBase];
            double ry = state[probeBase+1] - state[titanBase+1];
            double rz = state[probeBase+2] - state[titanBase+2];
            double vx = state[probeBase+3] - state[titanBase+3];
            double vy = state[probeBase+4] - state[titanBase+4];
            double vz = state[probeBase+5] - state[titanBase+5];

            double dist      = Math.sqrt(rx*rx + ry*ry + rz*rz);
            double radialVel = (rx*vx + ry*vy + rz*vz) / dist;

            // detect periapsis crossing
            if (!burned && prevRadialVel < 0 && radialVel > 0) {
                double muTitan = 6.6743e-20 * mass.get(titanIdx);
                double vCirc   = Math.sqrt(muTitan / dist);
                Vector3d relVel= new Vector3d(vx, vy, vz);
                double vInf    = relVel.length();
                double deltaV  = vInf - vCirc;

                // smoother burn
                double perStepDV = deltaV / burnSteps;
                for (int k = 0; k < burnSteps; k++) {
                    Vector3d unit = relVel.normalize();
                    relVel.sub(unit.mul(perStepDV));

                    // write back absolute probe velocity
                    state[probeBase+3] = relVel.x + state[titanBase+3];
                    state[probeBase+4] = relVel.y + state[titanBase+4];
                    state[probeBase+5] = relVel.z + state[titanBase+5];

                    // advance one RK4 step during burn
                    state = rk4Step(eq, t, state, dt);
                    t += dt;

                    // recompute relVel for next increment
                    vx = state[probeBase+3] - state[titanBase+3];
                    vy = state[probeBase+4] - state[titanBase+4];
                    vz = state[probeBase+5] - state[titanBase+5];
                    relVel.set(vx, vy, vz);
                }

                burned = true;
                prevRadialVel = Double.POSITIVE_INFINITY;
                continue;
            }
            prevRadialVel = radialVel;

            // normal RK4 step
            state = rk4Step(eq, t, state, dt);
            t += dt;
        }

        // 4) write trajectory CSV
        CSVwriter writer = new CSVwriter();
        writer.write(traj, "rk4_output.csv", names);
    }

    public Equations(ArrayList<Planet> planets) {
        this.planets = planets;
    }

    public double[] f(double t, double[] y) {
        updatePos(y);
        double[] ydot = new double[y.length];
        int block = y.length / planets.size();

        for (int i = 0; i < planets.size(); i++) {
            ArrayList<Double> k = planets.get(i).yDot(planets);
            for (int j = 0; j < k.size(); j++) {
                ydot[block*i + j] = k.get(j);
            }
        }
        return ydot;
    }

    private void updatePos(double[] y) {
        int block = y.length / planets.size();
        for (int i = 0; i < planets.size(); i++) {
            ArrayList<Double> pos = new ArrayList<>(), vel = new ArrayList<>();
            for (int j = 0; j < block/2; j++) {
                pos.add(y[block*i + j]);
                vel.add(y[block*i + block/2 + j]);
            }
            planets.get(i).setCoord(pos);
            planets.get(i).setspeed(vel);
        }
    }

    // RK4 single-step helper
    private static double[] rk4Step(Equations eq, double t, double[] y, double h) {
        double[] k1 = eq.f(t, y);
        double[] k2 = eq.f(t + h/2, addVec(y, multVec(k1, h/2)));
        double[] k3 = eq.f(t + h/2, addVec(y, multVec(k2, h/2)));
        double[] k4 = eq.f(t + h,   addVec(y, multVec(k3, h)));

        double[] sum = addVec(k1, k4);
        sum = addVec(sum, multVec(k2, 2.0));
        sum = addVec(sum, multVec(k3, 2.0));
        sum = multVec(sum, h/6.0);
        return addVec(y, sum);
    }

    private static double[] multVec(double[] v, double a) {
        double[] w = new double[v.length];
        for (int i = 0; i < v.length; i++) w[i] = v[i] * a;
        return w;
    }

    private static double[] addVec(double[] v1, double[] v2) {
        double[] w = new double[v1.length];
        for (int i = 0; i < v1.length; i++) w[i] = v1[i] + v2[i];
        return w;
    }
}
