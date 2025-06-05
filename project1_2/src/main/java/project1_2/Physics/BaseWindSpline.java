package project1_2.Physics;

import java.io.File;
import java.util.ArrayList;
import java.util.Arrays;

/**
 * Represents a natural cubic spline for base wind data, defined on fixed knots.
 */
public final class BaseWindSpline {

    /* === 1.  Knot abscissae  (strictly increasing) ============ */
    // Edit these two arrays if you want to change the spline’s control points:
    private static final double[] X_KNOTS = {
        0.0,   20.0,  40.0,  65.0,  75.0,  95.0,
        110.0, 120.0, 130.0, 150.0, 210.0, 250.0, 300.0
    };

    private static final double[] Y_KNOTS = {
         0.0,  10.0,  15.0,  40.0,  10.0,  50.0,
        60.0, 110.0, 120.0, 120.0, 260.0, 235.0, 210.0
    };

    /* ------------------------------------------------------------
     * Internally computed spline coefficients a_i, b_i, c_i, d_i
     * for each interval [X_KNOTS[i], X_KNOTS[i+1]].
     * ------------------------------------------------------------ */
    private final double[] a, b, c, d;
    private final int n;  // number of knots

    /**
     * Constructs a natural cubic spline passing through the defined X_KNOTS and Y_KNOTS.
     */
    public BaseWindSpline() {
        double[] x = Arrays.copyOf(X_KNOTS, X_KNOTS.length);
        double[] y = Arrays.copyOf(Y_KNOTS, Y_KNOTS.length);

        this.n = x.length;
        if (n < 2) {
            throw new IllegalStateException("Need at least two knots for a spline.");
        }
        // a[i] will hold the value y[i]
        this.a = new double[n - 1];
        System.arraycopy(y, 0, a, 0, n - 1);

        // Allocate b[i], d[i] for i = 0..(n-2), and c[i] for i = 0..(n-1)
        this.b = new double[n - 1];
        this.c = new double[n];
        this.d = new double[n - 1];

        // Step 1: build h[i] = x[i+1] - x[i], then alpha[i] (RHS of tridiagonal system)
        double[] h = new double[n - 1];
        for (int i = 0; i < n - 1; i++) {
            h[i] = x[i + 1] - x[i];
            if (h[i] <= 0.0) {
                throw new IllegalArgumentException("X_KNOTS must be strictly increasing.");
            }
        }

        double[] alpha = new double[n];
        for (int i = 1; i < n - 1; i++) {
            alpha[i] = 3.0 * (
                (y[i + 1] - y[i]) / h[i]
                - (y[i] - y[i - 1]) / h[i - 1]
            );
        }

        // Step 2: Solve the tridiagonal system for c[i] using the Thomas algorithm
        double[] l  = new double[n];
        double[] mu = new double[n];
        double[] z  = new double[n];

        l[0]  = 1.0;
        mu[0] = 0.0;
        z[0]  = 0.0;

        for (int i = 1; i < n - 1; i++) {
            l[i]  = 2.0 * (x[i + 1] - x[i - 1]) - h[i - 1] * mu[i - 1];
            mu[i] = h[i] / l[i];
            z[i]  = (alpha[i] - h[i - 1] * z[i - 1]) / l[i];
        }

        l[n - 1] = 1.0;
        z[n - 1] = 0.0;
        c[n - 1] = 0.0;

        for (int j = n - 2; j >= 0; j--) {
            c[j] = z[j] - mu[j] * c[j + 1];
            b[j] = (y[j + 1] - y[j]) / h[j]
                 - h[j] * (c[j + 1] + 2.0 * c[j]) / 3.0;
            d[j] = (c[j + 1] - c[j]) / (3.0 * h[j]);
        }
    }

    /**
     * Evaluates the spline at a given x-coordinate.
     * @param xVal The x-coordinate for evaluation.
     * @return The interpolated y-value.
     * @throws IllegalArgumentException If xVal is outside the spline's domain.
     */
    public double evaluate(double xVal) {
        if (xVal < X_KNOTS[0] || xVal > X_KNOTS[n - 1]) {
            throw new IllegalArgumentException("x = " + xVal + " is outside the domain [" + X_KNOTS[0] + ", " + X_KNOTS[n - 1] + "].");
        }

        // Find index i so that X_KNOTS[i] ≤ xVal ≤ X_KNOTS[i+1]
        int i = Arrays.binarySearch(X_KNOTS, xVal);
        if (i < 0) {
            // If not an exact match, binarySearch returns -(insertionPoint) - 1
            i = -i - 2;
        }
        // In the rare case xVal == X_KNOTS[n-1], binarySearch returns n-1,
        // so clamp interval to n-2 if i == n-1:
        if (i == n - 1) {
            i = n - 2;
        }

        double dx = xVal - X_KNOTS[i];
        // Horner’s method: S(x) = ((d[i]*dx + c[i])*dx + b[i])*dx + a[i]
        double result = ((d[i] * dx + c[i]) * dx + b[i]) * dx + a[i];

        // Multiply by -1 if xVal is in the range [0.7, 6.0]
        if (xVal >= 0.7 && xVal <= 6.0) {
            result *= -1;
        }

        return result;
    }

    /**
     * Evaluates the spline at 0.1 km steps and writes the data to a CSV file.
     */
    public void evaluateAndWriteToCsv() {
        String filePath = "project1_2/src/main/java/project1_2/Physics/BaseWindFunction.csv";
        File csvFile = new File(filePath);

        if (csvFile.exists()) {
            csvFile.delete();
        }

        ArrayList<Double> xValues = new ArrayList<>();
        ArrayList<Double> yValues = new ArrayList<>();

        double startX = X_KNOTS[0];
        double endX = X_KNOTS[n - 1];
        double step = 0.1;

        for (double x = startX; x <= endX; x += step) {
            xValues.add(x);
            yValues.add(evaluate(x));
        }

        CSVwriter csvWriter = new CSVwriter();
        csvWriter.windWrite(xValues, yValues, filePath, "BaseWindSpline_x");

        System.out.println("Base wind spline data written to " + filePath);
    }

    /**
     * Returns a copy of the X knot values.
     * @return A copy of the X knot values array.
     */
    public static double[] getXKnots() {
        return Arrays.copyOf(X_KNOTS, X_KNOTS.length);
    }

    /**
     * Returns a copy of the Y knot values.
     * @return A copy of the Y knot values array.
     */
    public static double[] getYKnots() {
        return Arrays.copyOf(Y_KNOTS, Y_KNOTS.length);
    }

    /**
     * Main method for demonstrating spline evaluation and CSV writing.
     * @param args Command line arguments (not used).
     */
    public static void main(String[] args) {
        BaseWindSpline spline = new BaseWindSpline();
        spline.evaluateAndWriteToCsv();

        System.out.println("=== Check interpolation at each knot ===");
        for (int k = 0; k < X_KNOTS.length; k++) {
            double xk = X_KNOTS[k];
            double ySpline = spline.evaluate(xk);
            double yTrue   = Y_KNOTS[k];
            System.out.printf("S(%.1f) = %.6f   (expected %.6f)%n", xk, ySpline, yTrue);
        }

        System.out.println("\n=== Sample a few intermediate points ===");
        double[] probes = {  5, 30, 70, 100, 140, 180, 225, 275, 300 };
        for (double xx : probes) {
            System.out.printf("S(%.1f) = %.6f%n", xx, spline.evaluate(xx));
        }

        double maxY = Double.NEGATIVE_INFINITY;
        double maxX = Double.NaN;
        for (double xx = 0.0; xx <= 300.0; xx += 0.5) {
            double yy = spline.evaluate(xx);
            if (yy > maxY) {
                maxY = yy;
                maxX = xx;
            }
        }
        System.out.printf("%nGlobal peak at x = %.1f,  y ≈ %.6f%n", maxX, maxY);
    }
}
