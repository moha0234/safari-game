package model;

import java.awt.Point;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;
import java.util.Queue;
import java.util.Random;
import java.util.Set;

/**
 * JeepModel - Represents a jeep used by tourists for safari tours
 * Jeeps can only travel on roads and carry up to 4 passengers
 */
public class JeepModel {
    // Constants
    private static final int MAX_PASSENGERS = 4;
    private static final double MOVEMENT_SPEED = 0.05; // Units per update
    private static final double GRID_SNAP_THRESHOLD = 0.01; // Threshold for snapping to grid (smaller than movement speed)
    
    // Jeep state constants
    public enum JeepState {
        WAITING,  // Waiting at start tile for tourists
        TOURING,  // Actively moving around the map with tourists
        RETURNING // Returning to start tile after tour
    }
    
    // Fields
    private int id;
    private double x;
    private double y;
    private double targetX;
    private double targetY;
    private boolean active;
    private boolean rented;
    private List<TouristModel> tourists;
    private Point nextWaypoint;
    private List<Point> route;
    private int routeIndex;
    private Random random;
    private String orientation; // "up", "down", "left", "right"
    private JeepState state;
    private Point startTile;
    private Point exitTile;
    private GameStateModel gameStateModel;
    private int roadLength;
    private List<Point> routeToExit; // Store the route to exit for reuse when returning
    
    /**
     * Constructor for JeepModel
     * @param id The unique identifier for this jeep
     * @param startX The starting X position
     * @param startY The starting Y position
     * @param gameStateModel Reference to the game state model
     */
    public JeepModel(int id, int startX, int startY, GameStateModel gameStateModel) {
        this.id = id;
        this.x = startX;
        this.y = startY;
        this.targetX = startX;
        this.targetY = startY;
        this.active = true;
        this.rented = false;
        this.tourists = new ArrayList<>();
        this.route = new ArrayList<>();
        this.routeToExit = new ArrayList<>();
        this.routeIndex = 0;
        this.random = new Random();
        this.orientation = "right"; // Default orientation
        this.state = JeepState.WAITING; // Start in waiting mode
        this.startTile = new Point(startX, startY);
        this.gameStateModel = gameStateModel;
        // We'll find the exit tile later when update is called with the map model
    }
    
    /**
     * Update the jeep's position and state
     * @param mapModel The map model for reference
     * @return True if the jeep moved, false otherwise
     */
    public boolean update(MapModel mapModel) {
        // Skip if not active
        if (!active) return false;
        
        // Find exit tile if we don't have it yet
        if (exitTile == null) {
            findExitTile(mapModel);
            
        }
        
        // Debug current state
        
        
        // If in WAITING state, check if we're at the start tile and load tourists
        if (state == JeepState.WAITING) {
            if (isAtStartTile()) {
                // Try to load tourists (happens automatically)
                loadTourists();
                
                // Make sure we're exactly on the start tile coordinates
                x = startTile.x;
                y = startTile.y;
                targetX = startTile.x;
                targetY = startTile.y;
                
                return false; // No movement in waiting state
            }
        }
        
        // If in TOURING state, generate and follow route to exit
        if (state == JeepState.TOURING) {
            // If route is empty or we've reached the end, generate a new route to exit
            if (route.isEmpty() || routeIndex >= route.size()) {
                generateRouteToExit(mapModel);
                routeIndex = 0;
                
                // If still no route, go back to waiting
                if (route.isEmpty()) {
                    state = JeepState.WAITING;
                    return false;
                }
                
                // Set first waypoint as target
                if (!route.isEmpty()) {
                    Point waypoint = route.get(routeIndex);
                    targetX = waypoint.x;
                    targetY = waypoint.y;
                }
            }
        }
        
        // If in RETURNING state, generate and follow route back to start
        if (state == JeepState.RETURNING) {
            // If route is empty or we've reached the end, generate a new route to start
            if (route.isEmpty() || routeIndex >= route.size()) {
                // Debug log - regenerating route
                
                
                generateRouteToStart(mapModel);
                routeIndex = 0;
                
                // If still no route, try direct path to start
                if (route.isEmpty()) {
                    
                    route.add(startTile);
                }
                
                // Set first waypoint as target
                if (!route.isEmpty()) {
                    Point waypoint = route.get(routeIndex);
                    targetX = waypoint.x;
                    targetY = waypoint.y;
                    
                }
            }
            
            // Check if we've reached the start tile
            if (isAtStartTile()) {
                state = JeepState.WAITING;
                route.clear();
                
                // Ensure we're exactly on the start tile to prevent drift
                x = startTile.x;
                y = startTile.y;
                targetX = startTile.x;
                targetY = startTile.y;
                
                return true;
            }
        }
        
        // Move towards target
        double dx = targetX - x;
        double dy = targetY - y;
        double distance = Math.sqrt(dx * dx + dy * dy);
        
        // Update orientation based on movement direction
        updateOrientation(dx, dy);
        
        // If we're close enough to the target, get the next waypoint
        if (distance < MOVEMENT_SPEED) {
            // Exact positioning - snap exactly to grid position to prevent drift
            x = targetX;
            y = targetY;
            routeIndex++;
            
            // Check if we've reached the exit tile
            if (state == JeepState.TOURING && isAtExitTile()) {
                
                
                unloadTourists();
                state = JeepState.RETURNING;
                
                // Ensure we're exactly on the exit tile to prevent drift
                x = exitTile.x;
                y = exitTile.y;
                targetX = exitTile.x;
                targetY = exitTile.y;
                
                // Debug log - reached exit
                
                
                // Reset route index and generate the return route
                route.clear();
                routeIndex = 0;
                
                // Generate the route back to start by reusing the path to exit in reverse
                generateRouteToStart(mapModel);
                
                // Set first waypoint as target if route was generated successfully
                if (!route.isEmpty()) {
                    Point waypoint = route.get(0);
                    targetX = waypoint.x;
                    targetY = waypoint.y;
                    
                } else {
                    // No route found, try direct path
                    
                    route.add(startTile);
                    targetX = startTile.x;
                    targetY = startTile.y;
                }
                
                return true;
            }
            
            // Check if we've reached the start tile while returning
            if (state == JeepState.RETURNING && isAtStartTile()) {
                state = JeepState.WAITING;
                route.clear();
                
                // Ensure we're exactly on the start tile to prevent drift
                x = startTile.x;
                y = startTile.y;
                targetX = startTile.x;
                targetY = startTile.y;
                
                return true;
            }
            
            // If we've reached the end of the route, handle based on state
            if (routeIndex >= route.size()) {
                if (state == JeepState.TOURING) {
                    generateRouteToExit(mapModel);
                } else if (state == JeepState.RETURNING) {
                    generateRouteToStart(mapModel);
                }
                routeIndex = 0;
                if (route.isEmpty()) return false;
            }
            
            // Set new target
            if (routeIndex < route.size()) {
                Point waypoint = route.get(routeIndex);
                targetX = waypoint.x;
                targetY = waypoint.y;
            }
            
            return true;
        } else {
            // Move towards target - making sure to move directly along the road
            if (distance > 0) {
                // Calculate step size based on movement speed
                double step = MOVEMENT_SPEED;
                
                // Ensure the jeep stays exactly on the grid lines for better road alignment
                if (Math.abs(dx) > Math.abs(dy)) {
                    // Moving primarily horizontally
                    double moveX = (dx / distance) * step;
                    x += moveX;
                    // Only adjust Y if we're not close to the target Y
                    if (Math.abs(y - targetY) > GRID_SNAP_THRESHOLD) {
                        y += (dy / distance) * step;
                    } else {
                        y = targetY; // Snap to the exact Y coordinate
                    }
                } else {
                    // Moving primarily vertically
                    double moveY = (dy / distance) * step;
                    y += moveY;
                    // Only adjust X if we're not close to the target X
                    if (Math.abs(x - targetX) > GRID_SNAP_THRESHOLD) {
                        x += (dx / distance) * step;
                    } else {
                        x = targetX; // Snap to the exact X coordinate
                    }
                }
            }
            return true;
        }
    }
    
    /**
     * Check if the jeep is at the start tile
     * @return True if at start tile, false otherwise
     */
    private boolean isAtStartTile() {
        // Make sure startTile is not null
        if (startTile == null) return false;
        
        // Use a distance check instead of rounding for more precise positioning
        double distance = Math.sqrt(Math.pow(x - startTile.x, 2) + Math.pow(y - startTile.y, 2));
        boolean isAtStart = distance < 0.2; // Increased threshold for being "at" the tile
        
        // Debug log when we reach the start tile
        if (isAtStart && state == JeepState.RETURNING) {
            
        }
        
        return isAtStart;
    }
    
    /**
     * Check if the jeep is at the exit tile
     * @return True if at exit tile, false otherwise
     */
    private boolean isAtExitTile() {
        if (exitTile == null) return false;
        
        // Use a distance check instead of rounding for more precise positioning
        double distance = Math.sqrt(Math.pow(x - exitTile.x, 2) + Math.pow(y - exitTile.y, 2));
        boolean result = distance < 0.3; // Increased threshold for more reliable detection
        
        // Debug output
        if (state == JeepState.TOURING && distance < 1.0) {
            
        }
        
        return result;
    }
    
    /**
     * Find the exit tile in the map
     * @param mapModel The map model
     */
    private void findExitTile(MapModel mapModel) {
        for (int x = 0; x < mapModel.getWidth(); x++) {
            for (int y = 0; y < mapModel.getHeight(); y++) {
                if (mapModel.getTileAt(x, y) == MapModel.TileType.EXIT) {
                    exitTile = new Point(x, y);
                    return;
                }
            }
        }
    }
    
    /**
     * Load tourists into the jeep (auto-loads when in waiting mode at start tile)
     */
    private void loadTourists() {
        // Don't load if already full
        if (tourists.size() >= MAX_PASSENGERS) return;
        
        // Generate random tourists
        int touristsToLoad = MAX_PASSENGERS - tourists.size();
        for (int i = 0; i < touristsToLoad; i++) {
            String name = "Tourist " + (i + 1);
            TouristModel tourist = new TouristModel(name);
            tourists.add(tourist);
        }
    }
    
    /**
     * Unload tourists at the exit tile and collect payment
     */
    private void unloadTourists() {
        if (tourists.isEmpty()) return;
        
        // Calculate satisfaction and collect payment for each tourist
        int totalPayment = 0;
        int animalCount = countAnimalsOnMap();
        
        for (TouristModel tourist : tourists) {
            tourist.calculateSatisfaction(animalCount, roadLength);
            int payment = tourist.calculatePayment();
            totalPayment += payment;
        }
        
        // Add money to player's account
        if (totalPayment > 0 && gameStateModel != null) {
            gameStateModel.addMoney(totalPayment);
        }
        
        // Clear tourists
        tourists.clear();
    }
    
    /**
     * Count animals on the map (used for tourist satisfaction)
     * @return Number of animals on the map
     */
    private int countAnimalsOnMap() {
        // This would typically use the map model to count animals
        // For now, return a default value that can be updated later
        return 10;
    }
    
    /**
     * Update the jeep's orientation based on movement direction
     * @param dx The x-direction change
     * @param dy The y-direction change
     */
    private void updateOrientation(double dx, double dy) {
        if (Math.abs(dx) > Math.abs(dy)) {
            // Horizontal movement is dominant
            orientation = dx > 0 ? "right" : "left";
        } else if (Math.abs(dy) > 0) {
            // Vertical movement is dominant
            orientation = dy > 0 ? "down" : "up";
        }
    }
    
    /**
     * Generate a route to the exit tile using BFS pathfinding
     * @param mapModel The map model for reference
     */
    private void generateRouteToExit(MapModel mapModel) {
        // Ensure we have an exit tile
        if (exitTile == null) {
            findExitTile(mapModel);
        }
        
        if (exitTile != null) {
            // Always use fixed grid positions
            int startX = (int) x;
            int startY = (int) y;
            
            // Force position to be on a valid road tile before pathfinding
            if (!canMoveTo(startX, startY, mapModel)) {
                Point nearestRoad = findNearestRoad(startX, startY, mapModel);
                if (nearestRoad != null) {
                    x = nearestRoad.x;
                    y = nearestRoad.y;
                    startX = nearestRoad.x;
                    startY = nearestRoad.y;
                } else {
                    // Can't find a valid road, stay where we are
                    route = new ArrayList<>();
                    return;
                }
            }
            
            // Make sure we use exact integer coordinates everywhere
            route = findPathToDestination(startX, startY, exitTile.x, exitTile.y, mapModel);
            
            // Store the route to exit for reuse when returning
            routeToExit = new ArrayList<>(route);
            
            // Calculate road length for tourist satisfaction
            roadLength = route.size();
            
            // Validate the generated route - ensure every point is on a valid road
            validateRoute(mapModel);
        } else {
            route = new ArrayList<>();
        }
    }
    
    /**
     * Validate the generated route to ensure all points are on valid roads
     * and each point is properly connected to the next one
     * @param mapModel The map model for reference
     */
    private void validateRoute(MapModel mapModel) {
        List<Point> validRoute = new ArrayList<>();
        
        // First check if route is empty
        if (route.isEmpty()) {
            return;
        }
        
        // Add the first point if it's valid
        if (canMoveTo((int)route.get(0).x, (int)route.get(0).y, mapModel)) {
            validRoute.add(route.get(0));
        }
        
        // Now check each subsequent point to ensure it's connected to the previous one
        for (int i = 1; i < route.size(); i++) {
            Point current = route.get(i);
            Point previous = route.get(i-1);
            
            // Check if the current point is valid and properly connected to the previous one
            if (canMoveTo((int)current.x, (int)current.y, mapModel) && 
                isConnectedRoad((int)previous.x, (int)previous.y, (int)current.x, (int)current.y, mapModel)) {
                validRoute.add(current);
            } else {
                break; // Stop at first invalid connection
            }
        }
        
        // If the valid route is empty but original had points, something's wrong
        if (validRoute.isEmpty() && !route.isEmpty()) {
            // Try to get a valid starting point
            Point start = new Point((int)x, (int)y);
            if (canMoveTo(start.x, start.y, mapModel)) {
                validRoute.add(start);
            } else {
                Point nearestRoad = findNearestRoad(start.x, start.y, mapModel);
                if (nearestRoad != null) {
                    validRoute.add(nearestRoad);
                }
            }
        }
        
        // Debug info
        if (validRoute.size() < route.size()) {
            
        }
        
        // Replace route with validated version
        route = validRoute;
        
        // Also update routeToExit if in TOURING state
        if (state == JeepState.TOURING) {
            routeToExit = new ArrayList<>(validRoute);
        }
    }
    
    /**
     * Generate a route to the start tile using BFS pathfinding
     * @param mapModel The map model for reference 
     */
    private void generateRouteToStart(MapModel mapModel) {
        
        
        // Try to use a very simple approach first: create a direct route to start
        int startX = (int) x;
        int startY = (int) y;
        
        // Make sure startTile is not null
        if (startTile == null) {
            // Try to find the start tile
            for (int i = 0; i < mapModel.getWidth(); i++) {
                for (int j = 0; j < mapModel.getHeight(); j++) {
                    if (mapModel.getTileAt(i, j) == MapModel.TileType.START) {
                        startTile = new Point(i, j);
                        break;
                    }
                }
                if (startTile != null) break;
            }
            
            // If still null, we can't find a path
            if (startTile == null) {
                
                route = new ArrayList<>();
                return;
            }
        }
        
        // Try using standard pathfinding
        
        // Use BFS to find path to start with exact integer coordinates
        route = findPathToDestination(startX, startY, startTile.x, startTile.y, mapModel);
        
        // If pathfinding worked, we're done
        if (!route.isEmpty()) {
            
            return;
        }
        
        // If pathfinding failed, try using the original route in reverse
        if (routeToExit != null && !routeToExit.isEmpty()) {
            
            
            route = new ArrayList<>();
            
            // Add points in reverse order (from exit to start)
            for (int i = routeToExit.size() - 1; i >= 0; i--) {
                route.add(new Point(routeToExit.get(i))); // Create a new point to avoid reference issues
            }
            
            // If we don't end at the start tile, try to add it
            if (!route.isEmpty() && !route.get(route.size() - 1).equals(startTile)) {
                route.add(new Point(startTile));
            }
            
            
            return;
        }
        
        // Last resort: just add a direct route to the start tile
        
        route = new ArrayList<>();
        route.add(new Point(startTile));
    }
    
    /**
     * Validate the return route to ensure proper road connectivity
     * @param mapModel The map model for reference
     */
    private void validateReturnRoute(MapModel mapModel) {
        List<Point> validRoute = new ArrayList<>();
        
        // First check if route is empty
        if (route.isEmpty()) {
            
            return;
        }
        
        // Get current position as starting point
        Point currentPos = new Point((int)x, (int)y);
        
        // Debug starting point
        
        
        // Add the first route point if it's valid and connected to current position
        Point firstPoint = route.get(0);
        if (canMoveTo((int)firstPoint.x, (int)firstPoint.y, mapModel)) {
            // If directly connected to current position, add it
            if (isConnectedRoad((int)currentPos.x, (int)currentPos.y, 
                               (int)firstPoint.x, (int)firstPoint.y, mapModel)) {
                validRoute.add(firstPoint);
                
            } else {
                
                
                // Try to find a connecting point
                Point connector = findConnectingRoad((int)currentPos.x, (int)currentPos.y, 
                                                  (int)firstPoint.x, (int)firstPoint.y, mapModel);
                if (connector != null) {
                    
                    validRoute.add(connector);
                    validRoute.add(firstPoint);
                } else {
                    
                    validRoute.add(firstPoint); // Add it anyway and hope for the best
                }
            }
        } else {
            
        }
        
        // Now check each subsequent point to ensure it's connected to the previous one
        for (int i = 1; i < route.size(); i++) {
            Point current = route.get(i);
            
            // If validRoute is empty, we can't continue
            if (validRoute.isEmpty()) {
                
                if (canMoveTo((int)current.x, (int)current.y, mapModel)) {
                    validRoute.add(current);
                }
                continue;
            }
            
            Point previous = validRoute.get(validRoute.size() - 1);
            
            // Check if the current point is valid and properly connected to the previous one
            if (canMoveTo((int)current.x, (int)current.y, mapModel)) {
                if (isConnectedRoad((int)previous.x, (int)previous.y, 
                                  (int)current.x, (int)current.y, mapModel)) {
                    validRoute.add(current);
                } else {
                    
                    
                    // Try to find a connecting point
                    Point connector = findConnectingRoad((int)previous.x, (int)previous.y, 
                                                     (int)current.x, (int)current.y, mapModel);
                    if (connector != null) {
                        
                        validRoute.add(connector);
                        validRoute.add(current);
                    } else {
                        
                        break;
                    }
                }
            } else {
                
                break;
            }
        }
        
        // Debug info
        if (validRoute.size() < route.size()) {
            
        }
        
        // Replace route with validated version
        route = validRoute;
        
        // If the route is empty now, create a direct path
        if (route.isEmpty()) {
            
            route.add(new Point(startTile));
        }
    }
    
    /**
     * Find a connecting road point between two disconnected points
     */
    private Point findConnectingRoad(int x1, int y1, int x2, int y2, MapModel mapModel) {
        // Try to find a road tile that connects these two points
        
        // Case 1: Check if moving first horizontally then vertically works
        int midX = x2;
        int midY = y1;
        
        if (canMoveTo(midX, midY, mapModel) && 
            isConnectedRoad(x1, y1, midX, midY, mapModel) && 
            isConnectedRoad(midX, midY, x2, y2, mapModel)) {
            return new Point(midX, midY);
        }
        
        // Case 2: Check if moving first vertically then horizontally works
        midX = x1;
        midY = y2;
        
        if (canMoveTo(midX, midY, mapModel) && 
            isConnectedRoad(x1, y1, midX, midY, mapModel) && 
            isConnectedRoad(midX, midY, x2, y2, mapModel)) {
            return new Point(midX, midY);
        }
        
        // No connector found
        return null;
    }
    
    /**
     * Find a path from start to destination using BFS algorithm
     * with strict road connectivity checks to prevent jumping across disconnected roads
     */
    private List<Point> findPathToDestination(int startX, int startY, int destX, int destY, MapModel mapModel) {
        // Exact integer positions - ensure we're starting with whole numbers
        startX = (int)startX;
        startY = (int)startY;
        destX = (int)destX;
        destY = (int)destY;
        
        // Debug info
        
        
        // Verify that start and destination are valid positions (on roads)
        if (!canMoveTo(startX, startY, mapModel)) {
            Point nearest = findNearestRoad(startX, startY, mapModel);
            if (nearest != null) {
                startX = nearest.x;
                startY = nearest.y;
                
            } else {
                // Can't find valid start position
                
                return new ArrayList<>();
            }
        }
        
        if (!canMoveTo(destX, destY, mapModel)) {
            Point nearest = findNearestRoad(destX, destY, mapModel);
            if (nearest != null) {
                destX = nearest.x;
                destY = nearest.y;
                
            } else {
                // Can't find valid destination
                
                return new ArrayList<>();
            }
        }
        
        // Check if start and destination are the same
        if (startX == destX && startY == destY) {
            
            List<Point> singlePointPath = new ArrayList<>();
            singlePointPath.add(new Point(destX, destY));
            return singlePointPath;
        }
        
        // List to store the final path
        List<Point> path = new ArrayList<>();
        
        // Queue for BFS
        Queue<Point> queue = new LinkedList<>();
        
        // Set to track visited tiles
        Set<Point> visited = new HashSet<>();
        
        // Map to store parent nodes for reconstructing the path
        Map<Point, Point> parentMap = new HashMap<>();
        
        // Start tile
        Point start = new Point(startX, startY);
        
        // Add the starting point to the queue and mark as visited
        queue.add(start);
        visited.add(start);
        
        // Destination tile
        Point dest = new Point(destX, destY);
        
        // Direction arrays for exploring in 4 directions (up, right, down, left)
        int[] dx = {0, 1, 0, -1};
        int[] dy = {-1, 0, 1, 0};
        
        // BFS algorithm
        boolean pathFound = false;
        int iterations = 0;
        final int MAX_ITERATIONS = 1000; // Safety limit
        
        while (!queue.isEmpty() && !pathFound && iterations < MAX_ITERATIONS) {
            iterations++;
            Point current = queue.poll();
            
            // If we've reached the destination
            if (current.x == dest.x && current.y == dest.y) {
                pathFound = true;
                break;
            }
            
            // Explore in all four directions
            for (int i = 0; i < 4; i++) {
                int newX = current.x + dx[i];
                int newY = current.y + dy[i];
                Point newPoint = new Point(newX, newY);
                
                // Check if the new point is valid and not visited
                // AND ensure it is a valid road tile connected to the current tile
                if (!visited.contains(newPoint)) {
                    boolean validMove = canMoveTo(newX, newY, mapModel) && 
                                        isConnectedRoad(current.x, current.y, newX, newY, mapModel);
                    
                    if (validMove) {
                        queue.add(newPoint);
                        visited.add(newPoint);
                        parentMap.put(newPoint, current);
                    }
                }
            }
        }
        
        if (iterations >= MAX_ITERATIONS) {
            
        }
        
        // Reconstruct the path if found
        if (pathFound) {
            Point current = dest;
            while (current != null && !current.equals(start)) {
                path.add(current);
                current = parentMap.get(current);
            }
            // Reverse the path to get start to destination order
            Collections.reverse(path);
            
            // Additional validation: check that each step in the path is valid
            boolean validPath = true;
            Point prev = start;
            
            for (Point p : path) {
                if (!isConnectedRoad(prev.x, prev.y, p.x, p.y, mapModel)) {
                    validPath = false;
                    break;
                }
                prev = p;
            }
            
            if (!validPath) {
                
                return new ArrayList<>();
            }
            
            // Log the path
            
            return path;
        }
        
        // If no path found, return empty path
        
        return new ArrayList<>();
    }
    
    /**
     * Check if two adjacent road tiles are connected
     */
    private boolean isConnectedRoad(int x1, int y1, int x2, int y2, MapModel mapModel) {
        // IMPORTANT: Only allow movement between directly adjacent tiles
        // This is critical to prevent cutting across unconnected roads
        
        // First check if the tiles are directly adjacent (no diagonal movement)
        int dx = Math.abs(x2 - x1);
        int dy = Math.abs(y2 - y1);
        
        if (!((dx == 1 && dy == 0) || (dx == 0 && dy == 1))) {
            return false;
        }
        
        // Now check if both tiles are valid road tiles
        boolean firstValid = canMoveTo(x1, y1, mapModel);
        boolean secondValid = canMoveTo(x2, y2, mapModel);
        
        if (!firstValid || !secondValid) {
            return false;
        }
        
        // For START/EXIT tiles, always consider them connected to any adjacent road
        MapModel.TileType firstType = mapModel.getTileAt(x1, y1);
        MapModel.TileType secondType = mapModel.getTileAt(x2, y2);
        
        boolean isStartOrExit1 = (firstType == MapModel.TileType.START || firstType == MapModel.TileType.EXIT);
        boolean isStartOrExit2 = (secondType == MapModel.TileType.START || secondType == MapModel.TileType.EXIT);
        
        // If either tile is START or EXIT, consider it connected to any adjacent road
        if (isStartOrExit1 || isStartOrExit2) {
            return true;
        }
        
        // Additional check: Verify both are road tiles (this might be redundant with canMoveTo)
        boolean isRoad1 = mapModel.isRoadAt(x1, y1);
        boolean isRoad2 = mapModel.isRoadAt(x2, y2);
        
        if (!isRoad1 || !isRoad2) {
            return false;
        }
        
        // Both are valid road tiles and they're directly adjacent
        return true;
    }
    
    /**
     * Find the nearest road tile
     * @param x The x coordinate
     * @param y The y coordinate
     * @param mapModel The map model for reference
     * @return A Point representing the nearest road, or null if none found
     */
    private Point findNearestRoad(int x, int y, MapModel mapModel) {
        int maxDistance = 10; // Maximum search distance
        Point nearest = null;
        double nearestDist = Double.MAX_VALUE;
        
        for (int dx = -maxDistance; dx <= maxDistance; dx++) {
            for (int dy = -maxDistance; dy <= maxDistance; dy++) {
                int newX = x + dx;
                int newY = y + dy;
                
                // Check if this position is within bounds and is a road
                if (newX >= 0 && newX < mapModel.getWidth() && 
                    newY >= 0 && newY < mapModel.getHeight() && 
                    mapModel.isRoadAt(newX, newY)) {
                    
                    double dist = Math.sqrt(dx*dx + dy*dy);
                    if (dist < nearestDist) {
                        nearestDist = dist;
                        nearest = new Point(newX, newY);
                    }
                }
            }
        }
        
        return nearest;
    }
    
    /**
     * Check if the jeep can move to a specified position
     * @param x The target x coordinate
     * @param y The target y coordinate
     * @param mapModel The map model for reference
     * @return True if the jeep can move to the position, false otherwise
     */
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
    
    /**
     * Start the tour by transitioning to TOURING state and generating a route to exit
     */
    public void startTour(MapModel mapModel) {
        if (state == JeepState.WAITING && tourists.size() > 0) {
            // Critical fix: Always set to exact integer coordinates and THEN set target
            x = (int)startTile.x;
            y = (int)startTile.y;
            targetX = (int)startTile.x;
            targetY = (int)startTile.y;
            
            // Reset route completely
            route.clear();
            routeToExit.clear();
            routeIndex = 0;
            
            // Transition to touring state
            state = JeepState.TOURING;
            
            // Generate route to exit tile
            generateRouteToExit(mapModel);
            
            // Set first waypoint as target if route was generated
            if (!route.isEmpty()) {
                Point waypoint = route.get(0);
                targetX = waypoint.x;
                targetY = waypoint.y;
            } else {
                state = JeepState.WAITING;
            }
        }
    }
    
    /**
     * Get the current state of the jeep
     * @return The jeep state
     */
    public JeepState getState() {
        return state;
    }
    
    /**
     * Get the number of tourists currently in the jeep
     * @return Number of tourists
     */
    public int getTouristCount() {
        return tourists.size();
    }
    
    /**
     * Get the list of tourists
     * @return List of tourists
     */
    public List<TouristModel> getTourists() {
        return tourists;
    }
    
    /**
     * Get the jeep's ID
     * @return The jeep's ID
     */
    public int getId() {
        return id;
    }
    
    /**
     * Get the jeep's X position
     * @return The X position
     */
    public double getX() {
        return x;
    }
    
    /**
     * Get the jeep's Y position
     * @return The Y position
     */
    public double getY() {
        return y;
    }
    
    /**
     * Set the jeep's position
     * @param x The new X position
     * @param y The new Y position
     */
    public void setPosition(double x, double y) {
        this.x = x;
        this.y = y;
    }
    
    /**
     * Check if the jeep is active
     * @return True if active, false otherwise
     */
    public boolean isActive() {
        return active;
    }
    
    /**
     * Set the jeep's active state
     * @param active The new active state
     */
    public void setActive(boolean active) {
        this.active = active;
    }
    
    /**
     * Check if the jeep is rented
     * @return True if rented, false otherwise
     */
    public boolean isRented() {
        return rented;
    }
    
    /**
     * Set the jeep's rented state
     * @param rented The new rented state
     */
    public void setRented(boolean rented) {
        this.rented = rented;
    }
    
    /**
     * Get the jeep's orientation
     * @return The orientation ("up", "down", "left", "right")
     */
    public String getOrientation() {
        return orientation;
    }
} 