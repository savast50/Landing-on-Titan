package project1_2.Physics;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class OpenLoopControllerTest {

    @Test
    void main_shouldRunWithoutException() {
        assertDoesNotThrow(() -> OpenLoopController.main(new String[]{}));
    }
}
