package view;

import java.awt.*;
import model.animal.Carnivore;


public class CarnivoreView extends AnimalView {
    private static final Color CHASE_LINE_COLOR = new Color(255, 0, 0, 150);
    private static final Color EATING_COUNT_COLOR = new Color(255, 255, 255);
    private static final Color EATING_COUNT_BG = new Color(0, 0, 0, 150);
    
    public CarnivoreView() {
        super();
    }
    
    @Override
    public void draw(Graphics2D g2d, model.animal.AnimalBase animal, int tileSize) {
        super.draw(g2d, animal, tileSize);
        
        int x = (int) Math.round(animal.getCurrentX() * tileSize);
        int y = (int) Math.round(animal.getCurrentY() * tileSize);
        
        Carnivore carnivore = (Carnivore) animal;
        if (carnivore.isChasingPrey()) {
            int preyX = carnivore.getDetectedPreyX() * tileSize + tileSize / 2;
            int preyY = carnivore.getDetectedPreyY() * tileSize + tileSize / 2;
            
            g2d.setColor(CHASE_LINE_COLOR);
            g2d.setStroke(new BasicStroke(2.0f, BasicStroke.CAP_BUTT, BasicStroke.JOIN_BEVEL, 0, new float[]{5, 5}, 0));
            g2d.drawLine(x + tileSize / 2, y + tileSize / 2, preyX, preyY);
        }

        String eatingCount = carnivore.getEatingCount() + "/" + carnivore.getMaxEatingCount();
        g2d.setFont(new Font("Arial", Font.BOLD, 12));
        FontMetrics metrics = g2d.getFontMetrics();
        int textWidth = metrics.stringWidth(eatingCount);
        int textHeight = metrics.getHeight();
        
        g2d.setColor(EATING_COUNT_BG);
        g2d.fillRoundRect(x + 5, y + 5, textWidth + 10, textHeight + 5, 5, 5);
        
        g2d.setColor(EATING_COUNT_COLOR);
        g2d.drawString(eatingCount, x + 10, y + 20);
    }
} 