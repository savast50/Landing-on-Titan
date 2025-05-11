package project1_2.Physics;

import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

public class CSVwriterTest {

    @Test
    public void testWriteSimpleCSV() throws IOException {
        // Prepare mock data
        ArrayList<Double>[] data = new ArrayList[7];
        for (int i = 0; i < data.length; i++) {
            data[i] = new ArrayList<>();
        }

        // Row 1
        data[0].add(0.0);  // time
        data[1].add(1.0);  // Earth_x
        data[2].add(2.0);  // Earth_y
        data[3].add(3.0);  // Earth_z
        data[4].add(0.1);  // Earth_vx
        data[5].add(0.2);  // Earth_vy
        data[6].add(0.3);  // Earth_vz

        // Row 2
        data[0].add(1.0);
        data[1].add(1.1);
        data[2].add(2.1);
        data[3].add(3.1);
        data[4].add(0.4);
        data[5].add(0.5);
        data[6].add(0.6);

        ArrayList<String> names = new ArrayList<>();
        names.add("Earth");

        // Create a temp file
        Path tempFile = Files.createTempFile("test_output", ".csv");

        // Write data
        CSVwriter writer = new CSVwriter();
        writer.write(data, tempFile.toString(), names);

        // Read back and verify
        List<String> lines = Files.readAllLines(tempFile);
        assertEquals(3, lines.size());

        assertEquals("Time,Earth_x,Earth_y,Earth_z,Earth_v_x,Earth_v_y,Earth_v_z", lines.get(0));
        assertEquals("0.0,1.0,2.0,3.0,0.1,0.2,0.3", lines.get(1));
        assertEquals("1.0,1.1,2.1,3.1,0.4,0.5,0.6", lines.get(2));
    }
}
