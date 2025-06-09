package project1_2.Physics;

import java.text.DecimalFormat;

public class ImpulseInitializer {
    /**
     * Computes a first-guess impulse vector based on the difference between the
     * target and initial velocities, scaled by the mass.
     *
     * @param initialState A 6-element array representing the initial [x, y, z, vx, vy, vz].
     * @param finalState   A 6-element array representing the target/final [x, y, z, vx, vy, vz].
     * @param mass         The mass of the probe in kg.
     * @return             A 3-element array representing the impulse vector [Ix, Iy, Iz] in N·s.
     */
    public static double[] initialGuessImpulse(double[] initialState, double[] finalState, double mass) {
        // Compute Δv = v_final - v_initial for each component.
        double deltaVx = finalState[3] - initialState[3];
        double deltaVy = finalState[4] - initialState[4];
        double deltaVz = finalState[5] - initialState[5];
        
        // The required impulse (since v_new = v_initial + I/m):
        double[] impulse = new double[3];
        impulse[0] = deltaVx * mass;
        impulse[1] = deltaVy * mass;
        impulse[2] = deltaVz * mass;
        
        return impulse;
    }
    
    public static void main(String[] args) {
        double mass = 50000.0;
        //initial state when entering Titan
        double[] initialState = new double[] { 
            1.4113461079150271E9, 
            1.1334311012173702E8, 
            -5.841867380294241E7,
            53.572672914909596, 
            -11.975795209615864, 
            -5.9955709736717875
        };
        
        //final (target) state for departure from Titan
        double[] finalState = new double[] {
            1.4108863064681756E9, 
            1.1552444543420584E8, 
            -5.7860549067049354E7, 
            -46.24198111139257, 
            0.7881023782584695, 
            0.9404158439887266
        };
    
        // Compute the initial guess for the impulse vector.
        double[] impulseGuess = initialGuessImpulse(initialState, finalState, mass);
        
        System.out.println("Initial guess for the impulse vector:");
        System.out.println("Ix = " + (impulseGuess[0]) + " N·s");
        System.out.println("Iy = " + (impulseGuess[1]) + " N·s");
        System.out.println("Iz = " + (impulseGuess[2]) + " N·s");
    }
    
}
