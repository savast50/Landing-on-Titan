package project1_2.Physics;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

import java.io.IOException;

class WindDataProcessorTest {

    @Test
    void synthesizeBeforeLoad_shouldThrow() {
        WindDataProcessor p = new WindDataProcessor();
        assertThrows(IllegalStateException.class, () -> p.synthesizeNoisyBaseWind(0L));
    }

    @Test
    void initialNoisyBaseWindData_shouldBeNull() {
        WindDataProcessor p = new WindDataProcessor();
        assertNull(p.getNoisyBaseWindData());
        assertNull(p.getG());
    }

    @Test
    void loadBaseWindData_missingFile_shouldThrowIOException() {
        WindDataProcessor p = new WindDataProcessor();
        assertThrows(IOException.class, p::loadBaseWindData);
    }
}
