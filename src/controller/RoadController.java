package controller;

import java.awt.Graphics2D;
import java.awt.Point;
import java.util.HashMap;
import java.util.Map;
import model.MapModel;
import model.Road;
import model.GameStateModel;
import view.RoadView;

/**
 * RoadController - Controls the placement and management of roads
 */
public class RoadController {
    private MapModel mapModel;
    private GameStateModel gameStateModel;
    private Map<Point, Road> roads;
    private Map<Point, RoadView> roadViews;
    
    public RoadController(MapModel mapModel) {
        this.mapModel = mapModel;
        this.roads = new HashMap<>();
        this.roadViews = new HashMap<>();
    }
    
    /**
     * Constructor with game state model for testing
     */
    public RoadController(MapModel mapModel, GameStateModel gameStateModel) {
        this.mapModel = mapModel;
        this.gameStateModel = gameStateModel;
        this.roads = new HashMap<>();
        this.roadViews = new HashMap<>();
    }
    
    /**
     * Place a road of specified type at position
     */
    public boolean placeRoad(String roadType, int x, int y) {
        // Create a new road
        Road road = new Road(roadType, x, y, mapModel);
        
        // Check if the placement is valid
        if (!road.isValidPlacement()) {
            return false;
        }
        
        // Add the road to the map
        roads.put(new Point(x, y), road);
        
        // Create and store the road view
        RoadView roadView = new RoadView(roadType);
        roadViews.put(new Point(x, y), roadView);
        
        // Update the map model
        mapModel.setTileAt(x, y, MapModel.TileType.ROAD);
        
        return true;
    }
    
    /**
     * Simple road addition for testing
     */
    public void addRoad(int x, int y) {
        // Check if the position is within map bounds
        if (x < 0 || x >= mapModel.getWidth() || 
            y < 0 || y >= mapModel.getHeight()) {
            return;
        }
        
        // Add the road to the map
        mapModel.setTileAt(x, y, MapModel.TileType.ROAD);
    }
    
    /**
     * Connect two points with roads
     */
    public void connectRoads(int x1, int y1, int x2, int y2) {
        // Add roads at the endpoints
        addRoad(x1, y1);
        addRoad(x2, y2);
        
        // Simple path-finding algorithm to connect the points
        // This is a simple implementation and can be improved
        int currentX = x1;
        int currentY = y1;
        
        // First move horizontally to the x2 coordinate
        while (currentX != x2) {
            currentX += (x2 > currentX) ? 1 : -1;
            addRoad(currentX, currentY);
        }
        
        // Then move vertically to the y2 coordinate
        while (currentY != y2) {
            currentY += (y2 > currentY) ? 1 : -1;
            addRoad(currentX, currentY);
        }
    }
    
    /**
     * Get the cost of building a road
     */
    public int getRoadCost() {
        return gameStateModel.getRoadCost();
    }
    
    /**
     * Check if a road can be built based on available funds
     */
    public boolean canBuildRoad() {
        return gameStateModel.getMoney() >= getRoadCost();
    }
    
    public void removeRoad(int x, int y) {
        // Check if the position is within map bounds
        if (x < 0 || x >= mapModel.getWidth() || 
            y < 0 || y >= mapModel.getHeight()) {
            return;
        }
        
        Point pos = new Point(x, y);
        roads.remove(pos);
        roadViews.remove(pos);
        mapModel.setTileAt(x, y, MapModel.TileType.GRASS);
    }
    
    public Road getRoadAt(int x, int y) {
        return roads.get(new Point(x, y));
    }
    
    public RoadView getRoadViewAt(int x, int y) {
        return roadViews.get(new Point(x, y));
    }
    
    public boolean isRoadAt(int x, int y) {
        return roads.containsKey(new Point(x, y));
    }
    
    public void drawRoads(Graphics2D g2d) {
        for (Map.Entry<Point, Road> entry : roads.entrySet()) {
            Point pos = entry.getKey();
            Road road = entry.getValue();
            RoadView view = roadViews.get(pos);
            if (view != null) {
                view.draw(g2d, road);
            }
        }
    }
}
