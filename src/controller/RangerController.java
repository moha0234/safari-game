package controller;

import java.awt.Point;
import java.util.List;
import java.util.Map;
import model.MapModel;
import model.animal.AnimalBase;
import model.ranger.RangerBase;
import model.poacher.PoacherBase;
import view.ranger.RangerView;

public class RangerController {
    protected RangerBase ranger;
    protected RangerView view;
    protected MapModel mapModel;
    
    // Add missing variables
    private double targetX = -1;
    private double targetY = -1;
    private static final double MOVEMENT_THRESHOLD = 0.1;
    
    public RangerController(RangerBase ranger, RangerView view, MapModel mapModel) {
        this.ranger = ranger;
        this.view = view;
        this.mapModel = mapModel;
    }
    
    /**
     * Update the ranger's state
     */
    public void update() {
        // Update ranger's behavior
        if (ranger.isPatrolling()) {
            ranger.moveTowardsTarget();
            
            // Check for and capture nearby poachers
            ranger.captureNearbyPoachers(mapModel);
            
            // Also detect poachers within the awareness range (doesn't capture them)
            List<PoacherBase> detectedPoachers = ranger.updateNearbyPoacherDetection(mapModel);
        } else if (ranger.hasTarget()) {
            // If the ranger has a target carnivore, update the target position
            updateTargetPosition();
            if (targetX != -1 && targetY != -1) {
                // Use floating-point coordinates for smoother movement
                ranger.setTargetPosition(new Point((int)targetX, (int)targetY));
                ranger.moveTowardsTarget();
                
                // Attempt to capture the target carnivore
                ranger.captureTargetCarnivore(mapModel);
            }
        }
        
        // Update energy
        if (ranger.needsRest()) {
            ranger.rest();
        }
    }
    
    /**
     * Update the target position based on the target carnivore's position
     */
    private void updateTargetPosition() {
        if (ranger.getTargetCarnivoreId() == null) {
            targetX = -1;
            targetY = -1;
            return;
        }

        // Iterate through the animal behaviors map to find the target carnivore
        for (Map.Entry<Point, AnimalBase> entry : mapModel.getAnimalBehaviors().entrySet()) {
            AnimalBase animal = entry.getValue();
            if (animal.getShopItemModel().getId().equals(ranger.getTargetCarnivoreId())) {
                targetX = animal.getCurrentX();
                targetY = animal.getCurrentY();
                return;
            }
        }
        
        // If target not found, clear it
        ranger.clearTarget();
        targetX = -1;
        targetY = -1;
    }
    
    /**
     * Handle mouse click on the ranger
     * @param clickPoint The point where the mouse was clicked
     */
    public void handleClick(Point clickPoint) {
        // Check if click is on this ranger
        Point rangerPos = ranger.getCurrentPosition();
        if (rangerPos.x == clickPoint.x && rangerPos.y == clickPoint.y) {
            // Show ranger context menu or handle other click actions
        }
    }
    
    /**
     * Start patrolling for this ranger
     * @return true if patrol was started, false if ranger needs to rest
     */
    public boolean startPatrol() {
        return ranger.startPatrol();
    }
    
    /**
     * Stop patrolling for this ranger
     */
    public void stopPatrol() {
        ranger.stopPatrol();
    }
    
    /**
     * Make the ranger rest to recover energy
     */
    public void rest() {
        ranger.rest();
    }
    
    /**
     * Set a target carnivore for the ranger to chase
     * @param carnivoreId The ID of the target carnivore
     */
    public void setTargetCarnivore(String carnivoreId) {
        ranger.setTargetCarnivore(carnivoreId);
    }
    
    /**
     * Get the ranger model
     * @return The ranger model
     */
    public RangerBase getRanger() {
        return ranger;
    }
    
    /**
     * Get the ranger view
     * @return The ranger view
     */
    public RangerView getView() {
        return view;
    }
} 