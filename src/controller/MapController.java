package controller;

import model.GameStateModel;
import model.MapModel;
import view.GameButtonsView;
import view.GameMapView;

/**
 * MapController - Controls the map view and model
 * This class follows the MVC pattern as the Controller component
 */
public class MapController {
    private final MapModel mapModel;
    private final GameMapView gameMapView;
    private final GameStateModel gameStateModel;
    
    public MapController(MapModel mapModel, GameMapView gameMapView, GameButtonsView gameButtonsView) {
        this.mapModel = mapModel;
        this.gameMapView = gameMapView;
        this.gameStateModel = gameMapView.getGameStateModel();
        
        // Initialize the view with the model data
        gameMapView.setMapModel(mapModel);
    }
    
    // Method to update the game state
    public void updateGameState() {
        // This method will be called periodically to update the game state
        // For now, it's a placeholder for future game logic
    }
} 