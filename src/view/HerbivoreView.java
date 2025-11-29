package view;

import java.awt.*;

/**
 * HerbivoreView - Handles the rendering of herbivores on the map
 * This class extends AnimalView to provide herbivore-specific rendering
 */
public class HerbivoreView extends AnimalView {
    private static final Color FOOD_LINE_COLOR = new Color(0, 255, 0, 150);
    
    public HerbivoreView() {
        super();
    }
    
    @Override
    public void draw(Graphics2D g2d, model.animal.AnimalBase animal, int tileSize) {
        super.draw(g2d, animal, tileSize);
        
        // Get the herbivore's position
        int x = (int) Math.round(animal.getCurrentX() * tileSize);
        int y = (int) Math.round(animal.getCurrentY() * tileSize);
        
        // Draw eating indicator if the herbivore is eating
        if (animal.isEating()) {
            g2d.setColor(new Color(0, 255, 0, 100));
            g2d.fillOval(x - 5, y - 5, tileSize + 10, tileSize + 10);
        }
    }
} 