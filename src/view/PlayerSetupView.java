package view;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionListener;
import java.util.HashMap;
import java.util.Map;

public class PlayerSetupView extends JDialog {
    private JTextField nameField;
    private JButton startButton;
    private JButton returnButton;
    private JPanel mainPanel;
    
    // Difficulty buttons
    private JButton easyButton;
    private JButton mediumButton;
    private JButton hardButton;
    private String selectedDifficulty = "Medium"; 
    private Map<String, JButton> difficultyButtons = new HashMap<>();

    public PlayerSetupView(JFrame parent) {
        super(parent, "Player Setup", true);
        initializeComponents();
        setupLayout();
        setSize(600, 400);
        setLocationRelativeTo(parent);
        setResizable(false);
    }

    private void initializeComponents() {
        // Create name input field
        nameField = new JTextField(20);
        nameField.setFont(new Font("Arial", Font.PLAIN, 14));

        // Create difficulty buttons
        easyButton = createDifficultyButton("Easy", new Color(50, 150, 50));
        mediumButton = createDifficultyButton("Medium", new Color(50, 100, 150));
        hardButton = createDifficultyButton("Hard", new Color(150, 50, 50));
        
        // Add buttons to map for easy access
        difficultyButtons.put("Easy", easyButton);
        difficultyButtons.put("Medium", mediumButton);
        difficultyButtons.put("Hard", hardButton);
        
        // Set initial selection
        updateDifficultySelection("Medium");

        // Create action buttons
        startButton = createButton("Start Game", new Color(50, 150, 50));
        returnButton = createButton("Return to Menu", new Color(150, 50, 50));
    }
    
    private JButton createDifficultyButton(String text, Color color) {
        JButton button = new JButton(text);
        button.setFont(new Font("Arial", Font.BOLD, 14));
        button.setPreferredSize(new Dimension(150, 40));
        button.setBackground(color);
        button.setForeground(Color.WHITE);
        button.setFocusPainted(false);
        button.setBorderPainted(false);
        
        // Add hover effect
        button.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                if (!button.equals(difficultyButtons.get(selectedDifficulty))) {
                    button.setBackground(color.brighter());
                }
            }

            public void mouseExited(java.awt.event.MouseEvent evt) {
                if (!button.equals(difficultyButtons.get(selectedDifficulty))) {
                    button.setBackground(color);
                }
            }
        });
        
        // Add click action
        button.addActionListener(e -> updateDifficultySelection(text));
        
        return button;
    }
    
    private void updateDifficultySelection(String difficulty) {
        // Reset all buttons to their original colors
        for (Map.Entry<String, JButton> entry : difficultyButtons.entrySet()) {
            JButton button = entry.getValue();
            if (entry.getKey().equals("Easy")) {
                button.setBackground(new Color(50, 150, 50));
            } else if (entry.getKey().equals("Medium")) {
                button.setBackground(new Color(50, 100, 150));
            } else if (entry.getKey().equals("Hard")) {
                button.setBackground(new Color(150, 50, 50));
            }
        }
        
        // Highlight the selected button
        JButton selectedButton = difficultyButtons.get(difficulty);
        selectedButton.setBackground(selectedButton.getBackground().brighter().brighter());
        
        // Update the selected difficulty
        selectedDifficulty = difficulty;
    }

    private JButton createButton(String text, Color color) {
        JButton button = new JButton(text);
        button.setFont(new Font("Arial", Font.BOLD, 16));
        button.setPreferredSize(new Dimension(200, 40));
        button.setBackground(color);
        button.setForeground(Color.WHITE);
        button.setFocusPainted(false);
        button.setBorderPainted(false);
        return button;
    }

    private void setupLayout() {
        mainPanel = new JPanel();
        mainPanel.setLayout(new GridBagLayout());
        mainPanel.setBackground(new Color(240, 240, 240));

        // Create a panel for the form
        JPanel formPanel = new JPanel();
        formPanel.setLayout(new GridBagLayout());
        formPanel.setBackground(new Color(255, 255, 255));
        formPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridwidth = GridBagConstraints.REMAINDER;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(10, 20, 10, 20);

        // Add title
        JLabel titleLabel = new JLabel("Player Setup");
        titleLabel.setFont(new Font("Arial", Font.BOLD, 24));
        formPanel.add(titleLabel, gbc);

        // Add name field
        JLabel nameLabel = new JLabel("Enter Your Name:");
        nameLabel.setFont(new Font("Arial", Font.BOLD, 14));
        formPanel.add(nameLabel, gbc);
        formPanel.add(nameField, gbc);

        // Add difficulty selection
        JLabel difficultyLabel = new JLabel("Select Difficulty:");
        difficultyLabel.setFont(new Font("Arial", Font.BOLD, 14));
        formPanel.add(difficultyLabel, gbc);
        
        // Create a panel for difficulty buttons
        JPanel difficultyPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 0));
        difficultyPanel.setOpaque(false);
        difficultyPanel.add(easyButton);
        difficultyPanel.add(mediumButton);
        difficultyPanel.add(hardButton);
        formPanel.add(difficultyPanel, gbc);

        // Add buttons
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 20, 10));
        buttonPanel.setOpaque(false);
        buttonPanel.add(startButton);
        buttonPanel.add(returnButton);
        formPanel.add(buttonPanel, gbc);

        // Add form panel to main panel
        mainPanel.add(formPanel);
        add(mainPanel);
    }

    public void setStartButtonListener(ActionListener listener) {
        startButton.addActionListener(listener);
    }

    public void setReturnButtonListener(ActionListener listener) {
        returnButton.addActionListener(listener);
    }

    public String getPlayerName() {
        return nameField.getText().trim();
    }

    public String getDifficulty() {
        return selectedDifficulty;
    }

    public void showDialog() {
        setVisible(true);
    }
} 