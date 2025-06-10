
package project1_2.Physics;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

public class HeuristicControllerTest {

    @Test
    public void heuristicControllerTest_mainRunsWithoutException() {
        assertDoesNotThrow(() -> HeuristicControllerWithWind.main(new String[]{}));
    }
}
