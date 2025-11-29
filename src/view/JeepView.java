package view;

import java.awt.Graphics2D;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.util.HashMap;
import java.util.Map;
import javax.imageio.ImageIO;
import model.JeepModel;

/**
 * JeepView - Handles the rendering of jeep vehicles on the map
 */
public class JeepView {
    private static final int TILE_SIZE = 40; // Match the TILE_SIZE in GameMapView
    private static final int FRAME_COUNT = 48; // Total number of animation frames
    private static final int ANIMATION_SPEED = 1; // Frames to skip before showing next animation (increased from 3)
    private static final int DIRECTION_CHANGE_FRAMES = 8; // Number of frames to show during direction change
    
    private BufferedImage[] allFrames; // All animation frames
    private Map<String, Integer[]> directionFrameRanges; // Direction -> frame range indices
    private Map<String, Integer> stableFrames; // Direction -> stable frame index
    
    private int currentFrame = 0;
    private int frameCounter = 0;
    private String currentDirection = "right"; // Current direction
    private String previousDirection = "right"; // Previous direction
    private boolean isChangingDirection = false; // Flag to track if direction is changing
    private int framesSinceDirectionChange = 0; // Count frames since direction changed
    
    // Define transition maps for smooth turning
    private Map<String, Integer[]> transitionFrames; // From-To transition -> frame range
    
    public JeepView() {
        loadAnimationFrames();
        setupDirectionFrameRanges();
        setupTransitionFrames();
    }
    
    private void loadAnimationFrames() {
        allFrames = new BufferedImage[FRAME_COUNT];
        
        try {
            // Load all animation frames
            for (int i = 0; i < FRAME_COUNT; i++) {
                String filename = String.format("src/resources/jeeps/Magenta/SEPARATED/Magenta_JEEP_CLEAN_All_%03d.png", i);
                allFrames[i] = ImageIO.read(new File(filename));
            }
        } catch (IOException e) {
            // Error loading jeep animation frames
        }
    }
    
    private void setupDirectionFrameRanges() {
        directionFrameRanges = new HashMap<>();
        stableFrames = new HashMap<>();
        
        // Assign specific frame ranges for each direction when turning
        // These ranges are for animation during direction changes
        directionFrameRanges.put("right", new Integer[]{0, 1, 2, 3, 4, 5, 6, 7});
        directionFrameRanges.put("down", new Integer[]{12, 13, 14, 15, 16, 17, 18, 19});
        directionFrameRanges.put("left", new Integer[]{24, 25, 26, 27, 28, 29, 30, 31});
        directionFrameRanges.put("up", new Integer[]{36, 37, 38, 39, 40, 41, 42, 43});
        
        // Assign straight-facing frames for each direction (non-turning)
        // I've selected specific frames that show the car clearly facing in each direction
        stableFrames.put("right", 0); // Car facing right
        stableFrames.put("down", 12);  // Car facing down
        stableFrames.put("left", 24);  // Car facing left
        stableFrames.put("up", 36);    // Car facing up
    }
    
    private void setupTransitionFrames() {
        transitionFrames = new HashMap<>();
        
        // Define transitions between different directions
        // Format: "from_to" -> [sequence of frames showing the transition]
        
        // Right to Down transition (clockwise)
        transitionFrames.put("right_down", new Integer[]{0, 1, 2, 3, 4, 5, 6, 7, 8, 9, 10, 11, 12});
        
        // Down to Left transition (clockwise)
        transitionFrames.put("down_left", new Integer[]{12, 13, 14, 15, 16, 17, 18, 19, 20, 21, 22, 23, 24});
        
        // Left to Up transition (clockwise)
        transitionFrames.put("left_up", new Integer[]{24, 25, 26, 27, 28, 29, 30, 31, 32, 33, 34, 35, 36});
        
        // Up to Right transition (clockwise)
        transitionFrames.put("up_right", new Integer[]{36, 37, 38, 39, 40, 41, 42, 43, 44, 45, 46, 47, 0});
        
        // Down to Right transition (counter-clockwise)
        transitionFrames.put("down_right", new Integer[]{12, 11, 10, 9, 8, 7, 6, 5, 4, 3, 2, 1, 0});
        
        // Left to Down transition (counter-clockwise)
        transitionFrames.put("left_down", new Integer[]{24, 23, 22, 21, 20, 19, 18, 17, 16, 15, 14, 13, 12});
        
        // Up to Left transition (counter-clockwise)
        transitionFrames.put("up_left", new Integer[]{36, 35, 34, 33, 32, 31, 30, 29, 28, 27, 26, 25, 24});
        
        // Right to Up transition (counter-clockwise)
        transitionFrames.put("right_up", new Integer[]{0, 47, 46, 45, 44, 43, 42, 41, 40, 39, 38, 37, 36});
    }
    
    /**
     * Draw the jeep on the screen
     * @param g2d The graphics context
     * @param jeep The jeep model
     */
    public void draw(Graphics2D g2d, JeepModel jeep) {
        if (allFrames == null) {
            return;
        }
        
        // Get current direction
        String direction = jeep.getOrientation();
        
        // Check if direction has changed
        boolean directionChanged = !direction.equals(currentDirection);
        
        if (directionChanged) {
            // Direction change detected, start transition animation
            isChangingDirection = true;
            framesSinceDirectionChange = 0;
            currentFrame = 0;
            frameCounter = 0;
            previousDirection = currentDirection;
            currentDirection = direction;
        }
        
        int frameIndex;
        
        // If direction is changing, use transition animation
        if (isChangingDirection) {
            // Create transition key
            String transitionKey = previousDirection + "_" + currentDirection;
            Integer[] transitionSequence = transitionFrames.get(transitionKey);
            
            // If no specific transition is defined, use the basic direction frames
            if (transitionSequence == null) {
                transitionSequence = directionFrameRanges.get(currentDirection);
            }
            
            // Update animation frame
            frameCounter++;
            if (frameCounter >= ANIMATION_SPEED) {
                frameCounter = 0;
                currentFrame = (currentFrame + 1) % transitionSequence.length;
                framesSinceDirectionChange++;
                
                // If we've shown enough animation frames, stop animating
                if (framesSinceDirectionChange >= transitionSequence.length) {
                    isChangingDirection = false;
                }
            }
            
            // Get the frame for the current point in the transition
            frameIndex = transitionSequence[Math.min(currentFrame, transitionSequence.length - 1)];
        } else {
            // Use the stable frame for this direction
            frameIndex = stableFrames.get(currentDirection);
        }
        
        // Get the actual frame to display
        BufferedImage currentImage = allFrames[frameIndex];
        
        if (currentImage != null) {
            // Get the jeep's position
            double exactX = jeep.getX();
            double exactY = jeep.getY();
            
            // Calculate screen coordinates
            int x = (int)(exactX * TILE_SIZE);
            int y = (int)(exactY * TILE_SIZE);
            
            // Size the jeep appropriately for road tiles
            int jeepWidth = (int)(TILE_SIZE * 1.0);  // Reduced from 1.2 to better fit the road
            int jeepHeight = (int)(TILE_SIZE * 1.0); // Reduced from 1.2 to better fit the road
            
            // Center the jeep precisely on the tile with a slight vertical adjustment to position in middle of road
            int offsetX = (TILE_SIZE - jeepWidth) / 2;
            int offsetY = (TILE_SIZE - jeepHeight) / 2;
            
            // Apply an additional vertical correction to better center on road
            int verticalCorrection = -3; // Shift up slightly to better center on road
            
            // Draw the jeep centered on its position with the vertical correction
            g2d.drawImage(currentImage, x + offsetX, y + offsetY + verticalCorrection, jeepWidth, jeepHeight, null);
            
            // Debug: show an indicator dot for exact position
            // g2d.setColor(Color.RED);
            // g2d.fillOval(x + TILE_SIZE/2 - 2, y + TILE_SIZE/2 - 2, 4, 4);
        }
    }
}
