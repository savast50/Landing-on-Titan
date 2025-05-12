package project1_2.engine.entities;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

public class SceneTest {

    private Scene scene;

    @BeforeEach
    void setUp() {
        scene = new Scene();
    }

    @Test
    void testSpawnEntity() {
        Entity entity1 = scene.spawn();
        assertNotNull(entity1, "Spawned entity should not be null.");
        assertEquals(scene, entity1.getScene(), "Spawned entity's scene should be this scene.");
        assertNotNull(entity1.transform(), "Spawned entity should have a default transform component.");

        Entity retrievedEntity1 = scene.getEntity(entity1.getID());
        assertSame(entity1, retrievedEntity1, "getEntity should return the same spawned entity instance.");

        Entity entity2 = scene.spawn();
        assertNotNull(entity2, "Second spawned entity should not be null.");
        assertNotEquals(entity1.getID(), entity2.getID(), "Spawned entities should have unique IDs.");
        assertSame(entity2, scene.getEntity(entity2.getID()), "getEntity should retrieve the second entity.");
    }

    @Test
    void testGetEntity_nonExistent() {
        Entity nonExistent = scene.getEntity(999); // Assuming 999 is not a valid ID yet
        assertNull(nonExistent, "getEntity should return null for a non-existent ID.");
    }

    @Test
    void testDestroyEntity() {
        Entity entity = scene.spawn();
        int entityId = entity.getID();
        assertNotNull(scene.getEntity(entityId), "Entity should exist after spawning.");

        scene.destroy(entity);
        assertNull(scene.getEntity(entityId), "Entity should not exist after being destroyed.");
    }

    @Test
    void testNewID_reuseFreedIds() {
        Entity entity1 = scene.spawn(); // ID 0 (assuming idCounter starts at 0)
        Entity entity2 = scene.spawn(); // ID 1
        int id1 = entity1.getID();
        int id2 = entity2.getID();

        scene.destroy(entity1); // ID 0 is now free
        
        Entity entity3 = scene.spawn(); // Should reuse ID 0
        assertEquals(id1, entity3.getID(), "Scene should reuse the freed ID.");

        Entity entity4 = scene.spawn(); // Should use next available ID (ID 1 was used by entity2)
                                        // If entity2 was not destroyed, next ID should be 2.
        assertNotEquals(id1, entity4.getID(), "New entity should not get the ID just reused.");
        assertNotEquals(id2, entity4.getID(), "New entity should not get an ID currently in use.");
        // Assumes specific id generation logic (counter and free queue).
    }
    
    @Test
    void testCameraManagement() {
        assertNull(scene.getCamera(), "Initially, scene should have no camera.");

        Entity cameraEntity = scene.spawn();
        Camera cameraComponent = new Camera();
        cameraEntity.addComponent(cameraComponent); // Triggers scene.cameraAdded(cameraEntity).

        assertNotNull(scene.getCamera(), "Scene should have a camera after one is added.");
        assertSame(cameraComponent, scene.getCamera(), "getCamera should return the correct camera component.");
        
        // Explicitly destroy the entity to trigger its component lifecycle,
        // which should include Camera.onRemoved() -> scene.cameraRemoved().
        cameraEntity.destroy(); 
        // Then, Scene.destroy() removes it from its internal list.
        scene.destroy(cameraEntity);
        assertNull(scene.getCamera(), "Scene should have no camera after camera entity is fully processed and destroyed.");
    }

    @Test
    void testCameraAddedAndRemovedDirectly() {
        // Tests direct calls to scene's cameraAdded/cameraRemoved.
        Entity realCamEntity = scene.spawn();
        Camera cam = new Camera();
        // Add component, which should trigger scene.cameraAdded().
        realCamEntity.addComponent(cam); 

        assertEquals(cam, scene.getCamera(), "Camera should be retrievable after component addition.");

        // Manually call scene.cameraRemoved() to test its direct effect on clearing the scene's camera reference.
        scene.cameraRemoved();
        assertNull(scene.getCamera(), "Camera should be null after direct call to scene.cameraRemoved().");
    }

    // Basic tests for update() to ensure no crashes.
    @Test
    void testUpdate_noEntities() {
        assertDoesNotThrow(() -> scene.update(), "Update on empty scene should not throw.");
    }

    @Test
    void testUpdate_withEntities() {
        scene.spawn();
        assertDoesNotThrow(() -> scene.update(), "Update with entities should not throw.");
    }
}
