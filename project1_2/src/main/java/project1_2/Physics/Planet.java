package project1_2.Physics;

import java.util.*;

public class Planet{

  private String name;
  private ArrayList<Double> coord = new ArrayList<>();
  private ArrayList<Double> speed = new ArrayList<>();
  private double mass;
  //private final double G = 1.99356081 * Math.pow(10, -44);
  private final double G = 6.6743 * Math.pow(10, -20);

  public static void main(String[] args) {
      String FileName = "project1_2\\src\\main\\java\\project1_2\\Physics\\IC.csv";
      CSVreader file = new CSVreader();
      file.parser(FileName);
      ArrayList<String> names = file.getName();
      ArrayList<ArrayList<Double>> position = file.getCoord();
      ArrayList<ArrayList<Double>> speed = file.getspeed();
      ArrayList<Double> mass = file.getmass();
      ArrayList<Planet> planets = new ArrayList<>();
      
      for(int i = 0; i<names.size(); i++){
        planets.add(new Planet(names.get(i), position.get(i), speed.get(i), mass.get(i)));
      }
      //planets.get(3).Forces(planets);

  }

  public Planet (String name, ArrayList<Double> position, ArrayList<Double> speed, double mass){
      this.name = name;
      this.coord = position;
      this.speed = speed;
      this.mass = mass;
  }

  public String getName(){
    return this.name;
  }
  public ArrayList<Double> getCoord(){
    return this.coord;
  }
  public ArrayList<Double> getspeed(){
    return this.speed;
  }
  public double getmass(){
    return this.mass;
  }
  public void setName(String Name){
    this.name = Name;
  }
  public void setCoord(ArrayList<Double> Coord){
    this.coord = Coord;
  }
  public void setspeed(ArrayList<Double> speed){
    this.speed = speed;
  }
  public void setmass(double Mass){
    this.mass = Mass;
  }

  //forces of a planet in kN
  public ArrayList<Double> Forces(ArrayList<ArrayList<Double>> coords, ArrayList<Double> masses){
    ArrayList<Double> force = new ArrayList<>();
    double Fx = 0.0,Fy = 0.0, Fz = 0.0; //init for forces

    for(int j = 0; j<masses.size();j++){
      if (coords.get(j).get(0) == this.coord.get(0) && coords.get(j).get(1) == this.coord.get(1) && coords.get(j).get(2) == this.coord.get(2)) {
        continue;
      }
      double m = G * this.mass * masses.get(j);
      double x = this.coord.get(0) - coords.get(j).get(0);
      double y = this.coord.get(1) - coords.get(j).get(1);
      double z = this.coord.get(2) - coords.get(j).get(2);
      double norm = Math.pow(Math.sqrt(Math.pow(x, 2) + Math.pow(y, 2) + Math.pow(z, 2)), 3);
      Fx += m*(x/norm);
      Fy += m*(y/norm);
      Fz += m*(z/norm);
    }
    force.add(-Fx);
    force.add(-Fy);
    force.add(-Fz);
    return force;
  }
  public ArrayList<Double> Forces(ArrayList<Planet> planets){
    ArrayList<ArrayList<Double>> coords = new ArrayList<>();
    ArrayList<Double> masses = new ArrayList<>();
    for(int i = 0; i<planets.size() ; i++){
      coords.add(planets.get(i).getCoord());
      masses.add(planets.get(i).getmass());
    }
    //System.out.println(this.Forces(coords, masses));
    return this.Forces(coords, masses);
  }
  
  public ArrayList<Double> yDot(ArrayList<Planet> planets){
    ArrayList<Double> forces = this.Forces(planets);
    ArrayList<Double> yDot = new ArrayList<>();
    for(int i = 0 ; i<this.speed.size(); i++){
      yDot.add(this.speed.get(i));
    }
    for(int i = 0; i<forces.size();i++){
      yDot.add(forces.get(i)/this.mass);
    }
    return yDot;
  }
}

