package project1_2.odesolver;

import java.util.*;

import project1_2.Physics.Equations;

public class RK4Solver implements ODESolver{
    double f(double t, double y){
        return -2 * y;
    }
    @Override
    public ArrayList<Double>[] solve(double[] initialValues, double[] t_span, double stepSize, ODESystem systemOfEquations){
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
            res[0].add(t);
            for(int i = 0; i < varLength; i++)
                res[i+1].add(X[i]);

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
            t += h;
        }

        return res;
    }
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

    private double[] MultVec(double a, double[] v) {
        double[] w = new double[v.length];
        for(int i = 0; i < v.length; i++)
            w[i] = a * v[i];
        return w;
    }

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