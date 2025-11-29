package model.poacher;

import java.awt.Point;
import java.util.Random;
import model.MapModel;

public class PoacherBase {
    protected Point currentPosition;
    protected Point targetPosition;
    protected double currentX;
    protected double currentY;
    protected double targetX;
    protected double targetY;
    protected static final double MOVEMENT_SPEED = 0.1;
    protected static final double MIN_DISTANCE_TO_TARGET = 0.1;
    protected Random random;
    protected MapModel mapModel;
    
    /**
     * Constructor for PoacherBase
     * @param x The x coordinate of the poacher's position
     * @param y The y coordinate of the poacher's position
     * @param mapModel Reference to the map model for terrain checking
     */
    public PoacherBase(int x, int y, MapModel mapModel) {
        this.currentPosition = new Point(x, y);
        this.targetPosition = new Point(x, y);
        this.currentX = x;
        this.currentY = y;
        this.targetX = x;
        this.targetY = y;
        this.random = new Random();
        this.mapModel = mapModel;
        setRandomTarget();
    }
    
    /**
     * Move towards the target position
     */
    public void moveTowardsTarget() {
        // Calculate distance to target
        double dx = targetX - currentX;
        double dy = targetY - currentY;
        double distance = Math.sqrt(dx * dx + dy * dy);
        
        // If we're close enough to the target, set a new random target
        if (distance < MIN_DISTANCE_TO_TARGET) {
            currentX = targetX;
            currentY = targetY;
            currentPosition.x = (int) Math.round(currentX);
            currentPosition.y = (int) Math.round(currentY);
            setRandomTarget();
            return;
        }
        
        // Calculate movement for this step
        double moveX = (dx / distance) * MOVEMENT_SPEED;
        double moveY = (dy / distance) * MOVEMENT_SPEED;
        
        // Update position
        double newX = currentX + moveX;
        double newY = currentY + moveY;
        
        // Round to nearest grid position for validation
        int gridX = (int) Math.round(newX);
        int gridY = (int) Math.round(newY);
        
        // Check if the new position is valid
        if (isValidPosition(gridX, gridY)) {
            currentX = newX;
            currentY = newY;
            currentPosition.x = gridX;
            currentPosition.y = gridY;
        } else {
            // If position is invalid, try to find a new valid target
            setRandomTarget();
        }
    }
    
    /**
     * Set a random target for the poacher to move towards
     */
    public void setRandomTarget() {
        int maxAttempts = 10;
        int attempts = 0;
        
        do {
            // Generate random coordinates within map bounds
            int newX = random.nextInt(mapModel.getGridSize());
            int newY = random.nextInt(mapModel.getGridSize());
            
            if (isValidPosition(newX, newY)) {
                targetX = newX;
                targetY = newY;
                targetPosition.x = newX;
                targetPosition.y = newY;
                return;
            }
            
            attempts++;
        } while (attempts < maxAttempts);
        
        // If no valid position found after max attempts, just set current position as target
        targetX = currentX;
        targetY = currentY;
        targetPosition.x = (int) currentX;
        targetPosition.y = (int) currentY;
    }
    
    /**
     * Check if a position is valid for the poacher to move to
     * @param x The x coordinate
     * @param y The y coordinate
     * @return true if the position is valid
     */
    protected boolean isValidPosition(int x, int y) {
        if (x < 0 || x >= mapModel.getGridSize() || y < 0 || y >= mapModel.getGridSize()) {
            return false;
        }
        
        MapModel.TileType tileType = mapModel.getTileAt(x, y);
        return tileType == MapModel.TileType.GRASS || 
               tileType == MapModel.TileType.GRASS_FOOD;
    }
    
    /**
     * Get the current position of the poacher
     * @return The current position
     */
    public Point getCurrentPosition() {
        return currentPosition;
    }
    
    /**
     * Get the target position of the poacher
     * @return The target position
     */
    public Point getTargetPosition() {
        return targetPosition;
    }
    
    /**
     * Get the current X coordinate of the poacher
     * @return The current X coordinate
     */
    public double getCurrentX() {
        return currentX;
    }
    
    /**
     * Get the current Y coordinate of the poacher
     * @return The current Y coordinate
     */
    public double getCurrentY() {
        return currentY;
    }

    public MapModel getMapModel() {
        return mapModel;
    }
} 