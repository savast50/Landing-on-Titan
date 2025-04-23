package project1_2.Physics;

import java.util.*;

import project1_2.odesolver.RK4Solver;

public class Equations {
    private ArrayList<Planet> planets = new ArrayList<>();
    
    public static void main(String[] args) {
        String FileName = "project1_2\\src\\main\\java\\project1_2\\Physics\\IC.csv";
        CSVreader file = new CSVreader();
        file.parser(FileName);
        ArrayList<String> names = file.getName();
        ArrayList<ArrayList<Double>> position = file.getCoord();
        ArrayList<ArrayList<Double>> speed = file.getspeed();
        ArrayList<Double> mass = file.getmass();
        ArrayList<Planet> planets = new ArrayList<>();
        int size = names.size()*position.get(0).size()*2;
        double[] y = new double[size];

        int l = position.get(0).size()*2;
        for(int i = 0; i<names.size(); i++){
            planets.add(new Planet(names.get(i), position.get(i), speed.get(i), mass.get(i)));
            for(int j = 0; j<l/2; j++){
                y[l*i+j] = position.get(i).get(j);
                y[l*i+l/2+j] = speed.get(i).get(j);   
            }
        }
        //planets.get(3).Forces(planets);
        Equations equations = new Equations(planets);

        // varibales
        double years = 3600*24*365;
        double minute = 60;

        RK4Solver RK4 = new RK4Solver();
        double[] t_span = {0.0, 4*years};
        ArrayList<Double>[] traj = RK4.solve(y, t_span, 3*minute, equations);
        System.out.println("Done");

        CSVwriter result = new CSVwriter();
        result.write(traj, "resultnew.csv", names);
        System.out.println("csv");

    }
    public Equations(ArrayList<Planet> planets){
        this.planets = planets;
    }
    public double[] f(double t, double[] y){
        updatePos(y);
        double[] ydot = y.clone();
        for(int i = 0; i<this.planets.size(); i++){
            Planet p = planets.get(i);
            ArrayList<Double> k = p.yDot(planets);
            for(int j = 0 ; j<k.size();j++)
                ydot[k.size()*i+j] = k.get(j);
        }
        return ydot;
    }
    public void updatePos(double[] y){
        int l = y.length/planets.size(); //length of blocks
        for(int i = 0; i<planets.size(); i++){
            ArrayList<Double> v = new ArrayList<>();
            ArrayList<Double> pos = new ArrayList<>();
            for(int j = 0; j<l/2;j++){
                v.add(y[l*i+l/2+j]);
                pos.add(y[l*i+j]);
            }
            planets.get(i).setCoord(pos);
            planets.get(i).setspeed(v);
        }
    }
}
