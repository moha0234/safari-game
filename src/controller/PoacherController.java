package controller;

import java.awt.Point;
import java.util.Map;
import model.MapModel;
import model.animal.AnimalBase;
import model.poacher.PoacherBase;
import view.poacher.PoacherView;

public class PoacherController {
    protected PoacherBase poacher;
    protected PoacherView view;
    protected MapModel mapModel;
    
    public PoacherController(PoacherBase poacher, PoacherView view, MapModel mapModel) {
        this.poacher = poacher;
        this.view = view;
        this.mapModel = mapModel;
    }
    
    /**
     * Update the poacher's state
     */
    public void update() {
        // Update poacher's behavior
        poacher.moveTowardsTarget();
        
        // Check for nearby animals to hunt
        checkForPrey();
    }
    
    /**
     * Check for nearby animals that can be hunted
     */
    private void checkForPrey() {
        // Get current position
        Point currentPos = poacher.getCurrentPosition();
        
        // Check for animals within hunting range
        for (Map.Entry<Point, AnimalBase> entry : mapModel.getAnimalBehaviors().entrySet()) {
            Point animalPos = entry.getKey();
            AnimalBase animal = entry.getValue();
            
            // Calculate distance to the animal
            double dx = animalPos.x - currentPos.x;
            double dy = animalPos.y - currentPos.y;
            double distance = Math.sqrt(dx * dx + dy * dy);
            
            // If the animal is within hunting range, hunt it
            if (distance <= 3.0) { // Using a fixed value for hunting range
                // Remove the animal from the map
                mapModel.removeAnimal(animalPos.x, animalPos.y);
                
                // Set a new random target for the poacher
                poacher.setRandomTarget();
                
                // Deduct $1000 from player's money
                mapModel.getGameStateModel().spendMoney(1000);
                
                // Print a message
                
                
                // Break after hunting one animal
                break;
            }
        }
    }
    
    /**
     * Handle mouse click on the poacher
     * @param clickPoint The point where the mouse was clicked
     */
    public void handleClick(Point clickPoint) {
        // Check if click is on this poacher
        Point poacherPos = poacher.getCurrentPosition();
        if (poacherPos.x == clickPoint.x && poacherPos.y == clickPoint.y) {
            // Handle poacher click actions
            
        }
    }
    
    /**
     * Set a new random target for the poacher
     */
    public void setRandomTarget() {
        poacher.setRandomTarget();
    }
    
    /**
     * Get the poacher model
     * @return The poacher model
     */
    public PoacherBase getPoacher() {
        return poacher;
    }
    
    /**
     * Get the poacher view
     * @return The poacher view
     */
    public PoacherView getView() {
        return view;
    }
} 