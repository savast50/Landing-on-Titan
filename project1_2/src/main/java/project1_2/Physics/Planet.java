package project1_2.Physics;

import java.util.*;

public class Planet {

  private String name;
  private ArrayList<Double> coord = new ArrayList<>();
  private ArrayList<Double> speed = new ArrayList<>();
  private double mass;
  private final double G = 6.6743 * Math.pow(10, -20);
  private ArrayList<ArrayList<Double>> traj = new ArrayList<>();
  private ArrayList<ArrayList<Double>> vel = new ArrayList<>();

  public static void main(String[] args) {
    // load initial conditions
    String fileName = "project1_2\\src\\main\\java\\project1_2\\Physics\\IC.csv";
    ICReader reader = new ICReader();
    reader.parser(fileName);

    ArrayList<String> names               = reader.getName();
    ArrayList<ArrayList<Double>> position = reader.getCoord();
    ArrayList<ArrayList<Double>> speed    = reader.getspeed();
    ArrayList<Double> mass                = reader.getmass();

    ArrayList<Planet> planets = new ArrayList<>();
    for (int i = 0; i < names.size(); i++) {
      planets.add(new Planet(names.get(i), position.get(i), speed.get(i), mass.get(i)));
    }

    // Example: print each planet’s name and mass
    for (Planet p : planets) {
      System.out.println(p.getName() + " mass = " + p.getmass());
    }
  }

  public Planet(String name, ArrayList<Double> position, ArrayList<Double> speed, double mass) {
    this.name = name;
    this.coord = position;
    this.speed = speed;
    this.mass = mass;
    this.traj.add(position);
    this.vel.add(speed);
  }

  public String getName() {
    return name;
  }
  public ArrayList<Double> getCoord() {
    return coord;
  }
  public ArrayList<Double> getspeed() {
    return speed;
  }
  public double getmass() {
    return mass;
  }
  public ArrayList<ArrayList<Double>> getTraj(){
    return traj;
  }

  public ArrayList<ArrayList<Double>> getVel(){
    return vel;
  }
  public void setName(String name) {
    this.name = name;
  }
  public void setCoord(ArrayList<Double> coord) {
    this.traj.add(coord);
    this.coord = coord;
  }
  public void setspeed(ArrayList<Double> speed) {
    this.vel.add(speed);
    this.speed = speed;
  }
  public void setmass(double mass) {
    this.mass = mass;
  }
  public void setTraj(ArrayList<ArrayList<Double>> traj){
    this.traj = traj;
  }
  public void setVel(ArrayList<ArrayList<Double>> vel){
    this.vel = vel;
  }

  public ArrayList<Double> Forces(ArrayList<Planet> planets) {
    ArrayList<Double> force = new ArrayList<>();
    double Fx = 0, Fy = 0, Fz = 0;

    for (Planet other : planets) {
      if (other == this) continue;
      double dx = coord.get(0) - other.coord.get(0);
      double dy = coord.get(1) - other.coord.get(1);
      double dz = coord.get(2) - other.coord.get(2);
      double distCubed = Math.pow(Math.sqrt(dx*dx + dy*dy + dz*dz), 3);
      double mprod = G * this.mass * other.mass;
      Fx += -mprod * dx / distCubed;
      Fy += -mprod * dy / distCubed;
      Fz += -mprod * dz / distCubed;
    }

    force.add(Fx);
    force.add(Fy);
    force.add(Fz);
    return force;
  }

  public ArrayList<Double> yDot(ArrayList<Planet> planets) {
    ArrayList<Double> out = new ArrayList<>(speed);
    ArrayList<Double> forces = Forces(planets);
    for (double F : forces) {
      out.add(F / mass);
    }
    return out;
  }
}
