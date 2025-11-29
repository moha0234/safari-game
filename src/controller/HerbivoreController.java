package controller;

import model.MapModel;
import model.animal.Herbivore;
import view.HerbivoreView;

/**
 * HerbivoreController - Controls the behavior of herbivores
 * This class extends AnimalController to provide herbivore-specific behavior
 */
public class HerbivoreController extends AnimalController {
    private Herbivore herbivore;
    private HerbivoreView herbivoreView;
    
    public HerbivoreController(Herbivore herbivore, HerbivoreView view, MapModel mapModel) {
        super(herbivore, view, mapModel);
        this.herbivore = herbivore;
        this.herbivoreView = view;
    }
    
    @Override
    public void update() {
        super.update();
        
        // Additional herbivore-specific update logic can be added here
    }
    
    public Herbivore getHerbivore() {
        return herbivore;
    }
    
    public HerbivoreView getHerbivoreView() {
        return herbivoreView;
    }
} 