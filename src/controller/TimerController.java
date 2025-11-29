package controller;

import model.TimerModel;
import view.TimerView;
import javax.swing.Timer;
import java.awt.event.ActionListener;

/**
 * TimerController - Controls the timer model and view
 * This class follows the MVC pattern as the Controller component
 */
public class TimerController {
    private TimerModel timerModel;
    private TimerView timerView;
    private Timer updateTimer;
    private static final int BASE_UPDATE_INTERVAL = 1000; // Base interval: 1 second
    
    public TimerController(TimerModel timerModel, TimerView timerView) {
        this.timerModel = timerModel;
        this.timerView = timerView;
        
        // Create a timer that updates every 1000 milliseconds (1 second)
        updateTimer = new Timer(BASE_UPDATE_INTERVAL, e -> {
            try {
                timerModel.update();
                timerView.updateTimeDisplay();
            } catch (Exception ex) {
                // Log the error but don't let it stop the game
                System.err.println("Error in timer update: " + ex.getMessage());
                ex.printStackTrace();
            }
        });
        
        // Start the update timer
        updateTimer.start();
        
        // Start the game timer
        timerModel.startTimer();
        
        // Add a listener to the timer model to update the timer interval when speed changes
        timerModel.addSpeedChangeListener(speedMultiplier -> {
            // Adjust the timer interval based on the speed multiplier
            // Lower interval = faster updates
            int newInterval = BASE_UPDATE_INTERVAL / speedMultiplier;
            
            updateTimer.setDelay(newInterval);
        });
    }
    
    public void dispose() {
        updateTimer.stop();
    }
} 