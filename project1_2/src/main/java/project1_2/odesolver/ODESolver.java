package project1_2.odesolver;
public interface ODESolver{
    double[] solve(double[] initialValues, double start, double end, double stepSize, ODESystem systemOfEquations);
}