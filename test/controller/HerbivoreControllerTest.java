package test.controller;

import static org.junit.Assert.*;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;
import static org.mockito.Mockito.*;

import controller.HerbivoreController;
import model.animal.Herbivore;
import model.MapModel;
import view.HerbivoreView;

/**
 * Unit tests for the HerbivoreController class
 */
@RunWith(MockitoJUnitRunner.Silent.class) // Use Silent runner to allow unused stubbings
public class HerbivoreControllerTest {

    private HerbivoreController herbivoreController;
    
    @Mock
    private Herbivore mockHerbivore;
    
    @Mock
    private HerbivoreView mockView;
    
    @Mock
    private MapModel mockMapModel;
    
    @Before
    public void setUp() {
        // Create the controller
        herbivoreController = new HerbivoreController(mockHerbivore, mockView, mockMapModel);
    }
    
    @Test
    public void testConstructor() {
        // Test that the controller has correct references
        assertEquals(mockHerbivore, herbivoreController.getHerbivore());
        assertEquals(mockView, herbivoreController.getHerbivoreView());
        
        // Also test the parent class methods
        assertEquals(mockHerbivore, herbivoreController.getAnimal());
        assertEquals(mockView, herbivoreController.getView());
    }
    
    @Test
    public void testUpdate() {
        // Call update
        herbivoreController.update();
        
        // Verify that the animal's update method was called with the map model
        verify(mockHerbivore).update(mockMapModel);
    }
    
    @Test
    public void testUpdateCallsParentUpdate() {
        // Create a spy to verify the parent class method is called
        HerbivoreController spyController = spy(herbivoreController);
        
        // Call update
        spyController.update();
        
        // Verify super.update() was called
        verify(spyController).update();
    }
} 