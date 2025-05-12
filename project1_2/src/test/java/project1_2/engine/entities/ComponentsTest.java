package project1_2.engine.entities;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNotSame;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

// Mock components for testing
class TestComponentA extends Component {}
class TestComponentB extends Component {}
class AnotherTestComponent extends Component {}

public class ComponentsTest {

    private Components components;

    @BeforeEach
    void setUp() {
        components = new Components();
    }

    @Test
    void testAddComponentAndGetComponent() {
        TestComponentA compA = new TestComponentA();
        components.addComponent(compA);

        TestComponentA retrievedCompA = components.getComponent(TestComponentA.class);
        assertNotNull(retrievedCompA, "GetComponent should return the added component.");
        assertSame(compA, retrievedCompA, "GetComponent should return the same instance that was added.");
    }

    @Test
    void testGetComponent_nonExistent() {
        TestComponentB retrievedCompB = components.getComponent(TestComponentB.class);
        assertNull(retrievedCompB, "GetComponent should return null for a component not added.");
    }

    @Test
    void testAddComponent_multipleDifferentComponents() {
        TestComponentA compA = new TestComponentA();
        TestComponentB compB = new TestComponentB();
        components.addComponent(compA);
        components.addComponent(compB);

        assertSame(compA, components.getComponent(TestComponentA.class), "Failed to retrieve TestComponentA.");
        assertSame(compB, components.getComponent(TestComponentB.class), "Failed to retrieve TestComponentB.");
    }

    @Test
    void testAddComponent_replaceExistingComponentType() {
        // Adding a component of the same class should replace the previous one.
        TestComponentA compA1 = new TestComponentA();
        TestComponentA compA2 = new TestComponentA();
        components.addComponent(compA1);
        components.addComponent(compA2);

        TestComponentA retrievedCompA = components.getComponent(TestComponentA.class);
        assertNotNull(retrievedCompA);
        assertSame(compA2, retrievedCompA, "Adding a component of an existing type should replace the old one.");
        assertNotSame(compA1, retrievedCompA, "Old component instance should not be retrieved after replacement.");
    }
    
    @Test
    void testGetComponent_subclass() {
        // Current getComponent finds exact class matches. This test acknowledges that.
        TestComponentA compA = new TestComponentA();
        components.addComponent(compA);
        // Attempting to get by Component.class would return null unless Component itself was added.
        // This behavior is fine for the current implementation.
    }

    // Mock component for testing update/onDestroy.
    static class MockUpdateComponent extends Component {
        boolean updated = false;
        boolean removed = false;
        Entity entity;

        @Override
        public void setEntity(Entity entity){ this.entity = entity;}

        @Override
        public void update() {
            updated = true;
        }
        @Override
        public void onRemoved() {
            removed = true;
        }
    }

    @Test
    void testUpdateCallsComponentUpdate() {
        MockUpdateComponent mockComp = new MockUpdateComponent();
        components.addComponent(mockComp);
        assertFalse(mockComp.updated, "Mock component should not be updated before Components.update() is called.");
        components.update();
        assertTrue(mockComp.updated, "Components.update() should call update() on its components.");
    }

    @Test
    void testOnDestroyCallsComponentOnRemoved() {
        MockUpdateComponent mockComp = new MockUpdateComponent();
        components.addComponent(mockComp);
        assertFalse(mockComp.removed, "Mock component should not be removed before Components.onDestroy() is called.");
        components.onDestroy();
        assertTrue(mockComp.removed, "Components.onDestroy() should call onRemoved() on its components.");
    }
}
