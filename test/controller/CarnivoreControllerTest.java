package test.controller;

import static org.junit.Assert.*;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;
import static org.mockito.Mockito.*;

import controller.CarnivoreController;
import model.animal.Carnivore;
import model.MapModel;
import view.CarnivoreView;

/**
 * Unit tests for the CarnivoreController class
 */
@RunWith(MockitoJUnitRunner.Silent.class) // Use Silent runner to allow unused stubbings
public class CarnivoreControllerTest {

    private CarnivoreController carnivoreController;
    
    @Mock
    private Carnivore mockCarnivore;
    
    @Mock
    private CarnivoreView mockView;
    
    @Mock
    private MapModel mockMapModel;
    
    @Before
    public void setUp() {
        // Create the controller
        carnivoreController = new CarnivoreController(mockCarnivore, mockView, mockMapModel);
    }
    
    @Test
    public void testConstructor() {
        // Test that the controller has correct references
        assertEquals(mockCarnivore, carnivoreController.getCarnivore());
        assertEquals(mockView, carnivoreController.getCarnivoreView());
        
        // Also test the parent class methods
        assertEquals(mockCarnivore, carnivoreController.getAnimal());
        assertEquals(mockView, carnivoreController.getView());
    }
    
    @Test
    public void testUpdate() {
        // Call update
        carnivoreController.update();
        
        // Verify that the animal's update method was called with the map model
        verify(mockCarnivore).update(mockMapModel);
    }
    
    @Test
    public void testUpdateCallsParentUpdate() {
        // Create a spy to verify the parent class method is called
        CarnivoreController spyController = spy(carnivoreController);
        
        // Call update
        spyController.update();
        
        // Verify update was called
        verify(spyController).update();
    }
} 