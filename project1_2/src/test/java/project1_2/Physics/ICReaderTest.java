package project1_2.Physics;

import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

public class ICReaderTest {

    @Test
    public void testParseSimpleICFile() throws IOException {
        Path tempFile = Files.createTempFile("test_ic", ".csv");

        Files.write(tempFile, List.of(
            "Name;x;y;z;vx;vy;vz;mass",
            "Earth;1.0;2.0;3.0;0.1;0.2;0.3;5.97"
        ));

        ICReader reader = new ICReader();
        reader.parser(tempFile.toString());

        assertEquals(1, reader.getName().size());
        assertEquals("Earth", reader.getName().get(0));

        // Check position
        List<Double> pos = reader.getCoord().get(0);
        assertEquals(1.0, pos.get(0), 0.0001);
        assertEquals(2.0, pos.get(1), 0.0001);
        assertEquals(3.0, pos.get(2), 0.0001);

        // Check speed
        List<Double> spd = reader.getspeed().get(0);
        assertEquals(0.1, spd.get(0), 0.0001);
        assertEquals(0.2, spd.get(1), 0.0001);
        assertEquals(0.3, spd.get(2), 0.0001);

        // Check mass
        assertEquals(5.97, reader.getmass().get(0), 0.0001);
    }
}
