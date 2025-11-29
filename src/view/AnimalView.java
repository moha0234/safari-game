package view;

import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import javax.imageio.ImageIO;
import javax.swing.ImageIcon;
import model.animal.AnimalBase;


public class AnimalView {
    protected BufferedImage animalImage;
    
    public AnimalView() {
    }
    
    protected void loadAnimalImage(AnimalBase animal) {
        try {
            String imagePath = animal.getShopItemModel().getImagePath();
            animalImage = ImageIO.read(new File(imagePath));
        } catch (IOException e) {
            System.err.println("Error loading animal image: " + e.getMessage());
            e.printStackTrace();
        }
    }
    
    public void draw(Graphics2D g2d, AnimalBase animal, int tileSize) {
        if (animalImage == null) {
            loadAnimalImage(animal);
        }
        
        // Get the animal's position
        int x = (int) Math.round(animal.getCurrentX() * tileSize);
        int y = (int) Math.round(animal.getCurrentY() * tileSize);
        
        // Draw the age above the animal
        if (animal != null) {
            g2d.setColor(Color.WHITE);
            g2d.setFont(new Font("Arial", Font.BOLD, 12));
            String ageText = animal.getAgeInYears() + "y";
            FontMetrics metrics = g2d.getFontMetrics();
            int textWidth = metrics.stringWidth(ageText);
            int textX = x + (tileSize - textWidth) / 2;
            int textY = y - 5; // Position 5 pixels above the animal
            g2d.drawString(ageText, textX, textY);
        }
        
        // Draw the animal image
        if (animalImage != null) {
            g2d.drawImage(animalImage, x, y, tileSize, tileSize, null);
        } else {
            // Fallback if image couldn't be loaded
            g2d.setColor(Color.GRAY);
            g2d.fillOval(x + 4, y + 4, tileSize - 8, tileSize - 8);
        }
        
        if (animal.isAdult()) {
            g2d.setColor(Color.WHITE);
            g2d.setFont(new Font("Arial", Font.BOLD, 16));
            FontMetrics metrics = g2d.getFontMetrics();
            String text = "A";
            int textWidth = metrics.stringWidth(text);
            int textX = x + (tileSize - textWidth) / 2;
            int textY = y + 20; // Position above the animal
            g2d.drawString(text, textX, textY);
        }
        
        if (animal.isBreeding()) {
            g2d.setColor(new Color(255, 192, 203, 150)); // Pink with transparency
            int pulseSize = (int)(tileSize * 1.5);
            g2d.fillOval(x - (pulseSize - tileSize) / 2, y - (pulseSize - tileSize) / 2, pulseSize, pulseSize);
            
            g2d.setColor(Color.RED);
            int heartX = x + tileSize / 2;
            int heartY = y - 10;
            drawHeart(g2d, heartX, heartY, 10);
        }
        
        if (animal.isResting()) {
            g2d.setColor(Color.GREEN);
            g2d.setFont(new Font("Arial", Font.BOLD, 12));
            int textWidth = g2d.getFontMetrics().stringWidth("R");
            int textX = x + (tileSize - textWidth) / 2;
            int textY = y + tileSize + 5; // Position below the animal
            g2d.drawString("R", textX, textY);
        }
        
        if (animal.getEatingCount() > 0) {
            g2d.setColor(Color.YELLOW);
            g2d.setFont(new Font("Arial", Font.BOLD, 12));
            String countText = animal.getEatingCount() + "/" + animal.getMaxEatingCount();
            int textWidth = g2d.getFontMetrics().stringWidth(countText);
            g2d.drawString(countText, x + (tileSize - textWidth) / 2, y + tileSize + 15);
        }
        
        if (animal.isGroupLeader()) {
            drawCrown(g2d, x + tileSize/2, y - 10, 15);
        }
    }
    
    
    private void drawHeart(Graphics2D g2d, int x, int y, int size) {
        int[] xPoints = new int[6];
        int[] yPoints = new int[6];
        
        xPoints[0] = x - size / 2;
        yPoints[0] = y + size / 4;
        xPoints[1] = x - size / 2;
        yPoints[1] = y - size / 4;
        xPoints[2] = x;
        yPoints[2] = y - size / 2;
        
        xPoints[3] = x + size / 2;
        yPoints[3] = y - size / 4;
        xPoints[4] = x + size / 2;
        yPoints[4] = y + size / 4;
        xPoints[5] = x;
        yPoints[5] = y + size / 2;
        
        g2d.fillPolygon(xPoints, yPoints, 6);
    }
    
    
    private void drawCrown(Graphics2D g2d, int x, int y, int size) {
        g2d.setColor(Color.YELLOW);
        
        int[] xPoints = new int[5];
        int[] yPoints = new int[5];
        
        xPoints[0] = x - size/2;
        yPoints[0] = y + size/4;
        xPoints[1] = x - size/4;
        yPoints[1] = y - size/4;
        xPoints[2] = x;
        yPoints[2] = y + size/4;
        xPoints[3] = x + size/4;
        yPoints[3] = y - size/4;
        xPoints[4] = x + size/2;
        yPoints[4] = y + size/4;
        
        g2d.fillPolygon(xPoints, yPoints, 5);
        
        g2d.setColor(Color.RED);
        g2d.fillOval(x - size/3, y - size/6, size/6, size/6);
        g2d.fillOval(x, y - size/6, size/6, size/6);
        g2d.fillOval(x + size/3, y - size/6, size/6, size/6);
    }
} 