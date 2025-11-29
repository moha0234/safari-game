package view;

import java.awt.*;
import javax.swing.*;
import model.GameStateModel;
import model.TimerModel;


public class GameButtonsView extends JPanel {
    private JButton shopButton;
    private JButton pauseButton;
    private JButton sellButton;
    private JButton speedButton;
    private JButton jeepButton;  
    private JButton buildRoadButton; 
    private JLabel moneyLabel;
    private TimerModel timerModel;
    private GameStateModel gameStateModel;

    public GameButtonsView(GameStateModel gameStateModel, TimerModel timerModel) {
        this.gameStateModel = gameStateModel;
        this.timerModel = timerModel;
        setupUI();
    }

    private void setupUI() {
        setLayout(new FlowLayout(FlowLayout.LEFT, 10, 5));
        setBackground(new Color(240, 240, 240));

        shopButton = new JButton("Shop");
        pauseButton = new JButton("Start");
        sellButton = new JButton("Sell");
        speedButton = new JButton("Speed: 1x");
        jeepButton = new JButton("Add Jeep");  
        buildRoadButton = new JButton("Build Road"); 

        add(shopButton);
        add(pauseButton);
        add(sellButton);
        add(speedButton);
        add(jeepButton);  
        add(buildRoadButton); 

        add(Box.createHorizontalStrut(20));

        moneyLabel = new JLabel("Money: $" + gameStateModel.getMoney());
        moneyLabel.setFont(new Font("Arial", Font.BOLD, 14));
        moneyLabel.setForeground(Color.BLACK);  
        add(moneyLabel);

        gameStateModel.addMoneyChangeListener(money -> {
            SwingUtilities.invokeLater(() -> {
                
                moneyLabel.setText("Money: $" + money);
            });
        });
    }

    public JButton getShopButton() {
        return shopButton;
    }

    public JButton getPauseButton() {
        return pauseButton;
    }

    public JButton getSellButton() {
        return sellButton;
    }

    public JButton getSpeedButton() {
        return speedButton;
    }

    public JButton getJeepButton() {
        return jeepButton;
    }

    public JButton getBuildRoadButton() {
        return buildRoadButton;
    }

    public TimerModel getTimerModel() {
        return timerModel;
    }

    public void updatePauseButton(boolean isPaused) {
        if (isPaused) {
            pauseButton.setText("Resume");
            pauseButton.setBackground(new Color(50, 150, 50));
        } else {
            pauseButton.setText("Pause");
            pauseButton.setBackground(new Color(150, 150, 50));
        }
    }

    public void updateSpeedButton(String speedMode) {
        speedButton.setText(speedMode + " Speed");
        switch (speedMode) {
            case "Hour":
                speedButton.setBackground(new Color(50, 50, 150));
                break;
            case "Day":
                speedButton.setBackground(new Color(100, 50, 150));
                break;
            case "Week":
                speedButton.setBackground(new Color(150, 50, 150));
                break;
        }
    }

    public void updateMoneyLabel() {
        moneyLabel.setText("Money: $" + gameStateModel.getMoney());
    }
} 