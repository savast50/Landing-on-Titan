package project1_2.Physics;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

/**
 * Processes wind-related data, including loading base wind and gust envelope data from CSVs,
 * and synthesizing a noise-perturbed base wind for simulation.
 */
public class WindDataProcessor {

    private double[] B; // Base wind data (from BaseWindFunction.csv)
    private double[] G; // Gust envelope data (from TurbulenceFunction.csv)
    private double[] noisyBaseWindData; // Noise-perturbed base wind data

    /**
     * Default constructor for WindDataProcessor.
     */
    public WindDataProcessor() {
        // Initialization can be done here if needed
    }

    /**
     * Reads a multi-column CSV file and extracts data from the second column (index 1) as a double array.
     * This method is used for compatibility with the original CSV format.
     * @param filePath The path to the CSV file.
     * @return A double array containing data from the second column.
     * @throws IOException If there's an error reading the file or data format is incorrect.
     */
    private double[] readCsv(String filePath) throws IOException {
        CSVreader reader = new CSVreader();
        reader.parse(filePath);
        List<double[]> rows = reader.getRows();
        if (rows.isEmpty()) {
            throw new IOException("CSV file is empty or contains no data rows: " + filePath);
        }

        double[] dataArray = new double[rows.size()];
        for (int i = 0; i < rows.size(); i++) {
            if (rows.get(i).length > 1) {
                dataArray[i] = rows.get(i)[1]; // Get the second column (index 1)
            } else {
                throw new IOException("CSV row does not contain enough columns: " + filePath + " at row " + i);
            }
        }
        return dataArray;
    }

    /**
     * Reads a two-column CSV file using the specialized windRead method from CSVreader.
     * Extracts the y-values (second column) as a double array.
     * @param filePath The path to the CSV file.
     * @param dataColumnName The expected name of the second data column's header.
     * @return A double array containing the data from the specified column.
     * @throws IOException If there's an error reading the file or data format is incorrect.
     */
    private double[] readWindCsv(String filePath, String dataColumnName) throws IOException {
        CSVreader reader = new CSVreader();
        List<double[]> data = reader.windRead(filePath, dataColumnName);
        double[] dataArray = new double[data.size()];
        for (int i = 0; i < data.size(); i++) {
            dataArray[i] = data.get(i)[1]; // Get the y-value (index 1)
        }
        return dataArray;
    }

    /**
     * Synthesizes a noise-perturbed base wind from the base wind data.
     * Uses a filtered random walk to add smooth, random variations.
     * @param seed The seed for the random number generator to ensure reproducibility.
     */
    public void synthesizeNoisyBaseWind(long seed) {
        if (B == null) {
            throw new IllegalStateException("Base wind data (B) has not been loaded. Call loadBaseWindData() first.");
        }

        double[] w = new double[B.length];
        Random rng = new Random(seed);

        // White noise proportional to base speed (±1 %)
        for (int i = 0; i < w.length; i++) {
            w[i] = 0.01 * B[i] * (2 * rng.nextDouble() - 1);
        }

        // Simple low-pass filter: y[n] = α·w[n] + (1-α)·y[n-1]
        double alpha = 0.03; // Adjust for smoothing: smaller = smoother, larger = more tremor
        noisyBaseWindData = new double[B.length];
        noisyBaseWindData[0] = w[0]; // Initialize with the first noise value
        for (int i = 1; i < noisyBaseWindData.length; i++) {
            noisyBaseWindData[i] = alpha * w[i] + (1 - alpha) * noisyBaseWindData[i - 1];
        }

        // Final baseline: add filtered noise to the original base wind
        for (int i = 0; i < B.length; i++) {
            noisyBaseWindData[i] = B[i] + noisyBaseWindData[i];
        }
    }

    /**
     * Loads the base wind data from "BaseWindFunction.csv".
     * @throws IOException If there is an error reading the CSV file.
     */
    public void loadBaseWindData() throws IOException {
        String filePath = "project1_2/src/main/java/project1_2/Physics/BaseWindFunction.csv";
        this.B = readWindCsv(filePath, "BaseWindSpline_x");
        System.out.println("Base wind data loaded from " + filePath);
    }

    /**
     * Loads the gust envelope data from "TurbulenceFunction.csv".
     * @throws IOException If there is an error reading the CSV file.
     */
    public void loadGustEnvelopeData() throws IOException {
        String filePath = "project1_2/src/main/java/project1_2/Physics/TurbulenceFunction.csv";
        this.G = readWindCsv(filePath, "TurbulenceSpline_x");
        System.out.println("Gust envelope data loaded from " + filePath);
    }

    /**
     * Returns the noise-perturbed base wind data.
     * @return A double array representing the noisy base wind.
     */
    public double[] getNoisyBaseWindData() {
        return noisyBaseWindData;
    }

    /**
     * Returns the gust envelope data.
     * @return A double array representing the gust envelope.
     */
    public double[] getG() {
        return G;
    }

    /**
     * Main method for testing WindDataProcessor functionality.
     * Loads data, synthesizes noisy wind, and optionally writes it to a CSV.
     * @param args Command line arguments (not used).
     */
    public static void main(String[] args) {
        WindDataProcessor processor = new WindDataProcessor();
        try {
            processor.loadBaseWindData();
            processor.loadGustEnvelopeData();
            long seed = System.currentTimeMillis(); // Use a new seed for each run
            processor.synthesizeNoisyBaseWind(seed);

            // Optional: Print a few values from noisyBaseWindData to verify
            System.out.println("\nSample NoisyBaseWindFunction values:");
            for (int i = 0; i < 10; i++) {
                System.out.printf("NoisyBaseWindFunction[%d] = %.4f%n", i, processor.getNoisyBaseWindData()[i]);
            }

            // Optional: Write noisyBaseWindData to a CSV for verification
            ArrayList<Double> xValues = new ArrayList<>();
            ArrayList<Double> noisyBaseWindFunctionValues = new ArrayList<>();
            for (int i = 0; i < processor.getNoisyBaseWindData().length; i++) {
                xValues.add(i * 0.1); // Assuming 0.1km step size
                noisyBaseWindFunctionValues.add(processor.getNoisyBaseWindData()[i]);
            }

            CSVwriter csvWriter = new CSVwriter();
            String outputPath = "project1_2/src/main/java/project1_2/Physics/NoiseWindFunction.csv";
            csvWriter.windWrite(xValues, noisyBaseWindFunctionValues, outputPath, "NoiseWindFunction_x");
            System.out.println("Noisy base wind data written to " + outputPath);


        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}