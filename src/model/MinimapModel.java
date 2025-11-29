package model;

import java.awt.Point;
import java.awt.Rectangle;
import java.beans.PropertyChangeListener;
import java.beans.PropertyChangeSupport;

/**
 * MinimapModel - Model for the minimap
 * This class follows the MVC pattern as the Model component
 */
public class MinimapModel {
    private PropertyChangeSupport propertyChangeSupport;
    private int viewportX;
    private int viewportY;
    private int viewportWidth;
    private int viewportHeight;
    private int mapSize;
    private int tileSize;
    private MapModel mapModel;
    private static final int MINIMAP_SIZE = 150; // Reduced from 200 to 150 pixels

    /**
     * Constructor for MinimapModel
     * @param mapModel The map model
     * @param mapSize The size of the map grid
     * @param tileSize The size of each tile
     */
    public MinimapModel(MapModel mapModel, int mapSize, int tileSize) {
        this.propertyChangeSupport = new PropertyChangeSupport(this);
        this.mapModel = mapModel;
        this.mapSize = mapSize;
        this.tileSize = tileSize;
        this.viewportX = 0;
        this.viewportY = 0;
        this.viewportWidth = 0;
        this.viewportHeight = 0;
    }

    /**
     * Add a property change listener
     * @param listener The listener to add
     */
    public void addPropertyChangeListener(PropertyChangeListener listener) {
        propertyChangeSupport.addPropertyChangeListener(listener);
    }

    /**
     * Remove a property change listener
     * @param listener The listener to remove
     */
    public void removePropertyChangeListener(PropertyChangeListener listener) {
        propertyChangeSupport.removePropertyChangeListener(listener);
    }

    /**
     * Update the viewport position and size
     * @param x The x position of the viewport
     * @param y The y position of the viewport
     * @param width The width of the viewport
     * @param height The height of the viewport
     */
    public void updateViewport(int x, int y, int width, int height) {
        int oldX = this.viewportX;
        int oldY = this.viewportY;
        int oldWidth = this.viewportWidth;
        int oldHeight = this.viewportHeight;

        this.viewportX = x;
        this.viewportY = y;
        this.viewportWidth = width;
        this.viewportHeight = height;

        propertyChangeSupport.firePropertyChange("viewportX", oldX, x);
        propertyChangeSupport.firePropertyChange("viewportY", oldY, y);
        propertyChangeSupport.firePropertyChange("viewportWidth", oldWidth, width);
        propertyChangeSupport.firePropertyChange("viewportHeight", oldHeight, height);
    }

    /**
     * Get the x position of the viewport
     * @return The x position of the viewport
     */
    public int getViewportX() {
        return viewportX;
    }

    /**
     * Get the y position of the viewport
     * @return The y position of the viewport
     */
    public int getViewportY() {
        return viewportY;
    }

    /**
     * Get the width of the viewport
     * @return The width of the viewport
     */
    public int getViewportWidth() {
        return viewportWidth;
    }

    /**
     * Get the height of the viewport
     * @return The height of the viewport
     */
    public int getViewportHeight() {
        return viewportHeight;
    }

    /**
     * Get the size of the map grid
     * @return The size of the map grid
     */
    public int getMapSize() {
        return mapSize;
    }

    /**
     * Get the size of each tile
     * @return The size of each tile
     */
    public int getTileSize() {
        return tileSize;
    }

    /**
     * Get the fixed size of the minimap
     * @return The size of the minimap in pixels
     */
    public int getMinimapSize() {
        return MINIMAP_SIZE;
    }

    /**
     * Get the scale factor for converting between map and minimap coordinates
     * @return The scale factor
     */
    public double getScaleFactor() {
        return (double) MINIMAP_SIZE / (mapSize * tileSize);
    }

    /**
     * Get the map model
     * @return The map model
     */
    public MapModel getMapModel() {
        return mapModel;
    }

    /**
     * Convert minimap coordinates to map coordinates
     * @param minimapX The x coordinate on the minimap
     * @param minimapY The y coordinate on the minimap
     * @return The corresponding point on the map
     */
    public Point minimapToMap(int minimapX, int minimapY) {
        double scale = (double) (mapSize * tileSize) / MINIMAP_SIZE;
        int mapX = (int) (minimapX * scale);
        int mapY = (int) (minimapY * scale);
        return new Point(mapX, mapY);
    }

    /**
     * Get the viewport rectangle in minimap coordinates
     * @return The viewport rectangle
     */
    public Rectangle getViewport() {
        double scale = getScaleFactor();
        int x = (int) (viewportX * scale);
        int y = (int) (viewportY * scale);
        int width = (int) (viewportWidth * scale);
        int height = (int) (viewportHeight * scale);
        return new Rectangle(x, y, width, height);
    }
}