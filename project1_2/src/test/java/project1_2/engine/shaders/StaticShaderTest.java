package project1_2.engine.shaders;

import org.joml.Matrix4f;
import org.joml.Vector4f;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

public class StaticShaderTest {

    @Test
    public void testLoadMethodsDoNotThrow() {
        StaticShader shader = new StaticShaderMock();

        Matrix4f mat = new Matrix4f().identity();
        Vector4f vec = new Vector4f(1, 0, 0, 1);

        assertDoesNotThrow(() -> shader.loadTransformationMatrix(mat));
        assertDoesNotThrow(() -> shader.loadViewMatrix(mat));
        assertDoesNotThrow(() -> shader.loadProjectionMatrix(mat));
        assertDoesNotThrow(() -> shader.loadColor(vec));
    }

    // 👇 Override OpenGL calls to make this test-safe
    static class StaticShaderMock extends StaticShader {
        @Override
        protected void getAllUniformLocations() {
            // Fake uniform locations
            super.locationTransformationMatrix = 1;
            super.locationProjectionMatrix = 2;
            super.locationViewMatrix = 3;
            super.locationColor = 4;
        }

        @Override
        public void loadMatrix4(int location, Matrix4f value) {
            // No-op for test
        }

        @Override
        public void loadVector4(int location, Vector4f value) {
            // No-op for test
        }
    }
}
