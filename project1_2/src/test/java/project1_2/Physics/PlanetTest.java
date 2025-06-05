package project1_2.Physics;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import org.junit.jupiter.api.Test;

public class PlanetTest {

    private final double G = 6.6743 * Math.pow(10, -20); // km^3 kg^-1 s^-2 (if distances in km)
                                                        // The value in Planet.java is 10^-20,
                                                        // ensure units are consistent.
                                                        // If positions are in km, mass in kg, then G should be km^3 kg^-1 s^-2.
                                                        // Standard G is ~6.6743e-11 m^3 kg^-1 s^-2.
                                                        // If G is 6.6743e-20, it ollama lisstimplies distances are in km.

    private static final double DELTA = 1e-9; // Tolerance for floating point comparisons

    @Test
    void testPlanetConstructorAndGetters() {
        String name = "Earth";
        ArrayList<Double> position = new ArrayList<>(List.of(1.0, 2.0, 3.0));
        ArrayList<Double> speed = new ArrayList<>(List.of(0.1, 0.2, 0.3));
        double mass = 5.972e24; // kg

        Planet earth = new Planet(name, position, speed, mass);

        assertEquals(name, earth.getName());
        assertEquals(position, earth.getCoord());
        assertEquals(speed, earth.getspeed());
        assertEquals(mass, earth.getmass(), DELTA);
    }

    @Test
    void testSetters() {
        Planet planet = new Planet("OldName", new ArrayList<>(), new ArrayList<>(), 1.0);
        
        String newName = "NewName";
        ArrayList<Double> newPosition = new ArrayList<>(List.of(10.0, 20.0, 30.0));
        ArrayList<Double> newSpeed = new ArrayList<>(List.of(1.0, 2.0, 3.0));
        double newMass = 100.0;

        planet.setName(newName);
        planet.setCoord(newPosition);
        planet.setspeed(newSpeed);
        planet.setmass(newMass);

        assertEquals(newName, planet.getName());
        assertEquals(newPosition, planet.getCoord());
        assertEquals(newSpeed, planet.getspeed());
        assertEquals(newMass, planet.getmass(), DELTA);
    }

    @Test
    void testForces_noOtherPlanets() {
        Planet earth = new Planet("Earth", 
                                  new ArrayList<>(List.of(0.0, 0.0, 0.0)),
                                  new ArrayList<>(List.of(0.0, 0.0, 0.0)),
                                  5.972e24);
        ArrayList<Planet> planets = new ArrayList<>();
        planets.add(earth); // Only earth itself

        ArrayList<Double> forces = earth.Forces(planets);
        assertNotNull(forces);
        assertEquals(3, forces.size());
        assertEquals(0.0, forces.get(0), DELTA, "Fx should be 0 with no other planets.");
        assertEquals(0.0, forces.get(1), DELTA, "Fy should be 0 with no other planets.");
        assertEquals(0.0, forces.get(2), DELTA, "Fz should be 0 with no other planets.");
    }

    @Test
    void testForces_oneOtherPlanet_simpleCase() {
        // Planet 1 (p1) at origin
        Planet p1 = new Planet("P1", 
                               new ArrayList<>(List.of(0.0, 0.0, 0.0)),
                               new ArrayList<>(List.of(0.0, 0.0, 0.0)),
                               1.0e24); // m1
        // Planet 2 (p2) at (1.0, 0.0, 0.0) km
        Planet p2 = new Planet("P2",
                               new ArrayList<>(List.of(1.0, 0.0, 0.0)),
                               new ArrayList<>(List.of(0.0, 0.0, 0.0)),
                               1.0e24); // m2
        
        ArrayList<Planet> allPlanets = new ArrayList<>(Arrays.asList(p1, p2));

        // Calculate force on p1 due to p2
        ArrayList<Double> forcesOnP1 = p1.Forces(allPlanets);
        // dx = p1.x - p2.x = 0 - 1 = -1
        // dy = 0, dz = 0
        // dist = 1
        // Fx_p1 = -G * m1 * m2 * dx / dist^3 = -G * m1 * m2 * (-1) / 1^3 = G * m1 * m2
        double expectedForceMag = G * p1.getmass() * p2.getmass() / (1.0*1.0); // F = G*m1*m2/r^2
        // Force on p1 is towards p2 (+X direction)
        assertEquals(expectedForceMag, forcesOnP1.get(0), DELTA * expectedForceMag); // Allow relative delta
        assertEquals(0.0, forcesOnP1.get(1), DELTA);
        assertEquals(0.0, forcesOnP1.get(2), DELTA);

        // Calculate force on p2 due to p1
        ArrayList<Double> forcesOnP2 = p2.Forces(allPlanets);
        // dx = p2.x - p1.x = 1 - 0 = 1
        // Fx_p2 = -G * m1 * m2 * dx / dist^3 = -G * m1 * m2 * (1) / 1^3 = -G * m1 * m2
        // Force on p2 is towards p1 (-X direction)
        assertEquals(-expectedForceMag, forcesOnP2.get(0), DELTA * expectedForceMag);
        assertEquals(0.0, forcesOnP2.get(1), DELTA);
        assertEquals(0.0, forcesOnP2.get(2), DELTA);
    }
    
    @Test
    void testYDot_noForces() {
         Planet earth = new Planet("Earth", 
                                  new ArrayList<>(List.of(0.0, 0.0, 0.0)),
                                  new ArrayList<>(List.of(1.0, 2.0, 3.0)), // vx, vy, vz
                                  5.972e24);
        ArrayList<Planet> planets = new ArrayList<>();
        planets.add(earth);

        ArrayList<Double> yDot = earth.yDot(planets);
        assertNotNull(yDot);
        assertEquals(6, yDot.size(), "yDot should have 6 components (3 speed, 3 accel).");
        // Speeds should be copied
        assertEquals(1.0, yDot.get(0), DELTA, "vx should be from initial speed.");
        assertEquals(2.0, yDot.get(1), DELTA, "vy should be from initial speed.");
        assertEquals(3.0, yDot.get(2), DELTA, "vz should be from initial speed.");
        // Accelerations should be 0 (Force/mass)
        assertEquals(0.0, yDot.get(3), DELTA, "ax should be 0.");
        assertEquals(0.0, yDot.get(4), DELTA, "ay should be 0.");
        assertEquals(0.0, yDot.get(5), DELTA, "az should be 0.");
    }

    @Test
    void testYDot_withForces() {
        Planet p1 = new Planet("P1", 
                               new ArrayList<>(List.of(0.0, 0.0, 0.0)),
                               new ArrayList<>(List.of(0.1, 0.2, 0.3)),
                               1.0e24); // m1
        Planet p2 = new Planet("P2",
                               new ArrayList<>(List.of(1.0, 0.0, 0.0)), // p2 is 1km away in x
                               new ArrayList<>(List.of(0.0, 0.0, 0.0)),
                               1.0e24); // m2
        
        ArrayList<Planet> allPlanets = new ArrayList<>(Arrays.asList(p1, p2));

        // yDot for p1
        ArrayList<Double> yDot_p1 = p1.yDot(allPlanets);
        assertEquals(6, yDot_p1.size());
        assertEquals(0.1, yDot_p1.get(0), DELTA); // vx
        assertEquals(0.2, yDot_p1.get(1), DELTA); // vy
        assertEquals(0.3, yDot_p1.get(2), DELTA); // vz

        // Expected force on p1 is G*m1*m2 / r^2 in +X direction
        double forceMag = G * p1.getmass() * p2.getmass() / (1.0*1.0);
        double expected_ax_p1 = forceMag / p1.getmass();
        
        assertEquals(expected_ax_p1, yDot_p1.get(3), DELTA * Math.abs(expected_ax_p1) + DELTA); // ax
        assertEquals(0.0, yDot_p1.get(4), DELTA); // ay
        assertEquals(0.0, yDot_p1.get(5), DELTA); // az
    }
}
