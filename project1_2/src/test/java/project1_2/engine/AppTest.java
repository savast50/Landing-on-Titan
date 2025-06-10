package project1_2.engine;

import org.junit.jupiter.api.Test;
import project1_2.engine.entities.Scene;
import project1_2.engine.ui.UI;

import static org.junit.jupiter.api.Assertions.*;

public class AppTest {

    static class TestApp extends App {
        boolean startCalled = false;
        boolean updateCalled = false;
        boolean stopCalled = false;

        public TestApp() {
            super("Test Window", 800, 600);
        }

        @Override
        public void start() {
            startCalled = true;
        }

        @Override
        public void update() {
            updateCalled = true;
        }

        @Override
        public void stop() {
            stopCalled = true;
        }

        @Override
        public void lateUpdate() {
            // TODO Auto-generated method stub
            throw new UnsupportedOperationException("Unimplemented method 'lateUpdate'");
        }
    }

    @Test
    public void testConstructorInitializesComponents() {
        TestApp app = new TestApp();
        assertNotNull(app.scene());
        assertNotNull(app.ui());
        assertNotNull(app.loader());
    }

    @Test
    public void testLifecycleMethodsAreCallable() {
        TestApp app = new TestApp();
        app.start();
        app.update();
        app.stop();

        assertTrue(app.startCalled);
        assertTrue(app.updateCalled);
        assertTrue(app.stopCalled);
    }
}
