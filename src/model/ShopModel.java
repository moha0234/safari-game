package model;

import java.util.ArrayList;
import java.util.List;

/**
 * ShopModel - Manages the shop data and functionality
 * This class follows the MVC pattern as the Model component
 */
public class ShopModel {
    private List<ShopItemModel> items;
    private GameStateModel gameStateModel;
    
    public ShopModel(GameStateModel gameStateModel) {
        this.gameStateModel = gameStateModel;
        this.items = new ArrayList<>();
        initializeItems();
    }
    
    private void initializeItems() {
        // Add location chips
        items.add(new ShopItemModel(
            "location_chip",
            "Location Chip",
            "Track an animal's location at night",
            500, // Price
            "Equipment",
            "src/resources/SafariPics/location chip.png"
        ));
        
        // Add ponds
        items.add(new ShopItemModel("pond1", "Small Pond", "A small water feature", 500, "Pond", "src/resources/SafariPics/pond.png"));
        items.add(new ShopItemModel("pond2", "Medium Pond", "A medium-sized water feature", 1000, "Pond", "src/resources/SafariPics/pond.png"));
        items.add(new ShopItemModel("pond3", "Large Pond", "A large water feature", 2000, "Pond", "src/resources/SafariPics/pond.png"));
        
        // Add plants - simplified to just one tree and one bush
        items.add(new ShopItemModel("tree1", "Tree", "A tree for your safari park", 600, "Plant", "src/resources/SafariPics/tree.png"));
        items.add(new ShopItemModel("bush1", "Bush", "A bush for your safari park", 400, "Plant", "src/resources/SafariPics/bush.png"));
        
        // Add grass food
        items.add(new ShopItemModel("grass_food1", "Grass Food", "Food for herbivorous animals", 150, "Plant", "src/resources/SafariPics/grass food.png"));
        
        // Add road segments from resources/roads directory
        items.add(new ShopItemModel("horizontal", "Horizontal", "A horizontal road segment", 150, "Road", "src/resources/roads/horizontal.png"));
        items.add(new ShopItemModel("vertical", "Vertical", "A vertical road segment", 150, "Road", "src/resources/roads/vertical.png"));
        items.add(new ShopItemModel("topleft", "Top Left", "A top-left corner road segment", 150, "Road", "src/resources/roads/topleft.png"));
        items.add(new ShopItemModel("topright", "Top Right", "A top-right corner road segment", 150, "Road", "src/resources/roads/topright.png"));
        items.add(new ShopItemModel("downleft", "Down Left", "A bottom-left corner road segment", 150, "Road", "src/resources/roads/downleft.png"));
        items.add(new ShopItemModel("downright", "Down Right", "A bottom-right corner road segment", 150, "Road", "src/resources/roads/downright.png"));
        
        // Add jeep
        items.add(new ShopItemModel("jeep", "Safari Jeep", "A vehicle for touring the safari park", 500, "Jeep", "src/resources/SafariPics/jeep.jpg"));
        
        // Add charging point
        items.add(new ShopItemModel("charger", "Drone Charging Point", "A charging station for surveillance drones", 1000, "Charger", "src/resources/SafariPics/ChargerPoint.jpg"));
        
        // Add drone
        items.add(new ShopItemModel("drone", "Surveillance Drone", "A drone for monitoring the park from above", 2000, "Drone", "src/resources/SafariPics/Drone.png"));
        
        // Add ranger
        items.add(new ShopItemModel("ranger", "Ranger", "A park ranger who patrols and protects animals", 3000, "Ranger", "src/resources/SafariPics/ranger.png"));
        
        // Add herbivores
        items.add(new ShopItemModel("elephant1", "Elephant", "A large herbivorous animal", 5000, "Herbivore", "src/resources/SafariPics/elephant.png"));
        items.add(new ShopItemModel("giraffe1", "Giraffe", "A tall herbivorous animal", 4000, "Herbivore", "src/resources/SafariPics/giraffe.png"));
        items.add(new ShopItemModel("zebra1", "Zebra", "A striped herbivorous animal", 3000, "Herbivore", "src/resources/SafariPics/zebra.png"));
        items.add(new ShopItemModel("antelope1", "Antelope", "A fast herbivorous animal", 2500, "Herbivore", "src/resources/SafariPics/antelope.png"));
        items.add(new ShopItemModel("buffalo1", "Buffalo", "A strong herbivorous animal", 3500, "Herbivore", "src/resources/SafariPics/buffalo.png"));
        
        // Add carnivores
        items.add(new ShopItemModel("lion1", "Lion", "A powerful carnivorous animal", 6000, "Carnivore", "src/resources/SafariPics/lion.png"));
        items.add(new ShopItemModel("cheetah1", "Cheetah", "A fast carnivorous animal", 4500, "Carnivore", "src/resources/SafariPics/cheetah.png"));
        items.add(new ShopItemModel("leopard1", "Leopard", "A stealthy carnivorous animal", 5000, "Carnivore", "src/resources/SafariPics/leopard.png"));
        items.add(new ShopItemModel("hyena1", "Hyena", "A scavenging carnivorous animal", 3500, "Carnivore", "src/resources/SafariPics/hyena.png"));
        items.add(new ShopItemModel("wilddog1", "Wild Dog", "A pack-hunting carnivorous animal", 4000, "Carnivore", "src/resources/SafariPics/wilddog.png"));
    }
    
    public List<ShopItemModel> getItems() {
        return items;
    }
    
    public List<ShopItemModel> getItemsByCategory(String category) {
        List<ShopItemModel> categoryItems = new ArrayList<>();
        for (ShopItemModel item : items) {
            if (item.getCategory().equals(category)) {
                categoryItems.add(item);
            }
        }
        return categoryItems;
    }
    
    public boolean purchaseItem(ShopItemModel item) {
        if (gameStateModel.getMoney() >= item.getPrice()) {
            gameStateModel.spendMoney(item.getPrice());
            return true;
        }
        return false;
    }
    
    public int getPlayerMoney() {
        return gameStateModel.getMoney();
    }

    public GameStateModel getGameStateModel() {
        return gameStateModel;
    }
} 