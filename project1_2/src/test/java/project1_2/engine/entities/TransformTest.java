package project1_2.engine.entities;

import org.joml.Matrix4f;
import org.joml.Quaternionf;
import org.joml.Vector3f;
import static org.junit.jupiter.api.Assertions.assertEquals;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

public class TransformTest {

    private Transform transform;
    private static final float DELTA = 1e-6f;

    @BeforeEach
    void setUp() {
        transform = new Transform();
    }

    @Test
    void testInitialTransform() {
        assertEquals(new Vector3f(0, 0, 0), transform.getTranslation(), "Initial translation should be zero.");
        assertEquals(new Quaternionf().identity(), transform.getRotation(), "Initial rotation should be identity.");
        assertEquals(new Vector3f(1, 1, 1), transform.getScale(), "Initial scale should be one.");
        assertEquals(new Matrix4f().identity(), transform.getTransformationMatrix(), "Initial matrix should be identity.");
    }

    @Test
    void testSetTranslationXYZ() {
        transform.setTranslation(1, 2, 3);
        assertEquals(new Vector3f(1, 2, 3), transform.getTranslation(), "Translation not set correctly via x,y,z.");
        Matrix4f expectedMatrix = new Matrix4f().translate(1, 2, 3);
        assertEquals(expectedMatrix, transform.getTransformationMatrix(), "Transformation matrix incorrect after setTranslation(x,y,z).");
    }

    @Test
    void testSetTranslationVector() {
        Vector3f newTranslation = new Vector3f(4, 5, 6);
        transform.setTranslation(newTranslation);
        assertEquals(newTranslation, transform.getTranslation(), "Translation not set correctly via Vector3f.");
        Matrix4f expectedMatrix = new Matrix4f().translate(newTranslation);
        assertEquals(expectedMatrix, transform.getTransformationMatrix(), "Transformation matrix incorrect after setTranslation(Vector3f).");
    }

    @Test
    void testTranslateXYZ() {
        transform.translate(1, 1, 1);
        assertEquals(new Vector3f(1, 1, 1), transform.getTranslation(), "Translate(x,y,z) did not add correctly.");
        transform.translate(0.5f, -0.5f, 1.5f);
        assertEquals(new Vector3f(1.5f, 0.5f, 2.5f), transform.getTranslation(), "Translate(x,y,z) did not add correctly on second call.");
        Matrix4f expectedMatrix = new Matrix4f().translate(1.5f, 0.5f, 2.5f);
        assertEquals(expectedMatrix, transform.getTransformationMatrix(), "Transformation matrix incorrect after translate(x,y,z).");
    }

    @Test
    void testTranslateVector() {
        transform.translate(new Vector3f(2, 3, 4));
        assertEquals(new Vector3f(2, 3, 4), transform.getTranslation(), "Translate(Vector3f) did not add correctly.");
        Matrix4f expectedMatrix = new Matrix4f().translate(2,3,4);
        assertEquals(expectedMatrix, transform.getTransformationMatrix(), "Transformation matrix incorrect after translate(Vector3f).");
    }

    @Test
    void testSetRotationQuaternion() {
        Quaternionf newRotation = new Quaternionf().rotateY((float)java.lang.Math.toRadians(90));
        transform.setRotation(newRotation);
        assertEquals(newRotation, transform.getRotation(), "Rotation not set correctly via Quaternionf.");
        Matrix4f expectedMatrix = new Matrix4f().rotate(newRotation);
         for (int i = 0; i < 4; i++) {
            for (int j = 0; j < 4; j++) {
                assertEquals(expectedMatrix.get(i, j), transform.getTransformationMatrix().get(i,j), DELTA, "Matrix element ("+i+","+j+") differs after setRotation(Quaternionf).");
            }
        }
    }
    
    @Test
    void testSetRotationEuler() {
        Vector3f eulerAngles = new Vector3f((float)java.lang.Math.toRadians(45), 0, 0);
        transform.setRotation(eulerAngles);
        Quaternionf expectedQuaternion = new Quaternionf().rotationXYZ(eulerAngles.x, eulerAngles.y, eulerAngles.z);
        // Compare components of quaternion due to potential floating point issues with direct equals
        assertEquals(expectedQuaternion.x, transform.getRotation().x, DELTA, "Quaternion X component differs after setRotation(Euler).");
        assertEquals(expectedQuaternion.y, transform.getRotation().y, DELTA, "Quaternion Y component differs after setRotation(Euler).");
        assertEquals(expectedQuaternion.z, transform.getRotation().z, DELTA, "Quaternion Z component differs after setRotation(Euler).");
        assertEquals(expectedQuaternion.w, transform.getRotation().w, DELTA, "Quaternion W component differs after setRotation(Euler).");

        Matrix4f expectedMatrix = new Matrix4f().rotate(expectedQuaternion);
         for (int i = 0; i < 4; i++) {
            for (int j = 0; j < 4; j++) {
                assertEquals(expectedMatrix.get(i, j), transform.getTransformationMatrix().get(i,j), DELTA, "Matrix element ("+i+","+j+") differs after setRotation(Euler).");
            }
        }
    }

    @Test
    void testRotateAxisAngle() {
        transform.rotate(90, new Vector3f(0, 1, 0)); // Rotate 90 deg around Y
        Quaternionf expectedRotation = new Quaternionf().identity().rotateAxis((float)java.lang.Math.toRadians(90), new Vector3f(0,1,0));
        assertEquals(expectedRotation.x, transform.getRotation().x, DELTA, "Quaternion X component differs after rotate(axis,angle).");
        assertEquals(expectedRotation.y, transform.getRotation().y, DELTA, "Quaternion Y component differs after rotate(axis,angle).");
        assertEquals(expectedRotation.z, transform.getRotation().z, DELTA, "Quaternion Z component differs after rotate(axis,angle).");
        assertEquals(expectedRotation.w, transform.getRotation().w, DELTA, "Quaternion W component differs after rotate(axis,angle).");
        
        Matrix4f expectedMatrix = new Matrix4f().rotate(expectedRotation);
        for (int i = 0; i < 4; i++) {
            for (int j = 0; j < 4; j++) {
                assertEquals(expectedMatrix.get(i, j), transform.getTransformationMatrix().get(i,j), DELTA, "Matrix element ("+i+","+j+") differs after rotate(axis,angle).");
            }
        }
    }
    
    @Test
    void testGetRotationEulerAngles() {
        Quaternionf rotation = new Quaternionf().rotateX((float)java.lang.Math.toRadians(30))
                                               .rotateY((float)java.lang.Math.toRadians(45))
                                               .rotateZ((float)java.lang.Math.toRadians(60));
        transform.setRotation(rotation);
        Vector3f eulerAngles = transform.getRotationEulerAngles();
        
        Vector3f expectedEuler = new Vector3f();
        rotation.getEulerAnglesXYZ(expectedEuler);
        
        assertEquals(expectedEuler.x, eulerAngles.x, DELTA, "Euler X angle incorrect.");
        assertEquals(expectedEuler.y, eulerAngles.y, DELTA, "Euler Y angle incorrect.");
        assertEquals(expectedEuler.z, eulerAngles.z, DELTA, "Euler Z angle incorrect.");
    }

    @Test
    void testSetScale() {
        Vector3f newScale = new Vector3f(2, 0.5f, 3);
        transform.setScale(newScale);
        assertEquals(newScale, transform.getScale(), "Scale not set correctly.");
        Matrix4f expectedMatrix = new Matrix4f().scale(newScale);
        assertEquals(expectedMatrix, transform.getTransformationMatrix(), "Transformation matrix incorrect after setScale.");
    }

    @Test
    void testCombinedTransformations() {
        Vector3f translation = new Vector3f(1,2,3);
        Quaternionf rotation = new Quaternionf().rotateZ((float)java.lang.Math.toRadians(45));
        Vector3f scale = new Vector3f(2,2,2);

        transform.setTranslation(translation);
        transform.setRotation(rotation);
        transform.setScale(scale);

        assertEquals(translation, transform.getTranslation());
        assertEquals(rotation.x, transform.getRotation().x, DELTA);
        assertEquals(rotation.y, transform.getRotation().y, DELTA);
        assertEquals(rotation.z, transform.getRotation().z, DELTA);
        assertEquals(rotation.w, transform.getRotation().w, DELTA);
        assertEquals(scale, transform.getScale());

        Matrix4f expectedMatrix = project1_2.engine.util.Math.createTransformationMatrix(translation, rotation, scale);
         for (int i = 0; i < 4; i++) {
            for (int j = 0; j < 4; j++) {
                assertEquals(expectedMatrix.get(i, j), transform.getTransformationMatrix().get(i,j), DELTA, "Matrix element ("+i+","+j+") differs for combined transformation.");
            }
        }
    }
}
