package project1_2.odesolver;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.util.ArrayList;
import java.util.List;

import project1_2.odesolver.ODEParser.ParseError;

public class LogLogPlot {
    public static double[] logspace(double start, double stop, int numPoints) {
        double[] result = new double[numPoints];
        double logStart = Math.log10(start);
        double logStop = Math.log10(stop);
        double step = (logStop - logStart) / (numPoints - 1);

        for (int i = 0; i < numPoints; i++) {
            result[i] = Math.pow(10, logStart + i * step);
        }
        return result;
    }
    static double[] stepSizes(){
        return logspace(0.00001, 1.0, 1000);
    }
    static String prepareCSV(double[] stepSizes){
        String csv = "";
        csv += "Solver,";
        for (int i = 0; i < stepSizes.length;i++){
            csv += stepSizes[i];
            if (i < stepSizes.length - 1){
                csv += ",";
            }
        }
        return csv;
    }
    public static void main(String[] args) throws IOException{
        double[] stepSizes = stepSizes();
        String csv = prepareCSV(stepSizes);

        String[] solverOptions = {"Euler", "Runge-Kutta 4", "Heun"};

        double zeta = 0.1;
        double omega = Math.TAU;
        String[] equations = {
            "y' = y * sin(t)"
        };
        double[] initialValues = new double[]{1.0};
        double[] t_span = new double[]{0.0, Math.PI};
        ODESystem odeSystem = null;
        double actualSolution = Math.exp((1.0-Math.cos(t_span[1])));
        try{
            ODEParser parser = new ODEParser();
            odeSystem = parser.parse(equations);
        }
        catch(ParseError err){
            System.out.println(err.toString());
            return;
        }
        
        for (int i = 0; i < solverOptions.length; i++){
            csv += "\n" + solverOptions[i] + ",";
            for (int j = 0; j < stepSizes.length; j++){
                double stepSize = stepSizes[j];
                ODESolver solver = null;
                switch (solverOptions[i]){
                    case "Euler":
                        solver = new EulerSolver();
                        break;
                    case "Runge-Kutta 4":
                        solver = new RK4Solver();
                        break;
                    case "Heun":
                        solver = new HeunSolver();
                        break;
                }
                //double[] t_span = new double[]{0.0, stepSize};
                ArrayList<Double>[] array = solver.solve(initialValues, t_span, stepSize, odeSystem);
                double solution = array[1].getLast();
                //double solution = solver.step(initialValues, stepSize, odeSystem)[1];
                //double actualSolution = -2.5 * stepSize * stepSize + 1.0;
                double err = Math.abs(solution - actualSolution);
                //System.out.println(solution +"," + actualSolution);
                csv += err;
                if (j < stepSizes.length - 1){
                    csv += ",";
                }
            }
        }
        
        Path path = Path.of("loglog.csv");
        Files.writeString(path, csv, StandardOpenOption.CREATE, StandardOpenOption.TRUNCATE_EXISTING);
    
    }
    public static double[][] solveDampedOscillator(double omega, double zeta, 
                                                   double x0, double v0, double[] tSpan) {
        
        int n = tSpan.length;
        double[][] result = new double[2][n]; // [0] = position, [1] = velocity
        
        if (zeta < 1.0) {
            // Underdamped case (zeta < 1)
            double omegaD = omega * Math.sqrt(1 - zeta * zeta); // Damped frequency
            double alpha = zeta * omega; // Decay rate
            
            // Constants determined from initial conditions
            double A = x0;
            double B = (v0 + alpha * x0) / omegaD;
            
            for (int i = 0; i < n; i++) {
                double t = tSpan[i];
                double expTerm = Math.exp(-alpha * t);
                double cosTerm = Math.cos(omegaD * t);
                double sinTerm = Math.sin(omegaD * t);
                
                // Position: x(t) = e^(-alpha*t) * [A*cos(omegaD*t) + B*sin(omegaD*t)]
                result[0][i] = expTerm * (A * cosTerm + B * sinTerm);
                
                // Velocity: x'(t) = derivative of position
                result[1][i] = expTerm * ((-alpha * A + omegaD * B) * cosTerm + 
                                         (-alpha * B - omegaD * A) * sinTerm);
            }
            
        } else if (zeta == 1.0) {
            // Critically damped case (zeta = 1)
            double alpha = omega; // alpha = zeta * omega = omega
            
            // Constants determined from initial conditions
            double A = x0;
            double B = v0 + alpha * x0;
            
            for (int i = 0; i < n; i++) {
                double t = tSpan[i];
                double expTerm = Math.exp(-alpha * t);
                
                // Position: x(t) = e^(-alpha*t) * (A + B*t)
                result[0][i] = expTerm * (A + B * t);
                
                // Velocity: x'(t) = e^(-alpha*t) * (B - alpha*(A + B*t))
                result[1][i] = expTerm * (B - alpha * (A + B * t));
            }
            
        } else {
            // Overdamped case (zeta > 1)
            double discriminant = Math.sqrt(zeta * zeta - 1);
            double r1 = -omega * (zeta - discriminant); // First root
            double r2 = -omega * (zeta + discriminant); // Second root
            
            // Constants determined from initial conditions
            // x0 = A + B, v0 = r1*A + r2*B
            double A = (v0 - r2 * x0) / (r1 - r2);
            double B = x0 - A;
            
            for (int i = 0; i < n; i++) {
                double t = tSpan[i];
                double exp1 = Math.exp(r1 * t);
                double exp2 = Math.exp(r2 * t);
                
                // Position: x(t) = A*e^(r1*t) + B*e^(r2*t)
                result[0][i] = A * exp1 + B * exp2;
                
                // Velocity: x'(t) = r1*A*e^(r1*t) + r2*B*e^(r2*t)
                result[1][i] = r1 * A * exp1 + r2 * B * exp2;
            }
        }
        
        return result;
    }
}
