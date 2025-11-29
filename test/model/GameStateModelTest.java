package test.model;

import static org.junit.Assert.*;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;
import static org.mockito.Mockito.*;

import model.GameStateModel;
import model.MapModel;
import controller.RangerController;

import java.awt.Point;
import java.util.HashMap;
import java.util.Map;
import java.util.function.Consumer;

/**
 * Unit tests for the GameStateModel class
 */
@RunWith(MockitoJUnitRunner.class)
public class GameStateModelTest {

    private GameStateModel gameStateModel;

    @Mock
    private MapModel mockMapModel;

    @Mock
    private Consumer<Integer> mockMoneyListener;

    @Before
    public void setUp() {
        // Create a new GameStateModel with default constructor
        gameStateModel = new GameStateModel();
        gameStateModel.setMapModel(mockMapModel);

        // Set up basic mock behavior
//        Map<Point, RangerController> rangerControllers = new HashMap<>();
//        when(mockMapModel.getRangerControllers()).thenReturn(rangerControllers);
    }

    @Test
    public void testInitialState() {
        // Verify initial values
        assertEquals(160000, gameStateModel.getMoney()); // Initial money
        assertEquals(1, gameStateModel.getMonth()); // Starting month
        assertTrue(gameStateModel.isPaused()); // paused initially
        assertEquals(1, gameStateModel.getGameSpeed()); // Default game speed
    }

    @Test
    public void testAddMoney() {
        int initialMoney = gameStateModel.getMoney();
        int addAmount = 5000;

        gameStateModel.addMoney(addAmount);

        assertEquals(initialMoney + addAmount, gameStateModel.getMoney());
    }

    @Test
    public void testSpendMoney_Sufficient() {
        int initialMoney = gameStateModel.getMoney();
        int spendAmount = 10000;

        gameStateModel.spendMoney(spendAmount);

        assertEquals(initialMoney - spendAmount, gameStateModel.getMoney());
    }

    @Test
    public void testSpendMoney_Insufficient() {
        int initialMoney = gameStateModel.getMoney();
        int spendAmount = initialMoney + 10000; // More than available

        gameStateModel.spendMoney(spendAmount);

        // Money should remain unchanged as we can't spend more than we have
        assertEquals(initialMoney, gameStateModel.getMoney());
    }

    @Test
    public void testTogglePause() {
        // Initially paused
        assertTrue(gameStateModel.isPaused());

         // Toggle to paused
        gameStateModel.togglePause();
        assertFalse(gameStateModel.isPaused());
        
        // Toggle back to not paused
        gameStateModel.togglePause();
        assertTrue(gameStateModel.isPaused());
    }

    @Test
    public void testSetGameSpeed() {
        // Test valid speeds
        gameStateModel.setGameSpeed(1);
        assertEquals(1, gameStateModel.getGameSpeed());

        gameStateModel.setGameSpeed(2);
        assertEquals(2, gameStateModel.getGameSpeed());

        gameStateModel.setGameSpeed(3);
        assertEquals(3, gameStateModel.getGameSpeed());

        // Test invalid speeds (should not change)
        gameStateModel.setGameSpeed(0);
        assertEquals(3, gameStateModel.getGameSpeed()); // Should stay at 3

        gameStateModel.setGameSpeed(4);
        assertEquals(3, gameStateModel.getGameSpeed()); // Should stay at 3
    }

    @Test
    public void testMoneyChangeListener() {
        // Add a listener
        gameStateModel.addMoneyChangeListener(mockMoneyListener);

        // The listener should be notified immediately with the current money
        verify(mockMoneyListener).accept(gameStateModel.getMoney());

        // Reset to clear the initial notification
//        reset(mockMoneyListener);

        // Add money - listener should be notified
        gameStateModel.addMoney(1000);
        verify(mockMoneyListener).accept(gameStateModel.getMoney());
    }

    @Test
    public void testGetRoadCost() {
        // Test that road cost is 100
        assertEquals(100, gameStateModel.getRoadCost());
    }
}