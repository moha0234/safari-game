package view;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionListener;
import java.io.File;

public class MenuView extends JFrame {
    private JButton startButton;
    private JButton rulesButton;
    private JButton exitButton;
    private JPanel mainPanel;
    private JDialog rulesDialog;
    private Image backgroundImage;
    private JTextArea rulesText;

    public MenuView() {
        initializeFrame();
        loadBackgroundImage();
        createMainPanel();
        createButtons();
        setupRulesDialog();
        addComponentsToFrame();
    }

    private void initializeFrame() {
        setTitle("Safari Game");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(800, 600);
        setLocationRelativeTo(null);
        setResizable(false);
    }

    private void loadBackgroundImage() {
        try {
            File imageFile = new File("src/resources/SafariPics/background.jpg");
            if (imageFile.exists()) {
                backgroundImage = new ImageIcon(imageFile.getAbsolutePath()).getImage();
                
            } else {
                
            }
        } catch (Exception e) {
            
            e.printStackTrace();
        }
    }

    private void createMainPanel() {
        mainPanel = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                if (backgroundImage != null) {
                    g.drawImage(backgroundImage, 0, 0, getWidth(), getHeight(), this);
                } else {
                    g.setColor(new Color(100, 150, 100));
                    g.fillRect(0, 0, getWidth(), getHeight());
                }
            }
        };
        mainPanel.setLayout(new GridBagLayout());
    }

    private void createButtons() {
        startButton = createMenuButton("Start");
        rulesButton = createMenuButton("Rules");
        exitButton = createMenuButton("Exit");

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridwidth = GridBagConstraints.REMAINDER;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(10, 50, 10, 50);

        mainPanel.add(startButton, gbc);
        mainPanel.add(rulesButton, gbc);
        mainPanel.add(exitButton, gbc);
    }

    private JButton createMenuButton(String text) {
        JButton button = new JButton(text);
        button.setFont(new Font("Arial", Font.BOLD, 20));
        button.setPreferredSize(new Dimension(200, 50));
        return button;
    }

    private void setupRulesDialog() {
        rulesDialog = new JDialog(this, "Game Rules", true);
        rulesDialog.setSize(500, 400);
        rulesDialog.setLocationRelativeTo(this);
        
        JPanel rulesPanel = new JPanel(new BorderLayout());
        rulesText = new JTextArea();
        rulesText.setEditable(false);
        rulesText.setLineWrap(true);
        rulesText.setWrapStyleWord(true);
        rulesText.setMargin(new Insets(10, 10, 10, 10));
        rulesText.setFont(new Font("Arial", Font.PLAIN, 14));
        
        String rules = "SAFARI GAME RULES\n\n" +
                "Objective: Manage your safari park successfully!\n\n" +
                "Gameplay:\n" +
                "- You start with a certain amount of capital and a basic safari park\n" +
                "- You can buy animals, build facilities, and set admission prices\n" +
                "- Each month, visitors come to your park based on your attractions and prices\n" +
                "- Animals need food, shelter, and care\n" +
                "- Weather and other events can affect your park\n\n" +
                "Winning Conditions:\n" +
                "- The game is won if, depending on the difficulty level, for 3, 6, or 12\n" +
                "  consecutive months, the number of visitors, herbivorous and carnivorous\n" +
                "  animals, and the player's capital are all above preset thresholds.\n" +
                "- Each of the thresholds are different. For example, it could be at least\n" +
                "  80 visitors, 20 herbivores, etc.\n\n" +
                "Losing Conditions:\n" +
                "- The game is lost immediately if the player goes bankrupt or all animals\n" +
                "  become extinct.\n\n" +
                "Difficulty Levels:\n" +
                "- Easy: 3 consecutive months above thresholds\n" +
                "- Medium: 6 consecutive months above thresholds\n" +
                "- Hard: 12 consecutive months above thresholds";
        
        rulesText.setText(rules);
        
        JButton closeButton = new JButton("Close");
        closeButton.addActionListener(e -> rulesDialog.setVisible(false));
        
        rulesPanel.add(new JScrollPane(rulesText), BorderLayout.CENTER);
        rulesPanel.add(closeButton, BorderLayout.SOUTH);
        rulesDialog.add(rulesPanel);
    }

    private void addComponentsToFrame() {
        add(mainPanel);
    }

    public void setStartButtonListener(ActionListener listener) {
        startButton.addActionListener(listener);
    }

    public void setRulesButtonListener(ActionListener listener) {
        rulesButton.addActionListener(listener);
    }

    public void setExitButtonListener(ActionListener listener) {
        exitButton.addActionListener(listener);
    }

    public void showRulesDialog() {
        rulesDialog.setVisible(true);
    }
} 