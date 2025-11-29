package view;

import java.awt.Graphics2D;
import java.awt.Point;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import javax.imageio.ImageIO;
import model.Road;

/**
 * RoadView - Handles the rendering of roads on the map
 */
public class RoadView {
    private BufferedImage roadImage;
    private static final int TILE_SIZE = 40; // Match the TILE_SIZE in GameMapView
    
    public RoadView(String roadType) {
        loadRoadImage(roadType);
    }
    
    private void loadRoadImage(String roadType) {
        try {
            String imagePath = "src/resources/roads/" + roadType + ".png";
            roadImage = ImageIO.read(new File(imagePath));
        } catch (IOException e) {
            System.err.println("Error loading road image: " + e.getMessage());
            roadImage = null;
        }
    }
    
    public void draw(Graphics2D g2d, Road road) {
        if (roadImage != null) {
            Point pos = road.getPosition();
            int x = pos.x * TILE_SIZE;
            int y = pos.y * TILE_SIZE;
            g2d.drawImage(roadImage, x, y, TILE_SIZE, TILE_SIZE, null);
        }
    }
}
