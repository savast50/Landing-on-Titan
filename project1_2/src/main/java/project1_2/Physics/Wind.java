package project1_2.Physics;

import java.io.IOException;
import java.util.ArrayList; // Added for collecting data

/**
 * Represents the overall wind field, combining a noisy version of the base wind with dynamic gusts.
 * This is what you call to get the wind parameter.
 */
public class Wind {


    private WindDataProcessor dataProcessor;
    private GustManager gustMgr;
    private double[] noisyBaseWindData; // Noise-perturbed base wind data

    /**
     * Constructs the Wind field, initializing data processing and gust management.
     * @param seed A seed for random number generation to ensure reproducibility of noise and gusts.
     * @throws IOException If there is an error loading base wind or gust envelope data.
     */
    public Wind(long seed) throws IOException {
        this.dataProcessor = new WindDataProcessor();
        this.dataProcessor.loadBaseWindData();
        this.dataProcessor.loadGustEnvelopeData();
        this.dataProcessor.synthesizeNoisyBaseWind(seed);
        this.noisyBaseWindData = this.dataProcessor.getNoisyBaseWindData();

        // Use a different seed for gust manager to ensure independent randomness
        this.gustMgr = new GustManager(seed + 1, this.dataProcessor.getG());
    }
    public double getMaxValidAltitude() {
        return (noisyBaseWindData.length - 1) * 0.1;
    }
    /**
     * Calculates the total wind speed at a given altitude for a given time step.
     * Combines noisy base wind and active gust contributions.
     //* @param z The current altitude in km.
     //* @param dt The time step in seconds.
     * @return The total wind speed in m/s.
     */
    public double getWind(double z, double dt) {
        // Baseline from noisyBaseWindData table, with linear interpolation
        int i = (int) Math.floor(z / 0.1);

        // Handle out-of-bounds indices for interpolation
        if (i < 0) i = 0;
        if (i >= noisyBaseWindData.length - 1) i = noisyBaseWindData.length - 2; // Ensure i+1 is valid

        int i1 = i + 1;
        double t = (z - i * 0.1) / 0.1; // Interpolation factor (0.0 to 1.0)

        double base = (1 - t) * noisyBaseWindData[i] + t * noisyBaseWindData[i1];

        // Active gust contribution
        double gust = gustMgr.update(dt, z);

        double totalWind = base + gust;

        // Safe stop: gusts never reverse the direction of the wind
        // If base is positive and totalWind becomes negative, clamp to 0
        if (base >= 0 && totalWind < 0) {
            return 0.0;
        }
        // If base is negative and totalWind becomes positive, clamp to 0
        if (base < 0 && totalWind > 0) {
            return 0.0;
        }
        
        return totalWind;
    }

    /**
     * Main method for demonstrating wind simulation and data output.
     * @param args Command line arguments (not used).
     */
    public static void main(String[] args) {
        try {
            long simulationSeed = System.currentTimeMillis(); // Unique seed for each simulation run
            Wind windField = new Wind(simulationSeed);

            System.out.println("Simulating wind for a descent...");

            double altitude = 300.0; // Starting altitude in km
            double timeStep = 0.1;   // seconds
            double descentRate = 0.5; // km/s (example descent rate for demonstration)

            ArrayList<Double> altitudes = new ArrayList<>();
            ArrayList<Double> windValues = new ArrayList<>();

            // Simulate descent and collect data
            for (int tick = 0; tick < 6000; tick++) {
                double currentWind = windField.getWind(altitude, timeStep);
                System.out.printf("Altitude: %.1f km, Wind: %.4f m/s%n", altitude, currentWind);
                
                altitudes.add(altitude);
                windValues.add(currentWind);

                altitude -= descentRate * timeStep;
                if (altitude < 0) altitude = 0; // Stop at ground level
            }

            // Write simulation results to CSV
            CSVwriter csvWriter = new CSVwriter();
            String outputPath = "project1_2/src/main/java/project1_2/Physics/FinalWindRun.csv";

            csvWriter.windWrite(altitudes, windValues, outputPath, "FinalWindRun_x");
            System.out.println("\nFinal wind run data written to " + outputPath);

        } catch (IOException e) {
            e.printStackTrace();
            System.err.println("Failed to initialize WindField due to CSV reading error.");
        }
    }
}
