package project1_2.Physics;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class TurbulenceSplineTest {

    @Test
    void constructor_shouldNotThrow() {
        assertDoesNotThrow(TurbulenceSpline::new);
    }

    @Test
    void evaluate_atKnots_matchesYKnots() {
        TurbulenceSpline spline = new TurbulenceSpline();
        double[] X = {0.0, 20.0, 40.0, 65.0, 75.0, 95.0, 150.0, 210.0, 250.0, 300.0};
        double[] Y = {0.0, 10.0, 15.0, 25.0, 35.0, 45.0, 65.0, 70.0, 75.0, 80.0};
        for (int i = 0; i < X.length; i++) {
            assertEquals(Y[i], spline.evaluate(X[i]), 1e-9);
        }
    }

    @Test
    void evaluate_belowDomain_throws() {
        TurbulenceSpline spline = new TurbulenceSpline();
        assertThrows(IllegalArgumentException.class, () -> spline.evaluate(-0.1));
        assertThrows(IllegalArgumentException.class, () -> spline.evaluate(301.0));
    }
}
