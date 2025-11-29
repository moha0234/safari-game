package test.model.ranger;

import static org.junit.Assert.*;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;
import static org.mockito.Mockito.*;

import model.ranger.RangerBase;
import model.MapModel;
import model.poacher.PoacherBase;
import model.animal.AnimalBase;

import java.awt.Point;
import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Unit tests for the RangerBase class
 */
@RunWith(MockitoJUnitRunner.Silent.class)
public class RangerBaseTest {

    private RangerBase rangerBase;
    
    @Mock
    private MapModel mockMapModel;
    
    @Mock
    private PoacherBase mockPoacher;
    
    @Before
    public void setUp() {
        // Set up mock behavior
        when(mockMapModel.getGridSize()).thenReturn(20);
        when(mockMapModel.getTileAt(anyInt(), anyInt())).thenReturn(MapModel.TileType.GRASS);
        
        // Create a ranger at position (5, 5) with patrol radius 10
        rangerBase = new RangerBase("Test Ranger", 5, 5, 10, mockMapModel);
    }
    
    @Test
    public void testConstructor() {
        // Verify initial state
        assertEquals("Test Ranger", rangerBase.getName());
        assertEquals(new Point(5, 5), rangerBase.getCurrentPosition());
        assertEquals(5.0, rangerBase.getCurrentX(), 0.001);
        assertEquals(5.0, rangerBase.getCurrentY(), 0.001);
        assertEquals(10, rangerBase.getPatrolRadius());
        assertFalse(rangerBase.isPatrolling());
        assertFalse(rangerBase.isResting());
        assertFalse(rangerBase.hasTarget());
        assertEquals(100, rangerBase.getEnergy()); // Max energy
    }
    
    @Test
    public void testCanStartPatrol() {
        // Initially energy is at max, so should be able to start patrol
        assertTrue(rangerBase.canStartPatrol());
        
        // Force energy below threshold
        setEnergyField(20);
        
        // Should not be able to start patrol now
        assertFalse(rangerBase.canStartPatrol());
    }
    
    @Test
    public void testStartPatrol() {
        // Start patrol with full energy
        boolean result = rangerBase.startPatrol();
        
        // Should succeed
        assertTrue(result);
        assertTrue(rangerBase.isPatrolling());
        
        // Force energy below threshold
        setEnergyField(20);
        
        // Stop and try to restart
        rangerBase.stopPatrol();
        result = rangerBase.startPatrol();
        
        // Should fail
        assertFalse(result);
        assertFalse(rangerBase.isPatrolling());
    }
    
    @Test
    public void testStopPatrol() {
        // Start patrol
        rangerBase.startPatrol();
        assertTrue(rangerBase.isPatrolling());
        
        // Stop patrol
        rangerBase.stopPatrol();
        assertFalse(rangerBase.isPatrolling());
    }
    
    @Test
    public void testSetRandomTarget() {
        // Record initial target
        Point initialTarget = new Point(rangerBase.getTargetPosition());
        
        // Set a new random target
        rangerBase.setRandomTarget();
        
        // New target should be different and within patrol radius
        Point newTarget = rangerBase.getTargetPosition();
        assertNotEquals(initialTarget, newTarget);
        
        // Calculate distance between current position and new target
        double dx = newTarget.x - rangerBase.getCurrentPosition().x;
        double dy = newTarget.y - rangerBase.getCurrentPosition().y;
        double distance = Math.sqrt(dx * dx + dy * dy);
        
        // Distance should be less than or equal to patrol radius
        assertTrue(distance <= rangerBase.getPatrolRadius());
        
        // Target should be within grid bounds
        assertTrue(newTarget.x >= 0 && newTarget.x < mockMapModel.getGridSize());
        assertTrue(newTarget.y >= 0 && newTarget.y < mockMapModel.getGridSize());
    }
    
    @Test
    public void testMoveTowardsTarget() {
        // Set ranger to patrol
        rangerBase.startPatrol();
        
        // Set a specific target
        Point target = new Point(10, 10);
        rangerBase.setTargetPosition(target);
        
        // Record initial position
        double initialX = rangerBase.getCurrentX();
        double initialY = rangerBase.getCurrentY();
        
        // Move towards target
        rangerBase.moveTowardsTarget();
        
        // Position should have moved towards target
        double newX = rangerBase.getCurrentX();
        double newY = rangerBase.getCurrentY();
        
        // Should be closer to target now
        assertTrue(newX > initialX);
        assertTrue(newY > initialY);
    }
    
    @Test
    public void testIsValidPosition() {
        // Test valid position (on grass)
        when(mockMapModel.getTileAt(5, 5)).thenReturn(MapModel.TileType.GRASS);
        assertTrue(rangerBase.isValidPosition(5, 5));
        
        // Test valid position (on grass food)
        when(mockMapModel.getTileAt(6, 6)).thenReturn(MapModel.TileType.GRASS_FOOD);
        assertTrue(rangerBase.isValidPosition(6, 6));
        
        // Test invalid position (on water)
        when(mockMapModel.getTileAt(7, 7)).thenReturn(MapModel.TileType.POND);
        assertFalse(rangerBase.isValidPosition(7, 7));
        
        // Test out of bounds
        assertFalse(rangerBase.isValidPosition(-1, -1));
        assertFalse(rangerBase.isValidPosition(30, 30));
    }
    
    @Test
    public void testRest() {
        // Set energy below max
        setEnergyField(50);
        int initialEnergy = rangerBase.getEnergy();
        
        // Rest
        rangerBase.rest();
        
        // Energy should have increased
        assertTrue(rangerBase.getEnergy() > initialEnergy);
    }
    
    @Test
    public void testNeedsRest() {
        // Initially at full energy
        assertFalse(rangerBase.needsRest());
        
        // Force energy below threshold
        setEnergyField(20);
        
        // Should need rest now
        assertTrue(rangerBase.needsRest());
    }
    
    @Test
    public void testSetTargetCarnivore() {
        // Initially no target
        assertFalse(rangerBase.hasTarget());
        assertNull(rangerBase.getTargetCarnivoreId());
        
        // Set a target
        rangerBase.setTargetCarnivore("carnivore001");
        
        // Should have target now
        assertTrue(rangerBase.hasTarget());
        assertEquals("carnivore001", rangerBase.getTargetCarnivoreId());
    }
    
    @Test
    public void testClearTarget() {
        // Set a target
        rangerBase.setTargetCarnivore("carnivore001");
        assertTrue(rangerBase.hasTarget());
        
        // Clear target
        rangerBase.clearTarget();
        
        // Should have no target now
        assertFalse(rangerBase.hasTarget());
        assertNull(rangerBase.getTargetCarnivoreId());
    }
    
    /**
     * Helper method to set the energy field using reflection
     */
    private void setEnergyField(int value) {
        try {
            Field energyField = RangerBase.class.getDeclaredField("energy");
            energyField.setAccessible(true);
            energyField.set(rangerBase, value);
        } catch (Exception e) {
            fail("Failed to set energy field: " + e.getMessage());
        }
    }
} 