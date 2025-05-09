package project1_2.optimization;

import java.io.File;
import java.io.FileWriter;
import java.io.IOException; // For writing final results
import java.io.PrintWriter; // Potentially for reading baseline sim output if not using Equations.loadCelestialBodies
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Locale;

import project1_2.Physics.Equations;
import project1_2.Physics.Planet;

public class ProbeLaunchOptimizer {

    // Configuration Constants
    // Path relative to the 'project1_2' directory (module root)
    private static final String IC_FILE_PATH = "project1_2\\src\\main\\java\\project1_2\\Physics\\IC.csv";
    private static final String BASELINE_SIM_OUTPUT_CSV = "rk4_output_baseline.csv"; // For Titan's final position
    private static final String OPTIMIZATION_RESULTS_CSV = "launch_optimization_results.csv";
    private static final int TOP_N_RESULTS_TO_KEEP = 50;
    private static final double[] LAUNCH_SPEEDS_KMS = {35.0, 40.0, 45.0, 55.0}; // km/s
    private static final double LAUNCH_ARC_DEGREES = 120.0; // Total arc width
    private static final double ANGLE_STEP_DEGREES = 3.0;
    private static final int DISTANCE_CHECK_INTERVAL = 3500; // Check distance every N steps in trajectory

    // Simulation time parameters (must match Equations.java if used directly)
    private static final double SIMULATION_YEARS = 1.0;
    private static final double YEAR_IN_SECONDS = 3600 * 24 * 365;
    private static final double MINUTE_IN_SECONDS = 60;
    private static final double SIMULATION_TIME_STEP = 3 * MINUTE_IN_SECONDS;


    // Helper record to store launch results
    private static record LaunchResult(
            double launchAzimuthDeg,
            double launchElevationDeg,
            double launchSpeedKms,
            double minDistanceToTitanKm,
            ArrayList<Double> probeInitialPosSSB,
            ArrayList<Double> probeInitialVelSSB) implements Comparable<LaunchResult> {

        @Override
        public int compareTo(LaunchResult other) {
            return Double.compare(this.minDistanceToTitanKm, other.minDistanceToTitanKm);
        }

        @Override
        public String toString() {
            return String.format(Locale.US, "Az:%.1f, El:%.1f, Spd:%.1f, Dist:%.3e, Pos:[%.2f,%.2f,%.2f], Vel:[%.2f,%.2f,%.2f]",
                    launchAzimuthDeg, launchElevationDeg, launchSpeedKms, minDistanceToTitanKm,
                    probeInitialPosSSB.get(0), probeInitialPosSSB.get(1), probeInitialPosSSB.get(2),
                    probeInitialVelSSB.get(0), probeInitialVelSSB.get(1), probeInitialVelSSB.get(2));
        }
    }

    public static void main(String[] args) {
        System.out.println("Starting Probe Launch Optimization...");
        Locale.setDefault(Locale.US); // Ensure consistent number formatting for CSV

        try {
            // Phase 1: Load initial celestial bodies (excluding probe)
            Equations.InitialConditions initialCelestialData = Equations.loadCelestialBodies(IC_FILE_PATH);
            ArrayList<Planet> celestialBodies = initialCelestialData.planetsList;
            // ArrayList<String> celestialBodyNames = initialCelestialData.names; // Names of fixed bodies
            int numCoordinates = initialCelestialData.numCoordinates;
            int block = initialCelestialData.block;

            // Find Earth for later use
            Planet earth = null;
            for (Planet p : celestialBodies) {
                if (p.getName().equalsIgnoreCase("Earth")) {
                    earth = p;
                    break;
                }
            }
            if (earth == null) {
                System.err.println("Critical Error: Earth not found in initial conditions file: " + IC_FILE_PATH);
                return;
            }
            ArrayList<Double> earthInitialPos = earth.getCoord();
            ArrayList<Double> earthInitialVel = earth.getspeed();


            // Phase 2: Determine Titan's final position from a baseline simulation
            System.out.println("Running baseline simulation to determine Titan's final position...");
            double[] t_span = {0.0, SIMULATION_YEARS * YEAR_IN_SECONDS};
            ArrayList<Double>[] baselineTraj = Equations.runSimulation(
                new ArrayList<>(celestialBodies), // Pass a copy
                t_span,
                SIMULATION_TIME_STEP,
                numCoordinates,
                block
            );

            if (baselineTraj == null || baselineTraj.length == 0 || baselineTraj[0].isEmpty()) {
                System.err.println("Critical Error: Baseline simulation failed to produce trajectory.");
                return;
            }
            // Write baseline trajectory for verification (optional)
            // CSVwriter tempWriter = new CSVwriter();
            // tempWriter.write(baselineTraj, BASELINE_SIM_OUTPUT_CSV, new ArrayList<>(initialCelestialData.names));
            // System.out.println("Baseline trajectory written to " + BASELINE_SIM_OUTPUT_CSV);


            ArrayList<Double> titanFinalPos = getFinalPosition(baselineTraj, initialCelestialData.names, "Titan", numCoordinates);
            if (titanFinalPos == null) {
                System.err.println("Critical Error: Titan not found or no trajectory data in baseline simulation.");
                return;
            }
            System.out.println("Titan's final position (SSB): " + titanFinalPos);


            // Phase 3: Define the Launch Arc Center
            ArrayList<Double> vEarthInitialToTitanFinal = subtractVectors(titanFinalPos, earthInitialPos);
            ArrayList<Double> centerLaunchDirection = normalizeVector(vEarthInitialToTitanFinal);
            System.out.println("Center launch direction (from Earth towards Titan's final pos): " + centerLaunchDirection);


            // Phase 4 & 5: Generate Launch Parameters, Run Simulations, and Manage Top Results
            List<LaunchResult> topResults = new ArrayList<>();
            int simulationCount = 0;

            double halfArc = LAUNCH_ARC_DEGREES / 2.0;
            // Iterate over launch angles (phi - azimuth, theta - elevation relative to centerLaunchDirection)
            // This requires careful 3D rotation math to get the actual launch_direction_unit_vector from Earth's center.
            // For simplicity in this step, we'll represent phi and theta as deviations.
            // The actual conversion to a 3D vector needs a robust method.

            System.out.println("Starting iterative simulations...");
            for (double phiDeg = -halfArc; phiDeg <= halfArc; phiDeg += ANGLE_STEP_DEGREES) {
                for (double thetaDeg = -halfArc; thetaDeg <= halfArc; thetaDeg += ANGLE_STEP_DEGREES) {
                    // TODO: Convert (phiDeg, thetaDeg) relative to centerLaunchDirection into an actual 3D unit vector
                    // This is a placeholder for the actual launch direction calculation
                    // For now, let's assume a simplified way to get a unique direction for each (phi,theta)
                    // This part needs to be implemented correctly using 3D vector rotations.
                    // As a placeholder, we'll perturb the centerLaunchDirection slightly.
                    // THIS IS NOT PHYSICALLY CORRECT FOR SPHERICAL COORDINATES AND NEEDS REPLACEMENT
                    ArrayList<Double> launchDirectionUnitVector = calculateLaunchDirection(centerLaunchDirection, phiDeg, thetaDeg, numCoordinates);

                    ArrayList<Double> probeLaunchPosOnEarthSurface = new ArrayList<>();
                    for(int i=0; i<numCoordinates; ++i) {
                        probeLaunchPosOnEarthSurface.add(earthInitialPos.get(i) + launchDirectionUnitVector.get(i) * Equations.REARTH_KM);
                    }

                    for (double launchSpeed : LAUNCH_SPEEDS_KMS) {
                        simulationCount++;
                        if(simulationCount % 100 == 0) System.out.println("Running simulation #" + simulationCount + " (Top results so far: " + topResults.size() + ")");

                        ArrayList<Double> probeVelRelEarth = scaleVector(launchDirectionUnitVector, launchSpeed);
                        ArrayList<Double> probeInitialVelSSB = addVectors(earthInitialVel, probeVelRelEarth);

                        Planet probe = new Planet("Probe", probeLaunchPosOnEarthSurface, probeInitialVelSSB, Equations.PROBE_MASS_KG);

                        ArrayList<Planet> currentSimBodies = new ArrayList<>(celestialBodies);
                        currentSimBodies.add(probe);
                        ArrayList<String> currentSimNames = new ArrayList<>(initialCelestialData.names);
                        currentSimNames.add("Probe");

                        ArrayList<Double>[] probeTraj = Equations.runSimulation(
                            currentSimBodies, t_span, SIMULATION_TIME_STEP, numCoordinates, block
                        );

                        if (probeTraj == null || probeTraj.length == 0 || probeTraj[0].isEmpty()) {
                            System.err.println("Warning: Simulation #" + simulationCount + " failed for params: az=" + phiDeg + ", el=" + thetaDeg + ", spd=" + launchSpeed);
                            continue;
                        }

                        double minDistanceThisRun = findMinimumDistanceToTitan(probeTraj, currentSimNames, "Probe", "Titan", numCoordinates);

                        // Manage top N results
                        LaunchResult currentResult = new LaunchResult(phiDeg, thetaDeg, launchSpeed, minDistanceThisRun, probeLaunchPosOnEarthSurface, probeInitialVelSSB);
                        if (topResults.size() < TOP_N_RESULTS_TO_KEEP) {
                            topResults.add(currentResult);
                            Collections.sort(topResults); // Keep sorted by distance
                        } else if (minDistanceThisRun < topResults.get(topResults.size() - 1).minDistanceToTitanKm()) {
                            topResults.remove(topResults.size() - 1);
                            topResults.add(currentResult);
                            Collections.sort(topResults);
                        }
                    }
                }
            }
            System.out.println("Total simulations run: " + simulationCount);

            // Phase 6: Store Optimization Results
            writeResultsToCSV(topResults, OPTIMIZATION_RESULTS_CSV);
            System.out.println("Optimization complete. Top " + topResults.size() + " results written to " + OPTIMIZATION_RESULTS_CSV);
            for(LaunchResult lr : topResults) {
                System.out.println(lr);
            }

        } catch (IOException e) {
            System.err.println("IOException in ProbeLaunchOptimizer: " + e.getMessage());
            e.printStackTrace();
        } catch (Exception e) {
            System.err.println("Unexpected Exception in ProbeLaunchOptimizer: " + e.getMessage());
            e.printStackTrace();
        }
    }

    private static ArrayList<Double> getFinalPosition(ArrayList<Double>[] trajectory, ArrayList<String> names, String targetBodyName, int numCoords) {
        int bodyIndex = -1;
        for (int i = 0; i < names.size(); i++) {
            if (names.get(i).equalsIgnoreCase(targetBodyName)) {
                bodyIndex = i;
                break;
            }
        }
        if (bodyIndex == -1) return null;

        int lastTimeStepIndex = trajectory[0].size() - 1;
        if (lastTimeStepIndex < 0) return null;

        ArrayList<Double> finalPos = new ArrayList<>();
        for (int i = 0; i < numCoords; i++) {
            // Column index for x, y, z of the targetBody
            // traj[0] is time, traj[1] is Sun_x, traj[2] is Sun_y, etc.
            // The actual index is 1 (for first body x) + bodyIndex * (numCoords*2 for pos+vel) + i (for x,y,z component)
            // This needs to align with how CSVwriter structures its output if we were reading a CSV.
            // For direct trajectory data: traj[bodyIndex * numCoords * 2 + i] is not correct.
            // traj is an array of ArrayLists. Each ArrayList is a time series for ONE state variable.
            // So, traj[0] = time, traj[1]=Sun_x, traj[2]=Sun_y, traj[3]=Sun_z, traj[4]=Sun_vx ...
            // The index for targetBodyName's x-coordinate is: 1 (skip time) + bodyIndex * (numCoords*2) + 0 (for x)
            // The index for targetBodyName's y-coordinate is: 1 (skip time) + bodyIndex * (numCoords*2) + 1 (for y)
            // etc.
            int stateVarBaseIndex = 1 + bodyIndex * (numCoords * 2); // Skips time, gets to start of body's states
            finalPos.add(trajectory[stateVarBaseIndex + i].get(lastTimeStepIndex));
        }
        return finalPos;
    }

    private static double findMinimumDistanceToTitan(
        ArrayList<Double>[] trajectory, ArrayList<String> names,
        String probeName, String titanName, int numCoords) {

        int probeIdx = -1, titanIdx = -1;
        for(int i=0; i<names.size(); ++i) {
            if(names.get(i).equalsIgnoreCase(probeName)) probeIdx = i;
            if(names.get(i).equalsIgnoreCase(titanName)) titanIdx = i;
        }

        if(probeIdx == -1 || titanIdx == -1) {
            System.err.println("Probe or Titan not found in simulation names for distance calculation.");
            return Double.MAX_VALUE;
        }

        double minSqDistance = Double.MAX_VALUE;
        int numTimeSteps = trajectory[0].size();

        // Calculate base indices for state variables (x, y, z) for probe and Titan
        // Skips time column (index 0), then for each body, there are numCoords*2 state variables (pos then vel)
        int probeXVarIndex = 1 + probeIdx * (numCoords * 2);
        int titanXVarIndex = 1 + titanIdx * (numCoords * 2);

        for (int t = 0; t < numTimeSteps; t += DISTANCE_CHECK_INTERVAL) {
            double currentSqDistance = 0;
            for (int i = 0; i < numCoords; i++) {
                double probeCoord = trajectory[probeXVarIndex + i].get(t);
                double titanCoord = trajectory[titanXVarIndex + i].get(t);
                double diff = probeCoord - titanCoord;
                currentSqDistance += diff * diff;
            }
            if (currentSqDistance < minSqDistance) {
                minSqDistance = currentSqDistance;
            }
        }
        // Check the very last step as well if not covered by the interval
        if ((numTimeSteps -1) % DISTANCE_CHECK_INTERVAL != 0) {
             double currentSqDistance = 0;
            for (int i = 0; i < numCoords; i++) {
                double probeCoord = trajectory[probeXVarIndex + i].get(numTimeSteps-1);
                double titanCoord = trajectory[titanXVarIndex + i].get(numTimeSteps-1);
                double diff = probeCoord - titanCoord;
                currentSqDistance += diff * diff;
            }
            if (currentSqDistance < minSqDistance) {
                minSqDistance = currentSqDistance;
            }
        }

        return Math.sqrt(minSqDistance);
    }


    // --- Vector Math Utilities ---
    private static ArrayList<Double> subtractVectors(ArrayList<Double> v1, ArrayList<Double> v2) {
        ArrayList<Double> result = new ArrayList<>();
        for (int i = 0; i < v1.size(); i++) result.add(v1.get(i) - v2.get(i));
        return result;
    }

    private static ArrayList<Double> addVectors(ArrayList<Double> v1, ArrayList<Double> v2) {
        ArrayList<Double> result = new ArrayList<>();
        for (int i = 0; i < v1.size(); i++) result.add(v1.get(i) + v2.get(i));
        return result;
    }

    private static ArrayList<Double> scaleVector(ArrayList<Double> v, double scalar) {
        ArrayList<Double> result = new ArrayList<>();
        for (Double component : v) result.add(component * scalar);
        return result;
    }

    private static ArrayList<Double> normalizeVector(ArrayList<Double> v) {
        double mag = 0;
        for (Double component : v) mag += component * component;
        mag = Math.sqrt(mag);
        if (mag == 0) { // Should not happen for non-zero vectors, but good to check.
             // Return a copy of the zero vector or handle as an error.
            ArrayList<Double> zeroVec = new ArrayList<>();
            for(int i=0; i<v.size(); ++i) zeroVec.add(0.0);
            return zeroVec;
        }
        return scaleVector(v, 1.0 / mag);
    }

    private static ArrayList<Double> crossProduct(ArrayList<Double> v1, ArrayList<Double> v2) {
        if (v1.size() != 3 || v2.size() != 3) {
            throw new IllegalArgumentException("Cross product is only defined for 3D vectors.");
        }
        ArrayList<Double> result = new ArrayList<>();
        result.add(v1.get(1) * v2.get(2) - v1.get(2) * v2.get(1));
        result.add(v1.get(2) * v2.get(0) - v1.get(0) * v2.get(2));
        result.add(v1.get(0) * v2.get(1) - v1.get(1) * v2.get(0));
        return result;
    }

    /**
     * Calculates a launch direction vector based on a center direction and spherical angles.
     * phiDeg: Azimuthal angle around the centerDirection.
     * thetaDeg: Elevation angle from the plane perpendicular to centerDirection.
     */
    private static ArrayList<Double> calculateLaunchDirection(ArrayList<Double> centerDirectionNormalized, double phiDeg, double thetaDeg, int numCoords) {
        if (numCoords != 3) {
            System.err.println("Error: calculateLaunchDirection currently only supports 3D. Returning normalized centerDirection.");
            return new ArrayList<>(centerDirectionNormalized); // Ensure it's a copy and normalized
        }

        ArrayList<Double> N = centerDirectionNormalized; // Alias for clarity, assumed normalized

        // Create a local coordinate system {U, V, N}
        // U and V are orthogonal to N and to each other.
        ArrayList<Double> U, V;

        // Choose a temporary vector not collinear with N to find U
        ArrayList<Double> tempVec = new ArrayList<>();
        tempVec.add(0.0); tempVec.add(0.0); tempVec.add(1.0); // Global Z-axis

        // Check if N is parallel to tempVec (global Z)
        if (Math.abs(N.get(0)) < 1e-9 && Math.abs(N.get(1)) < 1e-9) { // N is (0,0,+-1)
            tempVec.set(0, 1.0); tempVec.set(1, 0.0); tempVec.set(2, 0.0); // Use global X-axis instead
        }

        U = normalizeVector(crossProduct(tempVec, N)); // U is perpendicular to N and tempVec
        V = normalizeVector(crossProduct(N, U));       // V is perpendicular to N and U (completes orthonormal basis)

        double phiRad = Math.toRadians(phiDeg);
        double thetaRad = Math.toRadians(thetaDeg); // This is elevation

        // Components in local frame {U, V, N}
        // N is the "forward" direction (z_local if N were (0,0,1))
        // U is "right" (x_local if U were (1,0,0))
        // V is "up" (y_local if V were (0,1,0))
        // Launch vector L = cos(thetaRad) * (cos(phiRad)*U + sin(phiRad)*V) + sin(thetaRad)*N
        // This means:
        // - cos(thetaRad) is the projection factor onto the U-V plane (plane perpendicular to N)
        // - sin(thetaRad) is the component along N
        // - In the U-V plane, cos(phiRad) is component along U, sin(phiRad) is component along V

        double componentN = Math.sin(thetaRad);
        double projectionOnUVPlane = Math.cos(thetaRad);
        double componentU = projectionOnUVPlane * Math.cos(phiRad);
        double componentV = projectionOnUVPlane * Math.sin(phiRad);

        ArrayList<Double> launchVec = new ArrayList<>();
        for (int i = 0; i < numCoords; i++) {
            launchVec.add(
                componentU * U.get(i) +
                componentV * V.get(i) +
                componentN * N.get(i)
            );
        }
        // The resulting vector should already be normalized if U,V,N form an orthonormal basis
        // and the local components correctly form a unit vector.
        // (cos(theta)cos(phi))^2 + (cos(theta)sin(phi))^2 + (sin(theta))^2 = cos^2(theta)(cos^2(phi)+sin^2(phi)) + sin^2(theta)
        // = cos^2(theta) + sin^2(theta) = 1. So it is normalized.
        return launchVec; // No need to re-normalize if math is correct
    }

    private static void writeResultsToCSV(List<LaunchResult> results, String filePath) throws IOException {
        File file = new File(filePath);
        System.out.println("Attempting to write optimization results to: " + file.getAbsolutePath());

        try (PrintWriter pw = new PrintWriter(new FileWriter(filePath))) {
            pw.println("Launch_Azimuth_Deg,Launch_Elevation_Deg,Launch_Speed_kms,Min_Distance_to_Titan_km," +
                       "Probe_Initial_X_SSB,Probe_Initial_Y_SSB,Probe_Initial_Z_SSB," +
                       "Probe_Initial_VX_SSB,Probe_Initial_VY_SSB,Probe_Initial_VZ_SSB");
            for (LaunchResult res : results) {
                pw.printf(Locale.US, "%.2f,%.2f,%.2f,%.6e,%.6e,%.6e,%.6e,%.6e,%.6e,%.6e\n",
                        res.launchAzimuthDeg(), res.launchElevationDeg(), res.launchSpeedKms(), res.minDistanceToTitanKm(),
                        res.probeInitialPosSSB().get(0), res.probeInitialPosSSB().get(1), res.probeInitialPosSSB().get(2),
                        res.probeInitialVelSSB().get(0), res.probeInitialVelSSB().get(1), res.probeInitialVelSSB().get(2)
                );
            }
            System.out.println("Successfully wrote " + results.size() + " results to " + filePath);
        } catch (IOException e) {
            System.err.println("Error writing results to CSV " + filePath + ": " + e.getMessage());
            throw e; // Re-throw to be caught by main
        }
    }
}
