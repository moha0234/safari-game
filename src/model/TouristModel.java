package model;

/**
 * TouristModel - Represents a tourist visiting the safari
 */
public class TouristModel {
    private static final int BASE_SATISFACTION = 50; // Base satisfaction level
    private static final int MAX_SATISFACTION = 100; // Maximum satisfaction
    private static final double ANIMAL_SATISFACTION_BOOST = 5; // Satisfaction boost per animal sighting
    private static final double ROAD_LENGTH_PENALTY = 0.5; // Penalty per road tile
    
    private int satisfaction; // Tourist's satisfaction level (0-100)
    private String name; // Tourist's name
    
    /**
     * Constructor for TouristModel
     * @param name The tourist's name
     */
    public TouristModel(String name) {
        this.name = name;
        this.satisfaction = BASE_SATISFACTION;
    }
    
    /**
     * Calculate the tourist's satisfaction based on animals and road length
     * @param animalCount Number of animals on the map
     * @param roadLength Length of the safari tour route
     */
    public void calculateSatisfaction(int animalCount, int roadLength) {
        // Calculate satisfaction based on animal count and road length
        int animalSatisfaction = (int)(animalCount * ANIMAL_SATISFACTION_BOOST);
        int roadPenalty = (int)(roadLength * ROAD_LENGTH_PENALTY);
        
        // Update satisfaction
        satisfaction = BASE_SATISFACTION + animalSatisfaction - roadPenalty;
        
        // Ensure satisfaction stays within bounds
        if (satisfaction > MAX_SATISFACTION) {
            satisfaction = MAX_SATISFACTION;
        } else if (satisfaction < 0) {
            satisfaction = 0;
        }
    }
    
    /**
     * Calculate the payment amount based on satisfaction
     * @return The amount the tourist pays
     */
    public int calculatePayment() {
        // Base payment is $100, which increases with satisfaction
        return 100 + (satisfaction * 5);
    }
    
    /**
     * Get the tourist's satisfaction level
     * @return Satisfaction level (0-100)
     */
    public int getSatisfaction() {
        return satisfaction;
    }
    
    /**
     * Get the tourist's name
     * @return The tourist's name
     */
    public String getName() {
        return name;
    }
} 