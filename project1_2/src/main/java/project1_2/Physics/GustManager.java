package project1_2.Physics;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Random;

/**
 * Manages the creation, updating, and removal of active wind gusts during a simulation.
 */
public class GustManager {
    private double freqPerSec;                      // Frequency of new gust spawns per second
    private List<Gust> active = new ArrayList<>(); // List of currently active gusts
    private Random rng;                           // Random number generator for gust properties
    private double[] G;                          // Reference to the Gust Envelope data (TurbulenceFunction.csv)

    /**
     * Constructs a GustManager.
     * @param seed A seed for random number generation to ensure reproducibility.
     * @param gustEnvelopeData The gust envelope data (G) from TurbulenceFunction.csv.
     */
    public GustManager(long seed, double[] gustEnvelopeData) {
        this.rng = new Random(seed);
        this.G = gustEnvelopeData;
        this.freqPerSec = 0.02; // Frequency of Gusts Spawning
    }

    /**
     * Updates all active gusts and potentially spawns new ones.
     * @param dt The time step in seconds.
     * @param z The current altitude in km.
     * @return The sum of offsets from all active gusts.
     */
    public double update(double dt, double z) {
        // Spawn a new gust based on frequency and time step
        if (rng.nextDouble() < freqPerSec * dt) {
            spawnGust(z);
        }

        double sum = 0;
        Iterator<Gust> it = active.iterator();
        while (it.hasNext()) {
            Gust g = it.next();
            g.update(dt);
            sum += g.getOffset();
            if (g.getTimeLeft() <= 0) {
                it.remove(); // Remove gust if its lifetime is over
            }
        }
        return sum;
    }

    /**
     * Spawns a new gust based on altitude and gust envelope data.
     * Gust amplitude and lifetime are randomized within defined ranges.
     * @param z The current altitude in km.
     */
    private void spawnGust(double z) {
        if (G == null || G.length == 0) {
            System.err.println("Gust envelope data (G) is not loaded. Cannot spawn gust.");
            return;
        }

        // Convert altitude to table index (0.1 km grid)
        int idx = (int) Math.round(z / 0.1);
        if (idx < 0) idx = 0;
        if (idx >= G.length) idx = G.length - 1;

        double gMax = G[idx];                             // Upper envelope from data
        double A = randUniform(gMax / 12.0, gMax / 6.0); // Adjusted amplitude range
        double T = randUniform(50.0, 80.0);     // Planned lifetime in seconds

        Gust g = new Gust(this.rng);    // Pass the shared Random instance
        g.setTheta(Math.log(10) /T); // Reversion rate
        g.setSigma(0.7 * A / 2);      // Volatility
        g.setOffset(0);
        g.setTimeLeft(T);

        active.add(g);
    }

    /**
     * Generates a random double between min (inclusive) and max (exclusive).
     * @param min The minimum value.
     * @param max The maximum value.
     * @return A random double within the specified range.
     */
    private double randUniform(double min, double max) {
        return min + (max - min) * rng.nextDouble();
    }

    /**
     * Sets the frequency of new gust spawns per second.
     * @param freqPerSec The new frequency.
     */
    public void setFreqPerSec(double freqPerSec) {
        this.freqPerSec = freqPerSec;
    }

    /**
     * Returns the list of currently active gusts.
     * @return A List of active Gust objects.
     */
    public List<Gust> getActiveGusts() {
        return active;
    }
}