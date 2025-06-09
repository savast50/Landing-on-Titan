
package project1_2.Physics;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

public class LandingModuleTest {

    @Test
    public void testUpdateDoesNotCrashAndUpdatesState() {
        LandingModule lm = new LandingModule(0.0, 100.0, 0.0, 0.0, 0.0, 0.0);
        lm.update(5.0, 0.1, 0.1);

        assertTrue(lm.vy != 0.0);
    }

    @Test
    public void testLandingDetectionSuccess() {
        LandingModule lm = new LandingModule(0.0, 0.0, 0.0, 0.0, 0.0, 0.0);
        assertTrue(lm.hasLandedSafely());
    }

    @Test
    public void testLandingDetectionFailure() {
        LandingModule lm = new LandingModule(1.0, 0.0, 1.0, 0.2, 0.5, 0.5);
        assertFalse(lm.hasLandedSafely());
    }
}
