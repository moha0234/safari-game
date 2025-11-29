package view;

import java.awt.Point;
import javax.swing.JMenuItem;
import javax.swing.JPopupMenu;
import javax.swing.JOptionPane;
import model.JeepModel;
import controller.JeepController;
import view.GameMapView;
import model.MapModel;

/**
 * JeepMenuView - Displays the jeep menu when a player clicks on a jeep
 */
public class JeepMenuView {
    private JeepModel activeJeep;
    private JPopupMenu popupMenu;
    private GameMapView gameMapView;
    
    /**
     * Constructor for JeepMenuView
     */
    public JeepMenuView() {
        popupMenu = new JPopupMenu();
    }
    
    /**
     * Show the menu for a specific jeep
     * @param jeep The jeep to show the menu for
     * @param screenX The X coordinate to position the menu
     * @param screenY The Y coordinate to position the menu
     * @param parent The parent component to show the popup menu on
     * @param gameMapView The GameMapView instance that contains the controller
     */
    public void showMenu(JeepModel jeep, int screenX, int screenY, java.awt.Component parent, GameMapView gameMapView) {
        this.activeJeep = jeep;
        this.gameMapView = gameMapView;
        
        // Clear existing menu items
        popupMenu.removeAll();
        
        // Add jeep status info as disabled menu item
        JMenuItem statusItem = new JMenuItem("Jeep Status: " + jeep.getState());
        statusItem.setEnabled(false);
        popupMenu.add(statusItem);
        
        // Add tourist count info as disabled menu item
        JMenuItem touristItem = new JMenuItem("Tourists: " + jeep.getTouristCount() + " / 4");
        touristItem.setEnabled(false);
        popupMenu.add(touristItem);
        
        // Add a separator
        popupMenu.addSeparator();
        
        // Add Start Tour menu item
        JMenuItem startTourItem = new JMenuItem("Start Tour");
        startTourItem.addActionListener(e -> {
            if (jeep.getState() == JeepModel.JeepState.WAITING) {
                if (jeep.getTouristCount() > 0) {
                    jeep.startTour(gameMapView.getMapModel());
                    hideMenu();
                } else {
                    JOptionPane.showMessageDialog(parent, "No tourists on board!", "Cannot Start Tour", JOptionPane.WARNING_MESSAGE);
                }
            } else {
                JOptionPane.showMessageDialog(parent, "Jeep is not in WAITING state!", "Cannot Start Tour", JOptionPane.WARNING_MESSAGE);
            }
        });
        startTourItem.setEnabled(jeep.getState() == JeepModel.JeepState.WAITING && jeep.getTouristCount() > 0);
        popupMenu.add(startTourItem);
        
        // Show the popup menu
        popupMenu.show(parent, screenX, screenY);
    }
    
    /**
     * Check if the menu is currently visible
     * @return True if the menu is visible
     */
    public boolean isVisible() {
        return popupMenu.isVisible() && activeJeep != null;
    }
    
    /**
     * Hide the menu
     */
    public void hideMenu() {
        popupMenu.setVisible(false);
        activeJeep = null;
    }
    
    /**
     * Get the active jeep
     * @return The active jeep
     */
    public JeepModel getActiveJeep() {
        return activeJeep;
    }
    
    /**
     * Get the popup menu
     * @return The popup menu
     */
    public JPopupMenu getPopupMenu() {
        return popupMenu;
    }

    public boolean canMoveTo(int x, int y, MapModel mapModel) {
        // Check if the position is within bounds
        if (x < 0 || x >= mapModel.getWidth() || y < 0 || y >= mapModel.getHeight()) {
            return false;
        }
        
        // Jeeps can only move on roads, start tiles, or exit tiles
        MapModel.TileType tileType = mapModel.getTileAt(x, y);
        return mapModel.isRoadAt(x, y) || 
               tileType == MapModel.TileType.START || 
               tileType == MapModel.TileType.EXIT;
    }
} 