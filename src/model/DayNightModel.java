package model;

import java.beans.PropertyChangeListener;
import java.beans.PropertyChangeSupport;

public class DayNightModel {
    private static final int DAY_LENGTH = 24; // 24 hours in a day
    private static final int DAY_START = 0;   // Day starts at 0:00
    private static final int NIGHT_START = 12; // Night starts at 12:00
    
    private int currentHour;
    private boolean isDay;
    private double darknessLevel; // 0.0 (full daylight) to 1.0 (full darkness)
    private PropertyChangeSupport support;
    
    public DayNightModel() {
        this.currentHour = 0; // Start at beginning of day
        this.isDay = true;
        this.darknessLevel = 0.0;
        this.support = new PropertyChangeSupport(this);
    }
    
    public void update(int hour) {
        int oldHour = currentHour;
        currentHour = hour % DAY_LENGTH;
        
        // Update day/night state
        boolean oldIsDay = isDay;
        isDay = currentHour >= DAY_START && currentHour < NIGHT_START;
        
        // Calculate darkness level
        double oldDarknessLevel = darknessLevel;
        if (isDay) {
            darknessLevel = 0.0;
        } else {
            darknessLevel = 1.0;
        }
        
        // Notify listeners of changes
        support.firePropertyChange("hour", oldHour, currentHour);
        support.firePropertyChange("isDay", oldIsDay, isDay);
        support.firePropertyChange("darknessLevel", oldDarknessLevel, darknessLevel);
    }
    
    public boolean isDay() {
        return isDay;
    }
    
    public double getDarknessLevel() {
        return darknessLevel;
    }
    
    public boolean isNight() {
        return !isDay;
    }
    
    public int getCurrentHour() {
        return currentHour;
    }
    
    public void addPropertyChangeListener(PropertyChangeListener listener) {
        support.addPropertyChangeListener(listener);
    }
    
    public void removePropertyChangeListener(PropertyChangeListener listener) {
        support.removePropertyChangeListener(listener);
    }
} 