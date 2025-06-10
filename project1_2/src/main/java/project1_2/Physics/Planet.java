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
  /**
    * Creat the object planet.
    * @param name this is the name of the celestial body.
    * @param position the 3 coordonate of the planet
    * @param speed the 3 value of speed
    * @param mass the mass of the celestial body
  */
  public Planet(String name, ArrayList<Double> position, ArrayList<Double> speed, double mass) {
    this.name = name;
    this.coord = position;
    this.speed = speed;
    this.mass = mass;
    this.traj.add(position);
    this.vel.add(speed);
  }
  /**
    * get the name of the planet.
    * @return the name of the planet
  */
  public String getName() {
    return name;
  }
  /**
    * get the coordonate of the planet.
    * @return the coordonate of the planet
  */
  public ArrayList<Double> getCoord() {
    return coord;
  }
  /**
    * get the speed of the planet.
    * @return the speed of the planet
  */
  public ArrayList<Double> getspeed() {
    return speed;
  }
  /**
    * get the mass of the planet.
    * @return the mass of the planet
  */
  public double getmass() {
    return mass;
  }
  /**
    * get the trajectory of the planet.
    * @return the trajectory of the planet
  */
  public ArrayList<ArrayList<Double>> getTraj(){
    return traj;
  }
  /**
    * get the speed of in x,y and z at each step of the planet.
    * @return the speed of the planet
  */
  public ArrayList<ArrayList<Double>> getVel(){
    return vel;
  }
  /**
    * set the name of the planet.
    * @param name name of the planet
  */
  public void setName(String name) {
    this.name = name;
  }  
  /**
    * set the coordonate of the planet.
    * @param coord coordonate of the planet
  */
  public void setCoord(ArrayList<Double> coord) {
    this.traj.add(coord);
    this.coord = coord;
  }
  /**
    * set the speed of the planet.
    * @param speed speed of the planet
  */
  public void setspeed(ArrayList<Double> speed) {
    this.vel.add(speed);
    this.speed = speed;
  }
  /**
    * set the mass of the planet.
    * @param mass mass of the planet
  */
  public void setmass(double mass) {
    this.mass = mass;
  }
  /**
    * set the trajectory of the planet.
    * @param traj trajectory of the planet
  */
  public void setTraj(ArrayList<ArrayList<Double>> traj){
    this.traj = traj;
  }
  /**
    * set the speed at each step  of the planet.
    * @param vel speed at each step of the planet
  */
  public void setVel(ArrayList<ArrayList<Double>> vel){
    this.vel = vel;
  }
  /**
    * compute the forces in x,y and z.
    * @param planets the different planets of the solar system
    * @return a arrayList that contain the 3 forces
  */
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
  /**
    * Creat the system of equation for the solver.
    * @param planets the different planets of the solar system
    * @return a system of equation for all the palents
  */
  public ArrayList<Double> yDot(ArrayList<Planet> planets) {
    ArrayList<Double> out = new ArrayList<>(speed);
    ArrayList<Double> forces = Forces(planets);
    for (double F : forces) {
      out.add(F / mass);
    }
    return out;
  }
}
