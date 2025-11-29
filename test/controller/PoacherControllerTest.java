package test.controller;

import static org.junit.Assert.*;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;
import static org.mockito.Mockito.*;

import controller.PoacherController;
import model.MapModel;
import model.poacher.PoacherBase;
import model.animal.AnimalBase;
import model.GameStateModel;
import view.poacher.PoacherView;

import java.awt.Point;
import java.util.HashMap;
import java.util.Map;

/**
 * Unit tests for the PoacherController class
 */
@RunWith(MockitoJUnitRunner.Silent.class)
public class PoacherControllerTest {

    private PoacherController poacherController;
    
    @Mock
    private PoacherBase mockPoacher;
    
    @Mock
    private PoacherView mockView;
    
    @Mock
    private MapModel mockMapModel;
    
    @Mock
    private GameStateModel mockGameStateModel;
    
    @Mock
    private AnimalBase mockAnimal;
    
    @Before
    public void setUp() {
        // Setup the mock behaviors
        when(mockMapModel.getGameStateModel()).thenReturn(mockGameStateModel);
        when(mockPoacher.getCurrentPosition()).thenReturn(new Point(5, 5));
        
        // Initialize the controller
        poacherController = new PoacherController(mockPoacher, mockView, mockMapModel);
    }
    
    @Test
    public void testConstructor() {
        // Test that the controller has the correct references
        assertEquals(mockPoacher, poacherController.getPoacher());
        assertEquals(mockView, poacherController.getView());
    }
    
    @Test
    public void testUpdate() {
        // Call the update method
        poacherController.update();
        
        // Verify that the poacher's moveTowardsTarget method was called
        verify(mockPoacher).moveTowardsTarget();
    }
    
    @Test
    public void testCheckForPreyNoAnimalsNearby() {
        // Setup an empty animal map
        Map<Point, AnimalBase> animalMap = new HashMap<>();
        when(mockMapModel.getAnimalBehaviors()).thenReturn(animalMap);
        
        // Call update which triggers checkForPrey
        poacherController.update();
        
        // Verify that no animals were removed
        verify(mockMapModel, never()).removeAnimal(anyInt(), anyInt());
        verify(mockGameStateModel, never()).spendMoney(anyInt());
    }
    
    @Test
    public void testCheckForPreyWithAnimalInRange() {
        // Setup an animal map with an animal close to the poacher
        Map<Point, AnimalBase> animalMap = new HashMap<>();
        Point animalPos = new Point(6, 6); // Animal at position (6, 6), close to poacher at (5, 5)
        animalMap.put(animalPos, mockAnimal);
        when(mockMapModel.getAnimalBehaviors()).thenReturn(animalMap);
        
        // Call update which triggers checkForPrey
        poacherController.update();
        
        // Verify that the animal was removed
        verify(mockMapModel).removeAnimal(eq(6), eq(6));
        
        // Verify that money was deducted
        verify(mockGameStateModel).spendMoney(eq(1000));
        
        // Verify that a new target was set
        verify(mockPoacher).setRandomTarget();
    }
    
    @Test
    public void testCheckForPreyWithAnimalOutOfRange() {
        // Setup an animal map with an animal far from the poacher
        Map<Point, AnimalBase> animalMap = new HashMap<>();
        Point animalPos = new Point(10, 10); // Animal at position (10, 10), far from poacher at (5, 5)
        animalMap.put(animalPos, mockAnimal);
        when(mockMapModel.getAnimalBehaviors()).thenReturn(animalMap);
        
        // Call update which triggers checkForPrey
        poacherController.update();
        
        // Verify that no animals were removed (out of hunting range)
        verify(mockMapModel, never()).removeAnimal(anyInt(), anyInt());
        verify(mockGameStateModel, never()).spendMoney(anyInt());
    }
    
    @Test
    public void testHandleClickOnPoacher() {
        // Set up a click point that matches the poacher's position
        Point clickPoint = new Point(5, 5);
        
        // Call the handle click method
        poacherController.handleClick(clickPoint);
        
        // Not much to verify as the method only prints a message
        // But we can verify the poacher's position was checked
        verify(mockPoacher, atLeastOnce()).getCurrentPosition();
    }
    
    @Test
    public void testHandleClickNotOnPoacher() {
        // Set up a click point that doesn't match the poacher's position
        Point clickPoint = new Point(10, 10);
        
        // Call the handle click method
        poacherController.handleClick(clickPoint);
        
        // Verify the poacher's position was checked
        verify(mockPoacher, atLeastOnce()).getCurrentPosition();
    }
    
    @Test
    public void testSetRandomTarget() {
        // Call the setRandomTarget method
        poacherController.setRandomTarget();
        
        // Verify that the poacher's setRandomTarget method was called
        verify(mockPoacher).setRandomTarget();
    }
} 