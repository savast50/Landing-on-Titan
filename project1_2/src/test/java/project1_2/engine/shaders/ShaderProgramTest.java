package project1_2.engine.shaders;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

public class ShaderProgramTest {

    @Test
    public void testMissingShaderFileFailsGracefully() {
        // Expect shader to fail and return ID 0
        int shaderID = ShaderProgramTestHelper.callLoadShader("nonexistent_file.glsl", 35633);
        assertEquals(0, shaderID);
    }

    // Minimal subclass to expose protected method for testing
    static class ShaderProgramTestHelper extends ShaderProgram {
        public ShaderProgramTestHelper() {
            super("dummy.vert", "dummy.frag");
        }

        @Override protected void getAllUniformLocations() {}
        @Override protected void bindAttribs() {}

        public static int callLoadShader(String file, int type) {
            return ShaderProgram.loadShader(file, type);
        }
    }
}
