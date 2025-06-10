package project1_2.Physics;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class ClosedLoopControllerTest {

    @Test
    void constructor_shouldNotThrow() {
        assertDoesNotThrow(() -> new ClosedLoopController());
    }

    @Test
    void main_shouldRunWithoutException() {
        assertDoesNotThrow(() -> ClosedLoopController.main(new String[]{}));
    }
}
