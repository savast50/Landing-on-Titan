package project1_2.Physics;

import org.junit.jupiter.api.Test;

import java.io.FileWriter;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

public class CSVreaderTest {

    @Test
    public void testParseValidCSV() throws IOException {
        // Create temp file with CSV content
        Path tempFile = Files.createTempFile("test", ".csv");
        Files.write(tempFile, List.of(
            "Time,Earth_x,Earth_y",
            "0,1.0,2.0",
            "1,1.1,2.1"
        ));

        // Parse it
        CSVreader reader = new CSVreader();
        reader.parse(tempFile.toString());

        // Check headers
        List<String> headers = reader.getHeaders();
        assertEquals(3, headers.size());
        assertEquals("Earth_x", headers.get(1));

        // Check row data
        List<double[]> rows = reader.getRows();
        assertEquals(2, rows.size());
        assertEquals(1.0, rows.get(0)[1], 0.0001);
        assertEquals(2.1, rows.get(1)[2], 0.0001);
    }

    @Test
    public void testEmptyFileThrows() throws IOException {
        Path tempFile = Files.createTempFile("empty", ".csv");
        CSVreader reader = new CSVreader();

        assertThrows(IOException.class, () -> reader.parse(tempFile.toString()));
    }

    @Test
    public void testMalformedRowThrows() throws IOException {
        Path tempFile = Files.createTempFile("bad", ".csv");
        Files.write(tempFile, List.of(
            "Time,Earth_x,Earth_y",
            "0,1.0",         // Missing one column
            "1,1.1,2.1"
        ));

        CSVreader reader = new CSVreader();
        assertThrows(IOException.class, () -> reader.parse(tempFile.toString()));
    }
}
