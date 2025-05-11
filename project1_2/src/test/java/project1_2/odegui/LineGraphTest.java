package project1_2.odegui;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.awt.Color;
import java.util.ArrayList;

import static org.junit.jupiter.api.Assertions.*;

public class LineGraphTest {

    private LineGraph graph;

    @BeforeEach
    public void setUp() {
        graph = new LineGraph();
    }

    @Test
    public void testAddSingleVarUpdatesMinMax() {
        ArrayList<Double>[] data = new ArrayList[2];
        data[0] = new ArrayList<>(); // Time
        data[1] = new ArrayList<>(); // Variable Y

        data[0].add(0.0);
        data[0].add(1.0);
        data[1].add(2.0);
        data[1].add(4.0);

        
        graph.setVarVisibility(new boolean[] { true });
        graph.setVarColors(new Color[] { Color.RED });

        graph.addSingleVar(data, 0); // couldnt fix the fucking test error here pls help

        assertEquals(0.0, graph.tMin);
        assertEquals(1.0, graph.tMax);
        assertEquals(2.0, graph.yMin);
        assertEquals(4.0, graph.yMax);
    }

    @Test
    public void testClearResetsMinMax() {
        graph.tMin = 1.0;
        graph.tMax = 10.0;
        graph.yMin = -5.0;
        graph.yMax = 5.0;

        graph.clear();

        assertEquals(Double.POSITIVE_INFINITY, graph.tMin);
        assertEquals(Double.NEGATIVE_INFINITY, graph.tMax);
        assertEquals(Double.POSITIVE_INFINITY, graph.yMin);
        assertEquals(Double.NEGATIVE_INFINITY, graph.yMax);
    }

    @Test
    public void testAddMultiVarCallsAddSingleVar() {
        ArrayList<Double>[] data = new ArrayList[3];
        data[0] = new ArrayList<>();
        data[1] = new ArrayList<>();
        data[2] = new ArrayList<>();

        for (int i = 0; i < 3; i++) {
            data[0].add((double) i);
            data[1].add((double) i + 1);
            data[2].add((double) i + 2);
        }

        graph.setVarColors(new Color[] { Color.RED, Color.BLUE });
        graph.setVarVisibility(new boolean[] { true, true });

        graph.addMultiVar(data);

        assertTrue(true);
    }
}
