package controller;

import java.awt.Point;
import java.util.HashMap;
import java.util.Map;
import model.GameStateModel;
import model.JeepModel;
import model.MapModel;
import view.JeepView;

/**
 * JeepController - Controls the jeep vehicles and their interactions
 */
public class JeepController {
    private MapModel mapModel;
    private GameStateModel gameStateModel;
    private Map<Integer, JeepModel> jeeps;
    private Map<Integer, JeepView> jeepViews;
    private int nextJeepId = 1;
    
    /**
     * Constructor for JeepController
     * @param mapModel The map model
     * @param gameStateModel The game state model
     * @param createInitialJeep Whether to create an initial jeep
     */
    public JeepController(MapModel mapModel, GameStateModel gameStateModel, boolean createInitialJeep) {
        this.mapModel = mapModel;
        this.gameStateModel = gameStateModel;
        this.jeeps = new HashMap<>();
        this.jeepViews = new HashMap<>();
        
        // Create the initial jeep at the start tile if requested
        if (createInitialJeep) {
            createInitialJeep();
        }
    }
    
    /**
     * Constructor for JeepController with default to create initial jeep
     * @param mapModel The map model
     * @param gameStateModel The game state model
     */
    public JeepController(MapModel mapModel, GameStateModel gameStateModel) {
        this(mapModel, gameStateModel, true);
    }
    
    /**
     * Create the initial jeep at the start tile
     */
    private void createInitialJeep() {
        // Find the start tile coordinates
        Point startTile = findStartTile();
        if (startTile != null) {
            // Create a new jeep at the start tile
            JeepModel jeep = new JeepModel(nextJeepId++, startTile.x, startTile.y, gameStateModel);
            jeeps.put(jeep.getId(), jeep);
            
            // Create a view for the jeep
            JeepView jeepView = new JeepView();
            jeepViews.put(jeep.getId(), jeepView);
        }
    }
    
    /**
     * Find the start tile coordinates
     * @return Point representing the start tile, or null if not found
     */
    private Point findStartTile() {
        for (int x = 0; x < mapModel.getWidth(); x++) {
            for (int y = 0; y < mapModel.getHeight(); y++) {
                if (mapModel.getTileAt(x, y) == MapModel.TileType.START) {
                    return new Point(x, y);
                }
            }
        }
        return null;
    }
    
    /**
     * Update all jeeps
     */
    public void update() {
        for (JeepModel jeep : jeeps.values()) {
            jeep.update(mapModel);
        }
    }
    
    /**
     * Get the jeep at the specified coordinates
     * @param x The X coordinate
     * @param y The Y coordinate
     * @return The jeep at the coordinates, or null if none found
     */
    public JeepModel getJeepAt(int x, int y) {
        for (JeepModel jeep : jeeps.values()) {
            // Check if the jeep is at the coordinates (with a small tolerance for floating-point coordinates)
            double tolerance = 0.5;
            if (Math.abs(jeep.getX() - x) < tolerance && Math.abs(jeep.getY() - y) < tolerance) {
                return jeep;
            }
        }
        return null;
    }
    
    /**
     * Start the tour for a jeep
     * @param jeepId The ID of the jeep to start
     * @return true if the tour was started successfully
     */
    public boolean startTour(int jeepId) {
        JeepModel jeep = jeeps.get(jeepId);
        if (jeep != null) {
            // Check if the jeep is in WAITING state and has tourists
            if (jeep.getState() == JeepModel.JeepState.WAITING && jeep.getTouristCount() > 0) {
                jeep.startTour(mapModel);
                // Force immediate state update
                jeep.update(mapModel);
                return true;
            } else {
                return false;
            }
        }
        return false;
    }
    
    /**
     * Get all jeeps
     * @return Map of jeep IDs to jeep models
     */
    public Map<Integer, JeepModel> getJeeps() {
        return jeeps;
    }
    
    /**
     * Get all jeep views
     * @return Map of jeep IDs to jeep views
     */
    public Map<Integer, JeepView> getJeepViews() {
        return jeepViews;
    }
    
    /**
     * Create a new jeep at the start tile
     * @return true if successful, false otherwise
     */
    public boolean createNewJeep() {
        // Find the start tile coordinates
        Point startTile = findStartTile();
        if (startTile != null) {
            // Create a new jeep at the start tile
            JeepModel jeep = new JeepModel(nextJeepId++, startTile.x, startTile.y, gameStateModel);
            jeeps.put(jeep.getId(), jeep);
            
            // Create a view for the jeep
            JeepView jeepView = new JeepView();
            jeepViews.put(jeep.getId(), jeepView);
            return true;
        }
        return false;
    }
}
