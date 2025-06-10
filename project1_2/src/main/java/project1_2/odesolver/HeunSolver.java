package project1_2.odesolver;

import java.util.ArrayList;
import project1_2.Physics.Equations;
import project1_2.odesolver.ODESystem.Function;

public class HeunSolver implements ODESolver{
    double f(double t, double y){
        return -2 * y;
    }

        
    /** solver for Heun
     * @param initialValues the initial value of the system
     * @param t_span the time span of the solver
     * @param stepSize the time step use for the solver
     * @param systemofEquation the system of equation use for the solver
     * @return the solution of the system
    */
    @Override
    public ArrayList<Double>[] solve(double[] initialValues, double[] t_span, double stepSize, ODESystem systemOfEquations){
        int variablesLen = initialValues.length;
        double[] y = initialValues.clone();

        @SuppressWarnings("unchecked")
        ArrayList<Double>[] res = new ArrayList[variablesLen + 1];

        for(int i = 0; i < variablesLen + 1; i++)
            res[i] = new ArrayList<Double>();

        double[] yPredict = new double[variablesLen];
        double[] f1 = new double[variablesLen];
        double[] f2 = new double[variablesLen];

        double t_start = t_span[0];
        double t_stop = t_span[1];
        double t = t_start;

        while (t < t_stop){
            res[0].add(t);
            for(int i = 0; i < variablesLen; i++)
                res[i+1].add(y[i]);

            f1 = systemOfEquations.f(t, y);

            for (int i = 0; i < variablesLen; i++) {
                yPredict[i] = y[i] + stepSize * f1[i];
            }

            f2 = systemOfEquations.f(t + stepSize, yPredict);

            for (int i = 0; i < variablesLen; i++) {
                y[i] = y[i] + (stepSize / 2) * (f1[i] + f2[i]);
            }
            t += stepSize; 
        }

        return res;
    }
    /** solver for Heun
     * @param initialValues the initial value of the system
     * @param t_span the time span of the solver
     * @param stepSize the time step use for the solver
     * @param systemofEquation the system of equation use for the solver
     * @return the solution of the system
    */
    public ArrayList<Double>[] solve(double[] initialValues, double[] t_span, double stepSize, Equations systemOfEquations){
        int variablesLen = initialValues.length;
        double[] y = initialValues.clone();

        @SuppressWarnings("unchecked")
        ArrayList<Double>[] res = new ArrayList[variablesLen + 1];

        for(int i = 0; i < variablesLen + 1; i++)
            res[i] = new ArrayList<Double>();

        double[] yPredict = new double[variablesLen];
        double[] f1 = new double[variablesLen];
        double[] f2 = new double[variablesLen];

        double t_start = t_span[0];
        double t_stop = t_span[1];
        double t = t_start;

        while (t < t_stop){
            res[0].add(t);
            for(int i = 0; i < variablesLen; i++)
                res[i+1].add(y[i]);

            f1 = systemOfEquations.f(t, y);

            for (int i = 0; i < variablesLen; i++) {
                yPredict[i] = y[i] + stepSize * f1[i];
            }

            f2 = systemOfEquations.f(t + stepSize, yPredict);

            for (int i = 0; i < variablesLen; i++) {
                y[i] = y[i] + (stepSize / 2) * (f1[i] + f2[i]);
            }
            t += stepSize;
            systemOfEquations.updatePos(y); 
        }
        
        return res;
    }

    public static void main(String[] args){
        double[] initialValues = {1};
        double[] t_span = {0.0 , 10000.0};
        double stepSize = 0.001;

        ODESystem odeSystem = new ODESystem();
        Function nativeFun = odeSystem.new NativeFunction((t, y) -> - 2.0 * y[0]);
        odeSystem.addAST(nativeFun);

        HeunSolver solver = new HeunSolver();
        ArrayList<Double>[] res = solver.solve(initialValues, t_span, stepSize, odeSystem);
        System.out.println(res[0].get(res[0].size() - 1));
    }
}
