package model;

import java.awt.Point;
import java.util.HashSet;
import java.util.Set;

/**
 * Road - Represents a road segment in the game
 * This class handles road connections and validation
 */
public class Road {
    private String type;
    private Point position;
    private Set<Point> connectionPoints;
    private MapModel mapModel;
    
    public Road(String type, int x, int y, MapModel mapModel) {
        this.type = type;
        this.position = new Point(x, y);
        this.mapModel = mapModel;
        this.connectionPoints = new HashSet<>();
        initializeConnectionPoints();
    }
    
    private void initializeConnectionPoints() {
        // Based on the road type, determine the connection points
        switch (type) {
            case "horizontal":
                // Horizontal road connects left and right
                connectionPoints.add(new Point(position.x - 1, position.y));
                connectionPoints.add(new Point(position.x + 1, position.y));
                break;
            case "vertical":
                // Vertical road connects top and bottom
                connectionPoints.add(new Point(position.x, position.y - 1));
                connectionPoints.add(new Point(position.x, position.y + 1));
                break;
            case "topleft":
                // Top-left corner connects left and top
                connectionPoints.add(new Point(position.x - 1, position.y));
                connectionPoints.add(new Point(position.x, position.y - 1));
                break;
            case "topright":
                // Top-right corner connects right and top
                connectionPoints.add(new Point(position.x + 1, position.y));
                connectionPoints.add(new Point(position.x, position.y - 1));
                break;
            case "downleft":
                // Bottom-left corner connects left and bottom
                connectionPoints.add(new Point(position.x - 1, position.y));
                connectionPoints.add(new Point(position.x, position.y + 1));
                break;
            case "downright":
                // Bottom-right corner connects right and bottom
                connectionPoints.add(new Point(position.x + 1, position.y));
                connectionPoints.add(new Point(position.x, position.y + 1));
                break;
        }
    }
    
    public boolean isValidPlacement() {
        // Check if the position is within map bounds
        if (position.x < 0 || position.x >= mapModel.getGridSize() || 
            position.y < 0 || position.y >= mapModel.getGridSize()) {
            return false;
        }
        
        // Check if the tile is grass (can only place roads on grass)
        if (mapModel.getTileAt(position.x, position.y) != MapModel.TileType.GRASS) {
            return false;
        }
        
        // Check if at least one connection point is valid
        boolean hasValidConnection = false;
        
        for (Point connection : connectionPoints) {
            if (isValidConnection(connection)) {
                hasValidConnection = true;
                break;
            }
        }
        
        return hasValidConnection;
    }
    
    private boolean isValidConnection(Point point) {
        // Check if the connection point is within bounds
        if (point.x < 0 || point.x >= mapModel.getGridSize() || 
            point.y < 0 || point.y >= mapModel.getGridSize()) {
            return false;
        }
        
        // Check if the connection point is a road, entrance, or exit
        MapModel.TileType tileType = mapModel.getTileAt(point.x, point.y);
        if (tileType == MapModel.TileType.START || tileType == MapModel.TileType.EXIT) {
            return true;
        }
        
        if (!mapModel.isRoadAt(point.x, point.y)) {
            return false;
        }
        
        // Get the road at the connection point
        Road connectedRoad = mapModel.getRoadController().getRoadAt(point.x, point.y);
        if (connectedRoad == null) {
            return false;
        }
        
        // Check if the connected road has a connection point back to this road
        Point reverseConnection = new Point(position.x, position.y);
        return connectedRoad.getConnectionPoints().contains(reverseConnection);
    }
    
    public String getType() {
        return type;
    }
    
    public Point getPosition() {
        return position;
    }
    
    public Set<Point> getConnectionPoints() {
        return connectionPoints;
    }
}
