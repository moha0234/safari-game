package view;

import java.awt.*;
import java.awt.event.*;
import java.awt.image.BufferedImage;
import javax.swing.*;
import model.MinimapModel;
import model.MapModel;

/**
 * MinimapView - Displays a miniature version of the game map
 * This class follows the MVC pattern as the View component
 */
public class MinimapView extends JPanel {
    private MinimapModel minimapModel;
    private BufferedImage minimapImage;
    private boolean isDragging = false;
    private MouseAdapter mouseAdapter;

    // Colors for different tile types
    private static final Color GRASS_COLOR = new Color(100, 180, 100);
    private static final Color TREE_COLOR = new Color(0, 100, 0);
    private static final Color BUSH_COLOR = new Color(0, 150, 0);
    private static final Color POND_COLOR = new Color(100, 150, 255);
    private static final Color GRASS_FOOD_COLOR = new Color(150, 200, 100);
    private static final Color START_COLOR = new Color(255, 215, 0);  // Gold color for start
    private static final Color EXIT_COLOR = new Color(255, 69, 0);    // Red-orange color for exit
    private static final Color VIEWPORT_COLOR = new Color(255, 255, 255, 96);
    private static final Color VIEWPORT_BORDER_COLOR = new Color(255, 255, 0);
    private static final Color ANIMAL_COLOR = new Color(200, 100, 100);
    private static final Color RANGER_COLOR = new Color(0, 0, 200);
    private static final Color POACHER_COLOR = new Color(200, 0, 0);

    /**
     * Constructor for MinimapView
     * @param minimapModel The minimap model
     */
    public MinimapView(MinimapModel minimapModel) {
        this.minimapModel = minimapModel;

        // Set fixed size based on the minimap model
        int size = minimapModel.getMinimapSize();
        setPreferredSize(new Dimension(size, size));
        setMinimumSize(new Dimension(size, size));
        setMaximumSize(new Dimension(size, size));

        // Make the panel transparent
        setOpaque(false);
        setBackground(new Color(0, 0, 0, 0));
        setBorder(BorderFactory.createLineBorder(Color.GRAY, 1));

        // Initialize the minimap image
        minimapImage = new BufferedImage(size, size, BufferedImage.TYPE_INT_ARGB);

        // Set up mouse listeners
        setupMouseListeners();

        // Update the minimap image initially
        updateMinimapImage();
    }

    /**
     * Set up mouse listeners for minimap interaction
     */
    private void setupMouseListeners() {
        mouseAdapter = new MouseAdapter() {
            @Override
            public void mousePressed(MouseEvent e) {
                isDragging = true;
                handleMinimapClick(e.getX(), e.getY());
            }

            @Override
            public void mouseReleased(MouseEvent e) {
                isDragging = false;
            }

            @Override
            public void mouseDragged(MouseEvent e) {
                if (isDragging) {
                    handleMinimapDrag(e.getX(), e.getY());
                }
            }
        };

        addMouseListener(mouseAdapter);
        addMouseMotionListener(mouseAdapter);
    }

    /**
     * Handle clicking on the minimap
     * @param x The x coordinate of the click
     * @param y The y coordinate of the click
     */
    private void handleMinimapClick(int x, int y) {
        Point mapPoint = minimapModel.minimapToMap(x, y);
        centerViewportOnPoint(mapPoint.x, mapPoint.y);
    }

    /**
     * Handle dragging on the minimap
     * @param x The x coordinate of the drag
     * @param y The y coordinate of the drag
     */
    private void handleMinimapDrag(int x, int y) {
        Point mapPoint = minimapModel.minimapToMap(x, y);
        centerViewportOnPoint(mapPoint.x, mapPoint.y);
    }

    /**
     * Center the viewport on a point in map coordinates
     * @param x The x coordinate in map space
     * @param y The y coordinate in map space
     */
    private void centerViewportOnPoint(int x, int y) {
        // Calculate new viewport position
        int newX = x - minimapModel.getViewportWidth() / 2;
        int newY = y - minimapModel.getViewportHeight() / 2;

        // Update the viewport in the model
        minimapModel.updateViewport(newX, newY,
                minimapModel.getViewportWidth(),
                minimapModel.getViewportHeight());
    }

    /**
     * Update the minimap image
     */
    public void updateMinimapImage() {
        int size = minimapModel.getMinimapSize();
        MapModel mapModel = minimapModel.getMapModel();
        double scale = minimapModel.getScaleFactor();

        // Create graphics context for the minimap image
        Graphics2D g2d = minimapImage.createGraphics();

        // Enable alpha compositing and anti-aliasing
        g2d.setComposite(AlphaComposite.Clear);
        g2d.fillRect(0, 0, size, size);
        g2d.setComposite(AlphaComposite.SrcOver);
        g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2d.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

        // Calculate tile size once
        int tileWidth = Math.max(1, (int) (scale * minimapModel.getTileSize()));

        // Draw map tiles with slight overlap to prevent lines
        for (int y = 0; y < mapModel.getHeight(); y++) {
            for (int x = 0; x < mapModel.getWidth(); x++) {
                // Get tile type and set appropriate color
                MapModel.TileType tileType = mapModel.getTileAt(x, y);
                Color tileColor = getTileColor(tileType);

                // Calculate minimap coordinates with slight overlap
                int minimapX = (int) (x * scale * minimapModel.getTileSize());
                int minimapY = (int) (y * scale * minimapModel.getTileSize());

                // Draw tile with transparency and slight overlap
                g2d.setColor(new Color(tileColor.getRed(), tileColor.getGreen(), tileColor.getBlue(), 135));
                g2d.fillRect(minimapX - 1, minimapY - 1, tileWidth + 2, tileWidth + 2);

                // Add text labels for START and EXIT tiles
                if (tileType == MapModel.TileType.START || tileType == MapModel.TileType.EXIT) {
                    // Set font for the label
                    g2d.setFont(new Font("Arial", Font.BOLD, Math.max(8, (int)(tileWidth * 0.6))));

                    // Set text color (white with black outline for better visibility)
                    String label = (tileType == MapModel.TileType.START) ? "START" : "EXIT";

                    // Draw text shadow for better visibility
                    g2d.setColor(new Color(0, 0, 0, 180));
                    g2d.drawString(label,
                            minimapX + 2,
                            minimapY + tileWidth/2 + 4);

                    // Draw the actual text
                    g2d.setColor(Color.WHITE);
                    g2d.drawString(label,
                            minimapX,
                            minimapY + tileWidth/2 + 2);
                }
            }
        }

        // Draw viewport rectangle with anti-aliasing
        Rectangle viewport = minimapModel.getViewport();
        g2d.setColor(new Color(255, 255, 255, 96));
        g2d.setStroke(new BasicStroke(1.0f));
        g2d.draw(viewport);

        g2d.dispose();
        repaint();
    }

    /**
     * Get the color for a tile type
     * @param tileType The tile type
     * @return The color for the tile
     */
    private Color getTileColor(MapModel.TileType tileType) {
        switch (tileType) {
            case GRASS:
                return GRASS_COLOR;
            case TREE:
                return TREE_COLOR;
            case BUSH:
                return BUSH_COLOR;
            case POND:
                return POND_COLOR;
            case GRASS_FOOD:
                return GRASS_FOOD_COLOR;
            case START:
                return START_COLOR;
            case EXIT:
                return EXIT_COLOR;
            default:
                return Color.GRAY;
        }
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        if (minimapImage != null) {
            g.drawImage(minimapImage, 0, 0, null);
        }
    }
} 