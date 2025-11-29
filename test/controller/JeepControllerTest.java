package test.controller;

import static org.junit.Assert.*;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;
import static org.mockito.Mockito.*;

import controller.JeepController;
import model.JeepModel;
import model.MapModel;
import model.GameStateModel;
import view.JeepView;

import java.awt.Point;
import java.util.Map;

/**
 * Unit tests for the JeepController class
 */
@RunWith(MockitoJUnitRunner.class)
public class JeepControllerTest {

    private JeepController jeepController;
    
    @Mock
    private MapModel mockMapModel;
    
    @Mock
    private GameStateModel mockGameStateModel;
    
    @Before
    public void setUp() {
        // Set up the mock map model behavior
        when(mockMapModel.getWidth()).thenReturn(10);
        when(mockMapModel.getHeight()).thenReturn(10);
        when(mockMapModel.getTileAt(1, 1)).thenReturn(MapModel.TileType.START);
        
        // Initialize the controller
        jeepController = new JeepController(mockMapModel, mockGameStateModel, true);
    }
    
    @Test
    public void testInitialJeepCreation() {
        // Verify that the controller has at least one jeep
        Map<Integer, JeepModel> jeeps = jeepController.getJeeps();
        assertNotNull(jeeps);
        assertFalse(jeeps.isEmpty());
        
        // Verify that the jeep view is created
        Map<Integer, JeepView> jeepViews = jeepController.getJeepViews();
        assertNotNull(jeepViews);
        assertFalse(jeepViews.isEmpty());
        
        // The number of jeeps and views should match
        assertEquals(jeeps.size(), jeepViews.size());
    }
    
    @Test
    public void testGetJeepAt() {
        // Create a mock jeep at position (2, 2)
        JeepModel mockJeep = mock(JeepModel.class);
        when(mockJeep.getX()).thenReturn(2.0);
        when(mockJeep.getY()).thenReturn(2.0);
        when(mockJeep.getId()).thenReturn(999);
        
        // Add it to the controller's jeeps
        jeepController.getJeeps().put(999, mockJeep);
        
        // Test getting the jeep at its position
        JeepModel jeepAtPosition = jeepController.getJeepAt(2, 2);
        assertNotNull(jeepAtPosition);
        assertEquals(999, jeepAtPosition.getId());
        
        // Test getting a jeep at a position where there is none
        JeepModel noJeep = jeepController.getJeepAt(5, 5);
        assertNull(noJeep);
    }
    
    @Test
    public void testUpdate() {
        // Create mock jeeps
        JeepModel mockJeep1 = mock(JeepModel.class);
        JeepModel mockJeep2 = mock(JeepModel.class);
        
        // Add them to the controller
        jeepController.getJeeps().put(1, mockJeep1);
        jeepController.getJeeps().put(2, mockJeep2);
        
        // Call update
        jeepController.update();
        
        // Verify both jeeps were updated
        verify(mockJeep1).update(mockMapModel);
        verify(mockJeep2).update(mockMapModel);
    }
    
    @Test
    public void testStartTour() {
        // Create a mock jeep
        JeepModel mockJeep = mock(JeepModel.class);
        lenient().when(mockJeep.getId()).thenReturn(1);
        lenient().when(mockJeep.getState()).thenReturn(JeepModel.JeepState.WAITING);
        lenient().when(mockJeep.getTouristCount()).thenReturn(2); // 2 tourists on board
        
        // Add it to the controller
        jeepController.getJeeps().put(1, mockJeep);
        
        // Start the tour
        boolean result = jeepController.startTour(1);
        
        // Verify the tour was started
        verify(mockJeep).startTour(mockMapModel);
        verify(mockJeep).update(mockMapModel);
        assertTrue(result);
    }
    
    @Test
    public void testStartTour_NoTourists() {
        // Create a mock jeep with no tourists
        JeepModel mockJeep = mock(JeepModel.class);
        lenient().when(mockJeep.getId()).thenReturn(1);
        lenient().when(mockJeep.getState()).thenReturn(JeepModel.JeepState.WAITING);
        lenient().when(mockJeep.getTouristCount()).thenReturn(0); // No tourists
        
        // Add it to the controller
        jeepController.getJeeps().put(1, mockJeep);
        
        // Try to start the tour
        boolean result = jeepController.startTour(1);
        
        // Verify the tour was not started
        assertFalse(result);
        verify(mockJeep, never()).startTour(any(MapModel.class));
    }
    
    @Test
    public void testStartTour_NotWaiting() {
        // Create a mock jeep that is already touring
        JeepModel mockJeep = mock(JeepModel.class);
        lenient().when(mockJeep.getId()).thenReturn(1);
        lenient().when(mockJeep.getState()).thenReturn(JeepModel.JeepState.TOURING);
        lenient().when(mockJeep.getTouristCount()).thenReturn(2); // 2 tourists on board
        
        // Add it to the controller
        jeepController.getJeeps().put(1, mockJeep);
        
        // Try to start the tour
        boolean result = jeepController.startTour(1);
        
        // Verify the tour was not started
        assertFalse(result);
        verify(mockJeep, never()).startTour(any(MapModel.class));
    }
    
    @Test
    public void testCreateNewJeep() {
        // Count the initial number of jeeps
        int initialJeepCount = jeepController.getJeeps().size();
        
        // Call createNewJeep
        boolean result = jeepController.createNewJeep();
        
        // Verify a new jeep was created
        assertTrue(result);
        assertEquals(initialJeepCount + 1, jeepController.getJeeps().size());
        assertEquals(initialJeepCount + 1, jeepController.getJeepViews().size());
    }
} 