package model;

import java.awt.Point;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.Timer;
import java.util.TimerTask;
import model.poacher.PoacherBase;

public class DroneModel {
    private double currentX;
    private double currentY;
    private double batteryLevel;
    private static final double MAX_BATTERY = 100.0;
    private static final double BATTERY_DRAIN_RATE = 1.0;
    private static final double LOW_BATTERY_THRESHOLD = 20.0;
    private static final double CHARGING_RATE = 2.0;
    private boolean isCharging;
    private double targetX;
    private double targetY;
    private double speed = 0.005;
    private Random random = new Random();
    private double hoverOffset = 0;
    private static final double HOVER_AMPLITUDE = 0.05;
    private static final double HOVER_FREQUENCY = 0.01;
    private double hoverTime = 0;
    private List<PoacherBase> detectedPoachers = new ArrayList<>();
    private static final int SURVEILLANCE_RANGE = 5;
    private Timer batteryTimer;
    private static final int BATTERY_UPDATE_INTERVAL = 1000;
    private boolean isReturningToCharger = false;
    private Point nearestCharger = null;
    
    public DroneModel(double x, double y) {
        this.currentX = x;
        this.currentY = y;
        this.batteryLevel = MAX_BATTERY;
        this.isCharging = false;
        this.targetX = x;
        this.targetY = y;
        
        batteryTimer = new Timer(true);
        batteryTimer.scheduleAtFixedRate(new TimerTask() {
            @Override
            public void run() {
                if (!isCharging) {
                    setBatteryLevel(batteryLevel - BATTERY_DRAIN_RATE);
                } else {
                    setBatteryLevel(Math.min(batteryLevel + CHARGING_RATE, MAX_BATTERY));
                }
            }
        }, 0, BATTERY_UPDATE_INTERVAL);
    }
    
    public static boolean canPurchaseDrone(MapModel mapModel) {
        return ChargerModel.hasChargers();
    }
    
    public double getBatteryLevel() {
        return batteryLevel;
    }
    
    public void setBatteryLevel(double level) {
        this.batteryLevel = Math.min(Math.max(level, 0), MAX_BATTERY);
        
        if (this.batteryLevel <= LOW_BATTERY_THRESHOLD && !isReturningToCharger && !isCharging) {
        }
    }
    
    public boolean isCharging() {
        return isCharging;
    }
    
    public void setCharging(boolean charging) {
        this.isCharging = charging;
    }

    private Point findNearestCharger(MapModel mapModel) {
        Point nearest = null;
        double shortestDistance = Double.MAX_VALUE;
        
        for (Map.Entry<Point, ChargerModel> entry : mapModel.getChargerModels().entrySet()) {
            Point chargerPos = entry.getKey();
            
            double dx = chargerPos.x - currentX;
            double dy = chargerPos.y - currentY;
            double distance = Math.sqrt(dx * dx + dy * dy);
            
            if (distance < shortestDistance) {
                shortestDistance = distance;
                nearest = chargerPos;
            }
        }
        
        return nearest;
    }

    public void update(MapModel mapModel) {
        if (batteryLevel <= LOW_BATTERY_THRESHOLD && !isReturningToCharger && !isCharging) {
            nearestCharger = findNearestCharger(mapModel);
            if (nearestCharger != null) {
                currentX = nearestCharger.x;
                currentY = nearestCharger.y;
                targetX = nearestCharger.x;
                targetY = nearestCharger.y;
                isReturningToCharger = true;
                isCharging = true;
                
                updateDronePositionInMapModel(mapModel);
            }
            return;
        }

        if (isCharging) {
            if (nearestCharger != null) {
                currentX = nearestCharger.x;
                currentY = nearestCharger.y;
                targetX = nearestCharger.x;
                targetY = nearestCharger.y;
                
                updateDronePositionInMapModel(mapModel);
            }
            
            if (batteryLevel >= MAX_BATTERY) {
                isCharging = false;
                isReturningToCharger = false;
                
                setRandomTarget(mapModel);
            }
            return;
        }

        hoverTime += HOVER_FREQUENCY;
        hoverOffset = Math.sin(hoverTime) * HOVER_AMPLITUDE;

        double dx = targetX - currentX;
        double dy = targetY - currentY;
        double distance = Math.sqrt(dx * dx + dy * dy);

        if (distance < 0.5 && !isReturningToCharger) {
            setRandomTarget(mapModel);
            return;
        }

        if (distance > 0) {
            dx = (dx / distance) * speed;
            dy = (dy / distance) * speed;
            
            currentX += dx;
            currentY += dy + hoverOffset;
        }

        currentX = Math.max(0, Math.min(currentX, mapModel.getWidth() - 1));
        currentY = Math.max(0, Math.min(currentY, mapModel.getHeight() - 1));

        updateDetectedPoachers(mapModel);
    }
    
    private void updateDetectedPoachers(MapModel mapModel) {
        detectedPoachers.clear();
        for (PoacherBase poacher : mapModel.getPoachers()) {
            if (isInRange(poacher.getCurrentPosition())) {
                detectedPoachers.add(poacher);
            }
        }
    }
    
    private boolean isInRange(Point point) {
        double dx = point.x - currentX;
        double dy = point.y - currentY;
        double distance = Math.sqrt(dx * dx + dy * dy);
        return distance <= SURVEILLANCE_RANGE;
    }

    private void setRandomTarget(MapModel mapModel) {
        targetX = random.nextDouble() * (mapModel.getWidth() - 1);
        targetY = random.nextDouble() * (mapModel.getHeight() - 1);
    }

    public double getCurrentX() {
        return currentX;
    }

    public double getCurrentY() {
        return currentY;
    }

    public double getHoverOffset() {
        return hoverOffset;
    }
    
    public List<PoacherBase> getDetectedPoachers() {
        return new ArrayList<>(detectedPoachers);
    }
    
    public int getSurveillanceRange() {
        return SURVEILLANCE_RANGE;
    }

    private void updateDronePositionInMapModel(MapModel mapModel) {
        Point oldPosition = null;
        DroneModel droneToUpdate = null;
        
        for (Map.Entry<Point, DroneModel> entry : mapModel.getDroneModels().entrySet()) {
            if (entry.getValue() == this) {
                oldPosition = entry.getKey();
                droneToUpdate = entry.getValue();
                break;
            }
        }
        
        if (oldPosition != null && droneToUpdate != null) {
            mapModel.getDroneModels().remove(oldPosition);
            
            Point newPos = new Point((int)Math.round(currentX), (int)Math.round(currentY));
            mapModel.getDroneModels().put(newPos, droneToUpdate);
        } else {
            Point newPos = new Point((int)Math.round(currentX), (int)Math.round(currentY));
            mapModel.getDroneModels().put(newPos, this);
        }
    }
}
