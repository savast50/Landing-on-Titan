package project1_2.Physics;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class SpacecraftTest {

    private ArrayList<Planet> emptyPlanets;
    private ArrayList<Double> initialCoord;
    private ArrayList<Double> initialSpeed;
    private double totalTime;
    private double stepSize;

    @BeforeEach
    void setUp() {
        emptyPlanets = new ArrayList<>();

        // [x, y, z]
        initialCoord = new ArrayList<>();
        initialCoord.add(1.0);
        initialCoord.add(2.0);
        initialCoord.add(3.0);

        // [vx, vy, vz]
        initialSpeed = new ArrayList<>();
        initialSpeed.add(0.1);
        initialSpeed.add(0.2);
        initialSpeed.add(0.3);

        totalTime = 100.0;   // arbitrary “time” argument
        stepSize  = 1.0;     // your integration step
    }

    @Test
    void constructor_seedsTrajectoryAndVelocityHistories() {
        // NOTE: the constructor signature is:
        //   Spacecraft(ArrayList<Planet> planets,
        //              double time,
        //              double timeStep,
        //              ArrayList<Double> coord,
        //              ArrayList<Double> speed)
        Spacecraft sc = new Spacecraft(
                emptyPlanets,
                totalTime,
                stepSize,
                initialCoord,
                initialSpeed
        );

        // Immediately after construction:
        // • traj.size()==1, and that single entry is exactly initialCoord
        assertEquals(1, sc.getTraj().size(),
                "Trajectory history should start with exactly one entry");
        assertSame(initialCoord, sc.getTraj().get(0),
                "First trajectory entry must be the same object passed in");

        // • vel.size()==1, and that single entry is exactly initialSpeed
        assertEquals(1, sc.getVel().size(),
                "Velocity history should start with exactly one entry");
        assertSame(initialSpeed, sc.getVel().get(0),
                "First velocity entry must be the same object passed in");
    }

    @Test
    void updatePos_appendsNewPositionAndVelocity() {
        Spacecraft sc = new Spacecraft(
                emptyPlanets,
                totalTime,
                stepSize,
                initialCoord,
                initialSpeed
        );

        // simulate solver callback: [x, y, z, vx, vy, vz]
        double[] y = { 10.0, 20.0, 30.0, 0.5, 0.6, 0.7 };
        sc.updatePos(y);

        // Now both histories should have grown to size 2:
        assertEquals(2, sc.getTraj().size(),
                "After updatePos, trajectory history size should be 2");
        List<Double> appendedPos = sc.getTraj().get(1);
        assertEquals(List.of(10.0, 20.0, 30.0), appendedPos,
                "Appended trajectory must match the solver output");

        assertEquals(2, sc.getVel().size(),
                "After updatePos, velocity history size should be 2");
        List<Double> appendedVel = sc.getVel().get(1);
        assertEquals(List.of(0.5, 0.6, 0.7), appendedVel,
                "Appended velocity must match the solver output");
    }

    @Test
    void main_runsWithoutThrowing() {
        assertDoesNotThrow(() -> Spacecraft.main(new String[]{}),
                "Calling Spacecraft.main(...) should not throw any exceptions");
    }
}
