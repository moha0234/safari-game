package test.controller;

import static org.junit.Assert.*;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;
import static org.mockito.Mockito.*;

import controller.ChargerController;
import model.ChargerModel;
import model.MapModel;
import view.ChargerView;

import java.awt.Point;

/**
 * Unit tests for the ChargerController class
 */
@RunWith(MockitoJUnitRunner.Silent.class)
public class ChargerControllerTest {

    private ChargerController chargerController;
    
    @Mock
    private ChargerModel mockModel;
    
    @Mock
    private ChargerView mockView;
    
    @Mock
    private MapModel mockMapModel;
    
    @Before
    public void setUp() {
        // Initialize the controller with mocked dependencies
        chargerController = new ChargerController(mockModel, mockView, mockMapModel);
    }
    
    @Test
    public void testConstructor() {
        // Test that the controller has the correct references
        assertEquals(mockModel, chargerController.getModel());
        assertEquals(mockView, chargerController.getView());
    }
    
    @Test
    public void testUpdate() {
        // Set up the charging state
        when(mockModel.isCharging()).thenReturn(true);
        
        // Call the update method
        chargerController.update();
        
        // The update method is currently mostly empty, but we can verify it checks
        // the charging state
        verify(mockModel).isCharging();
    }
    
    @Test
    public void testIsInRange() {
        // Create a test point
        Point testPoint = new Point(5, 5);
        
        // Mock the isInRange method of the model
        when(mockModel.isInRange(testPoint)).thenReturn(true);
        
        // Test that the controller returns the same value
        boolean result = chargerController.isInRange(testPoint);
        assertTrue(result);
        
        // Verify the model's isInRange was called with the correct point
        verify(mockModel).isInRange(testPoint);
    }
    
    @Test
    public void testIsInRangeOutOfRange() {
        // Create a test point
        Point testPoint = new Point(15, 15);
        
        // Mock the isInRange method of the model to return false
        when(mockModel.isInRange(testPoint)).thenReturn(false);
        
        // Test that the controller returns the same value
        boolean result = chargerController.isInRange(testPoint);
        assertFalse(result);
        
        // Verify the model's isInRange was called with the correct point
        verify(mockModel).isInRange(testPoint);
    }
    
    @Test
    public void testSetCharging() {
        // Call the setCharging method
        chargerController.setCharging(true);
        
        // Verify that the model's setCharging method was called with the correct parameter
        verify(mockModel).setCharging(true);
        
        // Test setting to false
        chargerController.setCharging(false);
        verify(mockModel).setCharging(false);
    }
} 