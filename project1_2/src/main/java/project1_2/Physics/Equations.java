package project1_2.Physics;

import java.io.File;
import java.io.IOException;
import java.util.ArrayList;

import project1_2.odesolver.RK4Solver;

public class Equations {
    // Constants that might be needed by the optimizer or for probe setup
    public static final double REARTH_KM = 6370.0;
    public static final double PROBE_MASS_KG = 1000.0; // Default probe mass

    private ArrayList<Planet> planets; // Instance variable

    public static void main(String[] args) {
        try {
            // 1) Load initial conditions for celestial bodies
            String icFileName = "project1_2/src/main/java/project1_2/Physics/IC.csv";
            InitialConditions ic = loadCelestialBodies(icFileName);
            ArrayList<Planet> celestialBodies = ic.planetsList;
            ArrayList<String> currentSimBodyNames = new ArrayList<>(ic.names); // Mutable copy for this sim run
            int numCoordinates = ic.numCoordinates;
            int block = ic.block;

            // 2) Setup Probe (example setup, this will be done by the optimizer)
            Planet earth = null;
            for (Planet p : celestialBodies) {
                if (p.getName().equalsIgnoreCase("Earth")) {
                    earth = p;
                    break;
                }
            }
            if (earth == null) {
                System.err.println("Error: Earth not found in initial conditions!");
                return;
            }

            ArrayList<Double> earthPos = earth.getCoord();
            ArrayList<Double> earthVel = earth.getspeed();

            // ---- START OF USER-SPECIFIED PROBE INITIAL CONDITIONS ----
            // Original ArrayList names to plug back into the equation after running this manual best case:
            // probeInitialPosSSB
            // probeInitialVelSSB

            ArrayList<Double> probeInitialPosSSB = new ArrayList<>();
            probeInitialPosSSB.add(-1.474094e+08); // Probe X position (km)
            probeInitialPosSSB.add(-2.971977e+07); // Probe Y position (km)
            probeInitialPosSSB.add(2.705072e+04);  // Probe Z position (km)

            ArrayList<Double> probeInitialVelSSB = new ArrayList<>();
            probeInitialVelSSB.add(1.973276e+01);  // Probe VX velocity (km/s)
            probeInitialVelSSB.add(1.318137e+01);  // Probe VY velocity (km/s)
            probeInitialVelSSB.add(-2.824446e+00); // Probe VZ velocity (km/s)

            // Commenting out the previous example calculation for probe's initial state:
            /*
            // Example launch normal: Use Earth's position vector relative to origin (normalized)
            // This is a placeholder; optimizer will use specific launch vectors.
            ArrayList<Double> launchNormal = new ArrayList<>();
            double earthPosMag = 0;
            for(int i=0; i<numCoordinates; ++i) earthPosMag += earthPos.get(i)*earthPos.get(i);
            earthPosMag = Math.sqrt(earthPosMag);

            if (earthPosMag == 0) { // Earth at origin? Unlikely. Default to Z-axis.
                for(int i=0; i<numCoordinates; ++i) launchNormal.add( (i==numCoordinates-1) ? 1.0 : 0.0);
            } else {
                for(int i=0; i<numCoordinates; ++i) launchNormal.add(earthPos.get(i)/earthPosMag);
            }

            // ArrayList<Double> probeInitialPosSSB = new ArrayList<>(); // Defined above
            for (int i = 0; i < numCoordinates; i++) {
                probeInitialPosSSB.add(earthPos.get(i) + launchNormal.get(i) * REARTH_KM);
            }
            double PROBE_LAUNCH_VEL_REL_EARTH_KMS = 15.0; // Example speed
            ArrayList<Double> probeVelRelEarth = new ArrayList<>();
            for (int i = 0; i < numCoordinates; i++) {
                probeVelRelEarth.add(launchNormal.get(i) * PROBE_LAUNCH_VEL_REL_EARTH_KMS);
            }
            // ArrayList<Double> probeInitialVelSSB = new ArrayList<>(); // Defined above
            for (int i = 0; i < numCoordinates; i++) {
                probeInitialVelSSB.add(earthVel.get(i) + probeVelRelEarth.get(i));
            }
            */
            // ---- END OF USER-SPECIFIED PROBE INITIAL CONDITIONS ----
            Planet probe = new Planet("Probe", probeInitialPosSSB, probeInitialVelSSB, PROBE_MASS_KG);

            ArrayList<Planet> allBodiesForThisSim = new ArrayList<>(celestialBodies);
            allBodiesForThisSim.add(probe);
            currentSimBodyNames.add("Probe");


            // 3) Define simulation parameters and run
            double yearsInSeconds = 3600 * 24 * 365;
            double minuteInSeconds = 60;
            double[] t_span = {0.0, 1 * yearsInSeconds};
            double timeStep = 3 * minuteInSeconds;

            ArrayList<Double>[] traj = runSimulation(allBodiesForThisSim, t_span, timeStep, numCoordinates, block);

            if (traj == null || traj.length == 0 || traj[0] == null || traj[0].isEmpty()) {
                System.err.println("Main: Simulation returned null or empty trajectory. Cannot write CSV.");
                return;
            }

            // 4) Write out the CSV
            String outCsvPath = "rk4_output_refactored_test.csv";
            System.out.println("Working dir = " + System.getProperty("user.dir"));
            File outputFile = new File(outCsvPath);
            System.out.println("Writing CSV to " + outputFile.getAbsolutePath());

            CSVwriter writer = new CSVwriter();
            writer.write(traj, outCsvPath, currentSimBodyNames);
            System.out.println("CSV written to " + outCsvPath);

        } catch (IOException e) {
            System.err.println("IOException during simulation setup or execution: " + e.getMessage());
            e.printStackTrace();
        } catch (Exception e) {
            System.err.println("An unexpected error occurred in main: " + e.getMessage());
            e.printStackTrace();
        }
    }

    public Equations(ArrayList<Planet> planets) {
        this.planets = planets;
    }

    /** RK4 derivative function */
    public double[] f(double t, double[] y) {
        updatePos(y);
        double[] ydot = y.clone();
        if (this.planets == null || this.planets.isEmpty()) {
            // Should not happen if constructor is used correctly and planets list is not cleared elsewhere
            System.err.println("Equations.f: planets list is null or empty.");
            return ydot; // Or throw an error
        }
        for (int i = 0; i < planets.size(); i++) {
            Planet p = planets.get(i);
            if (p == null) {
                System.err.println("Equations.f: planet at index " + i + " is null.");
                continue; // Skip this planet
            }
            ArrayList<Double> k = p.yDot(planets); // Assuming yDot can handle other planets being null if that's possible
            if (k == null || k.size() != (y.length / planets.size())) {
                 System.err.println("Equations.f: Mismatch in yDot result size for planet " + p.getName());
                 // Fill with zeros or handle error appropriately
                 int expected_k_size = y.length / planets.size();
                 for (int j = 0; j < expected_k_size; j++) {
                    ydot[expected_k_size * i + j] = 0; // Or some other default behavior
                 }
                 continue;
            }
            for (int j = 0; j < k.size(); j++) {
                ydot[k.size() * i + j] = k.get(j);
            }
        }
        return ydot;
    }

    /** Update internal Planet objects from the flat state vector y */
    public void updatePos(double[] y) {
        if (this.planets == null || planets.isEmpty()) {
            // System.err.println("updatePos: planets list is null or empty. Cannot update.");
            return;
        }
        if (y == null || y.length == 0) {
            // System.err.println("updatePos: state vector y is null or empty. Cannot update.");
            return;
        }

        if (y.length % planets.size() != 0) {
            System.err.println("Warning: updatePos y.length ("+y.length+") is not a multiple of planets.size() ("+planets.size()+"). State vector may be corrupted.");
            return;
        }
        int block = y.length / planets.size();
        if (block % 2 != 0 && block != 0) { // block could be 0 if y.length is 0 and planets.size() > 0
             System.err.println("Warning: updatePos block size ("+block+") is not even (expected pos + vel). State vector may be corrupted.");
             return;
        }
        int numCoordinates = block / 2;

        for (int i = 0; i < planets.size(); i++) {
            Planet p = planets.get(i);
            if (p == null) {
                System.err.println("updatePos: planet at index " + i + " is null. Skipping update.");
                continue;
            }
            ArrayList<Double> pos = new ArrayList<>();
            ArrayList<Double> vel = new ArrayList<>();
            for (int j = 0; j < numCoordinates; j++) {
                // Check array bounds carefully
                int posIndex = block * i + j;
                int velIndex = block * i + numCoordinates + j;
                if (posIndex < y.length && velIndex < y.length) {
                    pos.add(y[posIndex]);
                    vel.add(y[velIndex]);
                } else {
                    System.err.println("Error in updatePos: Index out of bounds while accessing state vector y for planet " + p.getName() + ". Skipping update for this planet.");
                    // Must clear pos and vel if partially filled, or ensure setCoord/setspeed can handle partials (they likely can't)
                    return; // Critical error, stop updating
                }
            }
            p.setCoord(pos);
            p.setspeed(vel);
        }
    }

    // Helper structure to return multiple values from loadInitialConditions
    public static class InitialConditions {
        public final ArrayList<Planet> planetsList;
        public final ArrayList<String> names;
        public final int numCoordinates;
        public final int block; // numCoordinates * 2

        public InitialConditions(ArrayList<Planet> planetsList, ArrayList<String> names, int numCoordinates, int block) {
            this.planetsList = planetsList;
            this.names = names;
            this.numCoordinates = numCoordinates;
            this.block = block;
        }
    }

    /**
     * Loads celestial body data from the specified IC.csv file.
     * Does NOT include the probe.
     */
    public static InitialConditions loadCelestialBodies(String icFilePath) throws IOException {
        ICReader file = new ICReader();
        try {
            file.parser(icFilePath); // This method should throw an IOException on failure (e.g., file not found)
                                     // or a custom parsing exception.
        } catch (Exception e) { // Catching a broader exception if parser() doesn't declare specific checked ones
            throw new IOException("Failed to parse IC file: " + icFilePath + ". Reason: " + e.getMessage(), e);
        }

        ArrayList<String> names = file.getName();
        ArrayList<ArrayList<Double>> position = file.getCoord();
        ArrayList<ArrayList<Double>> speed = file.getspeed();
        ArrayList<Double> mass = file.getmass();

        if (names == null || position == null || speed == null || mass == null ||
            names.isEmpty() || position.isEmpty() || speed.isEmpty() || mass.isEmpty()) {
            throw new IOException("IC file data is incomplete (e.g., empty lists) after parsing: " + icFilePath);
        }
        if (position.get(0) == null || position.get(0).isEmpty()) {
            throw new IOException("Initial conditions file has no coordinate data for the first body: " + icFilePath);
        }
        if (names.size() != position.size() || names.size() != speed.size() || names.size() != mass.size()) {
            throw new IOException("Inconsistent list sizes from ICReader for file: " + icFilePath +
                                  " (names: " + names.size() + ", positions: " + position.size() +
                                  ", speeds: " + speed.size() + ", masses: " + mass.size() + ")");
        }

        ArrayList<Planet> planetsList = new ArrayList<>();
        int numCoordinates = position.get(0).size();
        int block = numCoordinates * 2;

        for (int i = 0; i < names.size(); i++) {
            if (position.get(i) == null || speed.get(i) == null || mass.get(i) == null ||
                position.get(i).size() != numCoordinates || speed.get(i).size() != numCoordinates) {
                throw new IOException("Inconsistent data for body '" + names.get(i) + "' at index " + i + " in " + icFilePath +
                                      ". Expected " + numCoordinates + " coordinates/velocities.");
            }
            planetsList.add(new Planet(names.get(i), position.get(i), speed.get(i), mass.get(i)));
        }
        // Return a new ArrayList for names to ensure immutability of the original list from ICReader if needed
        return new InitialConditions(planetsList, new ArrayList<>(names), numCoordinates, block);
    }

    /**
     * Runs an RK4 simulation for a given list of bodies.
     *
     * @param allBodiesForSim List of all Planet objects for the simulation.
     * @param t_span      Simulation time span, e.g., {0.0, 1 * yearInSeconds}.
     * @param timeStep    Time step for the solver, e.g., 3 * minutesInSeconds.
     * @param numCoordinates Number of spatial coordinates (e.g., 3 for x,y,z).
     * @param block         Size of state block per planet (e.g., 6 for x,y,z,vx,vy,vz).
     * @return Trajectory data as ArrayList<Double>[]. Returns empty array on critical error.
     */
    public static ArrayList<Double>[] runSimulation(
            ArrayList<Planet> allBodiesForSim,
            double[] t_span,
            double timeStep,
            int numCoordinates,
            int block) {

        if (allBodiesForSim == null || allBodiesForSim.isEmpty()) {
            System.err.println("Error: runSimulation called with null or empty list of bodies.");
            return new ArrayList[0]; // Return empty trajectory
        }
        if (t_span == null || t_span.length != 2) {
            System.err.println("Error: runSimulation called with invalid t_span.");
            return new ArrayList[0];
        }


        // Build the state vector y for ALL bodies
        double[] y = new double[allBodiesForSim.size() * block];
        for (int i = 0; i < allBodiesForSim.size(); i++) {
            Planet p = allBodiesForSim.get(i);
            if (p == null || p.getCoord() == null || p.getspeed() == null ||
                p.getCoord().size() != numCoordinates || p.getspeed().size() != numCoordinates) {
                System.err.println("Error: Invalid planet data for " + (p != null && p.getName()!=null ? p.getName() : "unnamed/null planet") + " at index " + i);
                return new ArrayList[0]; // Critical error, cannot proceed
            }
            ArrayList<Double> pPos = p.getCoord();
            ArrayList<Double> pVel = p.getspeed();
            for (int j = 0; j < numCoordinates; j++) {
                y[block * i + j] = pPos.get(j);
                y[block * i + numCoordinates + j] = pVel.get(j);
            }
        }

        RK4Solver solver = new RK4Solver();
        // Pass a new Equations instance with a shallow copy of the list of bodies.
        // Planet objects themselves are not deep-copied here.
        ArrayList<Double>[] traj = solver.solve(y, t_span, timeStep, new Equations(new ArrayList<>(allBodiesForSim)));

        return traj;
    }
}
