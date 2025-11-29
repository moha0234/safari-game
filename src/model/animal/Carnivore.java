package model.animal;

import java.awt.Point;
import java.util.Map;
import model.MapModel;
import model.ShopItemModel;
import model.TimerModel;

/**
 * Carnivore - Represents a carnivorous animal that eats herbivores
 * This class extends AnimalBase and implements carnivore-specific behavior
 */
public class Carnivore extends AnimalBase {
    // Carnivore-specific properties
    private int eatingCooldown;
    private int maxEatingCooldown;
    private int chaseSpeed;
    private int attackRange;
    private int attackCooldown;
    private int maxAttackCooldown;
    
    // Track detected prey for visualization
    private ShopItemModel detectedPrey;
    private int detectedPreyX;
    private int detectedPreyY;
    private boolean isChasingPrey;
    
    // New properties for carnivore-specific behavior
    private int maxEatingCount;
    private int hungerTimeThreshold;
    private int eatingRange;
    private int visionRange;
    
    /**
     * Constructor for Carnivore
     * @param shopItemModel The ShopItemModel associated with this carnivore
     * @param timerModel The TimerModel for time-based behaviors
     */
    public Carnivore(ShopItemModel shopItemModel, TimerModel timerModel) {
        super(shopItemModel, timerModel);
        this.eatingCooldown = 0;
        this.maxEatingCooldown = 50;
        this.chaseSpeed = 2;
        this.attackRange = 1;
        this.attackCooldown = 0;
        this.maxAttackCooldown = 50;
        this.detectedPrey = null;
        this.detectedPreyX = -1;
        this.detectedPreyY = -1;
        this.isChasingPrey = false;
        
        // Set carnivore-specific values
        this.maxEatingCount = 5; // Rest after eating 5 animals
        this.hungerTimeThreshold = 5; // Become hungry after 5 hours
        this.eatingRange = 1; // Carnivores can eat from 1 tile away
        this.visionRange = 8; // Carnivores can see prey from 8 tiles away
    }
    
    /**
     * Constructor for Carnivore (backward compatibility)
     * @param shopItemModel The ShopItemModel associated with this carnivore
     */
    public Carnivore(ShopItemModel shopItemModel) {
        this(shopItemModel, null);
    }
    
    /**
     * Look for food (herbivores) in the surrounding area
     * @param mapModel The map model to check for food
     */
    @Override
    protected void lookForFood(MapModel mapModel) {
        // If the carnivore is currently eating, continue eating
        if (isEating) {
            eatingCooldown--;
            if (eatingCooldown <= 0) {
                isEating = false;
                // Set a new random target after eating
                setRandomTarget(mapModel);
            }
            return;
        }
        
        // If the carnivore is on attack cooldown, decrease the cooldown
        if (attackCooldown > 0) {
            attackCooldown--;
        }
        
        // Get the current position
        int currentX = (int) Math.round(this.currentX);
        int currentY = (int) Math.round(this.currentY);
        
        // Only look for prey if hungry
        if (isHungry()) {
            // Track the closest prey and its distance
            ShopItemModel closestPrey = null;
            int closestPreyX = 0;
            int closestPreyY = 0;
            double closestDistance = Double.MAX_VALUE;
            
            // Check for herbivores in the vision range
            for (int dx = -visionRange; dx <= visionRange; dx++) {
                for (int dy = -visionRange; dy <= visionRange; dy++) {
                    int checkX = currentX + dx;
                    int checkY = currentY + dy;
                    
                    // Skip if out of bounds
                    if (checkX < 0 || checkX >= mapModel.getGridSize() || 
                        checkY < 0 || checkY >= mapModel.getGridSize()) {
                        continue;
                    }
                    
                    // Check if there's a herbivore at this position
                    ShopItemModel herbivore = mapModel.getAnimalAt(checkX, checkY);
                    if (herbivore != null && isEdiblePrey(herbivore, mapModel)) {
                        // Calculate distance to the prey
                        double distance = Math.sqrt(dx * dx + dy * dy);
                        
                        // If the prey is on the same tile and not on cooldown, attack it
                        if (distance <= attackRange && attackCooldown <= 0) {
                            if (attackPrey(checkX, checkY, mapModel)) {
                                // Clear detected prey when attacking
                                detectedPrey = null;
                                isChasingPrey = false;
                                return;
                            }
                        } else {
                            // Track the closest prey
                            if (distance < closestDistance) {
                                closestPrey = herbivore;
                                closestPreyX = checkX;
                                closestPreyY = checkY;
                                closestDistance = distance;
                            }
                        }
                    }
                }
            }
            
            // If we found prey but it's not on the same tile, chase the closest one
            if (closestPrey != null) {
                // Store the detected prey for visualization
                detectedPrey = closestPrey;
                detectedPreyX = closestPreyX;
                detectedPreyY = closestPreyY;
                isChasingPrey = true;
                
                // Move towards the prey
                setTargetPosition(closestPreyX, closestPreyY);
                // Keep the same speed when chasing prey
                this.speed = shopItemModel.getSpeed();
                return;
            } else {
                // Clear detected prey if none found
                detectedPrey = null;
                isChasingPrey = false;
            }
        }
        
        // If we're not hungry or no prey was found, move randomly
        if (!isMoving || (Math.abs(currentX - targetX) < 0.1 && Math.abs(currentY - targetY) < 0.1)) {
            setRandomTarget(mapModel);
        }
    }
    
    /**
     * Check if the animal at the specified position is edible prey
     * @param animal The animal to check
     * @param mapModel The map model
     * @return true if the animal is edible prey
     */
    public boolean isEdiblePrey(ShopItemModel animal, MapModel mapModel) {
        // Carnivores can only eat herbivores
        // We need to check if the animal is a herbivore
        // This would typically be done by checking the animal's type or category
        // For now, we'll assume that any animal that's not a carnivore is a herbivore
        return !(mapModel.isCarnivore(animal));
    }
    
    /**
     * Attack prey at the specified location
     * @param x The x coordinate of the prey
     * @param y The y coordinate of the prey
     * @param mapModel The map model
     * @return true if the carnivore successfully attacked prey
     */
    public boolean attackPrey(int x, int y, MapModel mapModel) {
        // Get the prey
        ShopItemModel prey = mapModel.getAnimalAt(x, y);
        if (prey == null || !isEdiblePrey(prey, mapModel)) {
            return false;
        }
        
        // Start attack cooldown
        attackCooldown = maxAttackCooldown;
        
        // Remove the prey from the map
        // Make sure we're removing the prey, not the carnivore itself
        // We need to find the prey in the animals map and remove it
        boolean preyRemoved = false;
        
        // First try to remove the prey at the exact position
        Point preyPosition = new Point(x, y);
        if (mapModel.getAnimals().containsKey(preyPosition) && 
            mapModel.getAnimals().get(preyPosition).getId().equals(prey.getId())) {
            mapModel.removeAnimal(x, y);
            preyRemoved = true;
        } else {
            // If not found at the exact position, search through all animals
            for (Map.Entry<Point, ShopItemModel> entry : mapModel.getAnimals().entrySet()) {
                // Use equals() to compare animal IDs instead of using reference equality
                if (entry.getValue().getId().equals(prey.getId())) {
                    mapModel.removeAnimal(entry.getKey().x, entry.getKey().y);
                    preyRemoved = true;
                    break;
                }
            }
        }
        
        // Only play the sound and update eating count if the prey was successfully removed
        if (preyRemoved) {
            // Play the carnivore bite sound
            model.SoundManager.getInstance().playSound("src/resources/sounds/carnivoreBite.wav");
            
            // Clear the red beam by resetting the chasing state
            isChasingPrey = false;
            detectedPrey = null;
            
            // Start eating
            isEating = true;
            eatingCooldown = maxEatingCooldown;
            
            // Increase hunger level (satiety)
            hungerLevel = Math.min(maxHungerLevel, hungerLevel + 50);
            
            // If health is low, increase it slightly when eating
            if (healthLevel < maxHealthLevel) {
                healthLevel = Math.min(maxHealthLevel, healthLevel + 10);
            }
            
            // Call onSuccessfulEating to increment the eating count
            onSuccessfulEating(mapModel);
            
            // Set isMoving to true to ensure the carnivore continues moving after eating
            isMoving = true;
        }
        
        return preyRemoved;
    }
    
    /**
     * Eat food at the specified location
     * This method is not used for carnivores, as they eat prey through attackPrey
     * @param x The x coordinate of the food
     * @param y The y coordinate of the food
     * @param mapModel The map model
     * @return false, as carnivores don't eat food tiles
     */
    @Override
    protected boolean eatFood(int x, int y, MapModel mapModel) {
        // Check if there's prey at the specified location
        if (attackPrey(x, y, mapModel)) {
            // Call the parent method to handle successful eating
            onSuccessfulEating(mapModel);
            return true;
        }
        return false;
    }
    
    /**
     * Get the detected prey for visualization
     * @return The detected prey
     */
    public ShopItemModel getDetectedPrey() {
        return detectedPrey;
    }
    
    /**
     * Get the X coordinate of the detected prey
     * @return The X coordinate of the detected prey
     */
    public int getDetectedPreyX() {
        return detectedPreyX;
    }
    
    /**
     * Get the Y coordinate of the detected prey
     * @return The Y coordinate of the detected prey
     */
    public int getDetectedPreyY() {
        return detectedPreyY;
    }
    
    /**
     * Check if the carnivore is currently chasing prey
     * @return true if the carnivore is chasing prey
     */
    public boolean isChasingPrey() {
        return isChasingPrey;
    }
}
