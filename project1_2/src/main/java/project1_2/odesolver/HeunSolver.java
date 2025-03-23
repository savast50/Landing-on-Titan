package project1_2.odesolver;
public class HeunSolver implements ODESolver{
    double f(double t, double y){
        return -2 * y;
    }
    @Override
    public double[] solve(double[] initialValues, double start, double end, double stepSize, ODESystem systemOfEquations){
        int variablesLen = initialValues.length;
        double[] y = initialValues.clone();
        double t = start;
        
        double[] yPredict = new double[variablesLen];
        double[] f1 = new double[variablesLen];
        double[] f2 = new double[variablesLen];

        while (t < end){
            f1 = systemOfEquations.f(t, y);

            for (int i = 0; i < variablesLen; i++) {
                yPredict[i] = y[i] + stepSize * f1[i];
            }

            f2 = systemOfEquations.f(t + stepSize, yPredict);

            for (int i = 0; i < variablesLen; i++) {
                y[i] = y[i] + (stepSize / 2) * (f1[i] + f2[i]); 
            }
            t += stepSize;
            System.out.println("t = "  + t + ", y = " + y[0]);
            System.out.println("Actual value: " + Math.exp(-2.0 * t));
        }

        return y;
    }
    public static void main(String[] args){
        double[] initialValues = {1};
        double start = 0;
        double end = 10;
        double stepSize = 0.01;

        ODEParser odeParser = new ODEParser();
        ODESystem odeSystem = null;
        try {
            odeSystem = odeParser.parse(new String[]{"y' = -2 * y"});
        }
        catch (ODEParser.ParseError e){
            System.out.println(e.toString());
            return;
        }
        HeunSolver solver = new HeunSolver();
        solver.solve(initialValues, start, end, stepSize, odeSystem);
    }
}
