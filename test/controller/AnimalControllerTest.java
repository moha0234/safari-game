package test.controller;

import static org.junit.Assert.*;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;
import static org.mockito.Mockito.*;

import controller.AnimalController;
import model.animal.AnimalBase;
import model.MapModel;
import model.ShopItemModel;
import view.AnimalView;

import java.awt.Point;

/**
 * Unit tests for the AnimalController class
 */
@RunWith(MockitoJUnitRunner.Silent.class) // Use Silent runner to allow unused stubbings
public class AnimalControllerTest {

    private AnimalController animalController;
    
    @Mock
    private AnimalBase mockAnimal;
    
    @Mock
    private AnimalView mockView;
    
    @Mock
    private MapModel mockMapModel;
    
    @Mock
    private ShopItemModel mockShopItemModel;
    
    @Before
    public void setUp() {
        // Set up mock behavior
        when(mockAnimal.getShopItemModel()).thenReturn(mockShopItemModel);
        when(mockShopItemModel.getName()).thenReturn("Test Animal");
        
        // Create the controller
        animalController = new AnimalController(mockAnimal, mockView, mockMapModel);
    }
    
    @Test
    public void testConstructor() {
        // Test that the controller has correct references
        assertEquals(mockAnimal, animalController.getAnimal());
        assertEquals(mockView, animalController.getView());
    }
    
    @Test
    public void testUpdate() {
        // Call update
        animalController.update();
        
        // Verify that the animal's update method was called with the map model
        verify(mockAnimal).update(mockMapModel);
    }
    
    @Test
    public void testHandleClick() {
        // Create a click point
        Point clickPoint = new Point(5, 5);
        
        // Call the method
        animalController.handleClick(clickPoint);
        
        // Since we've removed the console output, we now just verify 
        // that the method executes without errors. The controller still 
        // accesses the animal name internally.
        verify(mockAnimal, atLeastOnce()).getShopItemModel();
        verify(mockShopItemModel, atLeastOnce()).getName();
    }
} 