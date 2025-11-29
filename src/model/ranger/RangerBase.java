package model.ranger;

import java.awt.Point;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.Timer;
import java.util.TimerTask;
import model.MapModel;
import model.animal.AnimalBase;
import model.poacher.PoacherBase;

public class RangerBase {
    private String name;
    private Point currentPosition;
    private Point targetPosition;
    private double currentX;
    private double currentY;
    private double targetX;
    private double targetY;
    private int patrolRadius;
    private boolean isPatrolling;
    private int energy;
    private static final int MAX_ENERGY = 100;
    private static final int ENERGY_DECREASE_RATE = 1;
    private static final int ENERGY_INCREASE_RATE = 2;
    private static final int ENERGY_THRESHOLD = 30;
    private static final double MOVEMENT_SPEED = 0.10; // Match animal base speed
    private static final double MIN_DISTANCE_TO_TARGET = 0.1; // Match animal movement threshold
    private static final double CAPTURE_RANGE = 2.0;
    private static final double POACHER_DETECTION_RANGE = 5.0; // Range at which ranger can detect poachers
    
    // Target carnivore properties
    private String targetCarnivoreId;
    private boolean hasTarget;
    
    // Reference to MapModel for terrain checking
    private MapModel mapModel;
    
    private Point lastPosition;
    private int stuckCounter;
    private static final int MAX_STUCK_COUNT = 5;
    
    private boolean isMoving;
    private boolean isResting;
    private Timer energyTimer;
    private static final int ENERGY_UPDATE_INTERVAL = 1000; // 1 second
    
    /**
     * Constructor for RangerBase
     * @param name The name of the ranger
     * @param x The x coordinate of the ranger's position
     * @param y The y coordinate of the ranger's position
     * @param patrolRadius The radius within which the ranger patrols
     * @param mapModel Reference to the map model for terrain checking
     */
    public RangerBase(String name, int x, int y, int patrolRadius, MapModel mapModel) {
        this.name = name;
        this.currentPosition = new Point(x, y);
        this.targetPosition = new Point(x, y);  // Initialize with current position
        this.currentX = x;
        this.currentY = y;
        this.targetX = x;
        this.targetY = y;
        this.patrolRadius = patrolRadius;
        this.isPatrolling = false;
        this.energy = MAX_ENERGY;
        this.targetCarnivoreId = null;
        this.hasTarget = false;
        this.mapModel = mapModel;
        this.lastPosition = null;
        this.stuckCounter = 0;
        this.isMoving = false;
        this.isResting = false;
        startEnergyTimer();
    }
    
    /**
     * Check if the ranger can start patrol
     * @return true if the ranger can start patrol (energy is above threshold)
     */
    public boolean canStartPatrol() {
        return energy > ENERGY_THRESHOLD;
    }
    
    /**
     * Start patrolling
     * @return true if patrol was started, false if ranger needs to rest
     */
    public boolean startPatrol() {
        if (energy <= ENERGY_THRESHOLD) {
            return false;
        }
        
        isPatrolling = true;
        // Ensure we have a valid target position before starting patrol
        if (targetPosition == null || (targetX == currentX && targetY == currentY)) {
            setRandomTarget();
        }
        return true;
    }
    
    /**
     * Stop patrolling
     */
    public void stopPatrol() {
        isPatrolling = false;
    }
    
    /**
     * Move towards the target position
     */
    public void moveTowardsTarget() {
        // Don't move if resting
        if (isResting) {
            return;
        }
        
        // Only move if the ranger is patrolling or has a target carnivore
        if (!isPatrolling && !hasTarget) {
            return;
        }
        
        // If we don't have a target position and we're patrolling, set a random target
        if (targetPosition == null && isPatrolling) {
            setRandomTarget();
            return;
        }
        
        // Check if we're stuck (same position for too long)
        if (lastPosition != null && 
            lastPosition.x == currentPosition.x && 
            lastPosition.y == currentPosition.y) {
            stuckCounter++;
            if (stuckCounter >= MAX_STUCK_COUNT) {
                // We're stuck, force a new random target
                if (isPatrolling) {
                    setRandomTarget();
                }
                stuckCounter = 0;
            }
        } else {
            stuckCounter = 0;
        }
        lastPosition = new Point(currentPosition.x, currentPosition.y);
        
        // Calculate distance to target
        double dx = targetX - currentX;
        double dy = targetY - currentY;
        double distance = Math.sqrt(dx * dx + dy * dy);
        
        // If we're close enough to the target, set a new random target
        if (distance < MIN_DISTANCE_TO_TARGET) {
            currentX = targetX;
            currentY = targetY;
            currentPosition.x = (int) Math.floor(currentX);
            currentPosition.y = (int) Math.floor(currentY);
            
            if (isPatrolling) {
                setRandomTarget();
            }
            return;
        }
        
        // Calculate movement for this step
        double moveX = (dx / distance) * MOVEMENT_SPEED;
        double moveY = (dy / distance) * MOVEMENT_SPEED;
        
        // Update position
        double newX = currentX + moveX;
        double newY = currentY + moveY;
        
        // Check if the new position is valid
        int gridX = (int) Math.floor(newX);
        int gridY = (int) Math.floor(newY);
        
        if (isValidPosition(gridX, gridY)) {
            currentX = newX;
            currentY = newY;
            currentPosition.x = gridX;
            currentPosition.y = gridY;
            
            // Decrease energy when moving
            decreaseEnergy();
        } else {
            // If position is invalid, try to find a new valid target
            if (isPatrolling) {
                setRandomTarget();
            }
        }
    }
    
    /**
     * Set a random target within the patrol radius
     */
    public void setRandomTarget() {
        Random random = new Random();
        int maxAttempts = 10;
        int attempts = 0;
        
        do {
            // Generate random coordinates within patrol radius
            double dx = (random.nextDouble() * patrolRadius * 2) - patrolRadius;
            double dy = (random.nextDouble() * patrolRadius * 2) - patrolRadius;
            
            double newX = currentX + dx;
            double newY = currentY + dy;
            
            // Convert to grid position for validation
            int gridX = (int) Math.floor(newX);
            int gridY = (int) Math.floor(newY);
            
            if (isValidPosition(gridX, gridY)) {
                targetX = newX;
                targetY = newY;
                targetPosition.x = gridX;
                targetPosition.y = gridY;
                return;
            }
            
            attempts++;
        } while (attempts < maxAttempts);
        
        // If no valid position found after max attempts, just set current position as target
        targetX = currentX;
        targetY = currentY;
        targetPosition.x = (int) Math.floor(currentX);
        targetPosition.y = (int) Math.floor(currentY);
    }
    
    /**
     * Check if a position is valid for the ranger to move to
     * @param x The x coordinate
     * @param y The y coordinate
     * @return true if the position is valid
     */
    public boolean isValidPosition(int x, int y) {
        if (x < 0 || x >= mapModel.getGridSize() || y < 0 || y >= mapModel.getGridSize()) {
            return false;
        }
        
        MapModel.TileType tileType = mapModel.getTileAt(x, y);
        return tileType == MapModel.TileType.GRASS || 
               tileType == MapModel.TileType.GRASS_FOOD;
    }
    
    /**
     * Find a valid position nearby
     * @param x The x coordinate
     * @param y The y coordinate
     * @return A valid position nearby
     */
    public Point findValidPositionNearby(int x, int y) {
        // Check in a spiral pattern
        for (int radius = 1; radius <= 5; radius++) {
            for (int dx = -radius; dx <= radius; dx++) {
                for (int dy = -radius; dy <= radius; dy++) {
                    // Skip positions that aren't on the edge of the current radius
                    if (Math.abs(dx) != radius && Math.abs(dy) != radius) {
                        continue;
                    }
                    
                    int checkX = x + dx;
                    int checkY = y + dy;
                    
                    if (isValidPosition(checkX, checkY)) {
                        return new Point(checkX, checkY);
                    }
                }
            }
        }
        
        // If no valid position found, return the original position
        return new Point(x, y);
    }
    
    /**
     * Rest to recover energy
     */
    public void rest() {
        energy = Math.min(MAX_ENERGY, energy + ENERGY_INCREASE_RATE);
    }
    
    /**
     * Decrease energy when moving
     */
    private void decreaseEnergy() {
        // This method is now handled directly in the timer
    }
    
    /**
     * Check if a point is within the ranger's patrol radius
     * @param point The point to check
     * @return true if the point is within the patrol radius
     */
    public boolean isWithinRange(Point point) {
        int dx = point.x - currentPosition.x;
        int dy = point.y - currentPosition.y;
        double distance = Math.sqrt(dx * dx + dy * dy);
        return distance <= patrolRadius;
    }
    
    /**
     * Check if the ranger needs to rest
     * @return true if the ranger needs to rest
     */
    public boolean needsRest() {
        return energy <= ENERGY_THRESHOLD;
    }
    
    /**
     * Set a target carnivore for the ranger to chase
     * @param carnivoreId The ID of the target carnivore
     */
    public void setTargetCarnivore(String carnivoreId) {
        this.targetCarnivoreId = carnivoreId;
        this.hasTarget = (carnivoreId != null);
        
        // If a target is set, update the target position
        if (hasTarget) {
            // The actual target position will be updated by the controller
            // This is just a placeholder to ensure the ranger knows it has a target
            this.targetPosition = new Point(currentPosition.x, currentPosition.y);
        } else {
            this.targetPosition = null;
        }
    }
    
    /**
     * Get the ID of the target carnivore
     * @return The ID of the target carnivore
     */
    public String getTargetCarnivoreId() {
        return targetCarnivoreId;
    }
    
    /**
     * Check if the ranger has a target
     * @return true if the ranger has a target
     */
    public boolean hasTarget() {
        return hasTarget;
    }
    
    /**
     * Clear the target carnivore
     */
    public void clearTarget() {
        this.targetCarnivoreId = null;
        this.hasTarget = false;
    }
    
    /**
     * Get the name of the ranger
     * @return The name of the ranger
     */
    public String getName() {
        return name;
    }
    
    /**
     * Get the current position of the ranger
     * @return The current position
     */
    public Point getCurrentPosition() {
        return currentPosition;
    }
    
    /**
     * Set the current position of the ranger
     * @param position The new position
     */
    public void setCurrentPosition(Point position) {
        this.currentPosition = position;
        this.currentX = position.x;
        this.currentY = position.y;
    }
    
    /**
     * Get the target position of the ranger
     * @return The target position
     */
    public Point getTargetPosition() {
        return targetPosition;
    }
    
    /**
     * Set the target position of the ranger
     * @param position The new target position
     */
    public void setTargetPosition(Point position) {
        this.targetPosition = position;
        this.targetX = position.x;
        this.targetY = position.y;
    }
    
    /**
     * Get the patrol radius of the ranger
     * @return The patrol radius
     */
    public int getPatrolRadius() {
        return patrolRadius;
    }
    
    /**
     * Check if the ranger is patrolling
     * @return true if the ranger is patrolling
     */
    public boolean isPatrolling() {
        return isPatrolling;
    }
    
    /**
     * Get the energy level of the ranger
     * @return The energy level
     */
    public int getEnergy() {
        return energy;
    }

    private void startEnergyTimer() {
        energyTimer = new Timer();
        energyTimer.scheduleAtFixedRate(new TimerTask() {
            @Override
            public void run() {
                if (isResting) {
                    // If resting, increase energy
                    energy = Math.min(MAX_ENERGY, energy + ENERGY_INCREASE_RATE);
                    if (energy == MAX_ENERGY) {
                        isResting = false;
                    }
                } else if (isPatrolling || hasTarget) {
                    // If moving (patrolling or has target), decrease energy
                    energy = Math.max(0, energy - ENERGY_DECREASE_RATE);
                    
                    // If energy is very low, force rest
                    if (energy <= ENERGY_THRESHOLD) {
                        isResting = true;
                        isPatrolling = false;
                        hasTarget = false;
                    }
                    
                    // If energy reaches 0, ranger dies
                    if (energy == 0) {
                        // Ranger dies from exhaustion
                        isResting = false;
                        isPatrolling = false;
                        hasTarget = false;
                        if (mapModel != null) {
                            mapModel.removeRanger(currentPosition.x, currentPosition.y);
                        }
                    }
                }
            }
        }, 0, ENERGY_UPDATE_INTERVAL);
    }

    public boolean isResting() {
        return isResting;
    }

    public void setResting(boolean resting) {
        this.isResting = resting;
    }

    public void setPatrolling(boolean patrolling) {
        this.isPatrolling = patrolling;
    }

    public double getCurrentX() {
        return currentX;
    }

    public double getCurrentY() {
        return currentY;
    }

    public void setCurrentPosition(double x, double y) {
        this.currentX = x;
        this.currentY = y;
    }

    /**
     * Attempt to capture the target carnivore if within range
     * @param mapModel The map model
     * @return true if the carnivore was captured, false otherwise
     */
    public boolean captureTargetCarnivore(MapModel mapModel) {
        if (!hasTarget || targetCarnivoreId == null) {
            return false;
        }

        // Find the target carnivore
        for (Map.Entry<Point, AnimalBase> entry : mapModel.getAnimalBehaviors().entrySet()) {
            AnimalBase animal = entry.getValue();
            if (animal.getShopItemModel().getId().equals(targetCarnivoreId)) {
                // Calculate distance to target
                double dx = animal.getCurrentX() - currentX;
                double dy = animal.getCurrentY() - currentY;
                double distance = Math.sqrt(dx * dx + dy * dy);

                // If within capture range, remove the carnivore
                if (distance <= CAPTURE_RANGE) {
                    mapModel.removeAnimal(entry.getKey().x, entry.getKey().y);
                    clearTarget();
                    return true;
                }
            }
        }
        return false;
    }

    /**
     * Check for and capture nearby poachers
     * @param mapModel The map model
     * @return true if a poacher was captured, false otherwise
     */
    public boolean captureNearbyPoachers(MapModel mapModel) {
        boolean captured = false;
        
        // Get all poachers from the map model
        List<PoacherBase> poachers = mapModel.getPoachers();
        
        // Check each poacher
        for (PoacherBase poacher : poachers) {
            // Calculate distance to poacher
            double dx = poacher.getCurrentX() - currentX;
            double dy = poacher.getCurrentY() - currentY;
            double distance = Math.sqrt(dx * dx + dy * dy);
            
            // If within capture range, remove the poacher
            if (distance <= CAPTURE_RANGE) {
                if (mapModel.removePoacher(poacher)) {
                    captured = true;
                }
            }
        }
        
        return captured;
    }
    
    /**
     * Detect poachers within the awareness range without capturing them
     * @param mapModel The map model
     * @return List of detected poachers within awareness range
     */
    public List<PoacherBase> updateNearbyPoacherDetection(MapModel mapModel) {
        // Create a list to store detected poachers
        java.util.ArrayList<PoacherBase> detectedPoachers = new java.util.ArrayList<>();
        
        // Get all poachers from the map model
        List<PoacherBase> poachers = mapModel.getPoachers();
        
        // Check each poacher
        for (PoacherBase poacher : poachers) {
            // Calculate distance to poacher
            double dx = poacher.getCurrentX() - currentX;
            double dy = poacher.getCurrentY() - currentY;
            double distance = Math.sqrt(dx * dx + dy * dy);
            
            // If within detection range but outside capture range, add to detected list
            if (distance <= POACHER_DETECTION_RANGE && distance > CAPTURE_RANGE) {
                detectedPoachers.add(poacher);
            }
        }
        
        return detectedPoachers;
    }
} 