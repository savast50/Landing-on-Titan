package project1_2.Physics;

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
        Spacecraft spacecraft = new Spacecraft(planets, 3 * minute, position.get(names.size()-1), speed.get(names.size()-1));
        double[] v0 = new double[block];
        for(int i = 0; i< block/2; i++){
            v0[i] = position.get(names.size()-1).get(i);
            v0[i+ block/2] = speed.get(names.size()-1).get(i);
        }

        //RK4Solver solver = new RK4Solver();
        EulerSolver solver = new EulerSolver();
        //HeunSolver solver = new HeunSolver();
        double[] t_span = {0.0, 1 * years};
        ArrayList<Double>[] traj = solver.solve(y, t_span, 3 * minute, new Equations(planets));
        //System.out.println(planets.get(0).getTraj());

        // 4) optimization
        double[] v = spacecraft.optimization(v0, 0.1,0.9,0.999,2875);
        for(int i = 0; i<6; i++){
            System.out.println("v: " + v[i]);
        }
        
    }
    
    public Spacecraft(ArrayList<Planet> planets, double step, ArrayList<Double> coord, ArrayList<Double> speed){
        super(planets);
        this.planets = planets;
        this.step = step;
        this.coord = coord;
        this.speed = speed;
        this.traj.add(coord);
    }

    public double[] optimization(double[] v0, double eta, double beta1, double beta2, double limit){ //eta is the learning rate  beta1 and beta2 are the 2 parameter for adam
        double cost = cost(v0);
        double[] v = v0.clone(); //vector of the spacecraft
        double[] gradient = v0.clone();
        double[] momentum = v0.clone();
        double[] RMS = v0.clone();
        double momentumCorrection = 0.0;
        double rmsCorrection = 0.0;
        double epsilon = 1e-8;

        for(int i = 0; i<momentum.length;i++){
            momentum[i] = 0.0;
            RMS[i] = 0.0;
        }

        ArrayList<Double> earthCoord = planets.get(3).getCoord();
        ArrayList<Double> earthSpeed = planets.get(3).getspeed();
        double position = Math.sqrt(Math.pow(v[0]-earthCoord.get(0), 2) + Math.pow(v[1]-earthCoord.get(1), 2) + Math.pow(v[2]-earthCoord.get(2), 2));
        double speed = Math.sqrt(Math.pow(v[3]-earthSpeed.get(0), 2) + Math.pow(v[4]-earthSpeed.get(1), 2) + Math.pow(v[5]-earthSpeed.get(2), 2));
         

        for(int t = 1; cost>limit; t++) {
            System.out.println("\n Cost at " + t + ": " + cost + "\n");
            gradient = Gradient(v, cost);
            //for(int i = 0; i<gradient.length;i++)
            //System.out.println(gradient[i]);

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
            speed = Math.sqrt(Math.pow(v[3]-earthSpeed.get(0), 2) + Math.pow(v[4]-earthSpeed.get(1), 2) + Math.pow(v[5]-earthSpeed.get(2), 2));
            if (speed > 60) {
                for(int j = 3; j<6; j++){
                    v[j] = 60*((v[j] - earthSpeed.get(j-3))/speed)+earthSpeed.get(j-3);
                }
            }
            position = Math.sqrt( Math.pow(v[0]-earthCoord.get(0), 2) + Math.pow(v[1]-earthCoord.get(1), 2) + Math.pow(v[2]-earthCoord.get(2), 2));
            if (position != 6370) {
                for(int i = 0; i<3; i++){
                    v[i] = 6370*((v[i] - earthCoord.get(i))/position)+earthCoord.get(i);
                }
            }
            cost = cost(v);

            // for(int i = 0; i<v0.length/2;i++){
            //     //  System.out.println("Coord " + i + ":" + (v[i]-earthCoord.get(i)));
            //     //  System.out.println("Speed " + i + ":" + (v[i+v0.length/2]-earthSpeed.get(i)) );
            // }
        }
        System.out.println("cost fianl: " + cost);
        return v;
    }

    public double[] Gradient(double[] v0, double cost){
        double[] grad = v0.clone();
        double[] tmp = v0.clone();
        double h = 0.0001;
        double c = 0.0;  

        for(int i = 0 ; i<grad.length; i++){
            tmp[i] += h;
            c = cost(tmp); 
            grad[i] = (c - cost)/h;
            tmp[i] -= h;
        }
        return grad;
    }

    private double cost(double[] v0){ // calculate ||x - x_titant||
        double cost = 0.0;
        double min = 1e12;

        double years = 3600 * 24 * 365;
        double[] t_span = {0.0, 1 * years};
        ArrayList<Double> init = traj.get(0);
        this.traj = new ArrayList<>();
        this.traj.add(init);
        ArrayList<Double>[] traj = solver.solve(v0, t_span, this.step, this);
        int length = traj[0].size();
        ArrayList<ArrayList<Double>> titanTraj = planets.get(8).getTraj();
        
        //System.out.println(planets.get(8).getName());
        for(int j = length-1; j>0; j--){
            cost = 0.0;
            for(int i = 1 ; i<4; i++){
                double dl = traj[i].get(j) - titanTraj.get(j).get(i-1);
                cost += dl*dl;
            }
            cost = Math.sqrt(cost);
            //System.out.println("cost " + cost + " j " + j);
            if (cost>min) {
                //System.out.println("j: " + j);
                //  for(int k = 1; k<4;k++){
                //      System.out.println("coord probe: " + traj[k].get(j));
                //      System.out.println("coord titan: " + titanTraj.get(j).get(k-1));
                //  }
                break;
            }
            min = cost;

        }
        return min;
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
    }
}
