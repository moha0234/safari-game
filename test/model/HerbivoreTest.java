package test.model;

import static org.junit.Assert.*;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;
import static org.mockito.Mockito.*;

import model.ShopItemModel;
import model.MapModel;
import model.GameStateModel;
import model.animal.Herbivore;

/**
 * Unit tests for the Herbivore class
 */
@RunWith(MockitoJUnitRunner.Silent.class) // Use Silent runner to allow unused stubbings
public class HerbivoreTest {

    @Mock
    private ShopItemModel mockShopItem;
    
    @Mock
    private MapModel mockMapModel;
    
    private Herbivore herbivore;
    
    @Before
    public void setUp() {
        // Setup basic mock behavior
        when(mockShopItem.getName()).thenReturn("Test Herbivore");
        when(mockShopItem.getCurrentX()).thenReturn(5.0);
        when(mockShopItem.getCurrentY()).thenReturn(5.0);
        when(mockShopItem.getTargetX()).thenReturn(5.0);
        when(mockShopItem.getTargetY()).thenReturn(5.0);
        when(mockShopItem.getSpeed()).thenReturn(0.1);
        
        // Create the herbivore
        herbivore = new Herbivore(mockShopItem);
    }
    
    @Test
    public void testGetShopItemModel() {
        // Test that the constructor properly sets the shop item model
        assertEquals(mockShopItem, herbivore.getShopItemModel());
    }
    
    @Test
    public void testCheckInitialPosition() {
        // Test that the initial position is set correctly from the shop item
        assertEquals(5.0, herbivore.getCurrentX(), 0.001);
        assertEquals(5.0, herbivore.getCurrentY(), 0.001);
        assertEquals(5.0, herbivore.getTargetX(), 0.001);
        assertEquals(5.0, herbivore.getTargetY(), 0.001);
    }
    
    @Test
    public void testInitialState() {
        // Test that the initial state is set correctly
        assertEquals(0, herbivore.getHungerLevel());
        assertEquals(100, herbivore.getHealthLevel());
        assertFalse(herbivore.isEating());
        assertFalse(herbivore.isDrinking());
        assertFalse(herbivore.isAdult());
    }
} 