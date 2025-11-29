package test.model;

import static org.junit.Assert.*;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.junit.MockitoJUnitRunner;

import model.ChargerModel;

import java.awt.Point;
import java.lang.reflect.Field;
import java.util.List;

/**
 * Unit tests for the ChargerModel class
 */
@RunWith(MockitoJUnitRunner.Silent.class)
public class ChargerModelTest {

    private ChargerModel chargerModel;
    
    @Before
    public void setUp() throws Exception {
        // Reset the static chargers list before each test to avoid interference
        resetChargersList();
        
        // Create a new charger model for testing
        chargerModel = new ChargerModel(5, 8);
    }
    
    /**
     * Helper method to reset the static chargers list using reflection
     */
    private void resetChargersList() throws Exception {
        Field chargersField = ChargerModel.class.getDeclaredField("chargers");
        chargersField.setAccessible(true);
        ((List<ChargerModel>)chargersField.get(null)).clear();
    }
    
    /**
     * Helper method to get the current chargers list using reflection
     */
    private List<ChargerModel> getChargersList() throws Exception {
        Field chargersField = ChargerModel.class.getDeclaredField("chargers");
        chargersField.setAccessible(true);
        return (List<ChargerModel>)chargersField.get(null);
    }
    
    @Test
    public void testConstructor() throws Exception {
        // Test that the charger is initialized with the correct position
        assertEquals(5, chargerModel.getX());
        assertEquals(8, chargerModel.getY());
        assertFalse(chargerModel.isOccupied());
        assertFalse(chargerModel.isCharging());
        
        // Test that the charger is added to the static list
        List<ChargerModel> chargers = getChargersList();
        assertTrue(chargers.contains(chargerModel));
        assertEquals(1, chargers.size());
    }
    
    @Test
    public void testHasChargers() throws Exception {
        // Initially there should be chargers (the one created in setUp)
        assertTrue(ChargerModel.hasChargers());
        
        // Clear the list
        resetChargersList();
        
        // Now there should be no chargers
        assertFalse(ChargerModel.hasChargers());
    }
    
    @Test
    public void testGetChargers() {
        // Get the list of chargers
        List<ChargerModel> chargers = ChargerModel.getChargers();
        
        // Should not be null and should contain our charger
        assertNotNull(chargers);
        assertEquals(1, chargers.size());
        assertTrue(chargers.contains(chargerModel));
        
        // The returned list should be a copy, not the original
        // So modifying it should not affect the original list
        chargers.clear();
        List<ChargerModel> chargersAfterClear = ChargerModel.getChargers();
        assertEquals(1, chargersAfterClear.size());
    }
    
    @Test
    public void testRemove() throws Exception {
        // Initially the charger should be in the list
        List<ChargerModel> chargers = getChargersList();
        assertTrue(chargers.contains(chargerModel));
        
        // Remove the charger
        chargerModel.remove();
        
        // Now the charger should not be in the list
        chargers = getChargersList();
        assertFalse(chargers.contains(chargerModel));
        assertEquals(0, chargers.size());
    }
    
    @Test
    public void testSetOccupied() {
        // Initially not occupied
        assertFalse(chargerModel.isOccupied());
        
        // Set to occupied
        chargerModel.setOccupied(true);
        assertTrue(chargerModel.isOccupied());
        
        // Set back to not occupied
        chargerModel.setOccupied(false);
        assertFalse(chargerModel.isOccupied());
    }
    
    @Test
    public void testSetCharging() {
        // Initially not charging
        assertFalse(chargerModel.isCharging());
        
        // Set to charging
        chargerModel.setCharging(true);
        assertTrue(chargerModel.isCharging());
        
        // Set back to not charging
        chargerModel.setCharging(false);
        assertFalse(chargerModel.isCharging());
    }
    
    @Test
    public void testIsInRange() throws Exception {
        // Get the charging range using reflection
        Field rangeField = ChargerModel.class.getDeclaredField("CHARGING_RANGE");
        rangeField.setAccessible(true);
        int range = (int)rangeField.get(null);
        
        // Points within range should return true
        for (int dx = -range; dx <= range; dx++) {
            for (int dy = -range; dy <= range; dy++) {
                Point point = new Point(chargerModel.getX() + dx, chargerModel.getY() + dy);
                assertTrue("Point " + point + " should be in range", chargerModel.isInRange(point));
            }
        }
        
        // Points just outside range should return false
        Point outsidePoint = new Point(chargerModel.getX() + range + 1, chargerModel.getY());
        assertFalse("Point " + outsidePoint + " should be out of range", chargerModel.isInRange(outsidePoint));
        
        outsidePoint = new Point(chargerModel.getX(), chargerModel.getY() + range + 1);
        assertFalse("Point " + outsidePoint + " should be out of range", chargerModel.isInRange(outsidePoint));
    }
} 