package model;

/**
 * ShopItemModel - Represents an item that can be purchased in the shop
 * This class follows the MVC pattern as the Model component
 */
public class ShopItemModel {
    private String id;
    private String name;
    private String description;
    private int price;
    private String category;
    private String imagePath;
    
    // Movement properties
    private double currentX;
    private double currentY;
    private double targetX;
    private double targetY;
    private double speed;
    private boolean isMoving;
    
    public ShopItemModel(String id, String name, String description, int price, String category, String imagePath) {
        this.id = id;
        this.name = name;
        this.description = description;
        this.price = price;
        this.category = category;
        this.imagePath = imagePath;
        
        // Initialize movement properties
        this.currentX = 0;
        this.currentY = 0;
        this.targetX = 0;
        this.targetY = 0;
        this.speed = 0.10; // Base movement speed for all animals
        this.isMoving = false;
    }
    
    public String getId() {
        return id;
    }
    
    public String getName() {
        return name;
    }
    
    public String getDescription() {
        return description;
    }
    
    public int getPrice() {
        return price;
    }
    
    public String getCategory() {
        return category;
    }
    
    public String getImagePath() {
        return imagePath;
    }
    
    // Movement getters and setters
    public double getCurrentX() { return currentX; }
    public double getCurrentY() { return currentY; }
    public double getTargetX() { return targetX; }
    public double getTargetY() { return targetY; }
    public double getSpeed() { return speed; }
    public boolean isMoving() { return isMoving; }
    
    public void setCurrentPosition(double x, double y) {
        this.currentX = x;
        this.currentY = y;
    }
    
    public void setTargetPosition(double x, double y) {
        this.targetX = x;
        this.targetY = y;
        this.isMoving = true;
    }
    
    public void updatePosition() {
        if (!isMoving) return;
        
        // Calculate direction vector
        double dx = targetX - currentX;
        double dy = targetY - currentY;
        double distance = Math.sqrt(dx * dx + dy * dy);
        
        // If we're close enough to the target, stop moving
        if (distance < 0.1) {
            currentX = targetX;
            currentY = targetY;
            isMoving = false;
            return;
        }
        
        // Normalize and scale by speed
        dx = (dx / distance) * speed;
        dy = (dy / distance) * speed;
        
        // Update position
        currentX += dx;
        currentY += dy;
    }
} 