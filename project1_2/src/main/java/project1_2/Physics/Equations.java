package project1_2.Physics;

import java.io.File;
import java.util.*;

import project1_2.odesolver.EulerSolver;
import project1_2.odesolver.RK4Solver;


public class Equations {
    private ArrayList<Planet> planets = new ArrayList<>();
    public static void main(String[] args) {
        // 1) Load initial conditions
        String FileName = "project1_2\\src\\main\\java\\project1_2\\Physics\\IC.csv";
        ICReader file = new ICReader();
        file.parser(FileName);

        ArrayList<String> names               = file.getName();
        ArrayList<ArrayList<Double>> position = file.getCoord();
        ArrayList<ArrayList<Double>> speed    = file.getspeed();
        ArrayList<Double> mass                = file.getmass();

        // 2) Build the state vector y
        ArrayList<Planet> planets = new ArrayList<>();
        int block = position.get(0).size() * 2;
        double[] y = new double[names.size() * block];
        for (int i = 0; i < names.size(); i++) {
            planets.add(new Planet(names.get(i), position.get(i), speed.get(i), mass.get(i)));
            for (int j = 0; j < block/2; j++) {
                y[block * i + j]           = position.get(i).get(j);
                y[block * i + block/2 + j] = speed.get(i).get(j);
            }
        }

        // 3) Solve with RK4
        double years = 3600 * 24 * 365;
        double minute = 60;
        //RK4Solver solver = new RK4Solver();
        EulerSolver solver = new EulerSolver();
        //HeunSolver solver = new HeunSolver();
        double[] t_span = {0.0, 1 * years};
        ArrayList<Double>[] traj = solver.solve(y, t_span, 3 * minute, new Equations(planets));

        // 4) Debug output for trajectory size
        System.out.println("traj.length = " + traj.length);
        if (traj.length > 0) {
            System.out.println("steps (traj[0].size) = " + traj[0].size());
        }

        // 5) Write out the CSV once, after solve
        String out = "rk4_output.csv";
        System.out.println("Working dir = " + System.getProperty("user.dir"));
        System.out.println("Writing CSV to " + new File(out).getAbsolutePath());

        CSVwriter writer = new CSVwriter();
        writer.write(traj, out, names);
        System.out.println("CSV written");
    }
    /**
    * Creat the object equation.
    * @param planets all the planets of the solar system
  */
    public Equations(ArrayList<Planet> planets) {
        this.planets = planets;
    }

    /** RK4 derivative function: no more file I/O here! 
     * @param t the t_span that we have
     * @param y the y vector of the current value
     * @return ydot the system of equation
    */
    public double[] f(double t, double[] y) {
        double[] ydot = y.clone();
        for (int i = 0; i < planets.size(); i++) {
            Planet p = planets.get(i);
            ArrayList<Double> k = p.yDot(planets);
            for (int j = 0; j < k.size(); j++) {
                ydot[k.size() * i + j] = k.get(j);
            }
        }
        return ydot;
    }

    /** Update internal Planet objects from the flat state vector y 
     * @param y the vector y with the current value
    */
    public void updatePos(double[] y) {
        int block = y.length / planets.size();
        for (int i = 0; i < planets.size(); i++) {
            ArrayList<Double> pos = new ArrayList<>();
            ArrayList<Double> vel = new ArrayList<>();
            for (int j = 0; j < block/2; j++) {
                pos.add(y[block * i + j]);
                vel.add(y[block * i + block/2 + j]);
            }
            planets.get(i).setCoord(pos);
            planets.get(i).setspeed(vel);
        }
    }
}
