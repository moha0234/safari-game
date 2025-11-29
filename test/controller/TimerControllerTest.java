package test.controller;

import static org.junit.Assert.*;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;
import static org.mockito.Mockito.*;

import controller.TimerController;
import model.TimerModel;
import view.TimerView;

import javax.swing.Timer;
import java.util.function.Consumer;

/**
 * Unit tests for the TimerController class
 */
@RunWith(MockitoJUnitRunner.Silent.class) // Use Silent runner to allow unused stubbings
public class TimerControllerTest {

    private TimerController timerController;
    
    @Mock
    private TimerModel mockTimerModel;
    
    @Mock
    private TimerView mockTimerView;
    
    @Before
    public void setUp() {
        // To avoid issues with the actual Timer running asynchronously,
        // we'll use a verification approach focused on what methods are called during initialization
        timerController = new TimerController(mockTimerModel, mockTimerView);
    }
    
    @Test
    public void testConstructor() {
        // Verify that the constructor initializes things properly
        verify(mockTimerModel).startTimer();
        verify(mockTimerModel).addSpeedChangeListener(any(Consumer.class));
    }
    
    @Test
    public void testDispose() {
        // Just verify the object was created successfully, as the actual Timer is started in constructor
        assertNotNull(timerController);
        
        // Call dispose
        timerController.dispose();
        
        // Nothing to verify since the timer is an internal field we can't access
        // in this test, and the method doesn't interact with our mocked dependencies
    }
    
    @Test
    public void testTimerUpdatesModel() {
        // Create a new controller that calls the ActionListener immediately
        // for the purposes of this test
        TimerController testController = new TimerController(mockTimerModel, mockTimerView) {
            {
                // This block will run after the superclass constructor
                // Immediately trigger one update to test the model update
                
                // Find the timer that was created and call its listeners directly
                javax.swing.Timer timer = null;
                try {
                    java.lang.reflect.Field timerField = TimerController.class.getDeclaredField("updateTimer");
                    timerField.setAccessible(true);
                    timer = (javax.swing.Timer) timerField.get(this);
                } catch (Exception e) {
                    fail("Failed to access updateTimer field: " + e.getMessage());
                }
                
                if (timer != null) {
                    for (java.awt.event.ActionListener listener : timer.getActionListeners()) {
                        listener.actionPerformed(null);
                    }
                }
            }
        };
        
        // Verify model and view were updated
        verify(mockTimerModel).update();
        verify(mockTimerView).updateTimeDisplay();
    }
} 