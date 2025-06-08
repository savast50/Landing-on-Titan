package project1_2.Physics;

import java.util.ArrayList;
import java.util.Arrays;


import project1_2.odesolver.RK4Solver;

public class ThrustTitan extends Equations {
    private RK4Solver solver = new RK4Solver();
    private double step;
    private ArrayList<Double> coord = new ArrayList<>();
    private ArrayList<Double> speed = new ArrayList<>();
    private double mass = 50000.0;
    private final double G = 6.6743 * Math.pow(10, -20);
    private ArrayList<Planet> planets = new ArrayList<>();
    private ArrayList<ArrayList<Double>> traj = new ArrayList<>();


    /**
     * The main method loads initial conditions, initializes the simulation, and 
     * performs the thrust optimization.
     *
     */
    public static void main(String[] args){
        // 1) Load initial conditions
        String FileName = "project1_2\\src\\main\\java\\project1_2\\Physics\\IC1Year.csv";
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
        

        // 3) Solve with RK4 + initialize spacecraft
        double halfmin = 60;
        ThrustTitan rocket = new ThrustTitan(planets, halfmin, position.get(names.size()-1), speed.get(names.size()-1));
        double[] v0 = new double[block];
        for(int i = 0; i< block/2; i++){
            v0[i] = position.get(names.size()-1).get(i);
            v0[i+ block/2] = speed.get(names.size()-1).get(i);
        }
       
        // Optimization of thrust vector
        RK4Solver solver = new RK4Solver();
        int days = 3600 * 24;
        double[] t_span = {0.0, 4 * days};
        ArrayList<Double>[] traj = solver.solve(y, t_span, halfmin, new Equations(planets));
        //System.out.println(planets.get(0).getTraj());

        /*for (Planet p : planets) {
            
           System.out.println(p.getTraj().get(1)); ;
        
        }/* */

        // 4) optimization
        double[] thrust = {-4990732.701315109, 638194.8793937167, 346799.3408830257};
        thrust = rocket.optimization(y, v0, thrust, 0.01,0.9,0.999,0);
        for(int i = 0; i<3; i++){
            System.out.println("t: " + thrust[i]);
        }
   }


    
    /**
     * Constructs a new {@code ThrustTitan} instance.
     *
     * @param planets A list of planet objects representing the celestial bodies.
     * @param step    The simulation step size in seconds.
     * @param coord   A 3-element ArrayList containing the initial position [x, y, z]
     *                of the spacecraft.
     * @param speed   A 3-element ArrayList containing the initial velocity [vx, vy, vz]
     *                of the spacecraft.
     */
    public ThrustTitan(ArrayList<Planet> planets, double step, ArrayList<Double> coord, ArrayList<Double> speed) {
        super(planets);
        this.planets = planets;
        this.step = step;
        this.coord = coord;
        this.speed = speed;
        this.traj.add(coord);
    }
    
   

    /**
     * Optimizes the impulse vector using an ADAM-based gradient descent algorithm.
     * The update rule follows:
     * <pre>
     *    v[i] = v[i] - eta * (momentumCorrection / (sqrt(rmsCorrection) + epsilon))
     * </pre>
     * where {@code eta} is the learning rate.
     * 
     * @param y      A state vector representing the current full state of the celestial bodies
     * @param v0     A state vector representing the initial state of the probe.
     * @param thrust A 3-element array representing the current impulse vector [Tx, Ty, Tz] in N.
     * @param eta    The learning rate.
     * @param beta1  The beta1 parameter for ADAM.
     * @param beta2  The beta2 parameter for ADAM.
     * @param limit  The convergence threshold for the cost function.
     * @return       A 3-element array representing the optimized impulse vector.
     */
    public double[] optimization(double[] y, double[] v0, double[] thrust, double eta, double beta1, double beta2, double limit){  //eta is the learning rate  beta1 and beta2 are the 2 parameter for adam
        System.out.println(Arrays.toString(v0));
        double [] v = v0.clone();
        double cost = cost(v, thrust, y);
        double[] tr = thrust.clone(); 
        double[] gradient = thrust.clone();
        double[] momentum = thrust.clone();
        double[] RMS = thrust.clone();
        double momentumCorrection = 0.0;
        double rmsCorrection = 0.0;
        double epsilon = 1e-8;
       
        
        // Initialize momentum and RMS vectors to zero.
        for(int i = 0; i<momentum.length;i++){
            momentum[i] = 0.0;
            RMS[i] = 0.0;
        }
     
         
        // ADAM iteration loop, optimize while cost > threshold.
        for(int t = 1; cost>limit; t++) {
            System.out.println("\n Cost at " + t + ": " + cost + "\n");
            gradient = Gradient(tr, thrust, cost, y);
           

            for(int i = 0; i<tr.length ;i++){
                momentum[i] = beta1*momentum[i] + (1-beta1)*gradient[i];
                RMS[i] = beta2*RMS[i] + ((1-beta2)*Math.pow(gradient[i], 2));
                momentumCorrection = momentum[i]/(1-Math.pow(beta1, t));
                rmsCorrection = RMS[i]/(1-Math.pow(beta2, t));
                tr[i] = tr[i] - eta*(momentumCorrection/(Math.sqrt(rmsCorrection)+epsilon));
                System.out.println("v " + tr[i]);
            }
           
            cost = cost(tr, thrust, y);

            
        }
        System.out.println("cost fianl: " + cost);
        return tr;
    }
    
     /**
     * Computes the gradient of the cost function with respect to the thrust vector.
     * The gradient is approximated via finite differences.
     *
     * @param thrust A 3-element array representing the current thrust vector.
     * @param v      A state vector representing the probe’s state.
     * @param cost   The current cost value.
     * @param y      The full state vector for the celestial bodies.
     * @return       A 3-element array representing the approximated gradient.
     */
    public double[] Gradient(double[] thrust, double[] v, double cost, double[] y){
        double[] grad = thrust.clone();
        double[] tmp = thrust.clone();
        double h = 0.0001;
        double c = 0.0;  

        for(int i = 0 ; i<grad.length; i++){
            tmp[i] += h;
            c = cost(v, thrust, y); 
            grad[i] = (c - cost)/h;
            tmp[i] -= h;
        }
        return grad;
    }

     /**
     * Computes the cost as the Euclidean distance between the probe's trajectory and 
     * a predefined target state. The cost function evaluates safety by ensuring
     * that the probe maintains a safe distance from Titan, and may adjust the thrust vector if the probe gets close tot Titan.
     *
     * @param y      The current full state vector (positions & speeds) of the celestial bodies.
     * @param v    The state vector prior to applying the instantaneous impulse.
     * @param thrust A 3-element array representing the thrust vector.
     * @return       The minimum cost (distance) computed over the simulation.
     */
     private double cost(double[] y, double[] v, double[] thrust){
        System.out.println(Arrays.toString(v));
        double cost = 0.0;
        double min = 1e12;
        double mass= 50000;
        double step = 30;
        double days = 3600 * 24;
        double[] t_span = {0.0, 4 * days};
        double amountSteps = days/step;
        //double[] initTitan = {1.4122822853128338E9, 1.1223667450876497E8, -5.792561846954764E7, 0.21933222934678664, 5.3666973984985304, 1.9213368088755887};
        double[] end = {1.4108863064681756E9, 1.1552444543420584E8, -5.7860549067049354E7, -46.24198111139257, 0.7881023782584695, 0.9404158439887266};
        int safeDistance = 2575;
        ArrayList<Double> between =  new ArrayList<>();
        
        // Apply the immediate impulse
        v = applyImpulse(v, thrust, mass);

        ArrayList<Double>[] trajProbe = solver.solve(v, t_span, this.step, this);
        ArrayList<Double>[] traj = solver.solve(y, t_span, step, new Equations(planets));

        Double[][] trajTitan = new Double[traj.length][5];
        for(int i = 0; i<traj.length; i++){
           for(int j = 49; j<55; j++){
            trajTitan[i][j-49] = traj[i].get(j); 
         }
        }


        

        for(int j = 0; j<trajProbe.length; j++){
        // Compute the difference
        double dx = trajProbe[j].get(0) - trajTitan[j][0];
        double dy = trajProbe[j].get(1) - trajTitan[j][1];
        double dz = trajProbe[j].get(2) - trajTitan[j][2];
        double dist = Math.sqrt(dx * dx + dy * dy + dz * dz);
        
        // If the probe is closer than safeDistance, compute a correction.
        if (dist < safeDistance || dist == safeDistance) {
            // Compute unit vector from Titan's center to the probe.
            double ux = dx / dist;
            double uy = dy / dist;
            double uz = dz / dist;
            
            double deficit = safeDistance - dist;
            
            double corrX = deficit * ux;
            double corrY = deficit * uy;
            double corrZ = deficit * uz;
            
            // Adjust the current thrust vector by adding the correction.
            double[] adjustedThrust = new double[3];
            adjustedThrust[0] = thrust[0] + corrX;
            adjustedThrust[1] = thrust[1] + corrY;
            adjustedThrust[2] = thrust[2] + corrZ;
            
            thrust = adjustedThrust;

            }
        }

        // Compute the cost over the trajectory
        for(int i = 0; i< amountSteps; i++ ){
            between.set(0, trajProbe[i].get(0));
            between.set(1, trajProbe[i].get(1));
            between.set(2, trajProbe[i].get(2));

            double dx = between.get(0) - end[0];
            double dy = between.get(1) - end[1];
            double dz = between.get(2) - end[2];
    
            cost =  Math.sqrt(dx * dx + dy * dy + dz * dz);
            if(cost == 0){
                System.out.println("Points are matching!");
                double[] closest = end.clone();
                System.out.println(Arrays.toString(closest));
            }

            if(cost<min){
                min = cost;
                double[] closest = end.clone();
                System.out.println(Arrays.toString(closest));
            }
            
        }
        
    
        return min;
        
    }

    /**
     * Applies an instantaneous impulse to the probe's velocity.
     * The velocity update is computed as:
     * 
     * @param v       A state vector that contains the probe's current state
     * @param thrust  A 3-element array representing the impulse vector in N·s.
     * @param mass    The mass of the probe in kilograms.
     * @return        The updated state vector after applying the impulse.
     */
    
    public static double[] applyImpulse(double[] v, double[] thrust, double mass) {
        double[] newVelocity = new double[3];

        
        for (int i = 3; i < 6; i++) {
        newVelocity[i - 3] = v[i] + thrust[i - 3] / mass;
        }
        for (int i = 3; i < 6; i++){
            v[i] = newVelocity[i-3];
        }

        return v;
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
