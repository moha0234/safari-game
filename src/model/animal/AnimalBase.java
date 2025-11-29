package model.animal;

import model.ShopItemModel;
import model.MapModel;
import model.WaterSource;
import java.awt.Point;
import java.util.Random;
import java.util.Map;
import model.TimerModel;
import java.util.List;
import java.util.ArrayList;

/**
 * AnimalBase - Base class for all animals in the game
 * This class provides common functionality for both herbivores and carnivores
 */
public abstract class AnimalBase {
    // Animal properties
    protected double currentX;
    protected double currentY;
    protected double targetX;
    protected double targetY;
    protected double speed;
    protected boolean isMoving;
    protected boolean isEating;
    protected boolean isDrinking;
    protected boolean isResting; // New field to track if animal is resting
    protected int hungerLevel;
    protected int maxHungerLevel;
    protected int healthLevel;
    protected int maxHealthLevel;
    protected int eatingRange;
    protected int visionRange;
    protected int drinkingCooldown;
    protected int maxDrinkingCooldown;
    protected int waterDetectionCooldown; // New field for water detection cooldown
    protected int maxWaterDetectionCooldown; // New field for max water detection cooldown
    protected int restingDuration; // How long the animal has been resting
    protected int maxRestingDuration; // Maximum time an animal will rest
    protected Random random;
    
    // Maturity property
    protected boolean isAdult;
    protected int placementMonth; // The month when the animal was placed
    protected static final int MONTHS_TO_ADULTHOOD = 24; // Changed from 12 to 24 months
    protected boolean hasBred = false; // Track if the animal has already bred
    protected boolean isBreeding = false; // Track if the animal is currently breeding
    protected int breedingDuration = 0; // Duration of the breeding process
    protected static final int BREEDING_DURATION = 50; // Number of updates for breeding animation
    
    // New fields for eating count and time-based hunger
    protected int eatingCount; // Count of food items eaten
    protected int maxEatingCount; // Maximum food items before resting
    protected int lastEatingTime; // Time when the animal last ate
    protected int hungerTimeThreshold; // Time threshold for becoming hungry again
    
    // Reference to the ShopItemModel for rendering
    protected ShopItemModel shopItemModel;
    protected MapModel mapModel;  // Add mapModel field
    
    private TimerModel timerModel;
    
    // Group behavior properties
    protected AnimalBase groupLeader;
    protected List<AnimalBase> groupMembers;
    public static final double GROUP_COHESION_RADIUS = 3.0;
    public static final double GROUP_SEPARATION_RADIUS = 1.5;
    public static final double GROUP_ALIGNMENT_WEIGHT = 0.3;
    public static final double GROUP_COHESION_WEIGHT = 0.3;
    public static final double GROUP_SEPARATION_WEIGHT = 0.4;
    
    // Add new fields for age tracking
    protected int ageInMonths;
    protected static final int MAX_AGE_IN_MONTHS = 60; // 5 years * 12 months
    
    // New fields for sideways movement
    protected double currentDirection;
    protected static final double SIDEWAYS_ANGLE = Math.PI / 2; // 90 degrees
    protected static final double DIRECTION_CHANGE_SPEED = 0.1; // How quickly to change direction
    
    // Add location chip property
    protected boolean hasLocationChip;
    
    /**
     * Constructor for AnimalBase
     * @param shopItemModel The ShopItemModel associated with this animal
     */
    public AnimalBase(ShopItemModel shopItemModel) {
        this(shopItemModel, null);
    }
    
    public AnimalBase(ShopItemModel shopItemModel, TimerModel timerModel) {
        this.shopItemModel = shopItemModel;
        this.timerModel = timerModel;
        this.currentX = shopItemModel.getCurrentX();
        this.currentY = shopItemModel.getCurrentY();
        this.targetX = shopItemModel.getTargetX();
        this.targetY = shopItemModel.getTargetY();
        this.speed = shopItemModel.getSpeed();
        this.isMoving = shopItemModel.isMoving();
        this.isEating = false;
        this.isDrinking = false;
        this.isResting = false;
        this.restingDuration = 0;
        this.maxRestingDuration = 100; // Default resting duration (can be overridden by subclasses)
        this.hungerLevel = 0;
        this.maxHungerLevel = 100;
        this.healthLevel = 100;
        this.maxHealthLevel = 100;
        this.eatingRange = 1; // Default eating range (1 tile)
        this.visionRange = 5; // Default vision range (5 tiles)
        this.drinkingCooldown = 0;
        this.maxDrinkingCooldown = 50;
        this.waterDetectionCooldown = 0;
        this.maxWaterDetectionCooldown = 200; // 8 seconds before looking for water again
        this.random = new Random();
        this.ageInMonths = 0;
        
        // Initialize adult status
        this.isAdult = false;
        this.placementMonth = 0; // Will be set when placed on the map
        this.hasBred = false;
        this.isBreeding = false;
        this.breedingDuration = 0;
        
        // Initialize new fields
        this.eatingCount = 0;
        this.maxEatingCount = 10; // Default value, will be overridden by subclasses
        this.lastEatingTime = 0;
        this.hungerTimeThreshold = 10; // 10 hours before becoming hungry again
        
        // Initialize group behavior properties
        this.groupLeader = null;
        this.groupMembers = new ArrayList<>();
    }
    
    /**
     * Update the animal's state
     * @param mapModel The map model to check for food and obstacles
     */
    public void update(MapModel mapModel) {
        this.mapModel = mapModel;  // Update mapModel reference
        // Update age
        int currentMonth = mapModel.getGameStateModel().getMonth();
        if (placementMonth >= 0) {
            ageInMonths = currentMonth - placementMonth;
            
            // Check for death due to old age
            if (ageInMonths >= MAX_AGE_IN_MONTHS) {
                // Remove the animal from the map
                int currentX = (int) Math.round(this.currentX);
                int currentY = (int) Math.round(this.currentY);
                mapModel.removeAnimal(currentX, currentY);
                return;
            }
            
            // Check if animal has reached adulthood
            if (ageInMonths >= MONTHS_TO_ADULTHOOD && !isAdult) {
                isAdult = true;
                // Start breeding if the animal hasn't bred yet
                if (!hasBred) {
                    startBreeding(mapModel);
                }
            }
        }
        
        // Update breeding state if breeding
        if (isBreeding) {
            breedingDuration++;
            if (breedingDuration >= BREEDING_DURATION) {
                isBreeding = false;
                breedingDuration = 0;
                hasBred = true;
            }
            return; // Don't do other actions while breeding
        }
        
        // If this is a group member, prioritize following the leader
        if (!isGroupLeader() && groupLeader != null) {
            // Get leader's position
            double leaderX = groupLeader.getCurrentX();
            double leaderY = groupLeader.getCurrentY();
            
            // Calculate distance to leader
            double dx = leaderX - currentX;
            double dy = leaderY - currentY;
            double distance = Math.sqrt(dx * dx + dy * dy);
            
            // If too far from leader, move towards them
            if (distance > GROUP_COHESION_RADIUS) {
                // Calculate a position to follow the leader
                double followX = leaderX - (dx / distance) * (GROUP_COHESION_RADIUS * 0.5);
                double followY = leaderY - (dy / distance) * (GROUP_COHESION_RADIUS * 0.5);
                
                // Ensure the follow position is within bounds
                followX = Math.max(0, Math.min(followX, mapModel.getWidth() - 1));
                followY = Math.max(0, Math.min(followY, mapModel.getHeight() - 1));
                
                // Set the target position
                setTargetPosition(followX, followY);
            }
        }
        
        // Check if animal is resting
        if (isResting) {
            restingDuration++;
            if (restingDuration >= maxRestingDuration) {
                isResting = false;
                restingDuration = 0;
                eatingCount = 0;
            }
            return;
        }
        
        // Check for water within 3 tiles only if not in cooldown
        if (!isDrinking && waterDetectionCooldown <= 0) {
            int currentX = (int) Math.round(this.currentX);
            int currentY = (int) Math.round(this.currentY);
            boolean foundWater = false;
            int waterX = -1;
            int waterY = -1;
            
            // Check surrounding tiles for water in a 7x7 area (3 tiles in each direction)
            for (int dx = -3; dx <= 3; dx++) {
                for (int dy = -3; dy <= 3; dy++) {
                    int checkX = currentX + dx;
                    int checkY = currentY + dy;
                    
                    if (checkX >= 0 && checkX < mapModel.getWidth() && 
                        checkY >= 0 && checkY < mapModel.getHeight() &&
                        mapModel.getTileAt(checkX, checkY) == MapModel.TileType.POND) {
                        foundWater = true;
                        waterX = checkX;
                        waterY = checkY;
                        break;
                    }
                }
                if (foundWater) break;
            }
            
            if (foundWater) {
                // Calculate distance to water
                double dx = waterX - currentX;
                double dy = waterY - currentY;
                double distance = Math.sqrt(dx * dx + dy * dy);
                
                // If we're close enough to the water, start drinking
                if (distance < 1.0) {
                    isDrinking = true;
                    drinkingCooldown = maxDrinkingCooldown;
                    model.SoundManager.getInstance().playSound("src/resources/sounds/animalDrinking.wav");
                } else {
                    // Move towards the water
                    setTargetPosition(waterX, waterY);
                }
            }
        } else if (waterDetectionCooldown > 0) {
            waterDetectionCooldown--; // Decrease water detection cooldown
        }
        
        // Check if animal is drinking
        if (isDrinking) {
            drinkingCooldown--;
            if (drinkingCooldown <= 0) {
                isDrinking = false;
                waterDetectionCooldown = maxWaterDetectionCooldown; // Start water detection cooldown
                // After drinking, either follow leader or move randomly
                if (!isGroupLeader() && groupLeader != null) {
                    // Group following is handled above
                } else {
                    setRandomTarget(mapModel);
                }
            }
            return;
        }
        
        // Check if animal is hungry based on time
        if (timerModel != null) {
            int currentTime = timerModel.getHours();
            if (currentTime - lastEatingTime >= hungerTimeThreshold) {
                decreaseHunger();
            }
        }
        
        // If hungry, look for food
        if (isHungry()) {
            lookForFood(mapModel);
        } else if (!isEating) {
            // If not hungry and not eating, either follow leader or move randomly
            if (!isGroupLeader() && groupLeader != null) {
                // Group following is handled above
            } else {
                setRandomTarget(mapModel);
            }
        }
        
        // Update position
        updatePosition(mapModel);
        
        // Update the associated ShopItemModel
        updateShopItemModel();
    }
    
    /**
     * Decrease hunger level over time
     */
    protected void decreaseHunger() {
        if (timerModel != null) {
            int currentTime = timerModel.getHours();
            if (currentTime - lastEatingTime >= hungerTimeThreshold) {
                hungerLevel = Math.max(0, hungerLevel - 1);
                lastEatingTime = currentTime;
            }
        }
    }
    
    /**
     * Check if the animal is hungry
     * @return true if the animal is hungry
     */
    protected boolean isHungry() {
        return hungerLevel <= maxHungerLevel / 2;
    }
    
    /**
     * Look for food in the surrounding area
     * @param mapModel The map model to check for food
     */
    protected abstract void lookForFood(MapModel mapModel);
    
    /**
     * Eat food at the specified location
     * @param x The x coordinate of the food
     * @param y The y coordinate of the food
     * @param mapModel The map model
     * @return true if the animal successfully ate food
     */
    protected abstract boolean eatFood(int x, int y, MapModel mapModel);
    
    /**
     * Drink from a water source at the specified location
     * @param x The x coordinate of the water source
     * @param y The y coordinate of the water source
     * @param mapModel The map model
     * @return true if the animal successfully drank from the water source
     */
    public boolean drinkFromWaterSource(int x, int y, MapModel mapModel) {
        // Check if the tile is a water source
        if (mapModel.getTileAt(x, y) == MapModel.TileType.POND) {
            // Start drinking
            isDrinking = true;
            drinkingCooldown = maxDrinkingCooldown;
            
            // Play the drinking sound
            model.SoundManager.getInstance().playSound("src/resources/sounds/animalDrinking.wav");
            
            return true;
        }
        return false;
    }
    
    /**
     * Set a random target for the animal to move to
     * @param mapModel The map model to get the actual map size
     */
    public void setRandomTarget(MapModel mapModel) {
        // Set a random target within the actual map bounds
        int mapWidth = mapModel.getWidth();
        int mapHeight = mapModel.getHeight();
        targetX = random.nextInt(mapWidth);
        targetY = random.nextInt(mapHeight);
        isMoving = true;
    }
    
    /**
     * Update the animal's position based on its current target
     * @param mapModel The map model
     */
    protected void updatePosition(MapModel mapModel) {
        if (!isMoving) {
            return;
        }

        // Get current position
        double currentX = getCurrentX();
        double currentY = getCurrentY();

        // Get target position
        double targetX = getTargetX();
        double targetY = getTargetY();

        // Calculate distance to target
        double dx = targetX - currentX;
        double dy = targetY - currentY;
        double distance = Math.sqrt(dx * dx + dy * dy);

        // If we're close enough to the target, set a new random target
        if (distance < 0.1) {
            if (!isGroupLeader() && groupLeader != null) {
                // If we're a group member, try to maintain group cohesion
                double leaderX = groupLeader.getCurrentX();
                double leaderY = groupLeader.getCurrentY();
                double leaderDx = leaderX - currentX;
                double leaderDy = leaderY - currentY;
                double leaderDistance = Math.sqrt(leaderDx * leaderDx + leaderDy * leaderDy);
                
                if (leaderDistance > GROUP_COHESION_RADIUS) {
                    // Move towards leader
                    setTargetPosition(leaderX, leaderY);
                } else {
                    // Stay near leader but with some random movement
                    double randomAngle = random.nextDouble() * 2 * Math.PI;
                    double randomDistance = random.nextDouble() * GROUP_COHESION_RADIUS * 0.5;
                    double newX = leaderX + Math.cos(randomAngle) * randomDistance;
                    double newY = leaderY + Math.sin(randomAngle) * randomDistance;
                    setTargetPosition(newX, newY);
                }
            } else {
                setRandomTarget(mapModel);
            }
            return;
        }

        // Use constant speed from ShopItemModel
        double speed = shopItemModel.getSpeed();

        // Calculate desired direction
        double desiredDirection = Math.atan2(dy, dx);
        
        // Check for nearby animals and adjust direction if needed
        Point currentPos = new Point((int)Math.round(currentX), (int)Math.round(currentY));
        boolean needsDirectionChange = false;
        double newDirection = currentDirection;
        
        for (Map.Entry<Point, AnimalBase> entry : mapModel.getAnimalBehaviors().entrySet()) {
            if (entry.getKey().equals(currentPos)) continue;
            
            AnimalBase otherAnimal = entry.getValue();
            double otherX = otherAnimal.getCurrentX();
            double otherY = otherAnimal.getCurrentY();
            
            double dxToOther = otherX - currentX;
            double dyToOther = otherY - currentY;
            double distanceToOther = Math.sqrt(dxToOther * dxToOther + dyToOther * dyToOther);
            
            if (distanceToOther < 1.5) { // If animals are too close
                // Calculate angle to other animal
                double angleToOther = Math.atan2(dyToOther, dxToOther);
                
                // Choose the best sideways direction (left or right)
                double leftAngle = angleToOther + SIDEWAYS_ANGLE;
                double rightAngle = angleToOther - SIDEWAYS_ANGLE;
                
                // Choose the direction that's closer to our desired direction
                double leftDiff = Math.abs(normalizeAngle(leftAngle - desiredDirection));
                double rightDiff = Math.abs(normalizeAngle(rightAngle - desiredDirection));
                
                // Only change direction if the difference is significant
                double targetAngle = leftDiff < rightDiff ? leftAngle : rightAngle;
                if (Math.abs(normalizeAngle(targetAngle - currentDirection)) > 0.1) {
                    newDirection = normalizeAngle(currentDirection + 
                        normalizeAngle(targetAngle - currentDirection) * DIRECTION_CHANGE_SPEED);
                    needsDirectionChange = true;
                }
                break;
            }
        }

        // Smoothly update direction
        if (needsDirectionChange) {
            currentDirection = newDirection;
        } else if (Math.abs(normalizeAngle(desiredDirection - currentDirection)) > 0.1) {
            // Only update direction if the difference is significant
            currentDirection = normalizeAngle(currentDirection + 
                normalizeAngle(desiredDirection - currentDirection) * DIRECTION_CHANGE_SPEED);
        }

        // Move with constant speed in current direction
        double newX = currentX + Math.cos(currentDirection) * speed;
        double newY = currentY + Math.sin(currentDirection) * speed;

        // Ensure the new position is within bounds
        newX = Math.max(0, Math.min(newX, mapModel.getWidth() - 1));
        newY = Math.max(0, Math.min(newY, mapModel.getHeight() - 1));

        setCurrentPosition(newX, newY);
    }
    
    /**
     * Update the associated ShopItemModel with the animal's current state
     */
    protected void updateShopItemModel() {
        shopItemModel.setCurrentPosition(currentX, currentY);
        shopItemModel.setTargetPosition(targetX, targetY);
    }
    
    /**
     * Get the current X position
     * @return The current X position
     */
    public double getCurrentX() {
        return currentX;
    }
    
    /**
     * Get the current Y position
     * @return The current Y position
     */
    public double getCurrentY() {
        return currentY;
    }
    
    /**
     * Get the target X position
     * @return The target X position
     */
    public double getTargetX() {
        return targetX;
    }
    
    /**
     * Get the target Y position
     * @return The target Y position
     */
    public double getTargetY() {
        return targetY;
    }
    
    /**
     * Set the current position
     * @param x The X position
     * @param y The Y position
     */
    public void setCurrentPosition(double x, double y) {
        this.currentX = x;
        this.currentY = y;
        updateShopItemModel();
    }
    
    /**
     * Set the target position
     * @param x The target X position
     * @param y The target Y position
     */
    public void setTargetPosition(double x, double y) {
        // Ensure target is within bounds using the actual map size
        x = Math.max(0, Math.min(x, mapModel.getWidth() - 1));
        y = Math.max(0, Math.min(y, mapModel.getHeight() - 1));
        
        // Always set the target position for group members
        if (!isGroupLeader() && groupLeader != null) {
            this.targetX = x;
            this.targetY = y;
            setMoving(true);
            return;
        }
        
        // For leaders and non-group members, only set new target if it's significantly different
        double currentX = getCurrentX();
        double currentY = getCurrentY();
        double distance = Math.sqrt(Math.pow(x - currentX, 2) + Math.pow(y - currentY, 2));
        
        if (distance > 0.5) { // Reduced threshold to prevent oscillation
            this.targetX = x;
            this.targetY = y;
            setMoving(true);
        }
    }
    
    /**
     * Get the hunger level
     * @return The hunger level
     */
    public int getHungerLevel() {
        return hungerLevel;
    }
    
    /**
     * Get the health level
     * @return The health level
     */
    public int getHealthLevel() {
        return healthLevel;
    }
    
    /**
     * Get the ShopItemModel associated with this animal
     * @return The ShopItemModel
     */
    public ShopItemModel getShopItemModel() {
        return shopItemModel;
    }
    
    public boolean isEating() {
        return isEating;
    }
    
    public boolean isDrinking() {
        return isDrinking;
    }
    
    public boolean isAdult() {
        return isAdult;
    }
    
    public void setPlacementMonth(int month) {
        this.placementMonth = month;
        
    }
    
    /**
     * Breed and create a new juvenile animal
     * @param mapModel The map model to place the new animal
     */
    protected void breed(MapModel mapModel) {
        // Only allow breeding if the animal is an adult
        if (!isAdult) {
            return;
        }

        // Find a valid position next to the current animal
        int currentX = (int) Math.round(this.currentX);
        int currentY = (int) Math.round(this.currentY);
        
        // First, find a valid position for the new animal
        int newX = -1;
        int newY = -1;
        boolean foundPosition = false;
        
        // Try positions in a 3x3 grid around the current position
        for (int dx = -1; dx <= 1 && !foundPosition; dx++) {
            for (int dy = -1; dy <= 1 && !foundPosition; dy++) {
                if (dx == 0 && dy == 0) continue; // Skip current position
                
                int checkX = currentX + dx;
                int checkY = currentY + dy;
                
                // Check if the position is valid and empty
                if (checkX >= 0 && checkX < mapModel.getWidth() && 
                    checkY >= 0 && checkY < mapModel.getHeight() && 
                    mapModel.getAnimalAt(checkX, checkY) == null &&
                    mapModel.getTileAt(checkX, checkY) == MapModel.TileType.GRASS) {
                    
                    newX = checkX;
                    newY = checkY;
                    foundPosition = true;
                }
            }
        }
        
        // If a valid position was found, create and place the new animal
        if (foundPosition) {
            // Create a new animal of the same species
            ShopItemModel newAnimal = new ShopItemModel(
                shopItemModel.getId(),
                shopItemModel.getName(),
                shopItemModel.getDescription(),
                shopItemModel.getPrice(),
                shopItemModel.getCategory(),
                shopItemModel.getImagePath()
            );
            
            // Place the new animal at the found position
            mapModel.placeAnimal(newX, newY, newAnimal);
            
            // Get the animal behavior and set its placement month to the current month
            AnimalBase newAnimalBehavior = mapModel.getAnimalBehavior(newAnimal);
            if (newAnimalBehavior != null) {
                newAnimalBehavior.setPlacementMonth(mapModel.getGameStateModel().getMonth());
            }
            
            hasBred = true;
        }
    }
    
    /**
     * Start the breeding process
     * @param mapModel The map model to place the new animal
     */
    protected void startBreeding(MapModel mapModel) {
        isBreeding = true;
        breedingDuration = 0;
        
        // Schedule the actual breeding to happen after a delay
        new Thread(() -> {
            try {
                // Wait for a short time to show the breeding animation
                Thread.sleep(2000);
                
                // Perform the breeding
                breed(mapModel);
            } catch (InterruptedException e) {
                e.printStackTrace();
            }
        }).start();
    }
    
    /**
     * Check if the animal is currently breeding
     * @return true if the animal is breeding
     */
    public boolean isBreeding() {
        return isBreeding;
    }
    
    /**
     * Start resting
     */
    public void startResting() {
        isResting = true;
        restingDuration = 0;
        isMoving = false;
        isEating = false;
    }
    
    /**
     * Check if the animal is resting
     * @return true if the animal is resting
     */
    public boolean isResting() {
        return isResting;
    }
    
    /**
     * Get the maximum resting duration
     * @return The maximum resting duration
     */
    public int getMaxRestingDuration() {
        return maxRestingDuration;
    }
    
    /**
     * Set the maximum resting duration
     * @param maxRestingDuration The maximum resting duration
     */
    public void setMaxRestingDuration(int maxRestingDuration) {
        this.maxRestingDuration = maxRestingDuration;
    }
    
    public int getMaxEatingCount() {
        return maxEatingCount;
    }
    
    public void setMaxEatingCount(int maxEatingCount) {
        this.maxEatingCount = maxEatingCount;
    }
    
    public int getEatingCount() {
        return eatingCount;
    }
    
    public int getHungerTimeThreshold() {
        return hungerTimeThreshold;
    }
    
    public void setHungerTimeThreshold(int hungerTimeThreshold) {
        this.hungerTimeThreshold = hungerTimeThreshold;
    }
    
    // New method to handle successful eating
    protected void onSuccessfulEating(MapModel mapModel) {
        eatingCount++;
        if (eatingCount >= maxEatingCount) {
            startResting();
            eatingCount = 0;
        } else {
            // If not resting, ensure the animal is moving
            if (!isResting) {
                isMoving = true;
            }
        }
    }
    
    /**
     * Join a group with the specified leader
     * @param leader The leader of the group to join
     */
    public void joinGroup(AnimalBase leader) {
        if (leader != null && leader.getClass().equals(this.getClass())) {
            // Leave current group if any
            leaveGroup();
            
            // Join new group
            this.groupLeader = leader;
            leader.groupMembers.add(this);
            
            // Set initial target to follow leader
            setTargetPosition(leader.getCurrentX(), leader.getCurrentY());
        }
    }
    
    /**
     * Leave the current group
     */
    public void leaveGroup() {
        if (groupLeader != null) {
            groupLeader.groupMembers.remove(this);
            groupLeader = null;
        }
    }
    
    /**
     * Check if this animal is a group leader
     * @return true if this animal is a group leader
     */
    public boolean isGroupLeader() {
        return groupMembers != null && !groupMembers.isEmpty();
    }
    
    /**
     * Get the leader of this animal's group
     * @return The group leader, or null if not in a group
     */
    public AnimalBase getGroupLeader() {
        return groupLeader;
    }
    
    /**
     * Get the members of this animal's group
     * @return List of group members
     */
    public List<AnimalBase> getGroupMembers() {
        return new ArrayList<>(groupMembers);
    }
    
    /**
     * Update group movement behavior
     * @param mapModel The map model
     */
    protected void updateGroupMovement(MapModel mapModel) {
        // If not in a group, no group movement needed
        if (groupLeader == null && !isGroupLeader()) {
            return;
        }
        
        // If this is a group member, follow the leader
        if (groupLeader != null) {
            double dx = groupLeader.getCurrentX() - currentX;
            double dy = groupLeader.getCurrentY() - currentY;
            double distance = Math.sqrt(dx * dx + dy * dy);
            
            // If too far from leader, move towards them
            if (distance > GROUP_COHESION_RADIUS) {
                // Calculate direction to leader
                double dirX = dx / distance;
                double dirY = dy / distance;
                
                // Set target position slightly behind the leader
                double targetX = groupLeader.getCurrentX() - dirX * GROUP_COHESION_RADIUS * 0.5;
                double targetY = groupLeader.getCurrentY() - dirY * GROUP_COHESION_RADIUS * 0.5;
                
                // Ensure target is within map bounds
                targetX = Math.max(0, Math.min(targetX, mapModel.getWidth() - 1));
                targetY = Math.max(0, Math.min(targetY, mapModel.getHeight() - 1));
                
                setTargetPosition(targetX, targetY);
                isMoving = true;
            }
        }
        // If this is a group leader, check group spread
        else if (isGroupLeader()) {
            double avgX = 0;
            double avgY = 0;
            int memberCount = groupMembers.size();
            
            if (memberCount > 0) {
                // Calculate average position of group members
                for (AnimalBase member : groupMembers) {
                    avgX += member.getCurrentX();
                    avgY += member.getCurrentY();
                }
                avgX /= memberCount;
                avgY /= memberCount;
                
                // Check if group is too spread out
                double maxSpread = 0;
                for (AnimalBase member : groupMembers) {
                    double dx = member.getCurrentX() - avgX;
                    double dy = member.getCurrentY() - avgY;
                    double spread = Math.sqrt(dx * dx + dy * dy);
                    maxSpread = Math.max(maxSpread, spread);
                }
                
                // If group is too spread out, slow down or stop
                if (maxSpread > GROUP_COHESION_RADIUS * 2) {
                    speed = speed * 0.5; // Slow down
                } else {
                    speed = shopItemModel.getSpeed(); // Reset to normal speed
                }
            }
        }
    }

    public boolean isMoving() {
        return isMoving;
    }
    
    public void setMoving(boolean moving) {
        this.isMoving = moving;
    }

    /**
     * Get the animal's age in years
     * @return The age in years
     */
    public int getAgeInYears() {
        return ageInMonths / 12;
    }

    /**
     * Get the animal's age in months
     * @return The age in months
     */
    public int getAgeInMonths() {
        return ageInMonths;
    }

    // Helper method to normalize angles to [-PI, PI]
    private double normalizeAngle(double angle) {
        while (angle > Math.PI) angle -= 2 * Math.PI;
        while (angle < -Math.PI) angle += 2 * Math.PI;
        return angle;
    }

    public boolean hasLocationChip() {
        return hasLocationChip;
    }
    
    public void setLocationChip(boolean hasLocationChip) {
        this.hasLocationChip = hasLocationChip;
    }
}
