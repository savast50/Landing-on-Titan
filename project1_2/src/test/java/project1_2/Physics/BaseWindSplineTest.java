package project1_2.Physics;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class BaseWindSplineTest {

    // hard-coded to match the private X_KNOTS and Y_KNOTS in BaseWindSpline
    private static final double[] X = {
            0.0,   20.0,  40.0,  65.0,  75.0,  95.0,
            110.0, 120.0, 130.0, 150.0, 210.0, 250.0, 300.0
    };

    private static final double[] Y = {
            0.0,  10.0,  15.0,  40.0,  10.0,  50.0,
            60.0, 110.0, 120.0, 120.0, 260.0, 235.0, 210.0
    };

    @Test
    void evaluate_atKnotPoints_shouldReturnKnotValues() {
        BaseWindSpline spline = new BaseWindSpline();

        for (int i = 0; i < X.length; i++) {
            double out = spline.evaluate(X[i]);
            assertEquals(Y[i], out, 1e-9, "S(" + X[i] + ")");
        }
    }

    @Test
    void evaluate_belowDomain_shouldThrow() {
        BaseWindSpline spline = new BaseWindSpline();
        assertThrows(IllegalArgumentException.class, () -> spline.evaluate(-0.1));
    }

    @Test
    void evaluate_aboveDomain_shouldThrow() {
        BaseWindSpline spline = new BaseWindSpline();
        assertThrows(IllegalArgumentException.class, () -> spline.evaluate(301.0));
    }
}
