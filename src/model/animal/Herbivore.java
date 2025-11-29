package model.animal;

import model.ShopItemModel;
import model.MapModel;
import model.TimerModel;
import java.awt.Point;
import java.util.Random;

/**
 * Herbivore - Represents a herbivorous animal that eats plants
 * This class extends AnimalBase and implements herbivore-specific behavior
 */
public class Herbivore extends AnimalBase {
    // Herbivore-specific properties
    private int eatingCooldown;
    private int maxEatingCooldown;
    
    /**
     * Constructor for Herbivore
     * @param shopItemModel The ShopItemModel associated with this herbivore
     * @param timerModel The TimerModel for time-based behaviors
     */
    public Herbivore(ShopItemModel shopItemModel, TimerModel timerModel) {
        super(shopItemModel, timerModel);
        this.eatingCooldown = 0;
        this.maxEatingCooldown = 50;
        
        // Set herbivore-specific values
        this.maxEatingCount = 10; // Rest after eating 10 plants
        this.hungerTimeThreshold = 10; // Become hungry after 10 hours
        this.eatingRange = 1; // Herbivores can eat from 1 tile away
        this.visionRange = 5; // Herbivores can see food from 5 tiles away
    }
    
    /**
     * Constructor for Herbivore (backward compatibility)
     * @param shopItemModel The ShopItemModel associated with this herbivore
     */
    public Herbivore(ShopItemModel shopItemModel) {
        this(shopItemModel, null);
    }
    
    /**
     * Look for food in the surrounding area
     * @param mapModel The map model to check for food
     */
    @Override
    protected void lookForFood(MapModel mapModel) {
        // If the herbivore is currently eating, continue eating
        if (isEating) {
            eatingCooldown--;
            if (eatingCooldown <= 0) {
                isEating = false;
            }
            return;
        }
        
        // Get the current position
        int currentX = (int) Math.round(this.currentX);
        int currentY = (int) Math.round(this.currentY);
        
        // Check for food in the vision range
        for (int dx = -visionRange; dx <= visionRange; dx++) {
            for (int dy = -visionRange; dy <= visionRange; dy++) {
                int checkX = currentX + dx;
                int checkY = currentY + dy;
                
                // Skip if out of bounds
                if (checkX < 0 || checkX >= mapModel.getGridSize() || 
                    checkY < 0 || checkY >= mapModel.getGridSize()) {
                    continue;
                }
                
                // Check if there's edible food at this position
                if (isEdibleFood(checkX, checkY, mapModel)) {
                    // Calculate distance to the food
                    double distance = Math.sqrt(dx * dx + dy * dy);
                    
                    // If the food is within eating range, eat it
                    if (distance <= eatingRange) {
                        if (eatFood(checkX, checkY, mapModel)) {
                            return;
                        }
                    } else {
                        // Move towards the food
                        setTargetPosition(checkX, checkY);
                        return;
                    }
                }
            }
        }
        
        // If no food found, move randomly
        if (!isMoving) {
            setRandomTarget(mapModel);
        }
    }
    
    /**
     * Check if the tile at the specified position contains edible food
     * @param x The x coordinate
     * @param y The y coordinate
     * @param mapModel The map model
     * @return true if the tile contains edible food
     */
    public boolean isEdibleFood(int x, int y, MapModel mapModel) {
        // Herbivores can eat trees, bushes, and grass food
        MapModel.TileType tileType = mapModel.getTileAt(x, y);
        return tileType == MapModel.TileType.TREE || 
               tileType == MapModel.TileType.BUSH || 
               tileType == MapModel.TileType.GRASS_FOOD;
    }
    
    /**
     * Eat food at the specified location
     * @param x The x coordinate of the food
     * @param y The y coordinate of the food
     * @param mapModel The map model
     * @return true if the herbivore successfully ate food
     */
    @Override
    public boolean eatFood(int x, int y, MapModel mapModel) {
        // Check if there's food at the specified location
        if (isEdibleFood(x, y, mapModel)) {
            // Eat the food
            isEating = true;
            eatingCooldown = maxEatingCooldown;
            
            // Remove the food from the map
            mapModel.setTileAt(x, y, MapModel.TileType.GRASS);
            
            // Call the parent method to handle successful eating
            onSuccessfulEating(mapModel);
            
            return true;
        }
        return false;
    }
}
