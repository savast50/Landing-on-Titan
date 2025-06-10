package project1_2.Physics;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

import java.io.IOException;

class WindTest {

    @Test
    void constructor_withMissingCsv_shouldThrowIOException() {
        assertThrows(IOException.class, () -> new Wind(42L));
    }

    @Test
    void getWind_basicCall_shouldNotThrow() throws IOException {
        // if you place the required CSVs later, this will pass
        Wind w = new Wind(123);
        assertDoesNotThrow(() -> w.getWind(0.0, 0.1));
    }
}
