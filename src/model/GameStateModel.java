package model;

import java.awt.Point;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.function.Consumer;
import model.animal.AnimalBase;

/**
 * GameStateModel - Manages the game state
 * This class follows the MVC pattern as the Model component
 */
public class GameStateModel {
    private int money = 160000; // Initial money set to 100000
    private int month = 1;
    private boolean isPaused = false;
    private int gameSpeed = 1;
    private List<Consumer<Integer>> moneyChangeListeners = new ArrayList<>();
    private static final int RANGER_MONTHLY_SALARY = 2000; // Monthly salary for each ranger
    private static final int ROAD_COST = 100; // Cost to build a road tile
    private MapModel mapModel;
    private TimerModel timerModel;
    
    // Win condition tracking
    private int consecutiveMonths = 0;
    private boolean hasWon = false;
    private boolean hasLost = false;
    private String difficulty;
    private List<Consumer<Boolean>> winConditionListeners = new ArrayList<>();
    private List<Consumer<Boolean>> loseConditionListeners = new ArrayList<>();
    private boolean hadAnimalsOnMap = false; // Track if animals were ever placed on the map
    
    // Win condition thresholds
    private static final int EASY_HERBIVORES = 2;
    private static final int EASY_CARNIVORES = 2;
    private static final int EASY_MONEY = 30000;
    private static final int EASY_MONTHS = 3;
    
    private static final int MEDIUM_HERBIVORES = 3;
    private static final int MEDIUM_CARNIVORES = 3;
    private static final int MEDIUM_MONEY = 50000;
    private static final int MEDIUM_MONTHS = 6;
    
    private static final int HARD_HERBIVORES = 4;
    private static final int HARD_CARNIVORES = 4;
    private static final int HARD_MONEY = 80000;
    private static final int HARD_MONTHS = 12;
    
    public GameStateModel() {
        this.isPaused = true; // Start paused
        if (timerModel != null) {
            timerModel.setPaused(true);
        }
        this.money = 160000;
        this.month = 1;
        this.gameSpeed = 1;
        this.consecutiveMonths = 0;
        this.hasWon = false;
    }
    
    public int getMoney() {
        return money;
    }
    
    /**
     * Spend money from the player's balance
     * @param amount The amount to spend
     */
    public void spendMoney(int amount) {
        if (amount > 0 && amount <= money) {
            money -= amount;
            System.out.println("Spent $" + amount + ". New balance: $" + money);
            notifyMoneyChangeListeners();
        }
    }
    
    /**
     * Add money to the player's balance
     * @param amount The amount to add
     */
    public void addMoney(int amount) {
        if (amount > 0) {
            money += amount;
            System.out.println("Added $" + amount + ". New balance: $" + money);
            notifyMoneyChangeListeners();
        }
    }
    
    public void addMoneyChangeListener(Consumer<Integer> listener) {
        moneyChangeListeners.add(listener);
        // Immediately notify the listener of the current money value
        listener.accept(money);
    }
    
    /**
     * Notify all money change listeners
     */
    private void notifyMoneyChangeListeners() {
        for (Consumer<Integer> listener : moneyChangeListeners) {
            listener.accept(money);
        }
    }
    
    public int getMonth() {
        return month;
    }
    
    /**
     * Increment the month counter
     */
    public void incrementMonth() {
        // Don't increment if game is already won or lost
        if (hasWon || hasLost) {
            return;
        }

        if (!isPaused) {
            System.out.println("\n=== Month " + month + " Update ===");
            month++;
            
            // Check lose conditions first
            if (checkLoseConditions()) {
                System.out.println("Lose conditions met! Game over!");
                hasLost = true;
                isPaused = true;
                if (timerModel != null) {
                    timerModel.setPaused(true);
                }
                notifyLoseConditionListeners(true);
                return;
            }

            // Check win conditions
            if (checkWinConditions()) {
                consecutiveMonths++;
                if (consecutiveMonths >= getRequiredMonths()) {
                    hasWon = true;
                    isPaused = true;
                    if (timerModel != null) {
                        timerModel.setPaused(true);
                    }
                    notifyWinConditionListeners(true);
                }
            } else {
                consecutiveMonths = 0;
            }

            // Pay ranger salaries
            payRangersSalaries();
        }
    }
    
    public int getRequiredMonths() {
        if (difficulty == null) {
            return EASY_MONTHS; // Default to easy if difficulty not set
        }
        
        switch (difficulty.toLowerCase()) {
            case "easy":
                return EASY_MONTHS;
            case "medium":
                return MEDIUM_MONTHS;
            case "hard":
                return HARD_MONTHS;
            default:
                return EASY_MONTHS; // Default to easy if invalid difficulty
        }
    }
    
    /**
     * Pay salaries to all rangers
     */
    private void payRangersSalaries() {
        // Get the number of rangers from MapModel
        int numRangers = mapModel.getRangerControllers().size();
        int totalSalary = numRangers * RANGER_MONTHLY_SALARY;
        
        // Pay rangers if we have enough money
        if (money >= totalSalary) {
            spendMoney(totalSalary);
        } else {
            // Not enough money - consequences?
        }
    }
    
    public boolean isPaused() {
        return isPaused;
    }
    
    public void togglePause() {
        // Don't allow unpausing if game is won or lost
        if (hasWon || hasLost) {
            return;
        }
        isPaused = !isPaused;
        if (timerModel != null) {
            timerModel.setPaused(isPaused);
        }
    }
    
    public int getGameSpeed() {
        return gameSpeed;
    }
    
    public void setGameSpeed(int speed) {
        if (speed >= 1 && speed <= 3) {
            this.gameSpeed = speed;
        }
    }

    public void setMapModel(MapModel mapModel) {
        this.mapModel = mapModel;
        // Check if there are any animals on the map
        if (mapModel != null && !mapModel.getAnimalBehaviors().isEmpty()) {
            hadAnimalsOnMap = true;
        }
    }
    
    /**
     * Get the cost to build a road
     * @return The cost of a road tile
     */
    public int getRoadCost() {
        return ROAD_COST;
    }

    public void setDifficulty(String difficulty) {
        this.difficulty = difficulty;
    }
    
    public String getDifficulty() {
        return difficulty;
    }
    
    public boolean hasWon() {
        return hasWon;
    }
    
    private boolean checkWinConditions() {
        if (mapModel == null) {
            System.out.println("Error: mapModel is null");
            return false;
        }
        
        // Count animals
        int herbivoreCount = 0;
        int carnivoreCount = 0;
        
        for (Map.Entry<Point, AnimalBase> entry : mapModel.getAnimalBehaviors().entrySet()) {
            AnimalBase animal = entry.getValue();
            if (animal instanceof model.animal.Herbivore) {
                herbivoreCount++;
            } else if (animal instanceof model.animal.Carnivore) {
                carnivoreCount++;
            }
        }
        
        // Get thresholds based on difficulty
        int requiredHerbivores;
        int requiredCarnivores;
        int requiredMoney;
        
        switch (difficulty.toLowerCase()) {
            case "easy":
                requiredHerbivores = EASY_HERBIVORES;
                requiredCarnivores = EASY_CARNIVORES;
                requiredMoney = EASY_MONEY;
                break;
            case "medium":
                requiredHerbivores = MEDIUM_HERBIVORES;
                requiredCarnivores = MEDIUM_CARNIVORES;
                requiredMoney = MEDIUM_MONEY;
                break;
            case "hard":
                requiredHerbivores = HARD_HERBIVORES;
                requiredCarnivores = HARD_CARNIVORES;
                requiredMoney = HARD_MONEY;
                break;
            default:
                System.out.println("Error: Invalid difficulty level");
                return false;
        }
        
        System.out.println("\nCurrent Status:");
        System.out.println("Herbivores: " + herbivoreCount + "/" + requiredHerbivores + " required");
        System.out.println("Carnivores: " + carnivoreCount + "/" + requiredCarnivores + " required");
        System.out.println("Money: $" + money + "/$" + requiredMoney + " required");
        
        // Check if conditions are met
        boolean conditionsMet = herbivoreCount >= requiredHerbivores &&
                              carnivoreCount >= requiredCarnivores &&
                              money >= requiredMoney;
        
        if (conditionsMet) {
            System.out.println("All win conditions are met!");
        } else {
            System.out.println("Win conditions not met.");
        }
        
        return conditionsMet;
    }

    public void setTimerModel(TimerModel timerModel) {
        this.timerModel = timerModel;
        if (timerModel != null && isPaused) {
            timerModel.setPaused(true);
        }
    }

    public TimerModel getTimerModel() {
        return timerModel;
    }

    public void addWinConditionListener(Consumer<Boolean> listener) {
        winConditionListeners.add(listener);
    }
    
    private void notifyWinConditionListeners(boolean hasWon) {
        for (Consumer<Boolean> listener : winConditionListeners) {
            listener.accept(hasWon);
        }
    }

    public void addLoseConditionListener(Consumer<Boolean> listener) {
        loseConditionListeners.add(listener);
    }

    private void notifyLoseConditionListeners(boolean hasLost) {
        for (Consumer<Boolean> listener : loseConditionListeners) {
            listener.accept(hasLost);
        }
    }

    public void setPaused(boolean paused) {
        this.isPaused = paused;
        if (timerModel != null) {
            timerModel.setPaused(paused);
        }
    }

    public boolean checkLoseConditions() {
        // Check for bankruptcy
        if (money <= 0) {
            hasLost = true;
            notifyLoseConditionListeners(true);
            return true;
        }
        
        // Only check for extinction if there were animals on the map previously
        if (mapModel != null && hadAnimalsOnMap && 
            mapModel.getAnimalBehaviors().isEmpty() && mapModel.getAnimals().isEmpty()) {
            hasLost = true;
            notifyLoseConditionListeners(true);
            return true;
        }
        
        return false;
    }

    public boolean hasLost() {
        return hasLost;
    }

    // Add public getters for win condition constants
    public static int getEasyHerbivores() { return EASY_HERBIVORES; }
    public static int getEasyCarnivores() { return EASY_CARNIVORES; }
    public static int getEasyMoney() { return EASY_MONEY; }
    public static int getEasyMonths() { return EASY_MONTHS; }

    public static int getMediumHerbivores() { return MEDIUM_HERBIVORES; }
    public static int getMediumCarnivores() { return MEDIUM_CARNIVORES; }
    public static int getMediumMoney() { return MEDIUM_MONEY; }
    public static int getMediumMonths() { return MEDIUM_MONTHS; }

    public static int getHardHerbivores() { return HARD_HERBIVORES; }
    public static int getHardCarnivores() { return HARD_CARNIVORES; }
    public static int getHardMoney() { return HARD_MONEY; }
    public static int getHardMonths() { return HARD_MONTHS; }

    public void addAnimalToMap() {
        hadAnimalsOnMap = true;
    }
} 