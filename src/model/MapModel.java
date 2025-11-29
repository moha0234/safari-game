package model;

import controller.AnimalController;
import controller.CarnivoreController;
import controller.HerbivoreController;
import controller.PoacherController;
import controller.RangerController;
import controller.RoadController;
import java.awt.Point;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.Timer;
import java.util.TimerTask;
import model.animal.AnimalBase;
import model.animal.Carnivore;
import model.animal.Herbivore;
import model.poacher.PoacherBase;
import model.ranger.RangerBase;
import view.AnimalView;
import view.CarnivoreView;
import view.GameButtonsView;
import view.HerbivoreView;
import view.poacher.PoacherView;
import view.ranger.RangerView;
import java.util.stream.Collectors;

public class MapModel {
    public enum TileType {GRASS,TREE,BUSH,POND,GRASS_FOOD,START,EXIT,ROAD}

    private static final int GRID_SIZE = 20; // Changed to 20 for a 20x20 map
    private static final int NUM_POACHERS = 0;
    private static final double POACHER_DETECTION_RANGE = 8.0; // Increased for larger map
    private static final double POACHER_HUNT_RANGE = 5.0; // Increased for larger map
    private static final int POACHER_CAPTURE_REWARD = 1000;
    private static final int POACHER_HUNT_REWARD = 500;
    private static final int PREDATOR_HUNT_REWARD = 800;
    private static final double OBSTACLE_DETECTION_RADIUS = 5.0; // Increased for larger map
    private static final double OBSTACLE_AVOIDANCE_STRENGTH = 0.5;
    private static final int RANGER_PATROL_RADIUS = 15; // Increased for larger map
    private static final int LEADER_CHANGE_INTERVAL = 5000; // Change leader every 5 seconds

    private TileType[][] map;
    private Map<Point, ShopItemModel> animals;
    private Map<Point, AnimalBase> animalBehaviors;
    private Map<Point, RangerBase> rangers;
    private List<PoacherBase> poachers;
    private Map<Point, RangerController> rangerControllers;
    private Map<Point, PoacherController> poacherControllers;
    private Map<Point, DroneModel> droneModels = new HashMap<>();
    private Map<Point, ChargerModel> chargerModels = new HashMap<>();
    private Random random;
    private Map<Point, AnimalView> animalViews;
    private Map<Point, AnimalController> animalControllers;
    private GameStateModel gameStateModel;

    // Timer for animal movement updates
    private Timer movementTimer;
    private static final int MOVEMENT_UPDATE_INTERVAL = 50; // 50ms = 20 updates per second

    // Obstacle avoidance parameters
    private static final double COLLISION_THRESHOLD = 0.5; // Minimum distance to keep from obstacles

    // Reference to GameButtonsView for UI updates
    private GameButtonsView gameButtonsView;

    private final RoadController roadController;

    private Map<Point, RangerView> rangerViews = new HashMap<>();

    private Map<String, AnimalBase> speciesLeaders; // Track first animal of each species as leader
    private long lastLeaderChangeTime = 0;

    public MapModel(GameStateModel gameStateModel, GameButtonsView gameButtonsView) {
        this.gameStateModel = gameStateModel;
        this.gameButtonsView = gameButtonsView;
        this.map = new TileType[GRID_SIZE][GRID_SIZE];
        this.animals = Collections.synchronizedMap(new HashMap<>());
        this.animalBehaviors = Collections.synchronizedMap(new HashMap<>());
        this.rangers = Collections.synchronizedMap(new HashMap<>());
        this.poachers = Collections.synchronizedList(new ArrayList<>());
        this.rangerControllers = Collections.synchronizedMap(new HashMap<>());
        this.poacherControllers = Collections.synchronizedMap(new HashMap<>());
        this.random = new Random();
        this.animalViews = Collections.synchronizedMap(new HashMap<>());
        this.animalControllers = Collections.synchronizedMap(new HashMap<>());
        this.speciesLeaders = Collections.synchronizedMap(new HashMap<>());
        this.roadController = new RoadController(this);
        
        initializeMap();
        initializePoachers();

        // Start the movement timer
        movementTimer = new Timer(true);
        movementTimer.scheduleAtFixedRate(new TimerTask() {
            @Override
            public void run() {
                if (!gameStateModel.isPaused()) {
                    try {
                        updateAnimals();
                        // Update rangers and poachers through their controllers
                        for (RangerController controller : rangerControllers.values()) {
                            controller.update();
                        }
                        for (PoacherController controller : poacherControllers.values()) {
                            controller.update();
                        }
                    } catch (Exception e) {
                        System.err.println("Error in movement update: " + e.getMessage());
                        e.printStackTrace();
                    }
                }
            }
        }, 0, MOVEMENT_UPDATE_INTERVAL);
    }

    private void initializeMap() {
        map = new TileType[GRID_SIZE][GRID_SIZE];

        // Initialize the map with grass
        for (int x = 0; x < GRID_SIZE; x++) {
            for (int y = 0; y < GRID_SIZE; y++) {
                map[x][y] = TileType.GRASS;
            }
        }

        // Place entrance (2 tiles wide) at the center of the left edge
        int centerY = GRID_SIZE / 2;
        map[0][centerY - 1] = TileType.START;
        map[0][centerY] = TileType.START;

        // Place exit (2 tiles wide) at the center of the right edge
        map[GRID_SIZE - 1][centerY - 1] = TileType.EXIT;
        map[GRID_SIZE - 1][centerY] = TileType.EXIT;

        // Place random tiles
        placeRandomTiles(TileType.TREE, 8);
        placeRandomTiles(TileType.BUSH, 8);
        placeRandomTiles(TileType.POND, 2);
        placeRandomTiles(TileType.GRASS_FOOD, 12);
    }

    private void placeRandomTiles(TileType type, int count) {
        int placed = 0;
        while (placed < count) {
            int x = random.nextInt(GRID_SIZE);
            int y = random.nextInt(GRID_SIZE);

            // Only place if the tile is currently grass
            if (map[x][y] == TileType.GRASS) {
                map[x][y] = type;
                placed++;
            }
        }
    }

    public TileType getTileAt(int x, int y) {
        if (x >= 0 && x < GRID_SIZE && y >= 0 && y < GRID_SIZE) {
            return map[x][y];
        }
        return null;
    }

    public void setTileAt(int x, int y, TileType type) {
        if (x >= 0 && x < GRID_SIZE && y >= 0 && y < GRID_SIZE) {
            map[x][y] = type;
        }
    }

    public int getGridSize() {
        return GRID_SIZE;
    }

    public int getHeight() {
        return GRID_SIZE;
    }

    public int getWidth() {
        return GRID_SIZE;
    }

    public void regenerateMap() {
        initializeMap();
    }

    /**
     * Place an animal on the map
     * @param x The x coordinate
     * @param y The y coordinate
     * @param animal The animal to place
     */
    public void placeAnimal(int x, int y, ShopItemModel animal) {
        // Check if the position is valid
        if (x < 0 || x >= GRID_SIZE || y < 0 || y >= GRID_SIZE) {
            return;
        }
        
        // Check if there's already an animal at this position
        Point position = new Point(x, y);
        if (animals.containsKey(position)) {
            return;
        }
        
        // Create the animal behavior based on its type
        AnimalBase animalBehavior;
        AnimalView animalView;
        AnimalController animalController;
        
        if (isCarnivore(animal)) {
            animalBehavior = new Carnivore(animal);
            CarnivoreView carnivoreView = new CarnivoreView();
            animalController = new CarnivoreController((Carnivore) animalBehavior, carnivoreView, this);
            animalView = carnivoreView;
        } else {
            animalBehavior = new Herbivore(animal);
            HerbivoreView herbivoreView = new HerbivoreView();
            animalController = new HerbivoreController((Herbivore) animalBehavior, herbivoreView, this);
            animalView = herbivoreView;
        }
        
        // Set the animal's position
        animal.setCurrentPosition(x, y);
        animal.setTargetPosition(x, y);
        animalBehavior.setCurrentPosition(x, y);
        
        // Set the placement month BEFORE updating
        animalBehavior.setPlacementMonth(gameStateModel.getMonth());
        
        // Update the animal with the map model
        animalBehavior.update(this);
        
        // Now set the target position
        animalBehavior.setTargetPosition(x, y);
        
        // Check if this is the first animal of its species
        String species = animal.getName();
        synchronized(speciesLeaders) {
            if (!speciesLeaders.containsKey(species)) {
                // This is the first animal of its species, make it a leader
                speciesLeaders.put(species, animalBehavior);
                // Initialize as a leader by joining its own group
                animalBehavior.joinGroup(animalBehavior);
            } else {
                // This is not the first animal, make it follow the leader
                AnimalBase leader = speciesLeaders.get(species);
                if (leader != null) {
                    animalBehavior.joinGroup(leader);
                    
                    // Find a valid position near the leader
                    Point leaderPos = new Point((int)Math.round(leader.getCurrentX()), 
                                             (int)Math.round(leader.getCurrentY()));
                    Point validPos = findValidPositionNearby(leaderPos.x, leaderPos.y);
                    
                    if (validPos != null) {
                        // Update positions to the valid position
                        animal.setCurrentPosition(validPos.x, validPos.y);
                        animal.setTargetPosition(validPos.x, validPos.y);
                        animalBehavior.setCurrentPosition(validPos.x, validPos.y);
                        animalBehavior.setTargetPosition(validPos.x, validPos.y);
                        position = validPos;
                    }
                }
            }
        }
        
        // Add the animal to the map
        synchronized(animals) { animals.put(position, animal); }
        synchronized(animalBehaviors) { animalBehaviors.put(position, animalBehavior); }
        synchronized(animalControllers) { animalControllers.put(position, animalController); }
        synchronized(animalViews) { animalViews.put(position, animalView); }
        
        // Notify GameStateModel that an animal has been added
        gameStateModel.addAnimalToMap();
    }

    /**
     * Find nearby group members of the same species
     * @param x The x coordinate
     * @param y The y coordinate
     * @param animalClass The class of the animal
     * @param species The species of the animal (from ShopItemModel)
     * @return List of nearby group members
     */
    public List<AnimalBase> findNearbyGroupMembers(int x, int y, Class<? extends AnimalBase> animalClass, String species) {
        List<AnimalBase> nearbyMembers = new ArrayList<>();
        
        for (Map.Entry<Point, AnimalBase> entry : animalBehaviors.entrySet()) {
            AnimalBase animal = entry.getValue();
            if (animal.getClass().equals(animalClass) && 
                animal.getGroupLeader() == null &&
                animal.getShopItemModel().getName().equals(species)) {
                Point pos = entry.getKey();
                double distance = Math.sqrt(Math.pow(pos.x - x, 2) + Math.pow(pos.y - y, 2));
                if (distance <= 5) { // Look for members within 5 tiles
                    nearbyMembers.add(animal);
                }
            }
        }
        
        return nearbyMembers;
    }

    /**
     * Find a nearby group leader of the same species
     * @param x The x coordinate
     * @param y The y coordinate
     * @param animalClass The class of the animal
     * @param species The species of the animal (from ShopItemModel)
     * @return The nearest group leader, or null if none found
     */
    public AnimalBase findNearbyGroupLeader(int x, int y, Class<? extends AnimalBase> animalClass, String species) {
        AnimalBase nearestLeader = null;
        double minDistance = Double.MAX_VALUE;
        
        for (Map.Entry<Point, AnimalBase> entry : animalBehaviors.entrySet()) {
            AnimalBase animal = entry.getValue();
            if (animal.getClass().equals(animalClass) && 
                animal.isGroupLeader() &&
                animal.getShopItemModel().getName().equals(species)) {
                Point pos = entry.getKey();
                double distance = Math.sqrt(Math.pow(pos.x - x, 2) + Math.pow(pos.y - y, 2));
                if (distance < minDistance && distance <= 5) { // Look for leaders within 5 tiles
                    minDistance = distance;
                    nearestLeader = animal;
                }
            }
        }
        
        return nearestLeader;
    }

    /**
     * Remove an animal from the map
     * @param x The x coordinate
     * @param y The y coordinate
     */
    public void removeAnimal(int x, int y) {
        Point position = new Point(x, y);
        AnimalBase animalBehavior = animalBehaviors.get(position);
        
        if (animalBehavior != null) {
            String species = animalBehavior.getShopItemModel().getName();
            
            // If this animal is a group leader, select a new leader from its group
            if (animalBehavior.isGroupLeader()) {
                // Create a defensive copy of group members to avoid concurrent modification
                List<AnimalBase> groupMembers;
                synchronized(animalBehavior) {
                    groupMembers = new ArrayList<>(animalBehavior.getGroupMembers());
                }
                
                if (!groupMembers.isEmpty()) {
                    // Filter group members to only those 3 years or younger
                    List<AnimalBase> eligibleLeaders = groupMembers.stream()
                        .filter(animal -> animal.getAgeInYears() <= 3)
                        .collect(Collectors.toList());
                    
                    AnimalBase newLeader;
                    // If we have eligible leaders, select from them
                    if (!eligibleLeaders.isEmpty()) {
                        newLeader = eligibleLeaders.get(random.nextInt(eligibleLeaders.size()));
                    } else {
                        // If no eligible leaders, select from all group members
                        newLeader = groupMembers.get(random.nextInt(groupMembers.size()));
                    }
                    
                    // Update the species leader map
                    synchronized(speciesLeaders) {
                        speciesLeaders.put(species, newLeader);
                    }
                    
                    // Make the new leader its own leader
                    newLeader.joinGroup(newLeader);
                    
                    // Update all other group members to follow the new leader
                    for (AnimalBase member : groupMembers) {
                        if (member != newLeader) {
                            member.joinGroup(newLeader);
                        }
                    }
                    
                    // Update the new leader's position in the maps
                    Point newLeaderPos = new Point((int)Math.round(newLeader.getCurrentX()), 
                                                 (int)Math.round(newLeader.getCurrentY()));
                    synchronized(animals) {
                        ShopItemModel animal = animals.get(newLeaderPos);
                        if (animal != null) {
                            animal.setCurrentPosition(newLeaderPos.x, newLeaderPos.y);
                        }
                    }
                }
            }
            // If this animal is a group member, remove it from its group
            else if (animalBehavior.getGroupLeader() != null) {
                AnimalBase leader = animalBehavior.getGroupLeader();
                synchronized(leader) {
                    leader.getGroupMembers().remove(animalBehavior);
                    
                    // If this was the last group member, make the leader its own leader
                    if (leader.getGroupMembers().isEmpty()) {
                        leader.joinGroup(leader);
                    }
                }
            }
            
            // If this animal was the species leader, select a new leader
            synchronized(speciesLeaders) {
                if (speciesLeaders.get(species) == animalBehavior) {
                    // Find another animal of the same species to be the new leader
                    for (Map.Entry<Point, AnimalBase> entry : animalBehaviors.entrySet()) {
                        AnimalBase animal = entry.getValue();
                        if (animal != animalBehavior && 
                            animal.getShopItemModel().getName().equals(species)) {
                            speciesLeaders.put(species, animal);
                            break;
                        }
                    }
                    
                    // If no other animals of this species, remove from species leaders
                    if (speciesLeaders.get(species) == animalBehavior) {
                        speciesLeaders.remove(species);
                    }
                }
            }
        }
        
        // Remove the animal from all maps
        animals.remove(position);
        animalBehaviors.remove(position);
        animalControllers.remove(position);
        animalViews.remove(position);
    }

    /**
     * Check if an animal is a carnivore
     * @param animal The animal to check
     * @return true if the animal is a carnivore
     */
    public boolean isCarnivore(ShopItemModel animal) {
        // Check if the animal's category is "Carnivore"
        return animal.getCategory().equals("Carnivore");
    }

    /**
     * Update all animals on the map
     */
    public void updateAnimals() {
        // Create a copy of the entries to avoid concurrent modification
        Map<Point, AnimalBase> animalBehaviorsCopy;
        synchronized(animalBehaviors) {
            animalBehaviorsCopy = new HashMap<>(animalBehaviors);
        }
        
        for (Map.Entry<Point, AnimalBase> entry : animalBehaviorsCopy.entrySet()) {
            Point oldPosition = entry.getKey();
            AnimalBase animalBehavior = entry.getValue();
            
            // Skip if the animal is not in the map anymore
            synchronized(animals) {
                if (!animals.containsKey(oldPosition)) {
                    continue;
                }
            }
        
            // Update the animal's behavior
            animalBehavior.update(this);
            
            // Skip if the animal was removed during the update
            synchronized(animals) {
                if (!animals.containsKey(oldPosition)) {
                    continue;
                }
            }
            
            // Get the new position
            double newX = animalBehavior.getCurrentX();
            double newY = animalBehavior.getCurrentY();
            Point newPosition = new Point((int)Math.round(newX), (int)Math.round(newY));
            
            // Skip position update if the animal hasn't moved
            if (newPosition.equals(oldPosition)) {
                continue;
            }
        
            // Check if the new position is valid
            if (newX < 0 || newX >= GRID_SIZE || newY < 0 || newY >= GRID_SIZE) {
                // Find a valid position nearby and set a new target
                Point validPosition = findValidPositionNearby(oldPosition.x, oldPosition.y);
                if (validPosition != null) {
                    newPosition = validPosition;
                    animalBehavior.setCurrentPosition(validPosition.x, validPosition.y);
                    animalBehavior.setRandomTarget(this);
                }
                continue;
            }
            
            // Check if there's already an animal at the new position
            synchronized(animals) {
                if (animals.containsKey(newPosition)) {
                    // Let the animal's updatePosition method handle the collision
                    // by moving sideways
                    continue;
                }
            }
            
            // Update the animal's position in all maps
            synchronized(animals) {
                ShopItemModel animal = animals.remove(oldPosition);
                if (animal != null) {
                    animals.put(newPosition, animal);
                    animal.setCurrentPosition(newPosition.x, newPosition.y);
                }
            }
            
            synchronized(animalBehaviors) {
                animalBehaviors.remove(oldPosition);
                animalBehaviors.put(newPosition, animalBehavior);
            }
            
            synchronized(animalControllers) {
                AnimalController controller = animalControllers.remove(oldPosition);
                if (controller != null) {
                    animalControllers.put(newPosition, controller);
                }
            }
            
            synchronized(animalViews) {
                AnimalView view = animalViews.remove(oldPosition);
                if (view != null) {
                    animalViews.put(newPosition, view);
                }
            }
            
            // Update group leader if this animal is a leader
            String species = animalBehavior.getShopItemModel().getName();
            synchronized(speciesLeaders) {
                if (speciesLeaders.get(species) == animalBehavior) {
                    speciesLeaders.put(species, animalBehavior);
                }
            }
        }
    }

    /**
     * Find a valid position nearby the given coordinates
     * @param x The x coordinate
     * @param y The y coordinate
     * @return A valid position or null if none found
     */
    private Point findValidPositionNearby(int x, int y) {
        // Check in expanding squares around the target position
        for (int radius = 1; radius <= 5; radius++) {
            // Check each position in the square
            for (int dx = -radius; dx <= radius; dx++) {
                for (int dy = -radius; dy <= radius; dy++) {
                    int newX = x + dx;
                    int newY = y + dy;

                    // Skip if out of bounds
                    if (newX < 0 || newX >= GRID_SIZE || newY < 0 || newY >= GRID_SIZE) {
                        continue;
                    }

                    // Check if this position is valid
                    if (!isObstacle(newX, newY)) {
                        return new Point(newX, newY);
                    }
                }
            }
        }
        return null;
    }

    private void setRandomTargetForAnimal(ShopItemModel animal) {
        // Get current position
        int currentX = (int) Math.round(animal.getCurrentX());
        int currentY = (int) Math.round(animal.getCurrentY());

        // Get the animal behavior to check if it's a leader
        AnimalBase animalBehavior = getAnimalBehavior(animal);
        if (animalBehavior == null) return;

        if (animalBehavior.isGroupLeader()) {
            // For leaders, always move in a random direction
            double angle = random.nextDouble() * 2 * Math.PI;
            int radius = random.nextInt(3) + 1; // Move 1-3 tiles
            
            int targetX = currentX + (int)(radius * Math.cos(angle));
            int targetY = currentY + (int)(radius * Math.sin(angle));
            
            // Ensure the target is within bounds
            targetX = Math.max(0, Math.min(targetX, GRID_SIZE - 1));
            targetY = Math.max(0, Math.min(targetY, GRID_SIZE - 1));
            
            // If the target is the same as current position, try again with a different angle
            if (targetX == currentX && targetY == currentY) {
                angle = (angle + Math.PI) % (2 * Math.PI);
                targetX = currentX + (int)(radius * Math.cos(angle));
                targetY = currentY + (int)(radius * Math.sin(angle));
                targetX = Math.max(0, Math.min(targetX, GRID_SIZE - 1));
                targetY = Math.max(0, Math.min(targetY, GRID_SIZE - 1));
            }
            
            animal.setTargetPosition(targetX, targetY);
            animalBehavior.setTargetPosition(targetX, targetY);
            animalBehavior.setMoving(true);
        } else {
            // For non-leaders, follow their leader or move randomly
            if (animalBehavior.getGroupLeader() != null) {
                // Follow the leader
                AnimalBase leader = animalBehavior.getGroupLeader();
                int leaderX = (int) Math.round(leader.getCurrentX());
                int leaderY = (int) Math.round(leader.getCurrentY());
                
                // Calculate direction to leader with some randomness
                double angle = Math.atan2(leaderY - currentY, leaderX - currentX);
                angle += (random.nextDouble() - 0.5) * Math.PI / 4; // Add some randomness to the angle
                
                int radius = random.nextInt(2) + 1; // Stay closer to leader
                int targetX = currentX + (int)(radius * Math.cos(angle));
                int targetY = currentY + (int)(radius * Math.sin(angle));
                
                // Ensure the target is within bounds
        targetX = Math.max(0, Math.min(targetX, GRID_SIZE - 1));
        targetY = Math.max(0, Math.min(targetY, GRID_SIZE - 1));

                // If the target is the same as current position, try again with a different angle
                if (targetX == currentX && targetY == currentY) {
                    angle = (angle + Math.PI) % (2 * Math.PI);
                    targetX = currentX + (int)(radius * Math.cos(angle));
                    targetY = currentY + (int)(radius * Math.sin(angle));
                    targetX = Math.max(0, Math.min(targetX, GRID_SIZE - 1));
                    targetY = Math.max(0, Math.min(targetY, GRID_SIZE - 1));
                }
                
                    animal.setTargetPosition(targetX, targetY);
                animalBehavior.setTargetPosition(targetX, targetY);
                animalBehavior.setMoving(true);
            } else {
                // Move randomly if no leader
            double angle = random.nextDouble() * 2 * Math.PI;
                int radius = random.nextInt(2) + 1;
            
            int targetX = currentX + (int)(radius * Math.cos(angle));
            int targetY = currentY + (int)(radius * Math.sin(angle));
            
            // Ensure the target is within bounds
            targetX = Math.max(0, Math.min(targetX, GRID_SIZE - 1));
            targetY = Math.max(0, Math.min(targetY, GRID_SIZE - 1));
            
                // If the target is the same as current position, try again with a different angle
                if (targetX == currentX && targetY == currentY) {
                    angle = (angle + Math.PI) % (2 * Math.PI);
                    targetX = currentX + (int)(radius * Math.cos(angle));
                    targetY = currentY + (int)(radius * Math.sin(angle));
                    targetX = Math.max(0, Math.min(targetX, GRID_SIZE - 1));
                    targetY = Math.max(0, Math.min(targetY, GRID_SIZE - 1));
                }
                
                            animal.setTargetPosition(targetX, targetY);
                animalBehavior.setTargetPosition(targetX, targetY);
                animalBehavior.setMoving(true);
                }
            }
    }

    private boolean isObstacle(int x, int y) {
        // Check if the tile is an obstacle
        TileType tileType = getTileAt(x, y);
        if (tileType != TileType.GRASS && tileType != TileType.GRASS_FOOD) {
            return true;
        }

        // Check if there's another animal at this position
        if (getAnimalAt(x, y) != null) {
            return true;
        }

        return false;
    }

    /**
     * Place a ranger on the map
     * @param x The x coordinate
     * @param y The y coordinate
     * @param name The name of the ranger
     * @return The created ranger
     */
    public RangerBase placeRanger(int x, int y, String name) {
        Point position = new Point(x, y);
        // Create a ranger with a descriptive name based on the ID
        String rangerName = "Ranger " + name;
        RangerBase ranger = new RangerBase(rangerName, x, y, RANGER_PATROL_RADIUS, this);
        RangerView view = new RangerView();
        RangerController controller = new RangerController(ranger, view, this);

        rangers.put(position, ranger);
        rangerControllers.put(position, controller);
        rangerViews.put(position, view);
        return ranger;
    }

    /**
     * Get the list of rangers
     * @return The list of rangers
     */
    public List<RangerBase> getRangers() {
        return new ArrayList<>(rangers.values());
    }

    /**
     * Initialize poachers on the map
     */
    private void initializePoachers() {
        for (int i = 0; i < NUM_POACHERS; i++) {
            Point pos = findValidPositionForPoacher();
            if (pos != null) {
                PoacherBase poacher = new PoacherBase(pos.x, pos.y, this);
                PoacherView view = new PoacherView();
                PoacherController controller = new PoacherController(poacher, view, this);

                poachers.add(poacher);
                poacherControllers.put(pos, controller);
            }
        }
    }

    /**
     * Find a valid position for a poacher
     * @return A valid position or null if none found
     */
    private Point findValidPositionForPoacher() {
        int maxAttempts = 100;
        int attempts = 0;

        while (attempts < maxAttempts) {
            int x = random.nextInt(GRID_SIZE);
            int y = random.nextInt(GRID_SIZE);

            // Only place if the position is valid (grass or grass food)
            if (map[x][y] == TileType.GRASS || map[x][y] == TileType.GRASS_FOOD) {
                // Check if position is not occupied by other entities
                Point pos = new Point(x, y);
                if (!rangers.containsKey(pos) && !animals.containsKey(pos)) {
                    return pos;
                }
            }
            attempts++;
        }
        return null;
    }

    public List<PoacherBase> getPoachers() {
        return new ArrayList<>(poachers);
    }

    public Map<Point, AnimalView> getAnimalViews() {
        return Collections.unmodifiableMap(animalViews);
    }

    public Map<Point, AnimalController> getAnimalControllers() {
        return Collections.unmodifiableMap(animalControllers);
    }

    public Map<Point, AnimalBase> getAnimalBehaviors() {
        return Collections.unmodifiableMap(animalBehaviors);
    }

    public GameStateModel getGameStateModel() {
        return gameStateModel;
    }

    /**
     * Removes a carnivore from the map when captured by a ranger
     * @param carnivoreId The ID of the carnivore to remove
     * @return true if the carnivore was found and removed, false otherwise
     */
    public boolean removeCarnivore(String carnivoreId) {
        for (int i = 0; i < animalBehaviors.size(); i++) {
            AnimalBase behavior = animalBehaviors.get(i);
            if (behavior instanceof Carnivore && 
                behavior.getShopItemModel().getId().equals(carnivoreId)) {
                animalBehaviors.remove(i);
                return true;
            }
        }
        return false;
    }

    public boolean isRoadAt(int x, int y) {
        if (x < 0 || x >= GRID_SIZE || y < 0 || y >= GRID_SIZE) {
            return false;
        }
        return map[x][y] == TileType.ROAD;
    }

    public RoadController getRoadController() {
        return roadController;
    }

    /**
     * Remove a ranger from the map
     * @param x The x coordinate
     * @param y The y coordinate
     */
    public void removeRanger(int x, int y) {
        Point position = new Point(x, y);
        RangerController controller = rangerControllers.get(position);
        if (controller != null) {
            // Remove the ranger from the controllers map
            rangerControllers.remove(position);
            // Clear any references to this ranger
            controller.getRanger().clearTarget();
        }
    }

    /**
     * Remove a poacher from the map
     * @param poacher The poacher to remove
     * @return true if the poacher was removed, false otherwise
     */
    public boolean removePoacher(PoacherBase poacher) {
        if (poacher == null) {
            return false;
        }
        
        // Find the poacher's position
        Point position = poacher.getCurrentPosition();
        
        // Remove the poacher from the list
        boolean removed = poachers.remove(poacher);
        
        // Remove the poacher's controller
        if (removed) {
            poacherControllers.remove(position);
            
            // Add reward to the game state
            gameStateModel.addMoney(POACHER_CAPTURE_REWARD);
            
            
        }
        
        return removed;
    }

    public Map<Point, RangerController> getRangerControllers() {
        return rangerControllers;
    }

    public Map<Point, DroneModel> getDroneModels() {
        return droneModels;
    }

    public Map<Point, ChargerModel> getChargerModels() {
        return chargerModels;
    }

    /**
     * Get the animal at the specified position
     * @param x The x coordinate
     * @param y The y coordinate
     * @return The animal at the position, or null if none exists
     */
    public ShopItemModel getAnimalAt(int x, int y) {
        return animals.get(new Point(x, y));
    }

    /**
     * Get all animals on the map
     * @return Map of positions to animals
     */
    public Map<Point, ShopItemModel> getAnimals() {
        return animals;
    }

    /**
     * Get the animal behavior for a given animal
     * @param animal The animal to get the behavior for
     * @return The animal behavior, or null if not found
     */
    public AnimalBase getAnimalBehavior(ShopItemModel animal) {
        // Create a copy of the entries to avoid concurrent modification
        List<Map.Entry<Point, ShopItemModel>> entries;
        synchronized(animals) {
            entries = new ArrayList<>(animals.entrySet());
        }
        
        // Find the animal in the animals map
        for (Map.Entry<Point, ShopItemModel> entry : entries) {
            if (entry.getValue() == animal) {
                // Return the corresponding animal behavior
                synchronized(animalBehaviors) {
                return animalBehaviors.get(entry.getKey());
                }
            }
        }
        return null;
    }

    private double[] calculateObstacleAvoidanceVector(ShopItemModel animal) {
        double[] avoidanceVector = new double[2]; // [x, y]
        double currentX = animal.getCurrentX();
        double currentY = animal.getCurrentY();

        // Check for obstacles in a radius around the animal
        for (int dx = -(int)OBSTACLE_DETECTION_RADIUS; dx <= OBSTACLE_DETECTION_RADIUS; dx++) {
            for (int dy = -(int)OBSTACLE_DETECTION_RADIUS; dy <= OBSTACLE_DETECTION_RADIUS; dy++) {
                int checkX = (int) Math.round(currentX + dx);
                int checkY = (int) Math.round(currentY + dy);

                // Skip if out of bounds
                if (checkX < 0 || checkX >= GRID_SIZE || checkY < 0 || checkY >= GRID_SIZE) {
                    continue;
                }

                // Calculate distance to the obstacle
                double distance = Math.sqrt(dx * dx + dy * dy);
                if (distance == 0) continue; // Skip the animal's own position

                // Check if there's an obstacle at this position
                boolean isObstacle = false;

                // Check for terrain obstacles (ponds, trees, bushes)
                TileType tileType = getTileAt(checkX, checkY);
                if (tileType != TileType.GRASS && tileType != TileType.GRASS_FOOD) {
                    isObstacle = true;
                }

                // Check for other animals
                if (getAnimalAt(checkX, checkY) != null && getAnimalAt(checkX, checkY) != animal) {
                    isObstacle = true;
                }

                // If there's an obstacle, add to the avoidance vector
                if (isObstacle) {
                    // The avoidance vector points away from the obstacle
                    // The strength is inversely proportional to the distance
                    double strength = OBSTACLE_AVOIDANCE_STRENGTH / (distance * distance);
                    avoidanceVector[0] -= (dx / distance) * strength;
                    avoidanceVector[1] -= (dy / distance) * strength;
                }
            }
        }

        return avoidanceVector;
    }

    private void applyObstacleAvoidance(ShopItemModel animal, double[] avoidanceVector) {
        // Get the current target
        double targetX = animal.getTargetX();
        double targetY = animal.getTargetY();

        // Get the current position
        double currentX = animal.getCurrentX();
        double currentY = animal.getCurrentY();

        // Calculate the direction vector to the target
        double dx = targetX - currentX;
        double dy = targetY - currentY;
        double distance = Math.sqrt(dx * dx + dy * dy);

        // If the distance is very small, don't apply avoidance
        if (distance < 0.1) {
            return;
        }

        // Normalize the direction vector
        dx /= distance;
        dy /= distance;

        // Apply the avoidance vector to the direction
        dx += avoidanceVector[0];
        dy += avoidanceVector[1];

        // Normalize the new direction vector
        double newDistance = Math.sqrt(dx * dx + dy * dy);
        if (newDistance > 0) {
            dx /= newDistance;
            dy /= newDistance;
        }

        // Calculate the new target position
        double newTargetX = currentX + dx * distance;
        double newTargetY = currentY + dy * distance;

        // Make sure the target stays within bounds
        newTargetX = Math.max(0, Math.min(newTargetX, GRID_SIZE - 1));
        newTargetY = Math.max(0, Math.min(newTargetY, GRID_SIZE - 1));

        // Set the new target
        animal.setTargetPosition(newTargetX, newTargetY);
    }

    /**
     * Randomly change some group leaders
     */
    private void changeRandomLeaders() {
        // Group animals by species
        Map<String, List<AnimalBase>> speciesGroups = new HashMap<>();
        
        // First, collect all animals by species
        for (AnimalBase animal : animalBehaviors.values()) {
            String species = animal.getShopItemModel().getName();
            speciesGroups.computeIfAbsent(species, k -> new ArrayList<>()).add(animal);
        }
        
        // For each species, randomly select a new leader
        for (Map.Entry<String, List<AnimalBase>> entry : speciesGroups.entrySet()) {
            String species = entry.getKey();
            List<AnimalBase> animals = entry.getValue();
            
            if (animals.size() > 1) { // Only change if there's more than one animal
                // Filter animals to only those 3 years or younger
                List<AnimalBase> eligibleLeaders = animals.stream()
                    .filter(animal -> animal.getAgeInYears() <= 3)
                    .collect(Collectors.toList());
                
                // If we have eligible leaders, select from them
                if (!eligibleLeaders.isEmpty()) {
                    // Randomly select a new leader from eligible animals
                    AnimalBase newLeader = eligibleLeaders.get(random.nextInt(eligibleLeaders.size()));
                    
                    // Update the species leader
                    synchronized(speciesLeaders) {
                        speciesLeaders.put(species, newLeader);
                    }
                    
                    // Make the new leader its own leader
                    newLeader.joinGroup(newLeader);
                    
                    // Make all other animals follow the new leader
                    for (AnimalBase animal : animals) {
                        if (animal != newLeader) {
                            animal.joinGroup(newLeader);
                        }
                    }
                }
            }
        }
    }
} 