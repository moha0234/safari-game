package test.model;

import static org.junit.Assert.*;
import org.junit.Before;
import org.junit.Test;
import org.mockito.ArgumentCaptor;
import static org.mockito.Mockito.*;

import model.TimerModel;
import model.TimerModel.TimerListener;

/**
 * Unit tests for the TimerModel class
 */
public class TimerModelTest {

    private TimerModel timerModel;
    
    @Before
    public void setUp() {
        timerModel = new TimerModel();
    }
    
    @Test
    public void testInitialState() {
        // Check initial values
        assertEquals(0, timerModel.getHours());
        assertEquals(0, timerModel.getDays());
        assertEquals(0, timerModel.getWeeks());
        assertEquals(0, timerModel.getMonths());
        assertEquals(1, timerModel.getSpeedMultiplier());
        assertFalse(timerModel.isRunning());
        assertFalse(timerModel.isPaused());
    }
    
    @Test
    public void testStartTimer() {
        // Start the timer
        timerModel.startTimer();
        
        // Check that the timer is running
        assertTrue(timerModel.isRunning());
        
        // Stop the timer
        timerModel.stopTimer();
        
        // Check that the timer is stopped
        assertFalse(timerModel.isRunning());
    }
    
    @Test
    public void testPauseTimer() {
        // Initially not paused
        assertFalse(timerModel.isPaused());
        
        // Pause the timer
        timerModel.setPaused(true);
        
        // Check that the timer is paused
        assertTrue(timerModel.isPaused());
        
        // Unpause the timer
        timerModel.setPaused(false);
        
        // Check that the timer is not paused
        assertFalse(timerModel.isPaused());
    }
    
    @Test
    public void testUpdateTime() {
        // Start with a clean timer
        timerModel = new TimerModel();
        
        // Set the speed multiplier to 1 for simplicity
        timerModel.setSpeedMultiplier(1);
        
        // Update once (simulating one second passing)
        timerModel.update();
        
        // Check updated values
        assertEquals(1, timerModel.getHours());
        assertEquals(0, timerModel.getDays());
        assertEquals(0, timerModel.getWeeks());
        assertEquals(0, timerModel.getMonths());
        
        // Update 23 more times (simulating 23 more seconds)
        for (int i = 0; i < 23; i++) {
            timerModel.update();
        }
        
        // Now we should be at the end of day 0
        assertEquals(0, timerModel.getHours());
        assertEquals(1, timerModel.getDays());
        assertEquals(0, timerModel.getWeeks());
        assertEquals(0, timerModel.getMonths());
    }
    
    @Test
    public void testUpdateTimeWithSpeedMultiplier() {
        // Start with a clean timer
        timerModel = new TimerModel();
        
        // Set the speed multiplier to 5 (5 hours pass per update)
        timerModel.setSpeedMultiplier(5);
        
        // Update once
        timerModel.update();
        
        // Check updated values (should be 5 hours)
        assertEquals(5, timerModel.getHours());
        assertEquals(0, timerModel.getDays());
        assertEquals(0, timerModel.getWeeks());
        assertEquals(0, timerModel.getMonths());
        
        // Update once more (5 more hours, total 10)
        timerModel.update();
        
        // Check updated values
        assertEquals(10, timerModel.getHours());
        assertEquals(0, timerModel.getDays());
        assertEquals(0, timerModel.getWeeks());
        assertEquals(0, timerModel.getMonths());
    }
    
    @Test
    public void testNoUpdateWhenPaused() {
        // Start with default values
        assertEquals(0, timerModel.getHours());
        
        // Pause the timer
        timerModel.setPaused(true);
        
        // Update (should not change time)
        timerModel.update();
        
        // Time should remain at 0
        assertEquals(0, timerModel.getHours());
        
        // Unpause
        timerModel.setPaused(false);
        
        // Update again
        timerModel.update();
        
        // Now time should advance
        assertEquals(1, timerModel.getHours());
    }
    
    @Test
    public void testTimeDisplay() {
        // Set some test values
        for (int i = 0; i < 50; i++) {
            timerModel.update(); // 50 hours
        }
        
        // Check display format
        String display = timerModel.getTimeDisplay();
        assertEquals("Months: 0  Weeks: 0  Days: 2  Hours: 2", display);
    }
    
    @Test
    public void testTimeNotifications() {
        // Create a mock listener
        TimerListener mockListener = mock(TimerListener.class);
        
        // Add the listener to the timer
        timerModel.addListener(mockListener);
        
        // Update the timer
        timerModel.update();
        
        // Verify that the listener was notified with the correct values
        verify(mockListener).onTimeUpdate(1, 0, 0, 0);
        
        // Update again
        timerModel.update();
        
        // Verify that the listener was notified again
        verify(mockListener).onTimeUpdate(2, 0, 0, 0);
        
        // Remove the listener
        timerModel.removeListener(mockListener);
        
        // Reset mock to clear previous calls
        reset(mockListener);
        
        // Update again
        timerModel.update();
        
        // Verify that the listener was not notified
        verify(mockListener, never()).onTimeUpdate(anyInt(), anyInt(), anyInt(), anyInt());
    }
    
    @Test
    public void testSpeedChangeNotifications() {
        // Create a mock speed change listener
        @SuppressWarnings("unchecked")
        java.util.function.Consumer<Integer> mockSpeedListener = mock(java.util.function.Consumer.class);
        
        // Add the listener
        timerModel.addSpeedChangeListener(mockSpeedListener);
        
        // Set speed multiplier
        timerModel.setSpeedMultiplier(3);
        
        // Verify listener was notified with correct value
        verify(mockSpeedListener).accept(3);
        
        // Remove the listener
        timerModel.removeSpeedChangeListener(mockSpeedListener);
        
        // Reset mock
        reset(mockSpeedListener);
        
        // Change speed again
        timerModel.setSpeedMultiplier(5);
        
        // Verify listener was not notified
        verify(mockSpeedListener, never()).accept(anyInt());
    }
} 