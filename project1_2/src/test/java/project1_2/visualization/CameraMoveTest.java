package project1_2.visualization;

import org.joml.Vector3f;
import static org.junit.jupiter.api.Assertions.assertEquals;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Disabled; 
import org.junit.jupiter.api.Test;

import project1_2.engine.Time;
import project1_2.engine.entities.Entity;
import project1_2.engine.entities.Scene;
import project1_2.engine.entities.Transform;

// These tests assume no keys are pressed and Time.getDelta() behaves predictably.

public class CameraMoveTest {

    private Scene scene;
    private Entity cameraEntity;
    private CameraMove cameraMove;
    private Transform cameraTransform;
    private static final float DELTA_ASSERT = 1e-6f;

    @BeforeEach
    void setUp() {
        Time.update(); // Initialize Time.lastTime to prevent very large initial deltaTime.

        scene = new Scene();
        cameraEntity = scene.spawn(); 
        cameraMove = new CameraMove();
        cameraEntity.addComponent(cameraMove);
        cameraTransform = cameraEntity.transform();
    }

    @Disabled("Test requires a live GLFW window or mocking of static Input.isKeyDown which relies on WindowManager.getWindow(). Input.isKeyDown will cause NPE in pure unit test if WindowManager.getWindow() is 0L.")
    @Test
    void testUpdate_noKeysPressed_noMovement() {
        // Simulate a small passage of time for Time.getDelta().
        Time.update(); 
        try { Thread.sleep(1); } catch (InterruptedException e) { Thread.currentThread().interrupt(); } 
        Time.update(); 

        Vector3f initialPosition = new Vector3f(cameraTransform.getTranslation());
        cameraMove.update(); 
        Vector3f finalPosition = cameraTransform.getTranslation();

        // With no keys pressed, translation vector in CameraMove.update() should be (0,0,0).
        // Thus, camera position should not change.
        assertEquals(initialPosition.x, finalPosition.x, DELTA_ASSERT, "X position should not change if no keys are pressed.");
        assertEquals(initialPosition.y, finalPosition.y, DELTA_ASSERT, "Y position should not change if no keys are pressed.");
        assertEquals(initialPosition.z, finalPosition.z, DELTA_ASSERT, "Z position should not change if no keys are pressed.");
    }

    @Disabled("Test requires a live GLFW window or mocking of static Input.isKeyDown which relies on WindowManager.getWindow(). Input.isKeyDown will cause NPE in pure unit test if WindowManager.getWindow() is 0L.")
    @Test
    void testUpdate_simulatedTimeDelta_noMovement() {
        // Verifies that even with a non-zero Time.getDelta(), no movement occurs if no keys are pressed.
        cameraTransform.setTranslation(1.0f, 2.0f, 3.0f);
        Vector3f initialPosition = new Vector3f(cameraTransform.getTranslation());

        Time.update(); 
        // Simulate some processing time.
        for(int i=0; i<1000; i++) { double val = Math.random(); } 
        Time.update(); // This call sets a deltaTime.

        cameraMove.update();
        Vector3f finalPosition = cameraTransform.getTranslation();

        assertEquals(initialPosition.x, finalPosition.x, DELTA_ASSERT, "X pos changed with no input.");
        assertEquals(initialPosition.y, finalPosition.y, DELTA_ASSERT, "Y pos changed with no input.");
        assertEquals(initialPosition.z, finalPosition.z, DELTA_ASSERT, "Z pos changed with no input.");
    }

}
