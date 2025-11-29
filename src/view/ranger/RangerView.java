package view.ranger;

import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.Point;
import java.awt.image.BufferedImage;
import java.io.File;
import javax.imageio.ImageIO;
import model.MapModel;
import model.ranger.RangerBase;
public class RangerView {
    private static final int RANGER_SIZE = 32;
    private static final int ENERGY_BAR_WIDTH = 30;
    private static final int ENERGY_BAR_HEIGHT = 4;
    private static final Color ENERGY_BAR_BG = new Color(0, 0, 0, 128);
    private static final Color ENERGY_BAR_FG = new Color(0, 255, 0);
    private static final Color TARGET_LINE_COLOR = new Color(255, 0, 0, 128);
    private static final int TARGET_LINE_THICKNESS = 2;

    private BufferedImage rangerImage;
    private MapModel mapModel;

    /**
     * Constructor for RangerView
     */
    public RangerView() {
        loadRangerImage();
    }

    /**
     * Constructor for RangerView with MapModel
     */
    public RangerView(MapModel mapModel) {
        this.mapModel = mapModel;
        loadRangerImage();
    }
    
    /**
     * Load the ranger image from resources
     */
    private void loadRangerImage() {
        try {
            rangerImage = ImageIO.read(new File("src/resources/SafariPics/ranger.png"));
        } catch (Exception e) {
            System.err.println("Error loading ranger image: " + e.getMessage());
            rangerImage = new BufferedImage(RANGER_SIZE, RANGER_SIZE, BufferedImage.TYPE_INT_ARGB);
            Graphics2D g2d = rangerImage.createGraphics();
            g2d.setColor(Color.BLUE);
            g2d.fillRect(0, 0, RANGER_SIZE, RANGER_SIZE);
            g2d.dispose();
        }
    }
    
    /**
     * Draw the ranger on the graphics context
     * @param g2d The graphics context to draw on
     * @param ranger The ranger model to draw
     * @param tileSize The size of each tile in pixels
     */
    public void draw(Graphics2D g2d, RangerBase ranger, int tileSize) {
        draw(g2d, ranger, tileSize, 0, 0);
    }

    /**
     * Draw the ranger on the graphics context with offset
     * @param g2d The graphics context to draw on
     * @param ranger The ranger model to draw
     * @param tileSize The size of each tile in pixels
     * @param offsetX The x offset
     * @param offsetY The y offset
     */
    public void draw(Graphics2D g2d, RangerBase ranger, int tileSize, int offsetX, int offsetY) {
        // Use floating-point coordinates for smooth movement
        double screenX = ranger.getCurrentX() * tileSize + offsetX;
        double screenY = ranger.getCurrentY() * tileSize + offsetY;

        // Draw patrol indicator if ranger is patrolling
        if (ranger.isPatrolling()) {
            g2d.setColor(new Color(0, 0, 255, 100)); // Semi-transparent blue
            g2d.fillOval((int)screenX - 5, (int)screenY - 5, tileSize + 10, tileSize + 10);
        }

        // Draw ranger
        g2d.drawImage(rangerImage, (int)screenX, (int)screenY, tileSize, tileSize, null);

        // Draw energy bar
        drawEnergyBar(g2d, (int)screenX, (int)screenY, tileSize, ranger.getEnergy());

        // Draw target line if ranger has a target
        if (ranger.hasTarget()) {
            Point targetPos = ranger.getTargetPosition();
            if (targetPos != null) {
                int targetScreenX = targetPos.x * tileSize + offsetX + tileSize / 2;
                int targetScreenY = targetPos.y * tileSize + offsetY + tileSize / 2;
                int rangerScreenX = (int)screenX + tileSize / 2;
                int rangerScreenY = (int)screenY + tileSize / 2;

                g2d.setColor(TARGET_LINE_COLOR);
                g2d.setStroke(new java.awt.BasicStroke(TARGET_LINE_THICKNESS));
                g2d.drawLine(rangerScreenX, rangerScreenY, targetScreenX, targetScreenY);
            }
        }
    }
    
    /**
     * Draw the energy bar for the ranger
     * @param g2d The graphics context to draw on
     * @param x The x coordinate of the ranger
     * @param y The y coordinate of the ranger
     * @param tileSize The size of each tile in pixels
     * @param energy The current energy level of the ranger
     */
    private void drawEnergyBar(Graphics2D g2d, int x, int y, int tileSize, int energy) {
        int barX = x + (tileSize - ENERGY_BAR_WIDTH) / 2;
        int barY = y + tileSize - ENERGY_BAR_HEIGHT - 2;

        // Draw background
        g2d.setColor(ENERGY_BAR_BG);
        g2d.fillRect(barX, barY, ENERGY_BAR_WIDTH, ENERGY_BAR_HEIGHT);
        
        // Draw energy level
        g2d.setColor(ENERGY_BAR_FG);
        int energyWidth = (int) ((energy / 100.0) * ENERGY_BAR_WIDTH);
        g2d.fillRect(barX, barY, energyWidth, ENERGY_BAR_HEIGHT);
    }
} 