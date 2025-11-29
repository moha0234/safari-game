package controller;

import java.awt.Point;
import java.util.List;
import java.util.Map;
import javax.swing.JOptionPane;
import model.DroneModel;
import model.MapModel;
import model.poacher.PoacherBase;
import view.DroneView;

public class DroneController {
    private DroneModel model;
    private DroneView view;
    private MapModel mapModel;
    
    public DroneController(DroneModel model, DroneView view, MapModel mapModel) {
        this.model = model;
        this.view = view;
        this.mapModel = mapModel;
    }
    
    public void update() {
        model.update(mapModel);
        
        if (model.isCharging()) {
            updateDronePositionInMapModel();
        }
    }
    
    private void findNearestCharger() {
    }
    
    public boolean validateDronePurchase() {
        if (!DroneModel.canPurchaseDrone(mapModel)) {
            JOptionPane.showMessageDialog(null,
                "You must purchase and install a charger before buying a drone.",
                "Purchase Error",
                JOptionPane.ERROR_MESSAGE);
            return false;
        }
        return true;
    }
    
    public DroneModel getModel() {
        return model;
    }
    
    public DroneView getView() {
        return view;
    }
    
    public List<PoacherBase> getDetectedPoachers() {
        return model.getDetectedPoachers();
    }
    
    private void updateDronePositionInMapModel() {
        Point oldPosition = null;
        
        for (Map.Entry<Point, DroneModel> entry : mapModel.getDroneModels().entrySet()) {
            if (entry.getValue() == model) {
                oldPosition = entry.getKey();
                break;
            }
        }
        
        if (oldPosition != null) {
            mapModel.getDroneModels().remove(oldPosition);
            
            Point newPos = new Point((int)model.getCurrentX(), (int)model.getCurrentY());
            mapModel.getDroneModels().put(newPos, model);
        } else {
            
        }
    }
}