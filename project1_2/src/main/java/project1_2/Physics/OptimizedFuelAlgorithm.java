package project1_2.Physics;

import java.io.FileWriter;
import java.io.IOException;
import java.util.*;

import project1_2.odesolver.RK4Solver;

public class OptimizedFuelAlgorithm {
    private final double G = 6.6743e-11; // Gravitational constant
    private final double shipMass = 50000; // Spacecraft mass (kg)
    private final double maxThrust = 3e7; // Nuclear-powered thrust limit

    public static void main(String[] args) {
        //Load Initial Planet Data
        ICReader reader = new ICReader();
        reader.parser("project1_2\\src\\main\\java\\project1_2\\Physics\\IC.csv");
    
        ArrayList<String> names = reader.getName();
        ArrayList<ArrayList<Double>> position = reader.getCoord();
        ArrayList<ArrayList<Double>> speed = reader.getspeed();
        ArrayList<Double> mass = reader.getmass();
    
        // Create Planet Objects
        ArrayList<Planet> planets = new ArrayList<>();
        for (int i = 0; i < names.size(); i++) {
            planets.add(new Planet(names.get(i), position.get(i), speed.get(i), mass.get(i)));
        }
    
        //Run Optimization Algorithm
        OptimizedFuelAlgorithm optimizer = new OptimizedFuelAlgorithm();
        double[] optimizedThrusts = optimizer.optimizeFuel(planets, 1000);
        
    }

    public double costFunction(double[] thrustProfile, ArrayList<Planet> planets) {
        double fuelUsed = 0.0;
        double[] state = initializeState(planets);

        for (double thrust : thrustProfile) {
            fuelUsed += Math.abs(thrust);  // Fuel usage proportional to thrust
            applyThrust(state, thrust);   // Modify trajectory based on thrust
            state = integrateMotion(state, planets);  // Run physics engine updates
        }

        // Ensure Titan orbit entry
        Planet titan = findPlanet(planets, "Titan");
        double titanDistance = computeDistance(state, titan);
        if (titanDistance < 100 || titanDistance > 300) {  
            return Double.MAX_VALUE; 
        }


        return fuelUsed;
    }

   
    private double[] initializeState(ArrayList<Planet> planets) {
        double[] state = new double[planets.size() * 6];

        for (int i = 0; i < planets.size(); i++) {
            for (int j = 0; j < 3; j++) {
                state[6 * i + j] = planets.get(i).getCoord().get(j); // Positions
                state[6 * i + j + 3] = planets.get(i).getspeed().get(j); // Velocities
            }
        }

        return state;
    
    }

    private double[] integrateMotion(double[] state, ArrayList<Planet> planets) {
        RK4Solver solver = new RK4Solver();
        double[] t_span = {0.0, 365 * 24 * 3600};  // Simulate 1-year journey (April 2025–April 2026)
        ArrayList<Double>[] result = solver.solve(state, t_span, 60, new Equations(planets)); // Get full trajectory

        writeTrajectoryToCSV(result);

    // Extract state variables correctly from ArrayList format
    double[] updatedState = new double[state.length]; 
    for (int i = 0; i < updatedState.length; i++) {
        updatedState[i] = result[i + 1].get(result[i + 1].size() - 1); // Get last computed state value
    }

    return updatedState; // Return updated trajectory state
    }

    private void applyThrust(double[] state, double thrust) {
        double vx = state[state.length - 3]; // Spaceship velocity x
        double vy = state[state.length - 2]; // Spaceship velocity y
        double vz = state[state.length - 1]; // Spaceship velocity z

        double magnitude = Math.sqrt(vx * vx + vy * vy + vz * vz);
        state[state.length - 3] += (thrust / shipMass) * (vx / magnitude);
        state[state.length - 2] += (thrust / shipMass) * (vy / magnitude);
        state[state.length - 1] += (thrust / shipMass) * (vz / magnitude);
    }

    private void writeTrajectoryToCSV(ArrayList<Double>[] result) {
    try (FileWriter writer = new FileWriter("rocket_trajectory.csv")) {
        writer.append("Time,X,Y,Z,Vx,Vy,Vz\n"); // CSV Headers

        for (int i = 0; i < result[0].size(); i++) {
            writer.append(String.format("%10.1f,%8.2f,%8.2f,%8.2f,%8.2f,%8.2f,%8.2f\n",
                result[0].get(i), // Time-step
                result[1].get(i), // X position
                result[2].get(i), // Y position
                result[3].get(i), // Z position
                result[4].get(i), // Vx velocity
                result[5].get(i), // Vy velocity
                result[6].get(i)  // Vz velocity
            ));
        }
        System.out.println("Rocket trajectory saved to rocket_trajectory.csv");
    } catch (IOException e) {
        e.printStackTrace();
        System.out.println("Error writing CSV file");
    }
    }

    private Planet findPlanet(ArrayList<Planet> planets, String targetName) {
        for (Planet planet : planets) {
            if (planet.getName().equalsIgnoreCase(targetName)) {
                return planet; 
            }
        }
        return null; 
    }

    private double computeDistance(double[] state, Planet targetPlanet) {
        ArrayList<Double> targetPos = targetPlanet.getCoord();
        
        double dx = state[state.length - 6] - targetPos.get(0);
        double dy = state[state.length - 5] - targetPos.get(1);
        double dz = state[state.length - 4] - targetPos.get(2);
    
        return Math.sqrt(dx * dx + dy * dy + dz * dz); // Euclidean distance formula
    }
    
    public double[] optimizeFuel(ArrayList<Planet> planets, int maxIterations) {
        double[] thrustProfile = new double[maxIterations]; // Initialize thrust sequence
        Arrays.fill(thrustProfile, 0); // Start with zero thrust

        double learningRate = 0.01; // Small steps to adjust thrust
        for (int iter = 0; iter < maxIterations; iter++) {
            double originalFuel = costFunction(thrustProfile, planets);
            double newFuel = originalFuel;

            // Adjust thrust randomly and check improvement
            for (int i = 0; i < thrustProfile.length; i++) {
                double delta = (Math.random() - 0.5) * maxThrust; // Small perturbation
                thrustProfile[i] += delta;
                newFuel = costFunction(thrustProfile, planets);

                if (newFuel > originalFuel) { // If worse, revert change
                    thrustProfile[i] -= delta;
                }
            }
            System.out.printf("Iteration %d | Total Fuel Used: %.2f | Thrust Profile: %s%n", 
            iter, newFuel, Arrays.toString(thrustProfile));
        }
        return thrustProfile;
    }
    
}

