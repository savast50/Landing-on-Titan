package project1_2.engine.render;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import project1_2.engine.entities.Entity;
import project1_2.engine.entities.Scene;
import project1_2.engine.shaders.ShaderProgram;
import project1_2.engine.shaders.StaticShader;
import project1_2.engine.textures.ModelTexture;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

public class RendererTest {

    private Renderer renderer;

    @BeforeEach
    public void setUp() {
        renderer = new Renderer();
    }

    @Test
    public void testPrepareDoesNotThrow() {
        assertDoesNotThrow(() -> renderer.prepare());
    }

    @Test
    public void testRenderWithMinimalMockedEntity() {
        // Mock shader with empty methods
        StaticShader shader = new StaticShader() {
            @Override protected void getAllUniformLocations() {}
            @Override protected void bindAttribs() {}
            @Override public void start() {}
            @Override public void stop() {}
        };

        // Mock model + texture
        ModelTexture texture = new ModelTexture(1); // dummy texture ID
        TexturedModel model = new TexturedModel(null, texture);

        // Fake scene (can be null or dummy)
        Scene dummyScene = null;

        // Create entity and manually add model
        Entity entity = new Entity(dummyScene, 1);
        entity.addComponent(model);

        assertDoesNotThrow(() -> {
            renderer.render(entity, shader);

        });
    }
}
