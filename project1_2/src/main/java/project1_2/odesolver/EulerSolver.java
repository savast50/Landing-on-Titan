package project1_2.odesolver;

import java.util.ArrayList;

import project1_2.Physics.Equations;

public class EulerSolver implements ODESolver {

    @Override
    public ArrayList<Double>[] solve(double[] initialValues, double[] t_span, double stepSize, ODESystem systemOfEquations) {
        int variablesLen = initialValues.length;
        double[] y = initialValues.clone();
        double t_start = t_span[0];
        double t_stop = t_span[1];
        
        @SuppressWarnings("unchecked")
        ArrayList<Double>[] res = new ArrayList[variablesLen + 1];
        for (int i = 0; i < variablesLen + 1; i++) {
            res[i] = new ArrayList<Double>();
        }

        double t = t_start;

        while (t <= t_stop) {
            res[0].add(t);
            for (int i = 0; i < variablesLen; i++) {
                res[i + 1].add(y[i]);
            }

            double[] f = systemOfEquations.f(t, y);

            for (int i = 0; i < variablesLen; i++) {
                y[i] = y[i] + stepSize * f[i];
            }

            t += stepSize;
        }

        return res;
    }
    public ArrayList<Double>[] solve(double[] initialValues, double[] t_span, double stepSize, Equations systemOfEquations) {
        int variablesLen = initialValues.length;
        double[] y = initialValues.clone();
        double t_start = t_span[0];
        double t_stop = t_span[1];
        
        @SuppressWarnings("unchecked")
        ArrayList<Double>[] res = new ArrayList[variablesLen + 1];
        for (int i = 0; i < variablesLen + 1; i++) {
            res[i] = new ArrayList<Double>();
        }

        double t = t_start;

        while (t < t_stop) {
            res[0].add(t);
            for (int i = 0; i < variablesLen; i++) {
                res[i + 1].add(y[i]);
            }

            double[] f = systemOfEquations.f(t, y);

            for (int i = 0; i < variablesLen; i++) {
                y[i] = y[i] + stepSize * f[i];
            }

            t += stepSize;
            systemOfEquations.updatePos(y);
        }

        return res;
    }
    public ArrayList<Double>[] solve(double[] initialValues, double[] t_span, double stepSize, Equations systemOfEquations) {
        int variablesLen = initialValues.length;
        double[] y = initialValues.clone();
        double t_start = t_span[0];
        double t_stop = t_span[1];
        
        @SuppressWarnings("unchecked")
        ArrayList<Double>[] res = new ArrayList[variablesLen + 1];
        for (int i = 0; i < variablesLen + 1; i++) {
            res[i] = new ArrayList<Double>();
        }

        double t = t_start;

        while (t < t_stop) {
            res[0].add(t);
            for (int i = 0; i < variablesLen; i++) {
                res[i + 1].add(y[i]);
            }

            double[] f = systemOfEquations.f(t, y);

            for (int i = 0; i < variablesLen; i++) {
                y[i] = y[i] + stepSize * f[i];
            }

            t += stepSize;
            systemOfEquations.updatePos(y);
        }

        return res;
    }

    public static void main(String[] args) {
        double[] initialValues = {1};
        double[] t_span = {0.0, 10.0};
        double stepSize = 0.01;

        ODEParser odeParser = new ODEParser();
        ODESystem odeSystem;
        try {
            odeSystem = odeParser.parse(new String[]{
                    "y' = -2 * y"
            });
        } catch (ODEParser.ParseError e) {
            System.out.println(e.toString());
            return;
        }

        EulerSolver solver = new EulerSolver();
        ArrayList<Double>[] res = solver.solve(initialValues, t_span, stepSize, odeSystem);

        for (int i = 0; i < res.length; i++) {
            System.out.println("Parameter  " + (i+1) + ": " + res[i]);
        }
    }
}
