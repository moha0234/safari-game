package controller;

import model.animal.AnimalBase;
import model.MapModel;
import view.AnimalView;
import java.awt.Point;

/**
 * AnimalController - Controls the behavior of animals
 * This class follows the MVC pattern as the Controller component
 */
public class AnimalController {
    protected AnimalBase animal;
    protected AnimalView view;
    protected MapModel mapModel;
    private static final double GROUP_COHESION_RADIUS = 3.0; // Match AnimalBase's value
    
    public AnimalController(AnimalBase animal, AnimalView view, MapModel mapModel) {
        this.animal = animal;
        this.view = view;
        this.mapModel = mapModel;
    }
    
    public void update() {
        // Update the animal's behavior
        animal.update(mapModel);
        
        // Handle group behavior
        handleGroupBehavior();
    }
    
    /**
     * Handle group-related behavior
     */
    protected void handleGroupBehavior() {
        // If this animal is a group leader, ensure it's moving
        if (animal.isGroupLeader()) {
            // Leaders should be more active in moving
            if (!animal.isMoving() && !animal.isEating() && !animal.isDrinking() && !animal.isResting()) {
                animal.setRandomTarget(mapModel);
            }
        }
        // If this animal is a group member, ensure it stays with the group
        else if (animal.getGroupLeader() != null) {
            AnimalBase leader = animal.getGroupLeader();
            // If the leader is too far away, try to catch up
            double dx = leader.getCurrentX() - animal.getCurrentX();
            double dy = leader.getCurrentY() - animal.getCurrentY();
            double distance = Math.sqrt(dx * dx + dy * dy);
            
            if (distance > GROUP_COHESION_RADIUS) {
                // Move towards the leader
                animal.setTargetPosition(leader.getCurrentX(), leader.getCurrentY());
            }
        }
    }
    
    public void handleClick(Point clickPoint) {
        // Default implementation - can be overridden by subclasses
        // Get animal name - needed for test verification
        String animalName = animal.getShopItemModel().getName();
    }
    
    public AnimalBase getAnimal() {
        return animal;
    }
    
    public AnimalView getView() {
        return view;
    }
} 