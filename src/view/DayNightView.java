package view;

import model.DayNightModel;
import model.MapModel;
import model.animal.AnimalBase;
import model.ranger.RangerBase;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.beans.PropertyChangeEvent;
import java.beans.PropertyChangeListener;
import java.util.Map;

public class DayNightView implements PropertyChangeListener {
    private DayNightModel model;
    private MapModel mapModel;
    private static final Color NIGHT_COLOR = new Color(0, 0, 0, 120);
    private static final double RANGER_VISIBILITY_RANGE = 3.0; 
    
    public DayNightView(DayNightModel model, MapModel mapModel) {
        this.model = model;
        this.mapModel = mapModel;
        model.addPropertyChangeListener(this);
    }
    
    @Override
    public void propertyChange(PropertyChangeEvent evt) {
    }
    
    public void applyDayNightEffect(Graphics2D g2d, int tileSize) {
        if (!model.isDay()) {
            BufferedImage overlay = new BufferedImage(
                mapModel.getWidth() * tileSize,
                mapModel.getHeight() * tileSize,
                BufferedImage.TYPE_INT_ARGB
            );
            Graphics2D overlayG2d = overlay.createGraphics();
            
            overlayG2d.setColor(NIGHT_COLOR);
            overlayG2d.fillRect(0, 0, overlay.getWidth(), overlay.getHeight());
            
            for (RangerBase ranger : mapModel.getRangers()) {
                int rangerX = (int)ranger.getCurrentX();
                int rangerY = (int)ranger.getCurrentY();
                
                int range = (int)(RANGER_VISIBILITY_RANGE * tileSize);
                int centerX = rangerX * tileSize + tileSize / 2;
                int centerY = rangerY * tileSize + tileSize / 2;
                
                RadialGradientPaint gradient = new RadialGradientPaint(
                    centerX, centerY, range,
                    new float[]{0.0f, 1.0f},
                    new Color[]{new Color(0, 0, 0, 0), NIGHT_COLOR}
                );
                
                overlayG2d.setPaint(gradient);
                overlayG2d.fillOval(
                    centerX - range,
                    centerY - range,
                    range * 2,
                    range * 2
                );
            }
            
            for (int x = 0; x < mapModel.getWidth(); x++) {
                for (int y = 0; y < mapModel.getHeight(); y++) {
                    MapModel.TileType tileType = mapModel.getTileAt(x, y);
                    if (tileType == MapModel.TileType.GRASS ||
                        tileType == MapModel.TileType.TREE ||
                        tileType == MapModel.TileType.BUSH ||
                        tileType == MapModel.TileType.POND ||
                        tileType == MapModel.TileType.ROAD ||
                        tileType == MapModel.TileType.START ||
                        tileType == MapModel.TileType.EXIT) {
                        
                        overlayG2d.setColor(new Color(0, 0, 0, 0));
                        overlayG2d.fillRect(
                            x * tileSize,
                            y * tileSize,
                            tileSize,
                            tileSize
                        );
                    }
                }
            }
            
            g2d.drawImage(overlay, 0, 0, null);
            overlayG2d.dispose();
        }
    }
    
    public boolean isVisibleAtNight(int x, int y) {
        if (!model.isNight()) {
            return true;
        }
        for (RangerBase ranger : mapModel.getRangers()) {
            double dx = ranger.getCurrentX() - x;
            double dy = ranger.getCurrentY() - y;
            double distance = Math.sqrt(dx * dx + dy * dy);
            
            if (distance <= RANGER_VISIBILITY_RANGE) {
                return true;
            }
        }

        MapModel.TileType tileType = mapModel.getTileAt(x, y);
        return tileType == MapModel.TileType.GRASS ||
               tileType == MapModel.TileType.TREE ||
               tileType == MapModel.TileType.BUSH ||
               tileType == MapModel.TileType.POND ||
               tileType == MapModel.TileType.ROAD;
    }
} 