package project1_2.odesolver;

public class EulerSolver implements ODESolver {

    @Override
    public double[] solve(double[] initialValues, double start, double end, double stepSize, ODESystem systemOfEquations) {
        int variablesLen = initialValues.length;
        double[] y = initialValues.clone();
        double t = start;

        while (t < end) {
            double[] f = systemOfEquations.f(t, y);

            for (int i = 0; i < variablesLen; i++) {
                y[i] = y[i] + stepSize * f[i];
            }

            t += stepSize;

            System.out.println("t = " + t + ", y = " + y[0]);
        }

        return y;
    }

    public static void main(String[] args) {
        double[] initialValues = {1,0};
        double start = 0;
        double end = 10;
        double stepSize = 0.01;

        ODEParser odeParser = new ODEParser();
        ODESystem odeSystem;
        try {
            odeSystem = odeParser.parse(new String[]{"y1' = y2",
                    "y2' = -0.2 * y2 - y1"});
        } catch (ODEParser.ParseError e) {
            System.out.println(e.toString());
            return;
        }

        EulerSolver solver = new EulerSolver();
        solver.solve(initialValues, start, end, stepSize, odeSystem);
    }
}
