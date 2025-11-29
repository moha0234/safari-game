package controller;

import model.MapModel;
import model.animal.Carnivore;
import view.CarnivoreView;

/**
 * CarnivoreController - Controls the behavior of carnivores
 * This class extends AnimalController to provide carnivore-specific behavior
 */
public class CarnivoreController extends AnimalController {
    private Carnivore carnivore;
    private CarnivoreView carnivoreView;
    
    public CarnivoreController(Carnivore carnivore, CarnivoreView view, MapModel mapModel) {
        super(carnivore, view, mapModel);
        this.carnivore = carnivore;
        this.carnivoreView = view;
    }
    
    @Override
    public void update() {
        super.update();
        
        // Additional carnivore-specific update logic can be added here
    }
    
    public Carnivore getCarnivore() {
        return carnivore;
    }
    
    public CarnivoreView getCarnivoreView() {
        return carnivoreView;
    }
} 