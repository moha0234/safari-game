package controller;

import java.awt.Point;
import model.ChargerModel;
import model.MapModel;
import view.ChargerView;

public class ChargerController {
    private ChargerModel model;
    private ChargerView view;
    private MapModel mapModel;
    
    public ChargerController(ChargerModel model, ChargerView view, MapModel mapModel) {
        this.model = model;
        this.view = view;
        this.mapModel = mapModel;
    }
    
    public void update() {
        if (model.isCharging()) {
        }
    }
    
    public boolean isInRange(Point point) {
        return model.isInRange(point);
    }
    
    public void setCharging(boolean charging) {
        model.setCharging(charging);
    }
    
    public ChargerModel getModel() {
        return model;
    }
    
    public ChargerView getView() {
        return view;
    }
} 