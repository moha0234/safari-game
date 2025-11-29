package model;

/**
 * WaterSource - Represents a water source in the game
 * This class provides functionality for animals to drink from water sources
 */
public class WaterSource {
    private int x;
    private int y;
    private MapModel.TileType type;
    
    /**
     * Constructor for WaterSource
     * @param x The x coordinate of the water source
     * @param y The y coordinate of the water source
     * @param type The type of water source (POND)
     */
    public WaterSource(int x, int y, MapModel.TileType type) {
        this.x = x;
        this.y = y;
        this.type = type;
    }
    
    /**
     * Check if the specified coordinates are a water source
     * @param x The x coordinate to check
     * @param y The y coordinate to check
     * @param mapModel The map model to check against
     * @return true if the coordinates are a water source
     */
    public static boolean isWaterSource(int x, int y, MapModel mapModel) {
        MapModel.TileType tileType = mapModel.getTileAt(x, y);
        return tileType == MapModel.TileType.POND;
    }
    
    /**
     * Get the x coordinate of the water source
     * @return The x coordinate
     */
    public int getX() {
        return x;
    }
    
    /**
     * Get the y coordinate of the water source
     * @return The y coordinate
     */
    public int getY() {
        return y;
    }
    
    /**
     * Get the type of water source
     * @return The type of water source
     */
    public MapModel.TileType getType() {
        return type;
    }
}
