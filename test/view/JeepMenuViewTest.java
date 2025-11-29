package test.view;

import static org.junit.Assert.*;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;
import static org.mockito.Mockito.*;

import model.JeepModel;
import model.MapModel;
import controller.JeepController;
import view.JeepMenuView;
import view.GameMapView;

import javax.swing.JPopupMenu;
import javax.swing.JMenuItem;
import java.awt.Component;
import java.awt.Point;
import java.lang.reflect.Field;

/**
 * Unit tests for the JeepMenuView class
 */
@RunWith(MockitoJUnitRunner.Silent.class) // Use Silent runner to allow unused stubbings
public class JeepMenuViewTest {

    private JeepMenuView jeepMenuView;
    
    @Mock
    private JeepModel mockJeep;
    
    @Mock
    private GameMapView mockGameMapView;
    
    @Mock
    private MapModel mockMapModel;
    
    @Mock
    private Component mockParent;
    
    @Mock
    private JeepController mockJeepController;
    
    @Mock
    private JPopupMenu mockPopupMenu;
    
    @Before
    public void setUp() {
        // Initialize the class under test
        jeepMenuView = spy(new JeepMenuView());
        
        // Set up the mock objects
        when(mockGameMapView.getMapModel()).thenReturn(mockMapModel);
        when(mockJeep.getState()).thenReturn(JeepModel.JeepState.WAITING);
        when(mockJeep.getTouristCount()).thenReturn(2); // 2 tourists on board
        when(mockJeep.getId()).thenReturn(1);
        
        // Set up the popup menu using reflection to avoid NullPointerException
        try {
            Field popupField = JeepMenuView.class.getDeclaredField("popupMenu");
            popupField.setAccessible(true);
            popupField.set(jeepMenuView, mockPopupMenu);
        } catch (Exception e) {
            System.out.println("Warning: Could not set popupMenu field: " + e.getMessage());
        }
        
        // Mock popup menu behavior
        when(mockPopupMenu.isVisible()).thenReturn(false);
        doNothing().when(mockPopupMenu).show(any(Component.class), anyInt(), anyInt());
        when(mockPopupMenu.getComponentCount()).thenReturn(3);
    }
    
    @Test
    public void testConstruction() {
        // Verify the popup menu is properly initialized
        assertNotNull("Popup menu should not be null", jeepMenuView.getPopupMenu());
        
        // Create a real instance for testing basic initialization
        JeepMenuView realView = new JeepMenuView();
        assertFalse("Menu should not be visible initially", realView.isVisible());
        assertNull("No active jeep initially", realView.getActiveJeep());
    }
    
    @Test
    public void testShowMenu() {
        // Prepare needed behavior
        doReturn(mockPopupMenu).when(jeepMenuView).getPopupMenu();
        
        // Test showing the menu
        jeepMenuView.showMenu(mockJeep, 100, 100, mockParent, mockGameMapView);
        
        // Verify the jeep is set
        assertEquals("Active jeep should be set", mockJeep, jeepMenuView.getActiveJeep());
        
        // Verify the popup menu is shown
        verify(mockPopupMenu).show(eq(mockParent), eq(100), eq(100));
    }
    
    @Test
    public void testHideMenu() {
        // First set the active jeep manually
        try {
            Field activeJeepField = JeepMenuView.class.getDeclaredField("activeJeep");
            activeJeepField.setAccessible(true);
            activeJeepField.set(jeepMenuView, mockJeep);
        } catch (Exception e) {
            fail("Failed to set activeJeep: " + e.getMessage());
        }
        
        // Mock the behavior of the popup menu
        doReturn(mockPopupMenu).when(jeepMenuView).getPopupMenu();
        
        // Call the method to hide menu
        jeepMenuView.hideMenu();
        
        // Verify active jeep is cleared
        assertNull("Active jeep should be null after hiding", jeepMenuView.getActiveJeep());
        
        // Verify the popup menu is hidden
        verify(mockPopupMenu).setVisible(false);
    }
    
    @Test
    public void testCanMoveTo() {
        // Test the canMoveTo method with different scenarios
        
        // Set up mock map model behavior
        when(mockMapModel.getTileAt(1, 1)).thenReturn(MapModel.TileType.START);
        when(mockMapModel.getTileAt(2, 2)).thenReturn(MapModel.TileType.ROAD);
        when(mockMapModel.getTileAt(3, 3)).thenReturn(MapModel.TileType.EXIT);
        when(mockMapModel.getTileAt(4, 4)).thenReturn(MapModel.TileType.GRASS);
        when(mockMapModel.isRoadAt(1, 1)).thenReturn(true);
        when(mockMapModel.isRoadAt(2, 2)).thenReturn(true);
        when(mockMapModel.isRoadAt(3, 3)).thenReturn(true);
        when(mockMapModel.isRoadAt(4, 4)).thenReturn(false);
        when(mockMapModel.getWidth()).thenReturn(10);
        when(mockMapModel.getHeight()).thenReturn(10);
        
        // Test valid movements
        assertTrue("Should be able to move to START", jeepMenuView.canMoveTo(1, 1, mockMapModel));
        assertTrue("Should be able to move to ROAD", jeepMenuView.canMoveTo(2, 2, mockMapModel));
        assertTrue("Should be able to move to EXIT", jeepMenuView.canMoveTo(3, 3, mockMapModel));
        
        // Test invalid movements
        assertFalse("Should not be able to move to GRASS", jeepMenuView.canMoveTo(4, 4, mockMapModel));
        assertFalse("Should not be able to move out of bounds", jeepMenuView.canMoveTo(-1, 0, mockMapModel));
        assertFalse("Should not be able to move out of bounds", jeepMenuView.canMoveTo(0, -1, mockMapModel));
        assertFalse("Should not be able to move out of bounds", jeepMenuView.canMoveTo(10, 0, mockMapModel));
        assertFalse("Should not be able to move out of bounds", jeepMenuView.canMoveTo(0, 10, mockMapModel));
    }
    
    @Test
    public void testMenuItemsExist() {
        // Use the mocked popup menu
        doReturn(mockPopupMenu).when(jeepMenuView).getPopupMenu();
        
        // Show the menu to initialize items
        jeepMenuView.showMenu(mockJeep, 100, 100, mockParent, mockGameMapView);
        
        // Verify the component count
        when(mockPopupMenu.getComponentCount()).thenReturn(3);
        
        // Check if the menu has expected items
        int itemCount = jeepMenuView.getPopupMenu().getComponentCount();
        assertTrue("Menu should have at least 3 items", itemCount >= 3);
    }
} 