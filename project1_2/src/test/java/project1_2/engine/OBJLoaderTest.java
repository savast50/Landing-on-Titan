package project1_2.engine;

import org.junit.jupiter.api.Test;
import project1_2.engine.render.ModelData;
import project1_2.engine.OBJLoader;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

public class OBJLoaderTest {

    @Test
    public void testMissingFileReturnsNull() {
        ModelData result = OBJLoader.loadOBJModel("nonexistent_file", new Loader() {
            @Override
            public ModelData loadtoVAO(float[] vertices, float[] textures, int[] indices) {
                return null; // We mock this to avoid OpenGL
            }
        });
        assertNull(result);
    }

    @Test
    public void testMinimalValidOBJParsesCorrectly() throws IOException {
        Path objFile = Files.createTempFile("test_model", ".obj");
        Files.write(objFile, List.of(
            "v 0.0 0.0 0.0",
            "v 1.0 0.0 0.0",
            "v 0.0 1.0 0.0",
            "vt 0.0 0.0",
            "vt 1.0 0.0",
            "vt 0.0 1.0",
            "vn 0.0 0.0 1.0",
            "vn 0.0 0.0 1.0",
            "vn 0.0 0.0 1.0",
            "f 1/1/1 2/2/2 3/3/3"
        ));

        String filename = objFile.getFileName().toString().replace(".obj", "");
        Path resFolder = Path.of("res");
        if (!Files.exists(resFolder)) {
            Files.createDirectory(resFolder);
        }
        Path destination = resFolder.resolve(filename + ".obj");
        Files.move(objFile, destination);

        final boolean[] vaoCalled = {false};

        ModelData result = OBJLoader.loadOBJModel(filename, new Loader() {
            @Override
            public ModelData loadtoVAO(float[] vertices, float[] textures, int[] indices) {
                vaoCalled[0] = true;
                assertEquals(9, vertices.length); // 3 verts * 3 coords
                assertEquals(6, textures.length); // 3 verts * 2 tex coords
                assertEquals(3, indices.length);  // 1 triangle
                return new ModelData(1, 3); // dummy values
            }
        });

        assertNotNull(result);
        assertTrue(vaoCalled[0], "loadtoVAO was not called");
    }
}
