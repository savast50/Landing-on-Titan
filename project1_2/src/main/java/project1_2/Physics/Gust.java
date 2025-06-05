package project1_2.Physics;

import java.util.Random;

/**
 * Represents a single wind gust with its own dynamics.
 */
public class Gust {
    double theta;                   // Reversion rate (1/s)
    double sigma;                  // Volatility (m/s · √s)
    double offset;                // Current gust offset (m/s)
    double timeLeft;             // Remaining lifetime of the gust (seconds)
    private Random rng;         // Random number generator for stochastic updates

    /**
     * Constructs a new Gust instance.
     * @param sharedRng A shared Random instance for generating random numbers.
     */
    public Gust(Random sharedRng) {
        this.rng = sharedRng;
    }

    /**
     * Updates the gust's offset over a given time step using a random walk model.
     * @param dt The time step in seconds.
     */
    public void update(double dt) {
        double dW = rng.nextGaussian(); // Random number from normal distribution N(0,1)
        offset += theta * (-offset) * dt + sigma * Math.sqrt(dt) * dW;
        timeLeft -= dt;
    }

    /**
     * Returns the current offset of the gust.
     * @return The gust offset in m/s.
     */
    public double getOffset() {
        return offset;
    }

    /**
     * Returns the remaining lifetime of the gust.
     * @return The time left in seconds.
     */
    public double getTimeLeft() {
        return timeLeft;
    }

    /**
     * Sets the reversion rate of the gust.
     * @param theta The reversion rate (1/s).
     */
    public void setTheta(double theta) {
        this.theta = theta;
    }

    /**
     * Sets the volatility of the gust.
     * @param sigma The volatility (m/s · √s).
     */
    public void setSigma(double sigma) {
        this.sigma = sigma;
    }

    /**
     * Sets the current offset of the gust.
     * @param offset The gust offset (m/s).
     */
    public void setOffset(double offset) {
        this.offset = offset;
    }

    /**
     * Sets the remaining lifetime of the gust.
     * @param timeLeft The time left in seconds.
     */
    public void setTimeLeft(double timeLeft) {
        this.timeLeft = timeLeft;
    }
}