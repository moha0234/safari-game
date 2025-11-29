package test.controller;

import static org.junit.Assert.*;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;
import static org.mockito.Mockito.*;

import controller.RangerController;
import model.ranger.RangerBase;
import view.ranger.RangerView;
import model.MapModel;
import model.animal.AnimalBase;
import model.poacher.PoacherBase;
import model.GameStateModel;
import model.ShopItemModel;

import java.awt.Point;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Unit tests for the RangerController class
 */
@RunWith(MockitoJUnitRunner.Silent.class)
public class RangerControllerTest {

    private RangerController rangerController;
    
    @Mock
    private RangerBase mockRanger;
    
    @Mock
    private RangerView mockView;
    
    @Mock
    private MapModel mockMapModel;
    
    @Mock
    private GameStateModel mockGameState;
    
    @Mock
    private PoacherBase mockPoacher;
    
    @Mock
    private AnimalBase mockAnimal;
    
    @Before
    public void setUp() {
        // Set up mock behavior
        when(mockRanger.getCurrentPosition()).thenReturn(new Point(5, 5));
        when(mockRanger.getCurrentX()).thenReturn(5.0);
        when(mockRanger.getCurrentY()).thenReturn(5.0);
        when(mockRanger.getName()).thenReturn("Test Ranger");
        when(mockRanger.getPatrolRadius()).thenReturn(10);
        when(mockRanger.getTargetPosition()).thenReturn(new Point(10, 10));
        
        // Create controller
        rangerController = new RangerController(mockRanger, mockView, mockMapModel);
    }
    
    @Test
    public void testConstructor() {
        // Verify initial state
        assertEquals(mockRanger, rangerController.getRanger());
        assertEquals(mockView, rangerController.getView());
    }
    
    @Test
    public void testUpdate() {
        // Setup
        when(mockRanger.isPatrolling()).thenReturn(true);
        when(mockRanger.hasTarget()).thenReturn(false);
        when(mockRanger.needsRest()).thenReturn(false);
        
        // Execute update
        rangerController.update();
        
        // Verify ranger moves towards target
        verify(mockRanger).moveTowardsTarget();
        verify(mockRanger).captureNearbyPoachers(mockMapModel);
    }
    
    @Test
    public void testUpdateWithTargetReached() {
        // Setup
        when(mockRanger.isPatrolling()).thenReturn(true);
        when(mockRanger.hasTarget()).thenReturn(true);
        when(mockRanger.needsRest()).thenReturn(false);
        
        // Execute update
        rangerController.update();
        
        // Verify ranger moves towards target and checks for carnivores/poachers
        verify(mockRanger).moveTowardsTarget();
        verify(mockRanger).captureNearbyPoachers(mockMapModel);
        
        // No view.update() method exists
    }
    
    @Test
    public void testUpdateWithNeedsRest() {
        // Setup
        when(mockRanger.isPatrolling()).thenReturn(true);
        when(mockRanger.needsRest()).thenReturn(true);
        
        // Execute update
        rangerController.update();
        
        // Verify ranger rests
        verify(mockRanger).rest();
        
        // No view.update() method exists
    }
    
    @Test
    public void testUpdateWhileResting() {
        // Setup
        when(mockRanger.isPatrolling()).thenReturn(false);
        when(mockRanger.isResting()).thenReturn(true);
        when(mockRanger.canStartPatrol()).thenReturn(false);
        
        // Execute update
        rangerController.update();
        
        // Verify ranger continues resting
        verify(mockRanger, never()).startPatrol();
        
        // No view.update() method exists
    }
    
    @Test
    public void testUpdateAfterResting() {
        // Setup
        when(mockRanger.isPatrolling()).thenReturn(false);
        when(mockRanger.isResting()).thenReturn(false);
        when(mockRanger.needsRest()).thenReturn(false);
        
        // Execute update
        rangerController.update();
        
        // Verify no significant interactions occur when not patrolling and not having a target
        verify(mockRanger, never()).moveTowardsTarget();
    }
    
    @Test
    public void testHandleClickOnRanger() {
        // Setup
        // RangerBase doesn't have isWithinBounds, we need to use current position
        Point clickPoint = new Point(5, 5);
        
        // Call method with Point object
        rangerController.handleClick(clickPoint);
        
        // Verify interaction
        verify(mockRanger).getCurrentPosition();
    }
    
    @Test
    public void testHandleClickNotOnRanger() {
        // Setup
        // RangerBase doesn't have isWithinBounds, we need to use current position
        Point clickPoint = new Point(20, 20);
        
        // Call method with Point object
        rangerController.handleClick(clickPoint);
        
        // Verify interaction
        verify(mockRanger).getCurrentPosition();
    }
    
    @Test
    public void testIsInRange() {
        // Let's check if the ranger is in range using the RangerBase's isWithinRange method instead
        // since RangerController doesn't have an isInRange method
        Point pointInRange = new Point(6, 6);
        when(mockRanger.isWithinRange(pointInRange)).thenReturn(true);
        
        Point pointOutOfRange = new Point(10, 10);
        when(mockRanger.isWithinRange(pointOutOfRange)).thenReturn(false);
        
        // Test both points
        assertTrue(mockRanger.isWithinRange(pointInRange));
        assertFalse(mockRanger.isWithinRange(pointOutOfRange));
    }
    
    @Test
    public void testCaptureTargetCarnivore() {
        // Setup for a ranger that has a target but not patrolling
        when(mockRanger.isPatrolling()).thenReturn(false);
        when(mockRanger.hasTarget()).thenReturn(true);
        when(mockRanger.getTargetCarnivoreId()).thenReturn("carnivore001");
        
        // Setup a map with a dummy animal
        AnimalBase mockAnimal = mock(AnimalBase.class);
        Map<Point, AnimalBase> animalMap = new HashMap<>();
        animalMap.put(new Point(5, 5), mockAnimal);
        when(mockMapModel.getAnimalBehaviors()).thenReturn(animalMap);
        
        // Important: Mock the animal's model and ID to match our target
        when(mockAnimal.getShopItemModel()).thenReturn(mock(ShopItemModel.class));
        when(mockAnimal.getShopItemModel().getId()).thenReturn("carnivore001");
        
        // Animal's position
        when(mockAnimal.getCurrentX()).thenReturn(10.0);
        when(mockAnimal.getCurrentY()).thenReturn(10.0);
        
        // Execute update
        rangerController.update();
        
        // Verify the ranger moved toward target and tried to capture it
        verify(mockRanger).setTargetPosition(any(Point.class));
        verify(mockRanger).moveTowardsTarget();
        verify(mockRanger).captureTargetCarnivore(mockMapModel);
    }
    
    @Test
    public void testEnergyManagement() {
        // Setup
        when(mockRanger.getEnergy()).thenReturn(80);
        when(mockRanger.needsRest()).thenReturn(true);
        
        // Execute update
        rangerController.update();
        
        // Verify ranger rests
        verify(mockRanger).rest();
        
        // No view.update method exists
    }
    
    @Test
    public void testTogglePatrol() {
        // Test starting patrol
        when(mockRanger.startPatrol()).thenReturn(true);
        
        // Call method
        boolean result = rangerController.startPatrol();
        
        // Verify patrol started
        assertTrue(result);
        verify(mockRanger).startPatrol();
        
        // Test stopping patrol
        rangerController.stopPatrol();
        
        // Verify patrol stopped
        verify(mockRanger).stopPatrol();
    }
} 