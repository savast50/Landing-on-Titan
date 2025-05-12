package project1_2.Physics;

import org.joml.Vector3d;
import project1_2.odesolver.RK4Solver;

import java.util.*;

public class InterceptFinder {
    private static final double MAX_SPEED = 60.0;        // km/s
    private static final double MIN_T     = 3600*24*30;  // 1 month
    private static final double MAX_T     = 3600*24*365; // 1 year
    private static final double TOL_SPEED = 0.01;        // km/s tolerance
    private static final double DT        = 3600;        // integration step

    public static void main(String[] args){
        // 1) load IC exactly as before...
        ICReader rdr = new ICReader();
        rdr.parser("project1_2/src/main/java/project1_2/Physics/IC.csv");
        List<String> names = rdr.getName();
        ArrayList<ArrayList<Double>> pos = rdr.getCoord();
        ArrayList<ArrayList<Double>> vel = rdr.getspeed();
        List<Double> mass = rdr.getmass();

        int eIdx = names.indexOf("Earth");
        int tIdx = names.indexOf("Titan");

        Vector3d rE0 = new Vector3d(pos.get(eIdx).get(0),
                pos.get(eIdx).get(1),
                pos.get(eIdx).get(2));
        Vector3d vE0 = new Vector3d(vel.get(eIdx).get(0),
                vel.get(eIdx).get(1),
                vel.get(eIdx).get(2));

        // binary‐search on flight time T
        double lo = MIN_T, hi = MAX_T, bestT = hi;
        for(int i=0; i<40; i++){
            double mid = 0.5*(lo+hi);

            // propagate Titan to t=mid
            Vector3d rTmid = propagateBody("Titan", mid, names, pos, vel, mass);

            // required probe velocity ℓineless of gravity
            Vector3d vP0 = new Vector3d(rTmid).sub(rE0).div(mid).add(vE0);
            double speed = vP0.length();

            if(speed > MAX_SPEED) {
                // too fast: need more time
                lo = mid;
            } else {
                // within limit: try faster intercept
                bestT = mid;
                hi = mid;
            }
        }

        // best estimated T and speed
        Vector3d rTbest = propagateBody("Titan", bestT, names, pos, vel, mass);
        Vector3d vPbest = new Vector3d(rTbest).sub(rE0).div(bestT).add(vE0);
        double launchSpeed = vPbest.sub(vE0, new Vector3d()).length();

        System.out.printf(
                "Intercept in T=%.1f days → launch=%.3f km/s%n",
                bestT/86400.0, launchSpeed
        );
    }

    // Propagate a single body for dt seconds under gravity with your RK4
    private static Vector3d propagateBody(
            String bodyName, double dt,
            List<String> names, ArrayList<ArrayList<Double>> pos,
            ArrayList<ArrayList<Double>> vel, List<Double> mass
    ){
        // build the state vector y0 for only the Sun+planets+Titan
        int N = names.size();
        double[] y0 = new double[N*6];
        ArrayList<Planet> bodies = new ArrayList<>();
        // load all bodies’ initial pos/vel
        for(int i=0;i<N;i++){
            bodies.add(new Planet(names.get(i),
                    new ArrayList<>(pos.get(i)),
                    new ArrayList<>(vel.get(i)),
                    mass.get(i)));
            for(int j=0;j<3;j++){
                y0[6*i+j]   = pos.get(i).get(j);
                y0[6*i+3+j] = vel.get(i).get(j);
            }
        }
        // integrate just that system for `dt`
        RK4Solver solver = new RK4Solver();
        Equations eq = new Equations(bodies);
        double[] tspan = {0.0, dt};
        @SuppressWarnings("unchecked")
        ArrayList<Double>[] traj = solver.solve(y0, tspan, DT, eq);

        // fetch final position of bodyName
        int idx = names.indexOf(bodyName);
        int base = idx*6;
        double x = traj[base+1].get(traj[0].size()-1);
        double y = traj[base+2].get(traj[0].size()-1);
        double z = traj[base+3].get(traj[0].size()-1);
        return new Vector3d(x,y,z);
    }
}
