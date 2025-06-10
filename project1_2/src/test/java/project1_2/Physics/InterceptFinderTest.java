package project1_2.Physics;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class InterceptFinderTest {

    @Test
    void classShouldLoad() {
        assertNotNull(InterceptFinder.class);
    }

    @Test
    void main_shouldLoadWithoutException() {
        assertDoesNotThrow(() -> InterceptFinder.main(new String[]{}));
    }
}
