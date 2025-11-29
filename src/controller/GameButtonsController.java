package controller;

import javax.swing.JFrame;
import javax.swing.SwingUtilities;
import javax.swing.JOptionPane;
import model.GameStateModel;
import model.ShopModel;
import model.TimerModel;
import view.GameButtonsView;
import view.GameMapView;
import view.ShopView;

/**
 * GameButtonsController - Controls the game buttons functionality
 * This class follows the MVC pattern as the Controller component
 */
public class GameButtonsController {
    private GameStateModel gameStateModel;
    private GameButtonsView gameButtonsView;
    private TimerModel timerModel;
    private GameMapView gameMapView;
    
    private boolean hasStarted = false;
    
    public GameButtonsController(GameStateModel gameStateModel, GameButtonsView gameButtonsView, GameMapView gameMapView) {
        this.gameStateModel = gameStateModel;
        this.gameButtonsView = gameButtonsView;
        this.timerModel = gameButtonsView.getTimerModel();
        this.gameMapView = gameMapView;
        
        // Add button listeners
        setupButtonListeners();
        
        // Add win condition listener
        gameStateModel.addWinConditionListener(hasWon -> {
            if (hasWon) {
                SwingUtilities.invokeLater(() -> {
                    String difficulty = gameStateModel.getDifficulty();
                    String winConditions = "";
                    
                    switch (difficulty.toLowerCase()) {
                        case "easy":
                            winConditions = String.format(
                                "\n\nWin Conditions Met:\n" +
                                "- At least %d herbivores\n" +
                                "- At least %d carnivores\n" +
                                "- At least $%d in money\n" +
                                "- Maintained for %d consecutive months",
                                GameStateModel.getEasyHerbivores(),
                                GameStateModel.getEasyCarnivores(),
                                GameStateModel.getEasyMoney(),
                                GameStateModel.getEasyMonths()
                            );
                            break;
                        case "medium":
                            winConditions = String.format(
                                "\n\nWin Conditions Met:\n" +
                                "- At least %d herbivores\n" +
                                "- At least %d carnivores\n" +
                                "- At least $%d in money\n" +
                                "- Maintained for %d consecutive months",
                                GameStateModel.getMediumHerbivores(),
                                GameStateModel.getMediumCarnivores(),
                                GameStateModel.getMediumMoney(),
                                GameStateModel.getMediumMonths()
                            );
                            break;
                        case "hard":
                            winConditions = String.format(
                                "\n\nWin Conditions Met:\n" +
                                "- At least %d herbivores\n" +
                                "- At least %d carnivores\n" +
                                "- At least $%d in money\n" +
                                "- Maintained for %d consecutive months",
                                GameStateModel.getHardHerbivores(),
                                GameStateModel.getHardCarnivores(),
                                GameStateModel.getHardMoney(),
                                GameStateModel.getHardMonths()
                            );
                            break;
                    }
                    
                    JOptionPane.showMessageDialog(
                        gameMapView,
                        "Congratulations! You have won the game!\n" +
                        "You have maintained the required number of animals and money for " + 
                        gameStateModel.getRequiredMonths() + " consecutive months." +
                        winConditions,
                        "Victory!",
                        JOptionPane.INFORMATION_MESSAGE
                    );
                });
            }
        });

        // Add lose condition listener
        gameStateModel.addLoseConditionListener(hasLost -> {
            if (hasLost) {
                SwingUtilities.invokeLater(() -> {
                    String loseMessage;
                    if (gameStateModel.getMoney() < 0) {
                        loseMessage = "Game Over: You have gone bankrupt!\n" +
                                    "Your money has fallen below $0.";
                    } else {
                        loseMessage = "Game Over: All animals have become extinct!\n" +
                                    "You have failed to maintain a sustainable wildlife population.";
                    }
                    
                    JOptionPane.showMessageDialog(
                        gameMapView,
                        loseMessage + "\n\nBetter luck next time!",
                        "Game Over",
                        JOptionPane.ERROR_MESSAGE
                    );
                });
            }
        });
    }
    
    private void setupButtonListeners() {
        // Shop button
        gameButtonsView.getShopButton().addActionListener(e -> handleShopButton());
        
        // Pause button
        gameButtonsView.getPauseButton().addActionListener(e -> handlePauseButton());
        
        // Sell button
        gameButtonsView.getSellButton().addActionListener(e -> handleSellButton());
        
        // Speed button
        gameButtonsView.getSpeedButton().addActionListener(e -> handleSpeedButton());
        
        // Jeep button
        gameButtonsView.getJeepButton().addActionListener(e -> handleJeepButton());
        
        // Build Road button
        gameButtonsView.getBuildRoadButton().addActionListener(e -> handleBuildRoadButton());
    }
    
    private void handleShopButton() {
        // Create shop model and view
        ShopModel shopModel = new ShopModel(gameStateModel);
        JFrame parentFrame = (JFrame) SwingUtilities.getWindowAncestor(gameButtonsView);
        ShopView shopView = new ShopView(parentFrame, shopModel);
        
        // Create and set up shop controller
        ShopController shopController = new ShopController(shopModel, shopView, gameButtonsView, gameMapView);
        
        // Show the shop window
        shopView.setVisible(true);
        
        // Set the shop model in the game map view
        gameMapView.setShopModel(shopModel);
    }
    
    private void handlePauseButton() {
        togglePause();
    }
    
    private void togglePause() {
        gameStateModel.togglePause();
        updatePauseButtonText();
    }

    private void updatePauseButtonText() {
        if (!hasStarted) {
            hasStarted = true;
            gameButtonsView.getPauseButton().setText("Pause");
        } else {
            if (gameStateModel.isPaused()) {
                gameButtonsView.getPauseButton().setText("Resume");
            } else {
                gameButtonsView.getPauseButton().setText("Pause");
            }
        }
    }
    
    private void handleSellButton() {
        // TODO: Implement sell functionality
        
    }
    
    private void handleSpeedButton() {
        
        int currentSpeed = gameStateModel.getGameSpeed();
        
        int newSpeed = (currentSpeed % 3) + 1;
        
        gameStateModel.setGameSpeed(newSpeed);
        
        // Update the speed multiplier based on the selected speed
        int speedMultiplier;
        String speedMode;
        
        switch (newSpeed) {
            case 1: // Normal speed: 1 hour per second
                speedMultiplier = 1;
                speedMode = "Hour";
                
                break;
            case 2: // Day speed: 4 hours per second (slower than before)
                speedMultiplier = 4;
                speedMode = "Day";
                
                break;
            case 3: // Week speed: 24 hours per second (slower than before)
                speedMultiplier = 24;
                speedMode = "Week";
                
                break;
            default:
                speedMultiplier = 1;
                speedMode = "Hour";
                
        }
        
        // Set the speed multiplier in the timer model
        timerModel.setSpeedMultiplier(speedMultiplier);
        
        // Update the button text
        gameButtonsView.updateSpeedButton(speedMode);
        
        // Verify the speed was actually changed
        
    }
    
    private void handleJeepButton() {
        // Instead of calling the undefined addJeep method
        // Purchase a jeep at the start tile
        int jeepCost = 1000; // Cost to buy a jeep
        
        // Check if player has enough money
        if (gameStateModel.getMoney() < jeepCost) {
            JOptionPane.showMessageDialog(null, 
                "You don't have enough money to add a jeep! Cost: $" + jeepCost, 
                "Insufficient Funds", 
                JOptionPane.WARNING_MESSAGE);
            return;
        }
        
        // Charge the player
        gameStateModel.spendMoney(jeepCost);
        gameButtonsView.updateMoneyLabel();
        
        // Create a new jeep
        gameMapView.createJeep();
        
        JOptionPane.showMessageDialog(null, 
            "New safari jeep added for $" + jeepCost + "!", 
            "Jeep Added", 
            JOptionPane.INFORMATION_MESSAGE);
    }
    
    private void handleBuildRoadButton() {
        // Call the actual buildRandomRoad method that we've implemented in GameMapView
        gameMapView.buildRandomRoad();
    }
} 