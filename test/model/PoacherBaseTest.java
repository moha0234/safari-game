package test.model;

import static org.junit.Assert.*;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;
import static org.mockito.Mockito.*;

import model.poacher.PoacherBase;
import model.MapModel;

import java.awt.Point;
import java.lang.reflect.Method;

/**
 * Unit tests for the PoacherBase class
 */
@RunWith(MockitoJUnitRunner.Silent.class)
public class PoacherBaseTest {

    private PoacherBase poacherBase;
    
    @Mock
    private MapModel mockMapModel;
    
    @Before
    public void setUp() {
        // Mock MapModel behavior
        when(mockMapModel.getGridSize()).thenReturn(20);
        
        // Setup valid position for grass tiles
        when(mockMapModel.getTileAt(anyInt(), anyInt())).thenReturn(MapModel.TileType.GRASS);
        
        // Create a PoacherBase instance at position (5, 5)
        poacherBase = new PoacherBase(5, 5, mockMapModel);
    }
    
    @Test
    public void testConstructor() {
        // Test that initial position is set correctly
        assertEquals(5, poacherBase.getCurrentPosition().x);
        assertEquals(5, poacherBase.getCurrentPosition().y);
        assertEquals(5.0, poacherBase.getCurrentX(), 0.001);
        assertEquals(5.0, poacherBase.getCurrentY(), 0.001);
        
        // Target position will be set by setRandomTarget, so it might differ from initial position
        assertNotNull(poacherBase.getTargetPosition());
        
        // Verify the MapModel was stored
        assertEquals(mockMapModel, poacherBase.getMapModel());
    }
    
    @Test
    public void testSetRandomTarget() {
        // Save current target
        Point originalTarget = new Point(poacherBase.getTargetPosition());
        
        // Set a new random target
        poacherBase.setRandomTarget();
        
        // New target should be within grid bounds
        Point newTarget = poacherBase.getTargetPosition();
        assertTrue(newTarget.x >= 0 && newTarget.x < mockMapModel.getGridSize());
        assertTrue(newTarget.y >= 0 && newTarget.y < mockMapModel.getGridSize());
        
        // Verify mapModel.getTileAt was called to validate positions
        verify(mockMapModel, atLeastOnce()).getTileAt(anyInt(), anyInt());
    }
    
    @Test
    public void testMoveTowardsTarget() {
        // Set up a specific target
        poacherBase.getTargetPosition().x = 10;
        poacherBase.getTargetPosition().y = 10;
        
        // Update the target coordinates
        try {
            // Access the protected targetX and targetY fields using reflection
            java.lang.reflect.Field targetXField = PoacherBase.class.getDeclaredField("targetX");
            java.lang.reflect.Field targetYField = PoacherBase.class.getDeclaredField("targetY");
            targetXField.setAccessible(true);
            targetYField.setAccessible(true);
            targetXField.set(poacherBase, 10.0);
            targetYField.set(poacherBase, 10.0);
        } catch (Exception e) {
            fail("Failed to access protected fields: " + e.getMessage());
        }
        
        // Initial position
        double initialX = poacherBase.getCurrentX();
        double initialY = poacherBase.getCurrentY();
        
        // Move towards target
        poacherBase.moveTowardsTarget();
        
        // Position should change towards target
        double newX = poacherBase.getCurrentX();
        double newY = poacherBase.getCurrentY();
        
        // Since target is at (10, 10) and initial is at (5, 5), the movement should be positive
        assertTrue("X position should increase towards target", newX > initialX);
        assertTrue("Y position should increase towards target", newY > initialY);
        
        // Current position Point should also be updated
        assertEquals((int)Math.round(newX), poacherBase.getCurrentPosition().x);
        assertEquals((int)Math.round(newY), poacherBase.getCurrentPosition().y);
    }
    
    @Test
    public void testIsValidPosition() throws Exception {
        // We need to use reflection to access the protected method
        Method isValidPositionMethod = PoacherBase.class.getDeclaredMethod("isValidPosition", int.class, int.class);
        isValidPositionMethod.setAccessible(true);
        
        // Test with valid position (grass tile)
        when(mockMapModel.getTileAt(5, 5)).thenReturn(MapModel.TileType.GRASS);
        boolean result = (boolean) isValidPositionMethod.invoke(poacherBase, 5, 5);
        assertTrue("Grass tiles should be valid positions", result);
        
        // Test with valid position (grass food tile)
        when(mockMapModel.getTileAt(6, 6)).thenReturn(MapModel.TileType.GRASS_FOOD);
        result = (boolean) isValidPositionMethod.invoke(poacherBase, 6, 6);
        assertTrue("Grass food tiles should be valid positions", result);
        
        // Test with invalid position (water tile)
        when(mockMapModel.getTileAt(7, 7)).thenReturn(MapModel.TileType.POND);
        result = (boolean) isValidPositionMethod.invoke(poacherBase, 7, 7);
        assertFalse("Pond tiles should be invalid positions", result);
        
        // Test with invalid position (out of bounds)
        result = (boolean) isValidPositionMethod.invoke(poacherBase, -1, -1);
        assertFalse("Out of bounds positions should be invalid", result);
        
        result = (boolean) isValidPositionMethod.invoke(poacherBase, 30, 30);
        assertFalse("Out of bounds positions should be invalid", result);
    }
} 