package controller;

import model.ShopModel;
import model.ShopItemModel;
import view.ShopView;
import view.GameButtonsView;
import view.GameMapView;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import javax.swing.JOptionPane;

/**
 * ShopController - Controls the shop functionality
 * This class follows the MVC pattern as the Controller component
 */
public class ShopController {
    private ShopModel shopModel;
    private ShopView shopView;
    private GameButtonsView gameButtonsView;
    private GameMapView gameMapView;
    
    public ShopController(ShopModel shopModel, ShopView shopView, GameButtonsView gameButtonsView) {
        this.shopModel = shopModel;
        this.shopView = shopView;
        this.gameButtonsView = gameButtonsView;
        
        // Set up purchase listener
        shopView.setPurchaseListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                if (e.getSource() instanceof ShopItemModel) {
                    handlePurchase((ShopItemModel) e.getSource());
                }
            }
        });
    }
    
    public ShopController(ShopModel shopModel, ShopView shopView, GameButtonsView gameButtonsView, GameMapView gameMapView) {
        this(shopModel, shopView, gameButtonsView);
        this.gameMapView = gameMapView;
        
        // Set the shop model in the game map view
        gameMapView.setShopModel(shopModel);
        
        // Set up purchase listener
        shopView.setPurchaseListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                if (e.getSource() instanceof ShopItemModel) {
                    handlePurchase((ShopItemModel) e.getSource());
                }
            }
        });
    }
    
    private void handlePurchase(ShopItemModel item) {
        // Check if player has enough money
        if (shopModel.getPlayerMoney() >= item.getPrice()) {
            // Try to purchase the item
            if (shopModel.purchaseItem(item)) {
                // Handle different types of items
                if (item.getCategory().equals("Jeep")) {
                    // Direct purchase - create jeep immediately
                    if (gameMapView != null) {
                        gameMapView.createJeep();
                        gameButtonsView.updateMoneyLabel();
                        JOptionPane.showMessageDialog(shopView, 
                            "New safari jeep added for $" + item.getPrice() + "!", 
                            "Jeep Added", 
                            JOptionPane.INFORMATION_MESSAGE);
                    }
                } else if (item.getId().equals("location_chip")) {
                    // For location chips, we need to select an animal first
                    if (gameMapView != null) {
                        // Show instructions to the player
                        JOptionPane.showMessageDialog(shopView,
                            "Click on an animal to install the location chip.\n" +
                            "The animal will be visible at night after installation.",
                            "Location Chip Installation", 
                            JOptionPane.INFORMATION_MESSAGE);
                        
                        // Set the item for placement
                        gameMapView.setSelectedItem(item);
                        
                        // Hide the shop window
                        shopView.setVisible(false);
                    }
                } else {
                    // For other items that need to be placed on the map
                    if (gameMapView != null) {
                        // Set the item for placement
                        gameMapView.setSelectedItem(item);
                        
                        // Show instructions to the player
                        JOptionPane.showMessageDialog(shopView,
                            "Click on the map to place your " + item.getName() + ".\n" +
                            "Left-click to place, right-click to cancel and get a refund.",
                            "Item Placement", 
                            JOptionPane.INFORMATION_MESSAGE);
                        
                        // Hide the shop window
                        shopView.setVisible(false);
                    }
                }
                
                // Update money display
                gameButtonsView.updateMoneyLabel();
            }
        } else {
            // Show insufficient funds message
            JOptionPane.showMessageDialog(shopView, 
                "You don't have enough money to purchase this item.", 
                "Insufficient Funds", 
                JOptionPane.WARNING_MESSAGE);
        }
    }
    
    public void showShop() {
        shopView.setVisible(true);
    }
} 