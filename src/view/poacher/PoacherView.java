package view.poacher;

import controller.RangerController;
import java.awt.Graphics2D;
import java.awt.Image;
import java.awt.Point;
import java.io.File;
import java.util.Map;
import javax.imageio.ImageIO;
import model.MapModel;
import model.poacher.PoacherBase;
import model.DroneModel;
import java.util.List;

public class PoacherView {
    protected Image poacherImage;
    protected static final double VISIBILITY_RANGE = 5.0; // Range in tiles where poacher becomes visible to rangers
    
    /**
     * Constructor for PoacherView
     */
    public PoacherView() {
        loadPoacherImage();
    }
    
    /**
     * Load the poacher image from resources
     */
    protected void loadPoacherImage() {
        try {
            poacherImage = ImageIO.read(new File("src/resources/SafariPics/poacher.png"));
        } catch (Exception e) {
            System.err.println("Error loading poacher image: " + e.getMessage());
        }
    }
    
    /**
     * Check if the poacher is within visibility range of any ranger
     * @param poacher The poacher to check
     * @param mapModel The map model containing ranger positions
     * @return true if the poacher is within visibility range of any ranger
     */
    private boolean isWithinRangerRange(PoacherBase poacher, MapModel mapModel) {
        Point poacherPos = poacher.getCurrentPosition();
        
        // Check distance to each ranger
        for (Map.Entry<Point, RangerController> entry : mapModel.getRangerControllers().entrySet()) {
            Point rangerPos = entry.getKey();
            
            // Calculate distance to the ranger
            double dx = rangerPos.x - poacherPos.x;
            double dy = rangerPos.y - poacherPos.y;
            double distance = Math.sqrt(dx * dx + dy * dy);
            
            // If within visibility range, return true
            if (distance <= VISIBILITY_RANGE) {
                return true;
            }
        }
        
        return false;
    }
    
    /**
     * Check if the poacher is detected by any drone
     * @param poacher The poacher to check
     * @param mapModel The map model containing drone positions
     * @return true if the poacher is detected by any drone
     */
    private boolean isDetectedByDrone(PoacherBase poacher, MapModel mapModel) {
        // Check if the poacher is in any drone's detected poachers list
        for (Map.Entry<Point, DroneModel> entry : mapModel.getDroneModels().entrySet()) {
            DroneModel drone = entry.getValue();
            if (drone.getDetectedPoachers().contains(poacher)) {
                return true;
            }
        }
        return false;
    }
    
    /**
     * Draw the poacher on the graphics context
     * @param g2d The graphics context to draw on
     * @param poacher The poacher model to draw
     * @param tileSize The size of each tile in pixels
     */
    public void draw(Graphics2D g2d, PoacherBase poacher, int tileSize) {
        if (poacherImage == null) {
            return;
        }
        
        Point pos = poacher.getCurrentPosition();
        int x = pos.x * tileSize;
        int y = pos.y * tileSize;
        
        // Draw the poacher if they're within range of a ranger OR detected by a drone
        if (isWithinRangerRange(poacher, poacher.getMapModel()) || isDetectedByDrone(poacher, poacher.getMapModel())) {
            // Draw the poacher image
            g2d.drawImage(poacherImage, x, y, tileSize, tileSize, null);
        }
    }
} 