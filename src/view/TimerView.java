package view;

import javax.swing.*;
import java.awt.*;
import model.TimerModel;

/**
 * TimerView - Displays the game time
 * This class follows the MVC pattern as the View component
 */
public class TimerView extends JPanel {
    private TimerModel timerModel;
    
    // Colors
    private static final Color TEXT_COLOR = new Color(0, 0, 0); // Changed to black for better visibility
    private static final Color SHADOW_COLOR = new Color(255, 255, 255, 150); // White shadow for contrast
    
    public TimerView(TimerModel timerModel) {
        this.timerModel = timerModel;
        setOpaque(false); // Make the panel transparent
        setLayout(new FlowLayout(FlowLayout.CENTER, 10, 5));
    }
    
    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2d = (Graphics2D) g;
        
        // Enable anti-aliasing for smoother text
        g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        
        // Set font and color
        g2d.setFont(new Font("Arial", Font.BOLD, 18));
        
        // Get time components
        int months = timerModel.getMonths();
        int weeks = timerModel.getWeeks();
        int days = timerModel.getDays();
        int hours = timerModel.getHours();
        
        // Create formatted time text
        String timeText = String.format("Months: %d  Weeks: %d  Days: %d  Hours: %d", months, weeks, days, hours);
        
        // Calculate text dimensions
        FontMetrics metrics = g2d.getFontMetrics();
        int textWidth = metrics.stringWidth(timeText);
        
        // Position text in the center of the panel
        int x = (getWidth() - textWidth) / 2;
        int y = getHeight() / 2 + metrics.getAscent() / 2;
        
        // Draw text with a white shadow for better visibility
        g2d.setColor(SHADOW_COLOR);
        g2d.drawString(timeText, x + 1, y + 1);
        g2d.setColor(TEXT_COLOR);
        g2d.drawString(timeText, x, y);
    }
    
    public void updateTimeDisplay() {
        repaint(); // Repaint the panel to update the time display
    }
} 