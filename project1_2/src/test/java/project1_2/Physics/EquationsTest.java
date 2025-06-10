package project1_2.Physics;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

import java.util.ArrayList;
import java.util.List;

class EquationsTest {

    @Test
    void constructor_shouldStorePlanets() {
        var planets = new ArrayList<Planet>();
        Equations eq = new Equations(planets);
        // no public getter for planets; just ensure no exception
        assertNotNull(eq);
    }

    @Test
    void updatePos_shouldSetPlanetStates() {
        var p1 = new Planet("A", new ArrayList<>(List.of(0.0,0.0,0.0)),
                new ArrayList<>(List.of(0.0,0.0,0.0)), 1.0);
        var planets = new ArrayList<Planet>();
        planets.add(p1);
        Equations eq = new Equations(planets);

        double[] y = { 1.0, 2.0, 3.0,   0.1, 0.2, 0.3 };
        eq.updatePos(y);
        assertEquals(List.of(1.0,2.0,3.0), p1.getCoord());
        assertEquals(List.of(0.1,0.2,0.3), p1.getspeed());
    }

    @Test
    void main_shouldRunWithoutException() {
        assertDoesNotThrow(() -> Equations.main(new String[]{}));
    }
}
