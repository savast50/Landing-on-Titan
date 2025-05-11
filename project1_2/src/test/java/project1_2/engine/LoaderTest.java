package project1_2.engine;

import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.*;

public class LoaderTest {

    @Test
    public void testLoadPNGTextureFailsWithMissingFile() {
        Loader loader = new Loader();

        Exception exception = assertThrows(RuntimeException.class, () -> {
            loader.loadPNGTexture("this_file_does_not_exist");
        });

        String msg = exception.getMessage();
        assertTrue(msg.contains("Failed to read a texture file"));
    }

    @Test
    public void testLoadJPGTextureFailsWithMissingFile() {
        Loader loader = new Loader();

        Exception exception = assertThrows(RuntimeException.class, () -> {
            loader.loadJPGTexture("nonexistent_texture");
        });

        String msg = exception.getMessage();
        assertTrue(msg.contains("Failed to read a texture file"));
    }
}
