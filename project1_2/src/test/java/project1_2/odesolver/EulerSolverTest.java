package project1_2.odesolver;

import java.util.ArrayList;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import org.junit.jupiter.api.Test;

public class EulerSolverTest {

    private static final double DEFAULT_DELTA = 1e-2; // Default tolerance - Lead to test errors
    private static final double RELAXED_DELTA_EULER = 2e-2; // Relaxed tolerance for specific Euler tests

    // Define a simple ODE: dy/dt = -0.5 * y
    // Analytical solution: y(t) = y(0) * exp(-0.5 * t)
    private static class SimpleTestODESystem extends ODESystem {
        public SimpleTestODESystem() {
            // Define the function dy/dt = -0.5 * y
            // y is y[0]
            Function eq1 = (t, y_arr) -> -0.5 * y_arr[0];
            this.addAST(eq1); // Using addAST to add our native function
            this.setNames(new String[]{"y"}, null); // One dependent variable "y"
        }
    }
    
    // Define another simple ODE: dy/dt = t
    // Analytical solution: y(t) = 0.5 * t^2 + y(0)
    private static class SimpleTimeTestODESystem extends ODESystem {
        public SimpleTimeTestODESystem() {
            Function eq1 = (t, y_arr) -> t;
            this.addAST(eq1);
            this.setNames(new String[]{"y"}, null);
        }
    }

    @Test
    void testSolve_exponentialDecay() {
        EulerSolver solver = new EulerSolver();
        ODESystem system = new SimpleTestODESystem();

        double[] initialValues = {1.0}; // y(0) = 1
        double[] t_span = {0.0, 2.0};   // from t=0 to t=2
        double stepSize = 0.01;

        ArrayList<Double>[] results = solver.solve(initialValues, t_span, stepSize, system);

        assertNotNull(results, "Solver result should not be null.");
        assertEquals(2, results.length, "Result should have 2 arrays (time and y0).");
        
        ArrayList<Double> timePoints = results[0];
        ArrayList<Double> y_values = results[1];

        assertFalse(timePoints.isEmpty(), "Time points should not be empty.");
        assertFalse(y_values.isEmpty(), "Y values should not be empty.");
        assertEquals(timePoints.size(), y_values.size(), "Time and Y value lists should have the same size.");

        // Check the last point
        double last_t = timePoints.get(timePoints.size() - 1);
        double last_y_numerical = y_values.get(y_values.size() - 1);
        double last_y_analytical = initialValues[0] * Math.exp(-0.5 * last_t);
        
        // Compare numerical result at the final time step with the analytical solution.
        assertEquals(last_y_analytical, last_y_numerical, DEFAULT_DELTA, 
                     "Numerical solution at t=" + last_t + " deviates too much from analytical solution.");
    }

    @Test
    void testSolve_timeDependent() {
        EulerSolver solver = new EulerSolver();
        ODESystem system = new SimpleTimeTestODESystem(); // dy/dt = t

        double[] initialValues = {0.0}; // y(0) = 0
        double[] t_span = {0.0, 3.0};   
        double stepSize = 0.01;

        ArrayList<Double>[] results = solver.solve(initialValues, t_span, stepSize, system);
        
        ArrayList<Double> timePoints = results[0];
        ArrayList<Double> y_values = results[1];

        double last_t = timePoints.get(timePoints.size() - 1);
        double last_y_numerical = y_values.get(y_values.size() - 1);
        double last_y_analytical = 0.5 * last_t * last_t + initialValues[0]; // Analytical: y(t) = 0.5 * t^2 + y(0)
        
        assertEquals(last_y_analytical, last_y_numerical, RELAXED_DELTA_EULER, // Using relaxed delta
                     "Numerical solution for dy/dt=t at t=" + last_t + " deviates too much.");
    }

    @Test
    void testSolve_multipleVariables() {
        EulerSolver solver = new EulerSolver();
        // System: dx/dt = -y, dy/dt = x (simple harmonic oscillator).
        // Analytical: x(t)=cos(t), y(t)=sin(t) for x(0)=1, y(0)=0.
        ODESystem system = new ODESystem() {
            {
                Function eqX = (t, vars) -> -vars[1]; 
                Function eqY = (t, vars) -> vars[0];  
                addAST(eqX);
                addAST(eqY);
                setNames(new String[]{"x", "y"}, null);
            }
        };
        
        double[] initialValues = {1.0, 0.0}; 
        double[] t_span = {0.0, Math.PI};    
        double stepSize = 0.001; 

        ArrayList<Double>[] results = solver.solve(initialValues, t_span, stepSize, system);

        assertEquals(3, results.length, "Result should have 3 arrays (time, x, y).");
        ArrayList<Double> timePoints = results[0];
        ArrayList<Double> x_values = results[1];
        ArrayList<Double> y_values = results[2];

        double last_t = timePoints.get(timePoints.size() - 1);
        double last_x_numerical = x_values.get(x_values.size() - 1);
        double last_y_numerical = y_values.get(y_values.size() - 1);

        double last_x_analytical = Math.cos(last_t);
        double last_y_analytical = Math.sin(last_t);

        double multiVarDelta = 5e-2; // Euler method has larger error for oscillatory systems.
        assertEquals(last_x_analytical, last_x_numerical, multiVarDelta, "Numerical x(t) for oscillator deviates too much.");
        assertEquals(last_y_analytical, last_y_numerical, multiVarDelta, "Numerical y(t) for oscillator deviates too much.");
    }
}
