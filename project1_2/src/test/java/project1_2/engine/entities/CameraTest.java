package project1_2.engine.entities;

import org.joml.Matrix4f;
import org.joml.Quaternionf;
import org.joml.Vector3f;
import static org.junit.jupiter.api.Assertions.assertEquals;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

public class CameraTest {

    private Scene scene;
    private Entity cameraEntity;
    private Camera camera;
    private Transform cameraTransform;
    private static final float DELTA = 1e-6f;

    @BeforeEach
    void setUp() {
        scene = new Scene(); 
        cameraEntity = new Entity(scene, 0); 
        camera = new Camera();
        cameraEntity.addComponent(camera); 
        cameraTransform = cameraEntity.transform(); 
    }

    @Test
    void testGetViewMatrix_identity() {
        // Default transform: pos (0,0,0), rot identity.
        // View matrix should also be identity based on Math.createViewMatrix logic.
        Matrix4f actualViewMatrix = camera.getViewMatrix();
        Matrix4f expectedViewMatrix = project1_2.engine.util.Math.createViewMatrix(
            new Vector3f(0,0,0), 
            new Quaternionf().identity()
        );

        for (int i = 0; i < 4; i++) {
            for (int j = 0; j < 4; j++) {
                assertEquals(expectedViewMatrix.get(i, j), actualViewMatrix.get(i, j), DELTA,
                             "Matrix element (" + i + "," + j + ") differs for identity view matrix.");
            }
        }
    }

    @Test
    void testGetViewMatrix_translated() {
        Vector3f translation = new Vector3f(1, 2, 3);
        cameraTransform.setTranslation(translation);

        Matrix4f actualViewMatrix = camera.getViewMatrix();
        Matrix4f expectedViewMatrix = project1_2.engine.util.Math.createViewMatrix(
            translation, 
            new Quaternionf().identity() 
        );
        
        for (int i = 0; i < 4; i++) {
            for (int j = 0; j < 4; j++) {
                assertEquals(expectedViewMatrix.get(i, j), actualViewMatrix.get(i, j), DELTA,
                             "Matrix element (" + i + "," + j + ") differs for translated view matrix.");
            }
        }
    }

    @Test
    void testGetViewMatrix_rotated() {
        Quaternionf rotation = new Quaternionf().rotateY((float) java.lang.Math.toRadians(90));
        cameraTransform.setRotation(rotation);

        Matrix4f actualViewMatrix = camera.getViewMatrix();
        Matrix4f expectedViewMatrix = project1_2.engine.util.Math.createViewMatrix(
            new Vector3f(0,0,0), 
            rotation
        );

        for (int i = 0; i < 4; i++) {
            for (int j = 0; j < 4; j++) {
                assertEquals(expectedViewMatrix.get(i, j), actualViewMatrix.get(i, j), DELTA,
                             "Matrix element (" + i + "," + j + ") differs for rotated view matrix.");
            }
        }
    }

    @Test
    void testGetViewMatrix_translatedAndRotated() {
        Vector3f translation = new Vector3f(5, -2, 10);
        Quaternionf rotation = new Quaternionf().rotateX((float) java.lang.Math.toRadians(30))
                                               .rotateZ((float) java.lang.Math.toRadians(-45));
        cameraTransform.setTranslation(translation);
        cameraTransform.setRotation(rotation);

        Matrix4f actualViewMatrix = camera.getViewMatrix();
        Matrix4f expectedViewMatrix = project1_2.engine.util.Math.createViewMatrix(
            translation, 
            rotation
        );

        for (int i = 0; i < 4; i++) {
            for (int j = 0; j < 4; j++) {
                assertEquals(expectedViewMatrix.get(i, j), actualViewMatrix.get(i, j), DELTA,
                             "Matrix element (" + i + "," + j + ") differs for translated and rotated view matrix.");
            }
        }
    }
}
