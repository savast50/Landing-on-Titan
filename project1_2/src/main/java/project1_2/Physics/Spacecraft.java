package project1_2.Physics;

import java.io.File;
import java.util.ArrayList;

import project1_2.odesolver.EulerSolver;
import project1_2.odesolver.HeunSolver;
import project1_2.odesolver.RK4Solver;

public class Spacecraft extends Equations{
    private RK4Solver solver = new RK4Solver();
    private double step;
    private ArrayList<Double> coord = new ArrayList<>();
    private ArrayList<Double> speed = new ArrayList<>();
    private double mass = 50000.0;
    private final double G = 6.6743 * Math.pow(10, -20);
    private ArrayList<Planet> planets = new ArrayList<>();
    private ArrayList<ArrayList<Double>> traj = new ArrayList<>();
    private ArrayList<ArrayList<Double>> vel = new ArrayList<>(); 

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
        for (int i = 0; i < names.size()-1; i++) {
            
            planets.add(new Planet(names.get(i), position.get(i), speed.get(i), mass.get(i)));

            for (int j = 0; j < block/2; j++) {
                y[block * i + j]           = position.get(i).get(j);
                y[block * i + block/2 + j] = speed.get(i).get(j);
            }
        }

        // 3) Solve with RK4 + Spacecraft
        double years = 3600 * 24 * 365;
        double minute = 60;
        Spacecraft spacecraft = new Spacecraft(planets, 24 * minute, position.get(names.size()-1), speed.get(names.size()-1));
        double[] v0 = new double[block];
        for(int i = 0; i< block/2; i++){
            v0[i] = position.get(names.size()-1).get(i);
            v0[i+ block/2] = speed.get(names.size()-1).get(i);
        }

        RK4Solver solver = new RK4Solver();
        //EulerSolver solver = new EulerSolver();
        //HeunSolver solver = new HeunSolver();
        double[] t_span = {0.0, 1 * years};
        ArrayList<Double>[] traj = solver.solve(y, t_span, 24 * minute, new Equations(planets));

        // 4) optimization
        //66470-2575 for titan to earth and the idx = 3, 2875-6370 earth-titan with idx 8
        // earth-titan: 8, 2875, 6370, -147411461.30448100, -29725787.30668050, 27450.63093020, 5.30683972, -29.34993232, 0.00066938
        // titan-earth: v0, 0.00001, 0.9, 0.999, 3, 6670, 2575, 1.411407348760007E9, 1.1336502978186692E8, -5.841940760854499E7, -2.554379374789837, 6.4613001109335455, 1.6329416786329685
        //double[] v = spacecraft.optimization(v0, 0.00001, 0.9, 0.999, 3, 6670, 2575, 1.411407348760007E9, 1.1336502978186692E8, -5.841940760854499E7, -2.554379374789837, 6.4613001109335455, 1.6329416786329685);
        double[] v = spacecraft.optimization(v0, 0.0000001, 0.9, 0.999, 8, 2875, 6370, -147411461.30448100, -29725787.30668050, 27450.63093020, 5.30683972, -29.34993232, 0.00066938);
        for(int i = 0; i<6; i++){
            System.out.println("v: " + v[i]);
        }

        ArrayList<ArrayList<Double>> scTraj = spacecraft.getTraj();
        ArrayList<ArrayList<Double>> scVel = spacecraft.getVel();

        
        for(int i = 0; i<traj[0].size(); i++){
            ArrayList<Double> p = scTraj.get(i);
            ArrayList<Double> vel = scVel.get(i);
            for(int j = 0; j < block/2; j++){ 
                traj[1 + planets.size()*block + j].set(i, p.get(j));
                traj[1 + planets.size()*block + j + block/2].set(i, vel.get(j));
            }
        }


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

    
    public Spacecraft(ArrayList<Planet> planets, double step, ArrayList<Double> coord, ArrayList<Double> speed){
        super(planets);
        this.planets = planets;
        this.step = step;
        this.coord = coord;
        this.speed = speed;
        this.traj.add(coord);
        this.vel.add(speed);
    }

    public ArrayList<ArrayList<Double>> getTraj(){
        return this.traj;
    }

    public ArrayList<ArrayList<Double>> getVel(){
        return this.vel;
    }

    public double[] optimization(double[] v0, double eta, double beta1, double beta2, int idx, double limit, double start, double x, double y, double z, double vx, double vy, double vz){ //eta is the learning rate  beta1 and beta2 are the 2 parameter for adam
        double cost = cost(v0, idx);
        double[] v = v0.clone(); //vector of the spacecraft
        double[] gradient = v0.clone();
        double[] momentum = v0.clone();
        double[] RMS = v0.clone();
        double momentumCorrection = 0.0;
        double rmsCorrection = 0.0;
        double epsilon = 1e-8;
        double eta0 = eta;
        double h = 0.13;

        for(int i = 0; i<momentum.length;i++){
            momentum[i] = 0.0;
            RMS[i] = 0.0;
        }

        ArrayList<Double> condCoord = new ArrayList<>();
        condCoord.add(x);
        condCoord.add(y);
        condCoord.add(z);

        ArrayList<Double> condSpeed = new ArrayList<>();
        condSpeed.add(vx);
        condSpeed.add(vy);
        condSpeed.add(vz);

        double position = Math.sqrt(Math.pow(v[0]-condCoord.get(0), 2) + Math.pow(v[1]-condCoord.get(1), 2) + Math.pow(v[2]-condCoord.get(2), 2));
        double speed = Math.sqrt(Math.pow(v[3]-condSpeed.get(0), 2) + Math.pow(v[4]-condSpeed.get(1), 2) + Math.pow(v[5]-condSpeed.get(2), 2));
        
        for(int t = 1; cost>limit; t++) {
            h = eta;

            if (eta >= 0.001) {
                h = 0.013;
            }
            gradient = Gradient(v, cost, eta, idx);
            // for(int z = 0; z <gradient.length;z++){
            // System.out.println(gradient[z]);
            // }
            double tmp =  0.0;

            for(int i = 0; i<v.length ;i++){
                momentum[i] = beta1*momentum[i] + (1-beta1)*gradient[i];
                RMS[i] = beta2*RMS[i] + ((1-beta2)*Math.pow(gradient[i], 2));
                //System.out.println("momentum in i " + momentum[i]);
                //System.out.println("RMS in i " + RMS[i]);
                momentumCorrection = momentum[i]/(1-Math.pow(beta1, t));
                //System.out.println("momentum" + " " + momentumCorrection);
                rmsCorrection = RMS[i]/(1-Math.pow(beta2, t));
                //System.out.println("rms " + rmsCorrection);
                v[i] = v[i] - eta*(momentumCorrection/(Math.sqrt(rmsCorrection)+epsilon));
                System.out.println("v " + v[i]);
            }
            speed = Math.sqrt(Math.pow(v[3]-condSpeed.get(0), 2) + Math.pow(v[4]-condSpeed.get(1), 2) + Math.pow(v[5]-condSpeed.get(2), 2));
            //System.out.println("speed:" + speed);
            if (speed > 60) {
                for(int j = 3; j<6; j++){
                    v[j] = 60*((v[j] - condSpeed.get(j-3))/speed)+condSpeed.get(j-3);
                    //System.out.println("speed " + j + ": " +v[j]);
                }
            }
            position = Math.sqrt(Math.pow(v[0]-condCoord.get(0), 2) + Math.pow(v[1]-condCoord.get(1), 2) + Math.pow(v[2]-condCoord.get(2), 2));
            //System.out.println("position: " + position);
            if (position != start) {
                for(int i = 0; i<3; i++){
                    v[i] = start*((v[i] - condCoord.get(i))/position)+condCoord.get(i);
                    //System.out.println("position " + i + ": " + v[i]);
                }
            }
            cost = cost(v, idx);
            //eta = eta0 * Math.exp(-0.00230258509299*t); //decay factor
            System.out.println("\n Cost at " + t + ": " + cost + "\n");

            // for(int i = 0; i<v0.length/2;i++){    print for all the coord
            //     System.out.println("Coord relative " + i + ":" + (v[i]-condCoord.get(i)));
            //     System.out.println("Speed relative " + i + ":" + (v[i+v0.length/2]-condSpeed.get(i)));
            //     System.out.println("Coord cond " + i + ":" + (condCoord.get(i)));
            //     System.out.println("Speed cond " + i + ":" + (condSpeed.get(i)));
            //     System.out.println("Coord init " + i + ":" + (v[i]));
            //     System.out.println("Speed init " + i + ":" + (v[i+v0.length/2]));
            // }
        }

        System.out.println("cost fianl: " + cost);
        System.out.println(planets.get(8).getCoord());
        return v;
    }

    public double[] Gradient(double[] v0, double cost, double h, int idx){
        double[] grad = v0.clone();
        double[] tmp = v0.clone();
        h = 0.000013;
        double c = 0.0;  

        for(int i = 0 ; i<grad.length; i++){
            tmp[i] += h;
            c = cost(tmp, idx); 
            grad[i] = (c - cost)/h;
            tmp[i] -= h;
        }
        return grad;
    }

    private double cost(double[] v0, int idx){ // calculate ||x - x_titant||
        double cost = 0.0;
        double min = 1e12;

        double years = 3600 * 24 * 365;
        double[] t_span = {0.0, 1 * years};
        ArrayList<Double> init = traj.get(0);
        this.traj = new ArrayList<>();
        this.traj.add(init);
        ArrayList<Double>[] traj = solver.solve(v0, t_span, this.step, this);
        int length = traj[0].size();
        ArrayList<ArrayList<Double>> targetTraj = planets.get(idx).getTraj();
        
        for(int i = 1 ; i<4; i++){
                double dl = traj[i].get(length-1) - targetTraj.get(length-1).get(i-1);
                // System.out.println("prob coord: " + i  + " " + traj[i].get(length-1));
                // System.out.println("dl: " + i + " " + dl);
                cost += dl*dl;
            }
        cost = Math.sqrt(cost);
        //System.out.println(planets.get(8).getName());
        // for(int j = length-1; j>0; j--){
        //     cost = 0.0;
        //     for(int i = 1 ; i<4; i++){
        //         double dl = traj[i].get(j) - titanTraj.get(j).get(i-1);
        //         cost += dl*dl;
        //     }
        //     cost = Math.sqrt(cost);
        //     System.out.println("cost " + cost + " j " + j);
        //     if (cost>min) {
        //         System.out.println("j: " + j);
        //          for(int k = 1; k<4;k++){
        //              System.out.println("coord probe: " + traj[k].get(j));
        //              System.out.println("coord titan: " + titanTraj.get(j).get(k-1));
        //          }
        //         break;
        //     }
        //     min = cost;

        // }
        return cost;
    }

    public double[] f(double t, double[] y) {
        double[] ydot = y.clone();
        ArrayList<Double> forces = Forces(planets, t, step);
        for(int i = 0; i<3;i++){
            ydot[i] = y[3+i];
            ydot[i+3] = forces.get(i)/mass; 
        }
        return ydot;
    }
    public ArrayList<Double> Forces(ArrayList<Planet> planets, double t, double step) {
        ArrayList<Double> force = new ArrayList<>();
        double Fx = 0, Fy = 0, Fz = 0;
        int index = (int) (t/step);
        for (Planet p : planets) {
            ArrayList<Double> traj = p.getTraj().get(index);
            //System.out.println("Hello i'm coord" + coord.get(0) + "\n");
            //System.out.println("Hello i'm traj" + traj.get(0) + "\n");
            double dx = coord.get(0) - traj.get(0);
            double dy = coord.get(1) - traj.get(1);
            double dz = coord.get(2) - traj.get(2);
            double distCubed = Math.pow(Math.sqrt(dx*dx + dy*dy + dz*dz), 3);
            double mprod = G * this.mass * p.getmass();
                Fx += -mprod * dx / distCubed;
                Fy += -mprod * dy / distCubed;
                Fz += -mprod * dz / distCubed;
        }

        force.add(Fx);
        force.add(Fy);
        force.add(Fz);
            return force;
    }
    @Override
    public void updatePos(double[] y) {
        int block = y.length;
            ArrayList<Double> pos = new ArrayList<>();
            ArrayList<Double> vel = new ArrayList<>();
            for (int j = 0; j < block/2; j++) {
                pos.add(y[j]);
                vel.add(y[block/2 + j]);
            }
            this.speed = vel;
            this.coord = pos;
            this.traj.add(pos);
            this.vel.add(vel);
    }
}
