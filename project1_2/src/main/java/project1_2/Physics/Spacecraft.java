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
    private double finalTime; 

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
        Spacecraft spacecraft = new Spacecraft(planets, years, 24 * minute, position.get(names.size()-1), speed.get(names.size()-1));
        double[] v0 = new double[block];
        double[] vi = new double[block];
        int pIndex = 3;
        for(int i = 0; i< block/2; i++){
            v0[i] = position.get(names.size()-1).get(i);
            v0[i+ block/2] = speed.get(names.size()-1).get(i);
            vi[i] = position.get(pIndex).get(i);
            vi[i+ block/2] = speed.get(pIndex).get(i);
        }

        RK4Solver solver = new RK4Solver();
        //EulerSolver solver = new EulerSolver();
        //HeunSolver solver = new HeunSolver();
        double[] t_span = {0.0, 1 * years};
        ArrayList<Double>[] traj = solver.solve(y, t_span, 24 * minute, new Equations(planets));

        // 4) optimization

        //66470-2575 for titan to earth and the idx = 3, 2875-6370 earth-titan with idx 8
        //double[] v = spacecraft.optimization(v0, 0.00001, 0.000013, 0.9, 0.999, 3, 6670, 2575, vi);
        double[] v = spacecraft.optimization(v0, 0.0000001, 0.000013, 0.9, 0.999, 8, 2875, 6370, vi);
        for(int i = 0; i<6; i++){
            System.out.println("v: " + v[i]);
        }

        ArrayList<ArrayList<Double>> scTraj = spacecraft.getTraj();
        ArrayList<ArrayList<Double>> scVel = spacecraft.getVel();

        ArrayList<Double> p;
        ArrayList<Double> vel;

        for(int i = 0; i<traj[0].size(); i++){
            p = scTraj.get(i);
            vel = scVel.get(i);
            for(int j = 0; j < block/2; j++){ 
                traj[1 + planets.size()*block + j].set(i, p.get(j));
                traj[1 + planets.size()*block + j + block/2].set(i, vel.get(j));
            }
        }

        //second simulation
        //init vector y
        ArrayList<Planet> planets2 = new ArrayList<>();

        for(int i = 0; i<names.size()-1; i++){
            position.set(i, planets.get(i).getCoord());
            speed.set(i, planets.get(i).getspeed());
        }

        //prob get the coord of titan during the landing
        position.set(names.size()-1, planets.get(8).getCoord());
        speed.set(names.size()-1, planets.get(8).getspeed());

        for (int i = 0; i < names.size()-1; i++) {
            
            planets2.add(new Planet(names.get(i), position.get(i), speed.get(i), mass.get(i)));

            for (int j = 0; j < block/2; j++) {
                y[block * i + j]           = position.get(i).get(j);
                y[block * i + block/2 + j] = speed.get(i).get(j);
            }
        }
        
        //RK4 during landing
        double days = 3600 * 24;

        solver = new RK4Solver();
        //solver = new EulerSolver();
        //solver = new HeunSolver();
        
        t_span[1] = 31 * days;
        ArrayList<Double>[] traj2 = solver.solve(y, t_span, 24 * minute, new Equations(planets2));

        ArrayList<ArrayList<Double>> titanTraj = planets2.get(8).getTraj();

        for(int i = 0; i<traj2[0].size(); i++){
            for(int j = 0; j < block/2; j++){ 
                traj2[1 + planets.size()*block + j].set(i, titanTraj.get(i).get(j));
            }
        }

        //back to earth
        //Parser
        FileName = "project1_2\\src\\main\\java\\project1_2\\Physics\\IC3.csv";
        ICReader file2 = new ICReader();
        file2.parser(FileName);

        ArrayList<Double> scPosition = file2.getCoord().get(11);
        ArrayList<Double> scSpeed    = file2.getspeed().get(11);

        //vector y
        ArrayList<Planet> planets3 = new ArrayList<>();
        for(int i = 0; i<names.size()-1; i++){
            position.set(i, planets2.get(i).getCoord());
            speed.set(i, planets2.get(i).getspeed());
        }

        for (int i = 0; i < names.size()-1; i++) {
            
            planets3.add(new Planet(names.get(i), position.get(i), speed.get(i), mass.get(i)));

            for (int j = 0; j < block/2; j++) {
                y[block * i + j]           = position.get(i).get(j);
                y[block * i + block/2 + j] = speed.get(i).get(j);
            }
        }

        //RK4 + Opti
        years = 3600 * 24 * (365-31);
        Spacecraft spacecraft2 = new Spacecraft(planets3, years, 24 * minute, scPosition, scSpeed);
        pIndex = 8;
        // earase the contain of v0 and vi
        v0 = new double[block];
        vi = new double[block];
        for(int i = 0; i< block/2; i++){
            v0[i] = scPosition.get(i);
            v0[i+ block/2] = scSpeed.get(i);
            vi[i] = position.get(pIndex).get(i);
            vi[i+ block/2] = speed.get(pIndex).get(i);
        }
       
        solver = new RK4Solver();
        //solver = new EulerSolver();
        //solver = new HeunSolver();
        t_span[1] = 1 * years;
        ArrayList<Double>[] traj3 = solver.solve(y, t_span, 24 * minute, new Equations(planets3));
        double[] v2 = spacecraft2.optimization(v0, 0.00001, 0.000013, 0.9, 0.999, 3, 6670, 2575, vi);
        
        for(int i = 0; i<6; i++){
            System.out.println("v: " + v2[i]);
        }

        scTraj = spacecraft2.getTraj();
        scVel = spacecraft2.getVel();
        
        for(int i = 0; i<traj3[0].size(); i++){
            p = scTraj.get(i);
            vel = scVel.get(i);
            for(int j = 0; j < block/2; j++){ 
                traj3[1 + planets3.size()*block + j].set(i, p.get(j));
                traj3[1 + planets3.size()*block + j + block/2].set(i, vel.get(j));
            }
        }
        
        //fuze of traj
        ArrayList<Double>[] trajFinal = new ArrayList[names.size()*block + 1];
        for(int i = 0; i<trajFinal.length; i++){
            trajFinal[i] = new ArrayList<>();
        }

        for(int i = 0; i<traj[0].size() ;i++){
            for(int j = 0; j<trajFinal.length; j++)
                trajFinal[j].add(traj[j].get(i));
        }
        for(int i = 0; i<traj2[0].size() ;i++){
            for(int j = 0; j<trajFinal.length; j++)
                trajFinal[j].add(traj2[j].get(i));
        }
        for(int i = 0; i<traj3[0].size();i++){
            for(int j = 0; j<trajFinal.length; j++)
                trajFinal[j].add(traj3[j].get(i));
        }

         // 4) Debug output for trajectory size
        System.out.println("traj.length = " + traj.length);
        if (traj.length > 0) {
            System.out.println("steps (traj[0].size) = " + traj[0].size());
        }

        // 5) Write out the CSV once, after solve
        String out = "rk4_outputFinal.csv";
        System.out.println("Working dir = " + System.getProperty("user.dir"));
        System.out.println("Writing CSV to " + new File(out).getAbsolutePath());

        CSVwriter writer = new CSVwriter();
        writer.write(trajFinal, out, names);
        System.out.println("CSV written");
    }

    /**
    * Creat the object spacecraft.
    * @param planets all the planets of the solar system.
    * @param time the duration of the simulation
    * @param timeStep the timestep of the simulation
    * @param coord the coordonate of the spacecraft
    * @param speed the speed of the spacecraft
  */
    public Spacecraft(ArrayList<Planet> planets, double time, double timeStep, ArrayList<Double> coord, ArrayList<Double> speed){
        super(planets);
        this.planets = planets;
        this.step = timeStep;
        this.coord = coord;
        this.speed = speed;
        this.traj.add(coord);
        this.vel.add(speed);
        this.finalTime = time;
    }
    /**
        * get the trajectory of the planet.
        * @return the trajectory of the planet
    */
    public ArrayList<ArrayList<Double>> getTraj(){
        return this.traj;
    }
    /**
        * get the speed of in x,y and z at each step of the planet.
        * @return the speed of the planet
    */
    public ArrayList<ArrayList<Double>> getVel(){
        return this.vel;
    }
    /**
    * the optimization algorithm that will try to find the trajectory.
    * @param v0 the initial value of the spacecraft.
    * @param eta the learning rate
    * @param h the learning rate of the gradient
    * @param beta1 the learning rate of the momentum
    * @param beta2 the learning rate of the RMS
    * @param idx the index of the planet (0-sun,3-earth,8-titan)
    * @param limit the distance we want to reach between the spacecraft and the planets
    * @param start the radius of the planets where we start, (Earth-6370,Titan-2575)
    * @param vi the initial condition of the planets we want to reach
    * @return the inital condition of the specacraft for reaching the targeted planet 
  */
    public double[] optimization(double[] v0, double eta, double h, double beta1, double beta2, int idx, double limit, double start, double[] vi){ //eta is the learning rate  beta1 and beta2 are the 2 parameter for adam
        double cost = cost(v0, idx);
        double[] v = v0.clone(); //vector of the spacecraft
        double[] gradient = v0.clone();
        double[] momentum = v0.clone();
        double[] RMS = v0.clone();
        double momentumCorrection = 0.0;
        double rmsCorrection = 0.0;
        double epsilon = 1e-8;
        double eta0 = eta;

        for(int i = 0; i<momentum.length;i++){
            momentum[i] = 0.0;
            RMS[i] = 0.0;
        }

        double position = 0.0;
        double speed = 0.0;
        for(int i = 0; i<vi.length/2; i++){
            position += Math.pow(v[i]-vi[i], 2);
            speed += Math.pow(v[vi.length/2 + i]-vi[vi.length/2 + i], 2);
        }
        
        position = Math.sqrt(position);
        speed = Math.sqrt(speed);

        for(int t = 1; cost>limit; t++) {
            // h = eta;

            // if (eta >= 0.001) {
            //     h = 0.13;
            // }
            gradient = Gradient(v, cost, h, idx);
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
            for(int i = 0; i<vi.length/2; i++){
                position += Math.pow(v[i]-vi[i], 2);
                speed += Math.pow(v[vi.length/2 + i]-vi[vi.length/2 + i], 2);
            }
        
            position = Math.sqrt(position);
            speed = Math.sqrt(speed);

            //System.out.println("speed:" + speed);
            if (speed > 60) {
                for(int j = 3; j<6; j++){
                    v[j] = 60*((v[j] - vi[j])/speed)+vi[j];
                //System.out.println("speed " + j + ": " +v[j]);
                }
            }
            //System.out.println("position: " + position);
            if (position != start) {
                for(int i = 0; i<3; i++){
                    v[i] = start*((v[i] - vi[i])/position)+vi[i];
                    //System.out.println("position " + i + ": " + v[i]);
                }
            }
            cost = cost(v, idx);
            //eta = eta0 * Math.exp(-0.00230258509299*t); //decay factor
            System.out.println("\n Cost at " + t + ": " + cost + "\n");
        }

        System.out.println("cost fianl: " + cost);
        System.out.println(planets.get(8).getCoord());
        return v;
    }
    /**
    * gradient computation.
    * @param v0 the initial condition of the spacecraft.
    * @param cost the cost at the previous iteration
    * @param h the learning rate of the gradient
    * @param idx index of the targeted planet
    * @return a array with 6 gradient, one for each initial parameter (x,y,z and vx,xy,vz)
  */
    public double[] Gradient(double[] v0, double cost, double h, int idx){
        double[] grad = v0.clone();
        double[] tmp = v0.clone();
        double c = 0.0;  

        for(int i = 0 ; i<grad.length; i++){
            tmp[i] += h;
            c = cost(tmp, idx); 
            grad[i] = (c - cost)/h;
            tmp[i] -= h;
        }
        return grad;
    }
    /**
    * compute the cost.
    * @param v0 this is the initial condition of the spacecraft.
    * @param idx this is the index of the trageted planet
    * @return the cost of the current simulation
  */
    private double cost(double[] v0, int idx){ // calculate ||x - x_titant||
        double cost = 0.0;

        double[] t_span = {0.0, this.finalTime};
        ArrayList<Double> init = traj.get(0);
        this.traj = new ArrayList<>();
        this.traj.add(init);
        init = vel.get(0);
        this.vel = new ArrayList<>();
        this.vel.add(init);
        ArrayList<Double>[] traj = solver.solve(v0, t_span, this.step, this);
        int length = traj[0].size();
        ArrayList<ArrayList<Double>> targetTraj = planets.get(idx).getTraj();
        
        for(int i = 1 ; i<4; i++){
                double dl = traj[i].get(length-1) - targetTraj.get(length-1).get(i-1);
                //System.out.println("prob coord: " + i  + " " + traj[i].get(length-1));
                //System.out.println("dl: " + i + " " + dl);
                cost += dl*dl;
            }
        cost = Math.sqrt(cost);
        // minimum trajectory computation
        //System.out.println(planets.get(8).getName());
        // double min = 1e12;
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
    /** RK4 derivative function: no more file I/O here! 
     * @param t the t_span that we have
     * @param y the y vector of the current value
     * @return ydot the system of equation
    */    
    public double[] f(double t, double[] y) {
        double[] ydot = y.clone();
        ArrayList<Double> forces = Forces(planets, t, step);
        for(int i = 0; i<3;i++){
            ydot[i] = y[3+i];
            ydot[i+3] = forces.get(i)/mass; 
        }
        return ydot;
    }
    /**
        * compute the forces in x,y and z.
        * @param planets the different planets of the solar system
        * @param t the duration of the simulation
        * @param step the timestep use in the simulation
        * @return a arrayList that contain the 3 forces
    */    
    public ArrayList<Double> Forces(ArrayList<Planet> planets, double t, double step) {
        ArrayList<Double> force = new ArrayList<>();
        double Fx = 0, Fy = 0, Fz = 0;
        int index = (int) (t/step);
        for (Planet p : planets) {
            ArrayList<Double> traj = p.getTraj().get(index);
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
    /** Update internal Planet objects from the flat state vector y 
     * @param y the vector y with the current value
    */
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
