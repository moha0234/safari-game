package model;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;

/**
 * TimerModel - Manages the game timer
 * This class follows the MVC pattern as the Model component
 */
public class TimerModel {
    private int hours = 0;
    private int days = 0;
    private int weeks = 0;
    private int months = 0;
    private boolean isRunning = false;
    private boolean isPaused = false;
    private int speedMultiplier = 1; // Default speed: 1 hour per second
    private List<TimerListener> listeners = new ArrayList<>();
    private List<Consumer<Integer>> speedChangeListeners = new ArrayList<>();
    
    public interface TimerListener {
        void onTimeUpdate(int hours, int days, int weeks, int months);
    }
    
    public void addListener(TimerListener listener) {
        listeners.add(listener);
    }
    
    public void removeListener(TimerListener listener) {
        listeners.remove(listener);
    }
    
    public void addSpeedChangeListener(Consumer<Integer> listener) {
        speedChangeListeners.add(listener);
    }
    
    public void removeSpeedChangeListener(Consumer<Integer> listener) {
        speedChangeListeners.remove(listener);
    }
    
    public void startTimer() {
        isRunning = true;
    }
    
    public void stopTimer() {
        isRunning = false;
    }
    
    public void setPaused(boolean paused) {
        this.isPaused = paused;
    }
    
    public boolean isPaused() {
        return isPaused;
    }
    
    public void update() {
        if (isPaused) return;

        // Update time based on speed multiplier
        for (int i = 0; i < speedMultiplier; i++) {
            hours++;
            if (hours >= 24) {
                hours = 0;
                days++;
                if (days >= 7) {
                    days = 0;
                    weeks++;
                    if (weeks >= 4) {
                        weeks = 0;
                        months++;
                    }
                }
            }
            notifyListeners(hours, days, weeks, months);
        }
    }
    
    private void notifyListeners(int hours, int days, int weeks, int months) {
        for (TimerListener listener : listeners) {
            listener.onTimeUpdate(hours, days, weeks, months);
        }
    }
    
    public void setSpeedMultiplier(int multiplier) {
        this.speedMultiplier = multiplier;
        
        // Notify speed change listeners
        for (Consumer<Integer> listener : speedChangeListeners) {
            listener.accept(multiplier);
        }
    }
    
    public int getSpeedMultiplier() {
        return speedMultiplier;
    }
    
    public String getTimeDisplay() {
        return String.format("Months: %d  Weeks: %d  Days: %d  Hours: %d", months, weeks, days, hours);
    }
    
    public int getHours() {
        return hours;
    }
    
    public int getDays() {
        return days;
    }
    
    public int getWeeks() {
        return weeks;
    }
    
    public int getMonths() {
        return months;
    }
    
    public boolean isRunning() {
        return isRunning;
    }
} 