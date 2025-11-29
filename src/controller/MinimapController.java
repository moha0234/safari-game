package controller;

import java.awt.Point;
import java.beans.PropertyChangeEvent;
import java.beans.PropertyChangeListener;
import model.MinimapModel;
import model.MapModel;
import view.MinimapView;

/**
 * MinimapController - Controller for the minimap
 * This class follows the MVC pattern as the Controller component
 */
public class MinimapController implements PropertyChangeListener {
    private MinimapModel minimapModel;
    private MinimapView minimapView;
    private MapModel mapModel;

    /**
     * Constructor for MinimapController
     * @param minimapModel The minimap model
     * @param minimapView The minimap view
     * @param mapModel The map model
     */
    public MinimapController(MinimapModel minimapModel, MinimapView minimapView, MapModel mapModel) {
        this.minimapModel = minimapModel;
        this.minimapView = minimapView;
        this.mapModel = mapModel;

        // Add property change listener to the minimap view
        minimapView.addPropertyChangeListener(this);
    }

    /**
     * Handle property change events from the minimap view
     * @param evt The property change event
     */
    @Override
    public void propertyChange(PropertyChangeEvent evt) {
        String propertyName = evt.getPropertyName();

        if ("minimapClick".equals(propertyName)) {
            Point clickPoint = (Point) evt.getNewValue();
            handleMinimapInteraction(clickPoint);
        } else if ("minimapDrag".equals(propertyName)) {
            Point dragPoint = (Point) evt.getNewValue();
            handleMinimapInteraction(dragPoint);
        }
    }

    /**
     * Handle minimap interaction (click or drag)
     * @param mapPoint The point on the map where the interaction occurred
     */
    private void handleMinimapInteraction(Point mapPoint) {
        // Calculate the viewport center
        int viewportWidth = minimapModel.getViewportWidth();
        int viewportHeight = minimapModel.getViewportHeight();

        // Calculate the new viewport position
        int newViewportX = mapPoint.x - viewportWidth / 2;
        int newViewportY = mapPoint.y - viewportHeight / 2;

        // Update the minimap viewport
        minimapModel.updateViewport(newViewportX, newViewportY, viewportWidth, viewportHeight);

        // Update the minimap view
        minimapView.updateMinimapImage();
    }

    /**
     * Update the minimap when the map changes
     */
    public void updateMinimap() {
        // Get the current viewport position and size from the minimap model
        int viewportX = minimapModel.getViewportX();
        int viewportY = minimapModel.getViewportY();
        int viewportWidth = minimapModel.getViewportWidth();
        int viewportHeight = minimapModel.getViewportHeight();

        // Update the minimap model
        minimapModel.updateViewport(viewportX, viewportY, viewportWidth, viewportHeight);

        // Update the minimap view
        minimapView.updateMinimapImage();
    }
}