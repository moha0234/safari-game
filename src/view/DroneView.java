package view;

import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.File;
import javax.imageio.ImageIO;
import model.DroneModel;
import model.poacher.PoacherBase;
import view.poacher.PoacherView;

public class DroneView {
    private BufferedImage droneImage;
    private static final Color RANGE_INDICATOR_COLOR = new Color(0, 150, 255, 50);
    private PoacherView poacherView;
    private static final Color BATTERY_BAR_BACKGROUND = new Color(200, 200, 200);
    private static final Color BATTERY_BAR_FILL = new Color(0, 255, 0);
    private static final Color BATTERY_BAR_BORDER = Color.BLACK;
    private static final int BATTERY_BAR_WIDTH = 30;
    private static final int BATTERY_BAR_HEIGHT = 5;
    private static final int BATTERY_BAR_OFFSET = 15;
    private static final Color CHARGING_INDICATOR_COLOR = new Color(255, 255, 0, 150);
    
    public DroneView() {
        loadDroneImage();
        poacherView = new PoacherView();
    }
    
    private void loadDroneImage() {
        try {
            droneImage = ImageIO.read(new File("src/resources/SafariPics/Drone.png"));
        } catch (Exception e) {
            System.err.println("Error loading drone image: " + e.getMessage());
            e.printStackTrace();
        }
    }
    
    public void draw(Graphics2D g2d, DroneModel model, int tileSize) {
        if (droneImage == null) {
            return;
        }

        int droneX = (int)(model.getCurrentX() * tileSize);
        int droneY = (int)(model.getCurrentY() * tileSize);
        
        if (!model.isCharging()) {
            droneY += (int)(model.getHoverOffset() * tileSize);
        }
        
        g2d.setColor(RANGE_INDICATOR_COLOR);
        int rangeSize = model.getSurveillanceRange() * 2 * tileSize;
        int rangeX = droneX - (rangeSize - tileSize) / 2;
        int rangeY = droneY - (rangeSize - tileSize) / 2;
        g2d.fillOval(rangeX, rangeY, rangeSize, rangeSize);
        
        for (PoacherBase poacher : model.getDetectedPoachers()) {
            poacherView.draw(g2d, poacher, tileSize);
        }
        
        drawBatteryIndicator(g2d, model, tileSize);
        
        if (model.isCharging()) {
            g2d.setColor(new Color(0, 255, 0, 128));
            g2d.fillOval(droneX - 5, droneY - 5, tileSize + 10, tileSize + 10);
            
            g2d.setColor(Color.GREEN);
            g2d.setFont(new Font("Arial", Font.BOLD, 12));
            String chargingText = "CHARGING";
            FontMetrics metrics = g2d.getFontMetrics();
            int textWidth = metrics.stringWidth(chargingText);
            g2d.drawString(chargingText, droneX + (tileSize - textWidth) / 2, droneY - 10);
        }
        
        g2d.drawImage(droneImage, droneX, droneY, tileSize, tileSize, null);
    }
    
    private void drawBatteryIndicator(Graphics2D g2d, DroneModel model, int tileSize) {
        int barX = (int)(model.getCurrentX() * tileSize) + (tileSize - BATTERY_BAR_WIDTH) / 2;
        int barY = (int)(model.getCurrentY() * tileSize) - BATTERY_BAR_OFFSET;
        
        g2d.setColor(BATTERY_BAR_BACKGROUND);
        g2d.fillRect(barX, barY, BATTERY_BAR_WIDTH, BATTERY_BAR_HEIGHT);
        
        g2d.setColor(BATTERY_BAR_FILL);
        int fillWidth = (int)(BATTERY_BAR_WIDTH * (model.getBatteryLevel() / 100.0));
        g2d.fillRect(barX, barY, fillWidth, BATTERY_BAR_HEIGHT);
        
        g2d.setColor(BATTERY_BAR_BORDER);
        g2d.drawRect(barX, barY, BATTERY_BAR_WIDTH, BATTERY_BAR_HEIGHT);
    }
} 