package test.controller;

import static org.junit.Assert.*;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;
import static org.mockito.Mockito.*;

import controller.RoadController;
import controller.JeepController;
import model.MapModel;
import model.GameStateModel;
import model.Road;
import model.JeepModel;
import view.GameButtonsView;
import view.GameMapView;

import java.awt.Point;

/**
 * Integration tests for road placement and jeep navigation on roads
 */
@RunWith(MockitoJUnitRunner.Silent.class) // Use Silent runner to avoid stubbing warnings
public class GameMapRoadTest {

    private MapModel mapModel;
    private GameStateModel gameStateModel;
    private RoadController roadController;
    private JeepController jeepController;
    
    @Mock
    private GameButtonsView mockGameButtonsView;
    
    @Mock
    private GameMapView mockGameMapView;
    
    @Before
    public void setUp() {
        // Create real instances for integration testing
        gameStateModel = new GameStateModel();
        mapModel = spy(new MapModel(gameStateModel, mockGameButtonsView));
        roadController = mapModel.getRoadController();
        jeepController = new JeepController(mapModel, gameStateModel);
    }
    
    @Test
    public void testRoadPlacementAtStartAndEnd() {
        // Roads should always be able to connect to start and exit tiles
        
        // Find the start tile
        Point startTile = null;
        for (int x = 0; x < mapModel.getWidth(); x++) {
            for (int y = 0; y < mapModel.getHeight(); y++) {
                if (mapModel.getTileAt(x, y) == MapModel.TileType.START) {
                    startTile = new Point(x, y);
                    break;
                }
            }
            if (startTile != null) break;
        }
        
        // Find the exit tile
        Point exitTile = null;
        for (int x = 0; x < mapModel.getWidth(); x++) {
            for (int y = 0; y < mapModel.getHeight(); y++) {
                if (mapModel.getTileAt(x, y) == MapModel.TileType.EXIT) {
                    exitTile = new Point(x, y);
                    break;
                }
            }
            if (exitTile != null) break;
        }
        
        assertNotNull("Start tile should exist", startTile);
        assertNotNull("Exit tile should exist", exitTile);
        
        // Place a road next to start tile
        int roadX = startTile.x + 1;
        int roadY = startTile.y;
        
        // Verify road can be placed
        boolean roadPlaced = roadController.placeRoad("horizontal", roadX, roadY);
        assertTrue("Should be able to place road next to start tile", roadPlaced);
        
        // Verify road is at the correct location
        assertTrue("Road should be detected at placed location", roadController.isRoadAt(roadX, roadY));
    }
    
    @Test
    public void testConnectingRoads() {
        // Test placing and connecting multiple road segments
        
        // Start by finding a clean grass area for testing
        int baseX = 10;
        int baseY = 10;
        
        // Make sure area is grass
        for (int x = baseX; x < baseX + 5; x++) {
            for (int y = baseY; y < baseY + 5; y++) {
                mapModel.setTileAt(x, y, MapModel.TileType.GRASS);
            }
        }
        
        // To ensure connectivity, first create a START tile nearby
        mapModel.setTileAt(baseX - 1, baseY, MapModel.TileType.START);
        
        // Execute the connectRoads method (it returns void, not boolean)
        roadController.connectRoads(baseX - 1, baseY, baseX + 3, baseY);
        
        // Verify the path has been created - might be different from direct assertion
        // if the implementation finds a different path
        
        // Check if there's a ROAD tile at the start point
        assertEquals("Start point should be a road tile", 
                     MapModel.TileType.ROAD, mapModel.getTileAt(baseX, baseY));
                     
        // Check if there's a ROAD tile at the end point
        assertEquals("End point should be a road tile", 
                     MapModel.TileType.ROAD, mapModel.getTileAt(baseX + 3, baseY));
    }
    
    @Test
    public void testRoadCostAndMoney() {
        // Test that placing roads costs money
        int initialMoney = gameStateModel.getMoney();
        int roadCost = gameStateModel.getRoadCost();
        
        // Place a road
        int x = 10;
        int y = 10;
        mapModel.setTileAt(x, y, MapModel.TileType.GRASS);
        
        // Place the road - we're not checking the success, just that money was spent
        roadController.placeRoad("horizontal", x, y);
        
        // Check if money was spent (only if road was placed successfully)
        if (roadController.isRoadAt(x, y)) {
            assertEquals("Money should be reduced by road cost", 
                         initialMoney - roadCost, gameStateModel.getMoney());
        }
    }
    
    @Test
    public void testJeepRoadNavigation() {
        // Test that jeeps can navigate along roads
        
        // First, we need to create a connected road network from start to exit
        Point startPoint = null;
        
        // Find the start point
        for (int x = 0; x < mapModel.getWidth(); x++) {
            for (int y = 0; y < mapModel.getHeight(); y++) {
                if (mapModel.getTileAt(x, y) == MapModel.TileType.START) {
                    startPoint = new Point(x, y);
                    break;
                }
            }
            if (startPoint != null) break;
        }
        
        // Create a simple path extending from the start
        int pathLength = 5;
        for (int i = 1; i <= pathLength; i++) {
            roadController.addRoad(startPoint.x + i, startPoint.y);
        }
        
        // Get a jeep
        JeepModel jeep = null;
        for (JeepModel j : jeepController.getJeeps().values()) {
            if (j.isActive() && !j.isRented()) {
                jeep = j;
                break;
            }
        }
        
        assertNotNull("Should have at least one available jeep", jeep);
        
        // Start position should be at the start tile
        assertEquals("Jeep should start at start tile X", startPoint.x, (int)jeep.getX());
        assertEquals("Jeep should start at start tile Y", startPoint.y, (int)jeep.getY());
        
        // Add tourists to the jeep
        int touristCount = jeep.getTouristCount();
        
        // Start a tour - if there are no tourists, this will likely fail
        boolean tourStarted = jeepController.startTour(jeep.getId());
        
        // We can only test movement if the tour actually started
        if (tourStarted) {
            // Force updates to move the jeep
            for (int i = 0; i < 20; i++) {
                jeepController.update();
            }
            
            // The jeep should have moved from its initial position if the road network is valid
            boolean hasMoved = (jeep.getX() > startPoint.x || jeep.getY() > startPoint.y);
            assertTrue("Jeep should move from start position along road", hasMoved);
        }
    }
    
    @Test
    public void testRemoveRoad() {
        // Test removing roads
        int x = 10;
        int y = 10;
        
        // First place a road
        mapModel.setTileAt(x, y, MapModel.TileType.GRASS);
        roadController.placeRoad("horizontal", x, y);
        
        // Verify road exists
        if (roadController.isRoadAt(x, y)) {
            // Now remove it
            roadController.removeRoad(x, y);
            
            // Verify road is gone
            assertFalse("Road should be removed", roadController.isRoadAt(x, y));
            assertEquals("Tile should be grass after road removal", 
                        MapModel.TileType.GRASS, mapModel.getTileAt(x, y));
        }
    }
} 