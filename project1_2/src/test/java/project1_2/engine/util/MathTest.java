package project1_2.engine.util;

import org.joml.Matrix4f;
import org.joml.Quaternionf;
import org.joml.Vector3f;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import org.junit.jupiter.api.Test;

public class MathTest {

    private static final float DELTA = 1e-6f; // A small delta for float comparisons

    @Test
    void testCreateTransformationMatrix_identity() {
        Matrix4f expectedMatrix = new Matrix4f().identity();
        Matrix4f actualMatrix = Math.createTransformationMatrix(
                new Vector3f(0, 0, 0),
                new Quaternionf().identity(),
                new Vector3f(1, 1, 1)
        );
        assertEquals(expectedMatrix, actualMatrix, "Identity transformation matrix should be an identity matrix.");
    }

    @Test
    void testCreateTransformationMatrix_translation() {
        Vector3f translation = new Vector3f(1, 2, 3);
        Matrix4f expectedMatrix = new Matrix4f().translation(translation);
        Matrix4f actualMatrix = Math.createTransformationMatrix(
                translation,
                new Quaternionf().identity(),
                new Vector3f(1, 1, 1)
        );
        assertEquals(expectedMatrix, actualMatrix, "Transformation matrix with only translation is incorrect.");
    }

    @Test
    void testCreateTransformationMatrix_rotationX() {
        Quaternionf rotationQuat = new Quaternionf().rotateX((float) java.lang.Math.toRadians(90));
        Matrix4f expectedMatrix = new Matrix4f().rotate(rotationQuat);
        Matrix4f actualMatrix = Math.createTransformationMatrix(
                new Vector3f(0,0,0),
                rotationQuat,
                new Vector3f(1,1,1)
        );

        for (int i = 0; i < 4; i++) {
            for (int j = 0; j < 4; j++) {
                assertEquals(expectedMatrix.get(i, j), actualMatrix.get(i, j), DELTA,
                             "Matrix element (" + i + "," + j + ") differs for X rotation.");
            }
        }
    }

    @Test
    void testCreateTransformationMatrix_rotationY() {
        Quaternionf rotationQuat = new Quaternionf().rotateY((float) java.lang.Math.toRadians(90));
        Matrix4f expectedMatrix = new Matrix4f().rotate(rotationQuat);
        Matrix4f actualMatrix = Math.createTransformationMatrix(
                new Vector3f(0,0,0),
                rotationQuat,
                new Vector3f(1,1,1)
        );

        for (int i = 0; i < 4; i++) {
            for (int j = 0; j < 4; j++) {
                assertEquals(expectedMatrix.get(i, j), actualMatrix.get(i, j), DELTA,
                             "Matrix element (" + i + "," + j + ") differs for Y rotation.");
            }
        }
    }

    @Test
    void testCreateTransformationMatrix_rotationZ() {
        Quaternionf rotationQuat = new Quaternionf().rotateZ((float) java.lang.Math.toRadians(90));
        Matrix4f expectedMatrix = new Matrix4f().rotate(rotationQuat);
        Matrix4f actualMatrix = Math.createTransformationMatrix(
                new Vector3f(0,0,0),
                rotationQuat,
                new Vector3f(1,1,1)
        );

        for (int i = 0; i < 4; i++) {
            for (int j = 0; j < 4; j++) {
                assertEquals(expectedMatrix.get(i, j), actualMatrix.get(i, j), DELTA,
                             "Matrix element (" + i + "," + j + ") differs for Z rotation.");
            }
        }
    }

    @Test
    void testCreateTransformationMatrix_scale() {
        Vector3f scaleVec = new Vector3f(2.0f, 2.0f, 2.0f);
        Matrix4f expectedMatrix = new Matrix4f().scale(scaleVec);
        Matrix4f actualMatrix = Math.createTransformationMatrix(
                new Vector3f(0,0,0),
                new Quaternionf().identity(),
                scaleVec
        );
        assertEquals(expectedMatrix, actualMatrix, "Transformation matrix with only scale is incorrect.");
    }

    @Test
    void testCreateTransformationMatrix_combined() {
        Vector3f translation = new Vector3f(1, 2, 3);
        Quaternionf rotationQuat = new Quaternionf()
                .rotateX((float) java.lang.Math.toRadians(30))
                .rotateY((float) java.lang.Math.toRadians(45))
                .rotateZ((float) java.lang.Math.toRadians(60));
        Vector3f scaleVec = new Vector3f(1.5f, 1.5f, 1.5f);
        
        Matrix4f actualMatrix = Math.createTransformationMatrix(translation, rotationQuat, scaleVec);

        Matrix4f expectedMatrix = new Matrix4f().identity();
        expectedMatrix.translate(translation);
        expectedMatrix.rotate(rotationQuat);
        expectedMatrix.scale(scaleVec);
        
        assertFalse(actualMatrix.equals(new Matrix4f().identity()), "Combined transformation matrix should not be identity.");

        for (int i = 0; i < 4; i++) {
            for (int j = 0; j < 4; j++) {
                assertEquals(expectedMatrix.get(i, j), actualMatrix.get(i, j), DELTA,
                             "Matrix element (" + i + "," + j + ") differs for combined transformation.");
            }
        }
    }

    @Test
    void testCreateViewMatrix_identity() {
        Vector3f translation = new Vector3f(0, 0, 0);
        Quaternionf rotation = new Quaternionf().identity();
        Matrix4f actualViewMatrix = Math.createViewMatrix(translation, rotation);
        
        // Math.createViewMatrix(T, R) does R * inv(T)
        Matrix4f expectedViewMatrix = new Matrix4f().identity();
        expectedViewMatrix.rotate(rotation); 
        expectedViewMatrix.translate(translation.negate());

        for (int i = 0; i < 4; i++) {
            for (int j = 0; j < 4; j++) {
                assertEquals(expectedViewMatrix.get(i, j), actualViewMatrix.get(i, j), DELTA,
                             "Matrix element (" + i + "," + j + ") differs for identity view matrix.");
            }
        }
    }

    @Test
    void testCreateViewMatrix_translated() {
        Vector3f translation = new Vector3f(0, 0, 5); 
        Quaternionf rotation = new Quaternionf().identity(); 
        Matrix4f actualViewMatrix = Math.createViewMatrix(translation, rotation);

        // Expected: R (identity) * inv(T) (translate by (0,0,-5))
        Matrix4f expectedViewMatrix = new Matrix4f().identity().translate(0, 0, -5);
        
        for (int i = 0; i < 4; i++) {
            for (int j = 0; j < 4; j++) {
                 assertEquals(expectedViewMatrix.get(i, j), actualViewMatrix.get(i, j), DELTA,
                             "Matrix element (" + i + "," + j + ") differs for translated view matrix.");
            }
        }
    }

    @Test
    void testCreateViewMatrix_rotatedYaw() {
        Vector3f translation = new Vector3f(0, 0, 0);
        Quaternionf rotation = new Quaternionf().rotateY((float) java.lang.Math.toRadians(90)); // Yaw 90 deg
        Matrix4f actualViewMatrix = Math.createViewMatrix(translation, rotation);

        // Expected based on Math.createViewMatrix = R_cam * T_negate(pos_cam)
        // For pos=(0,0,0), this is just R_cam.
        Matrix4f expectedBasedOnImplementation = new Matrix4f().identity();
        expectedBasedOnImplementation.rotate(rotation); 
        expectedBasedOnImplementation.translate(new Vector3f(0,0,0).negate());

        for (int i = 0; i < 4; i++) {
            for (int j = 0; j < 4; j++) {
                assertEquals(expectedBasedOnImplementation.get(i, j), actualViewMatrix.get(i, j), DELTA,
                             "Matrix element (" + i + "," + j + ") differs for yaw-rotated view matrix.");
            }
        }
    }

    @Test
    void testCreateViewMatrix_rotatedPitch() {
        Vector3f translation = new Vector3f(0, 0, 0);
        Quaternionf rotation = new Quaternionf().rotateX((float) java.lang.Math.toRadians(90)); // Pitch 90 deg
        Matrix4f actualViewMatrix = Math.createViewMatrix(translation, rotation);

        // Expected based on Math.createViewMatrix = R_cam * T_negate(pos_cam)
        Matrix4f expectedBasedOnImplementation = new Matrix4f().identity();
        expectedBasedOnImplementation.rotate(rotation);
        expectedBasedOnImplementation.translate(new Vector3f(0,0,0).negate()); 
        
        for (int i = 0; i < 4; i++) {
            for (int j = 0; j < 4; j++) {
                assertEquals(expectedBasedOnImplementation.get(i, j), actualViewMatrix.get(i, j), DELTA,
                             "Matrix element (" + i + "," + j + ") differs for pitch-rotated view matrix.");
            }
        }
    }
}
