package project1_2.engine.entities;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;


public class EntityTest {

    static class TestComponentC extends Component {
        boolean updated = false;
        @Override public void update() { updated = true; }
    }
    static class TestComponentD extends Component {}

    private Scene scene;
    private Entity entity;

    @BeforeEach
    void setUp() {
        scene = new Scene(); // Assuming Scene has a default constructor
        entity = new Entity(scene, 1); // Dummy ID 1
    }

    @Test
    void testEntityCreation() {
        assertNotNull(entity.getScene(), "Entity should have a scene.");
        assertEquals(scene, entity.getScene(), "Entity's scene should be the one it was constructed with.");
        assertEquals(1, entity.getID(), "Entity ID should match constructor.");
        assertNotNull(entity.transform(), "Entity should have a Transform component by default.");
        assertTrue(entity.hasComponent(Transform.class), "Entity should report having a Transform component.");
    }

    @Test
    void testAddComponentAndGetComponent() {
        TestComponentC compC = new TestComponentC();
        entity.addComponent(compC);

        TestComponentC retrievedCompC = entity.getComponent(TestComponentC.class);
        assertNotNull(retrievedCompC, "GetComponent should return the added component from entity.");
        assertSame(compC, retrievedCompC, "GetComponent should return the same instance from entity.");
        assertNotNull(compC.getParentEntity(), "Component's parent entity should be set.");
        assertSame(entity, compC.getParentEntity(), "Component's parent entity should be this entity.");
    }

    @Test
    void testHasComponent() {
        TestComponentD compD = new TestComponentD();
        entity.addComponent(compD);

        assertTrue(entity.hasComponent(TestComponentD.class), "hasComponent should return true for added component.");
        assertFalse(entity.hasComponent(TestComponentC.class), "hasComponent should return false for a component not added.");
    }

    @Test
    void testGetComponent_nonExistent() {
        TestComponentD retrievedCompD = entity.getComponent(TestComponentD.class);
        assertNull(retrievedCompD, "GetComponent should return null for a non-existent component on entity.");
    }
    
    @Test
    void testAddMultipleComponents() {
        TestComponentC compC = new TestComponentC();
        TestComponentD compD = new TestComponentD();
        entity.addComponent(compC);
        entity.addComponent(compD);

        assertSame(compC, entity.getComponent(TestComponentC.class));
        assertSame(compD, entity.getComponent(TestComponentD.class));
    }

    @Test
    void testUpdateCallsComponentUpdate() {
        TestComponentC mockComp = new TestComponentC();
        entity.addComponent(mockComp);
        
        assertFalse(mockComp.updated, "Mock component should not be updated before Entity.update().");
        entity.update(); // Entity.update() calls internal components.update().
        assertTrue(mockComp.updated, "Entity.update() should trigger update on its components.");
    }
    
    // Mock component for testing destroy behavior.
    static class MockDestroyComponent extends Component {
        boolean removed = false;
        @Override public void onRemoved() { removed = true; }
    }

    @Test
    void testDestroyCallsComponentOnRemoved() {
        MockDestroyComponent mockComp = new MockDestroyComponent();
        entity.addComponent(mockComp);
        
        assertFalse(mockComp.removed, "Mock component should not be removed before Entity.destroy().");
        entity.destroy(); // Entity.destroy() calls components.onDestroy()
        assertTrue(mockComp.removed, "Entity.destroy() should trigger onRemoved on its components.");
    }
}
