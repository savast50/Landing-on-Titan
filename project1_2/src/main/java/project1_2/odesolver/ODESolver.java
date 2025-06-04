package project1_2.odesolver;
import java.util.*;
public interface ODESolver{
    ArrayList<Double>[] solve(double[] initialValues, double[] t_span, double stepSize, ODESystem systemOfEquations);
    default double[] step(double[] initialValues, double stepSize, ODESystem systemOfEquations){
        return new double[0];
    }
}   