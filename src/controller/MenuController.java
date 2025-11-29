package controller;

import javax.swing.JOptionPane;
import javax.swing.SwingUtilities;
import model.GameModel;
import model.GameStateModel;
import model.MapModel;
import view.GameButtonsView;
import view.GameMapView;
import view.MenuView;
import view.PlayerSetupView;

public class MenuController {
    private final MenuView menuView;
    private final GameModel gameModel;
    private PlayerSetupView playerSetupView;
    private GameMapView gameMapView;
    private MapModel mapModel;
    private MapController mapController;
    private GameButtonsController gameButtonsController;
    private GameStateModel gameStateModel;
    private GameButtonsView gameButtonsView;

    public MenuController(MenuView menuView, GameModel gameModel) {
        this.menuView = menuView;
        this.gameModel = gameModel;
        initializeListeners();
    }

    private void initializeListeners() {
        menuView.setStartButtonListener(e -> handleStartButton());
        menuView.setRulesButtonListener(e -> handleRulesButton());
        menuView.setExitButtonListener(e -> handleExitButton());
    }

    private void handleStartButton() {
        playerSetupView = new PlayerSetupView(menuView);
        
        playerSetupView.setStartButtonListener(e -> handlePlayerSetupStart());
        playerSetupView.setReturnButtonListener(e -> handlePlayerSetupReturn());
        
        playerSetupView.showDialog();
    }

    private void handlePlayerSetupStart() {
        String playerName = playerSetupView.getPlayerName();
        String difficulty = playerSetupView.getDifficulty();
        
        if (playerName.isEmpty()) {
            JOptionPane.showMessageDialog(playerSetupView, 
                "Please enter your name!", 
                "Invalid Input", 
                JOptionPane.ERROR_MESSAGE);
            return;
        }
        
        playerSetupView.dispose();
        
        startGame(playerName, difficulty);
    }

    private void handlePlayerSetupReturn() {
        playerSetupView.dispose();
    }

    private void startGame(String playerName, String difficulty) {
        gameModel.setPlayerName(playerName);
        gameModel.setDifficulty(difficulty);
        gameModel.startGame();
        
        // Create game state model first
        gameStateModel = new GameStateModel();
        gameStateModel.setDifficulty(difficulty);
        
        // Create game map view first with the same game state model
        gameMapView = new GameMapView(playerName, difficulty, gameStateModel);
        
        // Create game buttons view with the same game state model
        gameButtonsView = new GameButtonsView(gameStateModel, gameMapView.getTimerModel());
        
        // Set the timer model in the game state model
        gameStateModel.setTimerModel(gameMapView.getTimerModel());
        
        // Create map model with the same game state model and game buttons view
        mapModel = new MapModel(gameStateModel, gameButtonsView);
        
        // Set the map model in the game state model
        gameStateModel.setMapModel(mapModel);
        
        // Create the map controller
        mapController = new MapController(mapModel, gameMapView, gameButtonsView);
        
        // Make sure the map model is set to the view
        gameMapView.setMapModel(mapModel);
        
        // Create the game buttons controller with the game map view
        gameButtonsController = new GameButtonsController(gameStateModel, gameButtonsView, gameMapView);
        
        // Show the game map view
        gameMapView.setVisible(true);
        
        // Hide the menu view
        menuView.setVisible(false);

        // Show welcome message
        SwingUtilities.invokeLater(() -> {
            JOptionPane.showMessageDialog(gameMapView,
                "Welcome to Wild Bytes Safari Park!\n\n" +
                "Your park is ready to begin after you buy your animals.\n" +
                "Click the Start button to start managing your park.\n\n" +
                "Good luck!",
                "Welcome",
                JOptionPane.INFORMATION_MESSAGE);
        });
    }

    private void handleRulesButton() {
        menuView.showRulesDialog();
    }

    private void handleExitButton() {
        System.exit(0);
    }
} 