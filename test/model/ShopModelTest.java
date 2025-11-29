package test.model;

import static org.junit.Assert.*;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;
import static org.mockito.Mockito.*;

import model.ShopModel;
import model.ShopItemModel;
import model.GameStateModel;

import java.util.List;

/**
 * Unit tests for the ShopModel class
 */
@RunWith(MockitoJUnitRunner.Silent.class)
public class ShopModelTest {

    private ShopModel shopModel;
    
    @Mock
    private GameStateModel mockGameStateModel;
    
    @Before
    public void setUp() {
        // Set up mock behavior
        when(mockGameStateModel.getMoney()).thenReturn(10000); // Start with sufficient money
        
        // Initialize the shop model
        shopModel = new ShopModel(mockGameStateModel);
    }
    
    @Test
    public void testConstructor() {
        // Verify that the shop model is initialized with items
        assertNotNull(shopModel.getItems());
        assertFalse(shopModel.getItems().isEmpty());
        
        // Verify the GameStateModel reference is correctly set
        assertEquals(mockGameStateModel, shopModel.getGameStateModel());
    }
    
    @Test
    public void testGetItems() {
        // Get all items
        List<ShopItemModel> items = shopModel.getItems();
        
        // Verify we have items of various categories
        boolean hasPond = false;
        boolean hasPlant = false;
        boolean hasRoad = false;
        boolean hasJeep = false;
        boolean hasCharger = false;
        boolean hasDrone = false;
        boolean hasRanger = false;
        boolean hasHerbivore = false;
        boolean hasCarnivore = false;
        
        for (ShopItemModel item : items) {
            switch (item.getCategory()) {
                case "Pond":
                    hasPond = true;
                    break;
                case "Plant":
                    hasPlant = true;
                    break;
                case "Road":
                    hasRoad = true;
                    break;
                case "Jeep":
                    hasJeep = true;
                    break;
                case "Charger":
                    hasCharger = true;
                    break;
                case "Drone":
                    hasDrone = true;
                    break;
                case "Ranger":
                    hasRanger = true;
                    break;
                case "Herbivore":
                    hasHerbivore = true;
                    break;
                case "Carnivore":
                    hasCarnivore = true;
                    break;
            }
        }
        
        // Verify we have at least one item of each category
        assertTrue("Should have pond items", hasPond);
        assertTrue("Should have plant items", hasPlant);
        assertTrue("Should have road items", hasRoad);
        assertTrue("Should have jeep items", hasJeep);
        assertTrue("Should have charger items", hasCharger);
        assertTrue("Should have drone items", hasDrone);
        assertTrue("Should have ranger items", hasRanger);
        assertTrue("Should have herbivore items", hasHerbivore);
        assertTrue("Should have carnivore items", hasCarnivore);
    }
    
    @Test
    public void testGetItemsByCategory() {
        // Test getting items by various categories
        List<ShopItemModel> pondItems = shopModel.getItemsByCategory("Pond");
        List<ShopItemModel> plantItems = shopModel.getItemsByCategory("Plant");
        List<ShopItemModel> roadItems = shopModel.getItemsByCategory("Road");
        List<ShopItemModel> herbivoreItems = shopModel.getItemsByCategory("Herbivore");
        List<ShopItemModel> carnivoreItems = shopModel.getItemsByCategory("Carnivore");
        
        // Verify we got the correct number of items per category
        assertNotNull(pondItems);
        assertFalse(pondItems.isEmpty());
        for (ShopItemModel item : pondItems) {
            assertEquals("Pond", item.getCategory());
        }
        
        assertNotNull(plantItems);
        assertFalse(plantItems.isEmpty());
        for (ShopItemModel item : plantItems) {
            assertEquals("Plant", item.getCategory());
        }
        
        assertNotNull(roadItems);
        assertFalse(roadItems.isEmpty());
        for (ShopItemModel item : roadItems) {
            assertEquals("Road", item.getCategory());
        }
        
        assertNotNull(herbivoreItems);
        assertFalse(herbivoreItems.isEmpty());
        for (ShopItemModel item : herbivoreItems) {
            assertEquals("Herbivore", item.getCategory());
        }
        
        assertNotNull(carnivoreItems);
        assertFalse(carnivoreItems.isEmpty());
        for (ShopItemModel item : carnivoreItems) {
            assertEquals("Carnivore", item.getCategory());
        }
        
        // Test with non-existent category
        List<ShopItemModel> nonExistentItems = shopModel.getItemsByCategory("NonExistentCategory");
        assertNotNull(nonExistentItems);
        assertTrue(nonExistentItems.isEmpty());
    }
    
    @Test
    public void testPurchaseItemWithSufficientMoney() {
        // Create a test item
        ShopItemModel testItem = new ShopItemModel("test", "Test Item", "A test item", 1000, "Test", "test.png");
        
        // Set up the mock to return sufficient money
        when(mockGameStateModel.getMoney()).thenReturn(2000);
        
        // Purchase the item
        boolean result = shopModel.purchaseItem(testItem);
        
        // Verify the purchase was successful
        assertTrue(result);
        
        // Verify the money was deducted
        verify(mockGameStateModel).spendMoney(1000);
    }
    
    @Test
    public void testPurchaseItemWithInsufficientMoney() {
        // Create a test item
        ShopItemModel testItem = new ShopItemModel("test", "Test Item", "A test item", 5000, "Test", "test.png");
        
        // Set up the mock to return insufficient money
        when(mockGameStateModel.getMoney()).thenReturn(1000);
        
        // Try to purchase the item
        boolean result = shopModel.purchaseItem(testItem);
        
        // Verify the purchase failed
        assertFalse(result);
        
        // Verify no money was deducted
        verify(mockGameStateModel, never()).spendMoney(anyInt());
    }
    
    @Test
    public void testGetPlayerMoney() {
        // Set up the mock to return a specific amount
        when(mockGameStateModel.getMoney()).thenReturn(5000);
        
        // Get the player's money
        int playerMoney = shopModel.getPlayerMoney();
        
        // Verify we got the correct amount
        assertEquals(5000, playerMoney);
        
        // Verify the mock method was called
        verify(mockGameStateModel).getMoney();
    }
} 