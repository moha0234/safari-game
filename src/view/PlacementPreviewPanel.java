package view;

import java.awt.AlphaComposite;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Point;
import java.awt.image.BufferedImage;
import javax.swing.JPanel;
import model.ShopItemModel;

/**
 * PlacementPreviewPanel - A panel that shows a preview of the item being placed
 * This panel is used to show a semi-transparent preview of the item at the mouse position
 */
public class PlacementPreviewPanel extends JPanel {
    private ShopItemModel selectedItem;
    private BufferedImage selectedItemImage;
    private Point placementLocation;
    private boolean isPlacingItem = false;
    private static final int TILE_SIZE = 40; // Match the TILE_SIZE in GameMapView
    
    /**
     * Constructor for PlacementPreviewPanel
     */
    public PlacementPreviewPanel() {
        setOpaque(false);
    }
    
    /**
     * Set the selected item and its image
     * @param item The selected item
     * @param image The image of the selected item
     */
    public void setSelectedItem(ShopItemModel item, BufferedImage image) {
        this.selectedItem = item;
        this.selectedItemImage = image;
        this.isPlacingItem = (item != null);
        repaint();
    }
    
    /**
     * Clear the selected item
     */
    public void clearSelectedItem() {
        this.selectedItem = null;
        this.selectedItemImage = null;
        this.isPlacingItem = false;
        repaint();
    }
    
    /**
     * Update the placement location
     * @param location The new placement location
     */
    public void updatePlacementLocation(Point location) {
        this.placementLocation = location;
        repaint();
    }
    
    /**
     * Check if an item is being placed
     * @return true if an item is being placed
     */
    public boolean isPlacingItem() {
        return isPlacingItem;
    }
    
    /**
     * Get the selected item
     * @return The selected item
     */
    public ShopItemModel getSelectedItem() {
        return selectedItem;
    }
    
    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        
        if (isPlacingItem && selectedItemImage != null && placementLocation != null) {
            Graphics2D g2d = (Graphics2D) g;
            
            // Calculate the screen position based on grid coordinates
            int screenX = placementLocation.x * TILE_SIZE;
            int screenY = placementLocation.y * TILE_SIZE;
            
            // Draw a semi-transparent preview
            g2d.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 0.5f));
            g2d.drawImage(selectedItemImage, screenX, screenY, TILE_SIZE, TILE_SIZE, null);
            
            // Reset composite
            g2d.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 1.0f));
        }
    }
} 