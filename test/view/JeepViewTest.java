package test.view;

import static org.junit.Assert.*;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.mockito.runners.MockitoJUnitRunner;
import static org.mockito.Mockito.*;

import model.JeepModel;
import view.JeepView;

import java.awt.Graphics2D;
import java.awt.image.BufferedImage;

/**
 * Unit tests for the JeepView class
 */
@RunWith(MockitoJUnitRunner.class)
public class JeepViewTest {

    private JeepView jeepView;
    
    @Mock
    private JeepModel mockJeep;
    
    @Mock
    private Graphics2D mockGraphics;
    
    @Before
    public void setUp() {
        // Initialize the JeepView
        jeepView = new JeepView();
        
        // Set up mock jeep behavior
        when(mockJeep.getX()).thenReturn(5.0);
        when(mockJeep.getY()).thenReturn(5.0);
        when(mockJeep.getOrientation()).thenReturn("right");
    }
    
    @Test
    public void testConstruction() {
        // Verify the JeepView was constructed properly
        // This is mostly checking that no exceptions are thrown
        assertNotNull(jeepView);
    }
    
    @Test
    public void testDraw() {
        // Test drawing the jeep
        // This mostly verifies that no exceptions are thrown during drawing
        jeepView.draw(mockGraphics, mockJeep);
        
        // Verify that the graphics methods are called 
        // Note: exact verification depends on implementation details
        verify(mockGraphics, atLeastOnce()).drawImage(
            any(BufferedImage.class), anyInt(), anyInt(), anyInt(), anyInt(), isNull());
    }
    
    @Test
    public void testAnimationFramesLoaded() {
        // Test that animation frames are loaded correctly
        // We can't directly access the frames, so we rely on the draw method working
        
        // Try drawing with different orientations
        when(mockJeep.getOrientation()).thenReturn("right");
        jeepView.draw(mockGraphics, mockJeep);
        
        when(mockJeep.getOrientation()).thenReturn("left");
        jeepView.draw(mockGraphics, mockJeep);
        
        when(mockJeep.getOrientation()).thenReturn("up");
        jeepView.draw(mockGraphics, mockJeep);
        
        when(mockJeep.getOrientation()).thenReturn("down");
        jeepView.draw(mockGraphics, mockJeep);
        
        // Verify that each call uses the graphics context
        verify(mockGraphics, times(4)).drawImage(
            any(BufferedImage.class), anyInt(), anyInt(), anyInt(), anyInt(), isNull());
    }
    
    @Test
    public void testDrawWithMovement() {
        // Test drawing while moving
        
        // Set up the jeep to be moving
        when(mockJeep.getX()).thenReturn(5.0);
        when(mockJeep.getY()).thenReturn(5.0);
        
        // First draw
        jeepView.draw(mockGraphics, mockJeep);
        
        // Move the jeep
        when(mockJeep.getX()).thenReturn(5.5);
        when(mockJeep.getY()).thenReturn(5.0);
        
        // Second draw should use a different position
        jeepView.draw(mockGraphics, mockJeep);
        
        // Verify graphics was used twice
        verify(mockGraphics, times(2)).drawImage(
            any(BufferedImage.class), anyInt(), anyInt(), anyInt(), anyInt(), isNull());
    }
    
    @Test
    public void testDrawWithDirectionChange() {
        // Test drawing while changing direction
        
        // Set initial direction
        when(mockJeep.getOrientation()).thenReturn("right");
        jeepView.draw(mockGraphics, mockJeep);
        
        // Change direction
        when(mockJeep.getOrientation()).thenReturn("down");
        jeepView.draw(mockGraphics, mockJeep);
        
        // Verify graphics was used twice
        verify(mockGraphics, times(2)).drawImage(
            any(BufferedImage.class), anyInt(), anyInt(), anyInt(), anyInt(), isNull());
    }
} 