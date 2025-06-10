package project1_2.odesolver;

import java.util.*;

import project1_2.Physics.Equations;

public class RK4Solver implements ODESolver{
    double f(double t, double y){
        return -2 * y;
    }
    @Override
    /** solver for Runge-Kutta order 4
     * @param initialValues the initial value of the system
     * @param t_span the time span of the solver
     * @param stepSize the time step use for the solver
     * @param systemofEquation the system of equation use for the solver
     * @return the solution of the system
    */
    public ArrayList<Double>[] solve(double[] initialValues, double[] t_span, double stepSize, ODESystem systemOfEquations) {
        if (initialValues == null || initialValues.length == 0) {
            throw new IllegalArgumentException("initialValues cannot be null or empty.");
        }
        if (t_span == null || t_span.length != 2) {
            throw new IllegalArgumentException("t_span must be an array of two doubles [t_start, t_end].");
        }
        if (stepSize <= 0) {
            throw new IllegalArgumentException("stepSize must be positive.");
        }
        if (systemOfEquations == null) {
            throw new IllegalArgumentException("systemOfEquations cannot be null.");
        }

        double t_start = t_span[0];
        double t_end = t_span[1];

        // Determine the number of variables in the system
        int numVariables = initialValues.length;

        // Initialize the list to store the results
        // results[0] will store time values.
        // results[i+1] will store the i-th state variable X[i].
        @SuppressWarnings("unchecked")
        ArrayList<Double>[] results = new ArrayList[numVariables + 1]; // +1 for time
        for (int i = 0; i < numVariables + 1; i++) {
            results[i] = new ArrayList<>();
        }

        // Initialize the current state vector X
        double[] X = new double[numVariables];
        System.arraycopy(initialValues, 0, X, 0, numVariables);

        double t = t_start;

        // Store initial values (time and state variables)
        results[0].add(t); // Add initial time
        for (int i = 0; i < numVariables; i++) {
            results[i + 1].add(X[i]); // Add initial state variable X[i] to results[i+1]
        }

        // RK4 integration loop
        while (t < t_end) {
            // Ensure we don't overshoot t_end with the last step
            double currentStepSize = Math.min(stepSize, t_end - t);

            // Calculate k1
            double[] k1_derivs = systemOfEquations.f(t, X);
            double[] k1 = new double[numVariables];
            for (int i = 0; i < numVariables; i++) {
                k1[i] = currentStepSize * k1_derivs[i];
            }

            // Calculate k2
            double[] X_k1_intermediate = new double[numVariables];
            for (int i = 0; i < numVariables; i++) {
                X_k1_intermediate[i] = X[i] + 0.5 * k1[i];
            }
            double[] k2_derivs = systemOfEquations.f(t + 0.5 * currentStepSize, X_k1_intermediate);
            double[] k2 = new double[numVariables];
            for (int i = 0; i < numVariables; i++) {
                k2[i] = currentStepSize * k2_derivs[i];
            }

            // Calculate k3
            double[] X_k2_intermediate = new double[numVariables];
            for (int i = 0; i < numVariables; i++) {
                X_k2_intermediate[i] = X[i] + 0.5 * k2[i];
            }
            double[] k3_derivs = systemOfEquations.f(t + 0.5 * currentStepSize, X_k2_intermediate);
            double[] k3 = new double[numVariables];
            for (int i = 0; i < numVariables; i++) {
                k3[i] = currentStepSize * k3_derivs[i];
            }

            // Calculate k4
            double[] X_k3_intermediate = new double[numVariables];
            for (int i = 0; i < numVariables; i++) {
                X_k3_intermediate[i] = X[i] + k3[i];
            }
            double[] k4_derivs = systemOfEquations.f(t + currentStepSize, X_k3_intermediate);
            double[] k4 = new double[numVariables];
            for (int i = 0; i < numVariables; i++) {
                k4[i] = currentStepSize * k4_derivs[i];
            }

            // Update X (the state vector)
            for (int i = 0; i < numVariables; i++) {
                X[i] = X[i] + (k1[i] + 2 * k2[i] + 2 * k3[i] + k4[i]) / 6.0;
            }

            // Update time
            t += currentStepSize;

            // Store the updated state (time and state variables)
            results[0].add(t); // Add current time
            for (int i = 0; i < numVariables; i++) {
                results[i + 1].add(X[i]); // Add current state variable X[i] to results[i+1]
            }
        }

        return results;
    }

    // public ArrayList<Double>[] solve(double[] initialValues, double[] t_span, double stepSize, ODESystem systemOfEquations){

    //     int varLength = initialValues.length;
    //     double[] X = initialValues.clone();
        
    //     @SuppressWarnings("unchecked")
    //     ArrayList<Double>[] res = new ArrayList[varLength + 1];

    //     for(int i = 0; i < varLength + 1; i++)
    //         res[i] = new ArrayList<Double>();


    //     double t_start = t_span[0];
    //     double t_stop = t_span[1];
    //     double t = t_start;
    

    //     double[] k1, k2, k3, k4, tmp;

    //     while( t < t_stop) {
    //         double h = Math.min(stepSize, t_stop - t);

    //         k1 = systemOfEquations.f(t, X);
    //         double[] tmp1 = MultVec(h/2., k1);
    //         k2 = systemOfEquations.f(t + h/2., AddVec(X, tmp1));
    //         double[] tmp2 = MultVec(h/2., k2);
    //         k3 = systemOfEquations.f(t + h/2., AddVec(X, tmp2));
    //         double[] tmp3 = MultVec(h, k3);
    //         k4 = systemOfEquations.f(t + h, AddVec(X, tmp3));

    //         tmp = AddVec(k1, k4);
    //         tmp = AddVec(tmp, MultVec(2., k2));
    //         tmp = AddVec(tmp, MultVec(2., k3));
    //         tmp = MultVec(h/6., tmp);
    //         X = AddVec(X, tmp);
    //         res[0].add(t);
    //         for(int i = 0; i < varLength; i++)
    //             res[i+1].add(X[i]);
    //         t += h;
    //     }

    //     return res;
    // }

    /** step for Runge-Kutta order 4
     * @param initialValues the initial value of the system
     * @param stepSize the time step use for the solver
     * @param systemofEquation the system of equation use for the solver
     * @return the step size
    */
    @Override
    public double[] step(double[] initialValues, double stepSize, ODESystem systemOfEquations) {
        double[] X = initialValues.clone();
        double t = 0.0;

        double[] k1 = systemOfEquations.f(t, X);
        double[] k2 = systemOfEquations.f(t + stepSize / 2.0, AddVec(X, MultVec(stepSize / 2.0, k1)));
        double[] k3 = systemOfEquations.f(t + stepSize / 2.0, AddVec(X, MultVec(stepSize / 2.0, k2)));
        double[] k4 = systemOfEquations.f(t + stepSize, AddVec(X, MultVec(stepSize, k3)));

        double[] delta = AddVec(
            AddVec(k1, MultVec(2.0, k2)),
            AddVec(MultVec(2.0, k3), k4)
        );
        delta = MultVec(stepSize / 6.0, delta);

        double[] newX = AddVec(X, delta);

        // Create result array: first element is t (still 0), followed by the new values
        double[] result = new double[1 + newX.length];
        result[0] = t + stepSize;  // optionally update t here (currently unused outside)
        System.arraycopy(newX, 0, result, 1, newX.length);

        return result;
    }

    /** solver for Runge-Kutta order 4
     * @param initialValues the initial value of the system
     * @param t_span the time span of the solver
     * @param stepSize the time step use for the solver
     * @param systemofEquation the system of equation use for the solver
     * @return the solution of the system
    */
    public ArrayList<Double>[] solve(double[] initialValues, double[] t_span, double stepSize, Equations systemOfEquations){
        double h = stepSize;

        int varLength = initialValues.length;
        double[] X = initialValues.clone();
        
        @SuppressWarnings("unchecked")
        ArrayList<Double>[] res = new ArrayList[varLength + 1];

        for(int i = 0; i < varLength + 1; i++)
            res[i] = new ArrayList<Double>();


        double t_start = t_span[0];
        double t_stop = t_span[1];
        double t = t_start;
    

        double[] k1, k2, k3, k4, tmp;

        while( t < t_stop) {
   
            k1 = systemOfEquations.f(t, X);
            tmp = MultVec(h/2., k1);
            k2 = systemOfEquations.f(t + h/2., AddVec(X, tmp));
            tmp = MultVec(h/2., k2);
            k3 = systemOfEquations.f(t + h/2., AddVec(X, tmp));
            tmp = MultVec(h, k3);
            k4 = systemOfEquations.f(t + h, AddVec(X, tmp));

            tmp = AddVec(k1, k4);
            tmp = AddVec(tmp, MultVec(2., k2));
            tmp = AddVec(tmp, MultVec(2., k3));
            tmp = MultVec(h/6., tmp);
            X = AddVec(X, tmp);
            res[0].add(t);
                for(int i = 0; i < varLength; i++)
                    res[i+1].add(X[i]);
            t += h;
            systemOfEquations.updatePos(X);
        }

        return res;
    }
    /** multiplication of vector
     * @param a the element that we use for the multiplication
     * @param v the second vector
     * @return the result
    */
    private double[] MultVec(double a, double[] v) {
        double[] w = new double[v.length];
        for(int i = 0; i < v.length; i++)
            w[i] = a * v[i];
        return w;
    }
    /** addition of vector
     * @param v1 the first vector
     * @param v2 the second vector
     * @return the result
    */
    private double[] AddVec(double[] v1, double[] v2) {
        double[] w = new double[v1.length];
        for(int i = 0; i < v1.length; i++)
            w[i] = v1[i] + v2[i];
        return w;
    }
    public static void main(String[] args){
        double[] initialValues = {1};
        double[] t_span = {0.0 , 10.0};
        double stepSize = 1;

        ODEParser odeParser = new ODEParser();
        ODESystem odeSystem = null;
        try {
            odeSystem = odeParser.parse(new String[]{"y' = -2 * y"});
        }
        catch (ODEParser.ParseError e){
            System.out.println(e.toString());
            return;
        }
        RK4Solver solver = new RK4Solver();
        ArrayList<Double>[] res = solver.solve(initialValues, t_span, stepSize, odeSystem);
        for(int i = 0; i < res.length; i++)
        System.out.println(res[i]);
    }
}