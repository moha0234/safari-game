package view;

import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.File;
import javax.imageio.ImageIO;

public class ChargerView {
    private BufferedImage chargerImage;
    private static final Color RANGE_INDICATOR_COLOR = new Color(0, 255, 0, 50);
    private static final int CHARGING_RANGE = 3;
    
    public ChargerView() {
        loadChargerImage();
    }
    
    private void loadChargerImage() {
        try {
            chargerImage = ImageIO.read(new File("src/resources/SafariPics/ChargerPoint.jpg"));
        } catch (Exception e) {
            System.err.println("Error loading charger image: " + e.getMessage());
            e.printStackTrace();
        }
    }
    
    public void draw(Graphics2D g2d, int x, int y, int tileSize) {
        if (chargerImage != null) {
            g2d.setColor(RANGE_INDICATOR_COLOR);
            int rangeSize = CHARGING_RANGE * 2 * tileSize;
            int rangeX = x * tileSize - (rangeSize - tileSize) / 2;
            int rangeY = y * tileSize - (rangeSize - tileSize) / 2;
            g2d.fillOval(rangeX, rangeY, rangeSize, rangeSize);
            
            g2d.drawImage(chargerImage, x * tileSize, y * tileSize, tileSize, tileSize, null);
        }
    }
} 