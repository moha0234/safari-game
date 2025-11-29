package controller;

import model.DayNightModel;
import model.TimerModel;
import view.DayNightView;
import view.GameMapView;

public class DayNightController {
    private DayNightModel model;
    private DayNightView view;
    private TimerModel timerModel;
    private GameMapView gameMapView;
    
    public DayNightController(DayNightModel model, DayNightView view, TimerModel timerModel, GameMapView gameMapView) {
        this.model = model;
        this.view = view;
        this.timerModel = timerModel;
        this.gameMapView = gameMapView;
        
        // Add timer listener to update day/night cycle
        timerModel.addListener(new TimerModel.TimerListener() {
            @Override
            public void onTimeUpdate(int hours, int days, int weeks, int months) {
                updateDayNightCycle(hours);
            }
        });
    }
    
    private void updateDayNightCycle(int hours) {
        model.update(hours);
        gameMapView.repaintMap();
    }
    
    public boolean isVisibleAtNight(int x, int y) {
        return view.isVisibleAtNight(x, y);
    }
    
    public void applyDayNightEffect(java.awt.Graphics2D g2d, int tileSize) {
        view.applyDayNightEffect(g2d, tileSize);
    }
    
    public DayNightModel getModel() {
        return model;
    }
} 