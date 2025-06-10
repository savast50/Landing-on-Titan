package project1_2.odesolver;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

import project1_2.odegui.LineGraph.DoublePoint;
import project1_2.odesolver.ODEParser.ParseError;

public class LogLogPlot {
    public static final double MIN_H = 0.00001;
    public static final double MAX_H = 1.0;
    public static final int NUM_POINTS = 1000;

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
        return logspace(MIN_H, MAX_H, NUM_POINTS);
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
    public class LogLogOutput{
        public HashMap<String, ArrayList<double[]>> solvers = new HashMap<>();
        public HashMap<String, ArrayList<double[]>> theoreticalLines = new HashMap<>();
    }
    public static LogLogOutput calculate(){
        LogLogPlot plot = new LogLogPlot();


        LogLogOutput output = plot.new LogLogOutput();

        double[] stepSizes = stepSizes();

        String[] solverOptions = {"Euler", "Runge-Kutta 4", "Heun"};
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
            return null;
        }
        
        for (int i = 0; i < solverOptions.length; i++){
            ArrayList<double[]> errs = new ArrayList<>();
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
                //double solution = array[1].get(array[1].size() - 1);
                //double solution = solver.step(initialValues, stepSize, odeSystem)[1];
                //double actualSolution = -2.5 * stepSize * stepSize + 1.0;
                double err = Math.abs(solution - actualSolution);
                //System.out.println(solution +"," + actualSolution);
                double[] point = new double[]{
                    Math.log10(stepSize), 
                    Math.log10(err)
                };
                errs.add(point);
            }
            output.solvers.put(solverOptions[i], errs);
        }

        ArrayList<double[]> slope1 = generateConvergenceLine(stepSizes, 1e-3, 1e-6, 1); // O(h)
        ArrayList<double[]> slope2 = generateConvergenceLine(stepSizes, 1e-3, 1e-6, 2); // O(h^2)
        ArrayList<double[]> slope4 = generateConvergenceLine(stepSizes, 1e-3, 1e-6, 4); // O(h^4)
        output.theoreticalLines.put("O(h)", slope1);
        output.theoreticalLines.put("O(h^2)", slope2);
        output.theoreticalLines.put("O(h^4)", slope4);

        return output;
    }
    public static void main(String[] args) throws IOException{
        double[] stepSizes = stepSizes();
        String csv = prepareCSV(stepSizes);

        String[] solverOptions = {"Euler", "Runge-Kutta 4", "Heun"};

        double zeta = 0.1;
        double omega = Math.TAU;
        //double omega = 2* Math.PI;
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
                //double solution = array[1].get(array[1].size() - 1);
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
    static ArrayList<double[]> generateConvergenceLine(double[] hValues, double hRef, double errorRef, int order) {
        ArrayList<double[]> points = new ArrayList<>();
        for (double h : hValues) {
            double error = errorRef * Math.pow(h / hRef, order);
            points.add(new double[] { Math.log10(h), Math.log10(error)});
        }
        return points;
    }
}
