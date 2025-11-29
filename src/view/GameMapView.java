package view;

import controller.AnimalController;
import controller.GameButtonsController;
import controller.TimerController;
import java.awt.*;
import java.awt.datatransfer.*;
import java.awt.event.ComponentAdapter;
import java.awt.event.ComponentEvent;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.event.MouseMotionAdapter;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.util.Map;
import java.util.Timer;
import java.util.TimerTask;
import javax.imageio.ImageIO;
import javax.swing.*;
import javax.swing.event.ChangeEvent;
import javax.swing.event.ChangeListener;
import model.GameStateModel;
import model.MapModel;
import model.ShopItemModel;
import model.ShopModel;
import model.TimerModel;
import model.poacher.PoacherBase;
import model.ranger.RangerBase;
import view.poacher.PoacherView;
import view.ranger.RangerView;
import model.MinimapModel;
import view.MinimapView;
import model.animal.AnimalBase;
import controller.RangerController;
import java.util.HashMap;
import java.util.Map;
import model.ChargerModel;
import model.DroneModel;
import controller.DroneController;
import java.util.List;
import java.util.ArrayList;
import java.awt.Point;
import javax.swing.JPopupMenu;
import javax.swing.JMenuItem;
import javax.swing.JOptionPane;
import controller.JeepController;
import model.JeepModel;
import view.JeepView;
import java.util.Random;
import view.JeepMenuView;
import model.DayNightModel;
import view.DayNightView;
import controller.DayNightController;

public class GameMapView extends JFrame {
    private static final int TILE_SIZE = 40;
    private JPanel mapPanel;
    private MapModel mapModel;
    private GameStateModel gameStateModel;
    private GameButtonsView gameButtonsView;
    private GameButtonsController gameButtonsController;
    private TimerView timerView;
    private TimerController timerController;
    private TimerModel timerModel;
    private JLayeredPane layeredPane;
    private ShopModel shopModel;
    private Map<Point, DroneView> droneViews = new HashMap<>();
    private Map<Point, ChargerView> chargerViews = new HashMap<>();
    private Map<Point, DroneModel> droneModels = new HashMap<>();
    private Map<Point, DroneController> droneControllers = new HashMap<>();
    
    private JeepController jeepController;
    private JeepMenuView jeepMenuView;

    private BufferedImage grassImage;
    private BufferedImage treeImage;
    private BufferedImage bushImage;
    private BufferedImage pondImage;
    private BufferedImage grassFoodImage;

    private int viewportX = 0;
    private int viewportY = 0;
    private int viewportWidth;
    private int viewportHeight;
    private int mapWidth;
    private int mapHeight;

    private static final int MIN_WIDTH = 1024; 
    private static final int MIN_HEIGHT = 768; 

    private ShopItemModel selectedItem;
    private boolean isPlacingItem = false;
    private Point placementLocation;
    private PlacementPreviewPanel placementPreviewPanel;
    private BufferedImage selectedItemImage;
    private int lastMouseX = 0;
    private int lastMouseY = 0;

    private javax.swing.Timer animationTimer;
    private static final int ANIMATION_UPDATE_INTERVAL = 16; 

    private Timer animalUpdateTimer;
    private static final int ANIMAL_UPDATE_INTERVAL = 100; 

    private final RangerView rangerView;
    private final PoacherView poacherView;

    private MinimapModel minimapModel;
    private MinimapView minimapView;

    private DayNightController dayNightController;

    public GameMapView(String playerName, String difficulty, GameStateModel gameStateModel) {
        super("Safari Game - " + playerName + " (" + difficulty + ")");
        this.gameStateModel = gameStateModel;

        this.rangerView = new RangerView();
        this.poacherView = new PoacherView();

        loadTileImages();
        setupUI();

        animationTimer = new javax.swing.Timer(ANIMATION_UPDATE_INTERVAL, e -> {
            if (!gameStateModel.isPaused()) {
                updateDrones();
                updateJeeps();
            }
            
            mapPanel.repaint();
        });
        animationTimer.start();

        animalUpdateTimer = new Timer(true);
        animalUpdateTimer.scheduleAtFixedRate(new TimerTask() {
            @Override
            public void run() {
                if (mapModel != null && !gameStateModel.isPaused()) {
                    try {
                        mapModel.updateAnimals();
                        
                        if (gameStateModel.hasWon()) {
                            SwingUtilities.invokeLater(() -> {
                                JOptionPane.showMessageDialog(GameMapView.this,
                                    "Congratulations! You have won the game!\n" +
                                    "You have successfully maintained a thriving safari park with:\n" +
                                    "- " + (gameStateModel.getDifficulty().equalsIgnoreCase("easy") ? "10" : 
                                           gameStateModel.getDifficulty().equalsIgnoreCase("medium") ? "15" : "20") + " herbivores\n" +
                                    "- " + (gameStateModel.getDifficulty().equalsIgnoreCase("easy") ? "5" : 
                                           gameStateModel.getDifficulty().equalsIgnoreCase("medium") ? "8" : "12") + " carnivores\n" +
                                    "- Over " + (gameStateModel.getDifficulty().equalsIgnoreCase("easy") ? "30,000" : 
                                               gameStateModel.getDifficulty().equalsIgnoreCase("medium") ? "50,000" : "80,000") + " capital\n" +
                                    "for " + (gameStateModel.getDifficulty().equalsIgnoreCase("easy") ? "3" : 
                                            gameStateModel.getDifficulty().equalsIgnoreCase("medium") ? "6" : "12") + " consecutive months!",
                                    "Victory!",
                                    JOptionPane.INFORMATION_MESSAGE);
                                
                                dispose();
                            });
                        }
                    } catch (Exception e) {
                        e.printStackTrace();
                    }
                }
            }
        }, 0, ANIMAL_UPDATE_INTERVAL);

        this.mapModel = new MapModel(gameStateModel, gameButtonsView);

        this.minimapModel = new MinimapModel(mapModel, mapModel.getWidth(), TILE_SIZE);
        this.minimapView = new MinimapView(minimapModel);

        JPanel minimapPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 0));
        minimapPanel.setOpaque(false);  // Make the panel transparent
        minimapPanel.setBackground(new Color(0, 0, 0, 0));  // Fully transparent background
        minimapPanel.add(minimapView);

        minimapPanel.setBounds(
                getWidth() - minimapModel.getMinimapSize() - 50,  // Changed from 10 to 50 to move it more to the left
                10,
                minimapModel.getMinimapSize(),
                minimapModel.getMinimapSize()
        );
        layeredPane.add(minimapPanel, JLayeredPane.PALETTE_LAYER);

        addComponentListener(new ComponentAdapter() {
            @Override
            public void componentResized(ComponentEvent e) {
                viewportWidth = getWidth();
                viewportHeight = getHeight();

                timerView.setBounds(0, 0, getWidth(), 40);

                mapPanel.repaint();

                minimapPanel.setBounds(
                        getWidth() - minimapModel.getMinimapSize() - 50,
                        10,
                        minimapModel.getMinimapSize(),
                        minimapModel.getMinimapSize()
                );
            }
        });

        jeepController = new JeepController(mapModel, gameStateModel, false);
        jeepMenuView = new JeepMenuView();

        DayNightModel dayNightModel = new DayNightModel();
        DayNightView dayNightView = new DayNightView(dayNightModel, mapModel);
        dayNightController = new DayNightController(dayNightModel, dayNightView, timerModel, this);
    }

    private void loadTileImages() {
        try {
            BufferedImage originalGrassImage = ImageIO.read(new File("src/resources/SafariPics/grass.png"));
            grassImage = resizeImage(originalGrassImage, TILE_SIZE, TILE_SIZE);

            BufferedImage originalTreeImage = ImageIO.read(new File("src/resources/SafariPics/tree.png"));
            treeImage = resizeImage(originalTreeImage, TILE_SIZE, TILE_SIZE);

            BufferedImage originalBushImage = ImageIO.read(new File("src/resources/SafariPics/bush.png"));
            bushImage = resizeImage(originalBushImage, TILE_SIZE, TILE_SIZE);

            BufferedImage originalPondImage = ImageIO.read(new File("src/resources/SafariPics/pond.png"));
            pondImage = resizeImage(originalPondImage, TILE_SIZE, TILE_SIZE);

            BufferedImage originalGrassFoodImage = ImageIO.read(new File("src/resources/SafariPics/grass food.png"));
            BufferedImage noBackground = removeBackground(originalGrassFoodImage);
            grassFoodImage = resizeImage(noBackground, TILE_SIZE, TILE_SIZE);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    
    private BufferedImage resizeImage(BufferedImage originalImage, int targetWidth, int targetHeight) {
        BufferedImage resizedImage = new BufferedImage(targetWidth, targetHeight, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g2d = resizedImage.createGraphics();
        g2d.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);
        g2d.drawImage(originalImage, 0, 0, targetWidth, targetHeight, null);
        g2d.dispose();
        return resizedImage;
    }

    
    private BufferedImage removeBackground(BufferedImage image) {
        int width = image.getWidth();
        int height = image.getHeight();
        BufferedImage result = new BufferedImage(width, height, BufferedImage.TYPE_INT_ARGB);

        for (int x = 0; x < width; x++) {
            for (int y = 0; y < height; y++) {
                int pixel = image.getRGB(x, y);
                int alpha = (pixel >> 24) & 0xff;
                int red = (pixel >> 16) & 0xff;
                int green = (pixel >> 8) & 0xff;
                int blue = pixel & 0xff;

                if (red > 240 && green > 240 && blue > 240) {
                    result.setRGB(x, y, 0x00000000);
                } else {
                    result.setRGB(x, y, pixel);
                }
            }
        }

        return result;
    }

    private void setupUI() {
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(new BorderLayout());
        setExtendedState(JFrame.MAXIMIZED_BOTH);
        setMinimumSize(new Dimension(MIN_WIDTH, MIN_HEIGHT));

        mapPanel = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2d = (Graphics2D) g;

                g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

                int startX = Math.max(0, viewportX / TILE_SIZE);
                int startY = Math.max(0, viewportY / TILE_SIZE);
                int endX = Math.min(mapModel.getGridSize(), startX + (viewportWidth / TILE_SIZE) + 1);
                int endY = Math.min(mapModel.getGridSize(), startY + (viewportHeight / TILE_SIZE) + 1);

                drawMapTiles(g2d);

                drawEntities(g2d);

                if (isPlacingItem && placementLocation != null) {
                    drawPlacementPreview(g2d);
                }
            }
        };

        mapPanel.setDoubleBuffered(true);
        mapPanel.setPreferredSize(new Dimension(3000, 3000));

        setupMouseListeners();
        setupKeyboardListeners();

        JPanel mainPanel = new JPanel(new BorderLayout(0, 0));
        mainPanel.setOpaque(false);

        layeredPane = new JLayeredPane();
        layeredPane.setOpaque(false);

        layeredPane.add(mapPanel, JLayeredPane.DEFAULT_LAYER);

        placementPreviewPanel = new PlacementPreviewPanel();
        placementPreviewPanel.setVisible(false);
        layeredPane.add(placementPreviewPanel, JLayeredPane.PALETTE_LAYER);

        timerModel = new TimerModel();
        
        timerView = new TimerView(timerModel);
        timerController = new TimerController(timerModel, timerView);
        
        timerModel.addListener(new TimerModel.TimerListener() {
            @Override
            public void onTimeUpdate(int hours, int days, int weeks, int months) {
                if (months > gameStateModel.getMonth()) {
                    gameStateModel.incrementMonth();
                }
            }
        });
        
        gameButtonsView = new GameButtonsView(gameStateModel, timerModel);
        
        gameButtonsController = new GameButtonsController(gameStateModel, gameButtonsView, this);

        gameButtonsView.setOpaque(false);
        gameButtonsView.setBackground(new Color(0, 0, 0, 0));

        for (Component comp : gameButtonsView.getComponents()) {
            if (comp instanceof JButton) {
                JButton button = (JButton) comp;
                button.setOpaque(false);
                button.setBackground(new Color(200, 200, 200, 100)); 
                button.setForeground(Color.BLACK);
                button.setBorderPainted(true);
                button.setFocusPainted(false);
            }
        }

        gameButtonsView.setBounds(10, 50, gameButtonsView.getPreferredSize().width, gameButtonsView.getPreferredSize().height);
        layeredPane.add(gameButtonsView, JLayeredPane.PALETTE_LAYER);

        timerView.setBounds(0, 0, getWidth(), 40);
        layeredPane.add(timerView, JLayeredPane.PALETTE_LAYER);

        mainPanel.add(layeredPane, BorderLayout.CENTER);

        add(mainPanel, BorderLayout.CENTER);

        pack();
        setExtendedState(JFrame.MAXIMIZED_BOTH);
        setLocationRelativeTo(null);
        setResizable(true);

        viewportWidth = getWidth();
        viewportHeight = getHeight();

        timerModel.startTimer();

        mapPanel.setBounds(0, 0, layeredPane.getWidth(), layeredPane.getHeight());

        addComponentListener(new ComponentAdapter() {
            @Override
            public void componentResized(ComponentEvent e) {
                viewportWidth = getWidth();
                viewportHeight = getHeight();

                timerView.setBounds(0, 0, getWidth(), 40);

                gameButtonsView.setBounds(10, 50, gameButtonsView.getPreferredSize().width, gameButtonsView.getPreferredSize().height);

                mapPanel.repaint();
            }
        });

        mapPanel.setTransferHandler(new TransferHandler() {
            @Override
            public boolean canImport(TransferSupport support) {
                return support.isDataFlavorSupported(DataFlavor.stringFlavor);
            }

            @Override
            public boolean importData(TransferSupport support) {
                if (!canImport(support)) {
                    return false;
                }

                try {
                    String itemId = (String) support.getTransferable().getTransferData(DataFlavor.stringFlavor);
                    

                    if (shopModel != null) {
                        for (ShopItemModel item : shopModel.getItems()) {
                            if (item.getId().equals(itemId)) {
                                
                                
                                setSelectedItem(item);
                                
                                Point dropLocation = support.getDropLocation().getDropPoint();
                                int gridX = (dropLocation.x + viewportX) / TILE_SIZE;
                                int gridY = (dropLocation.y + viewportY) / TILE_SIZE;
                                
                                if (placementPreviewPanel != null) {
                                    placementPreviewPanel.updatePlacementLocation(new Point(gridX, gridY));
                                }
                                break;
                            }
                        }
                    } else {
                    }
                    return true;
                } catch (Exception e) {
                    e.printStackTrace();
                    return false;
                }
            }
        });
    }

    private void setupMouseListeners() {
        mapPanel.addMouseWheelListener(e -> {
            int scrollAmount = e.getWheelRotation() * TILE_SIZE / 2;
            updateViewport(0, scrollAmount);
            mapPanel.repaint();
        });

        MouseAdapter mouseAdapter = new MouseAdapter() {
            private int lastX, lastY;
            private boolean isDragging = false;
            private JToolTip tooltip = null;

            @Override
            public void mousePressed(MouseEvent e) {
                lastX = e.getX();
                lastY = e.getY();

                int gridX = (e.getX() + viewportX) / TILE_SIZE;
                int gridY = (e.getY() + viewportY) / TILE_SIZE;

                JeepModel clickedJeep = jeepController.getJeepAt(gridX, gridY);
                if (clickedJeep != null) {
                    jeepMenuView.showMenu(clickedJeep, e.getX(), e.getY(), mapPanel, GameMapView.this);
                    return;
                }

                if (mapModel != null) {
                    for (RangerBase ranger : mapModel.getRangers()) {
                        Point pos = ranger.getCurrentPosition();
                        if (pos.x == gridX && pos.y == gridY) {
                            showRangerContextMenu(pos, ranger);
                            return;
                        }
                    }
                }

                if (isPlacingItem && selectedItem != null) {
                    if (SwingUtilities.isLeftMouseButton(e)) {
                        placeItemOnMap(gridX, gridY);
                    } else if (SwingUtilities.isRightMouseButton(e)) {
                        cancelItemPlacement();
                    }
                }

                hideTooltip();
            }

            @Override
            public void mouseReleased(MouseEvent e) {
                isDragging = false;
            }

            @Override
            public void mouseDragged(MouseEvent e) {
                if (!isPlacingItem) {
                    isDragging = true;
                    int dx = e.getX() - lastX;
                    int dy = e.getY() - lastY;

                    updateViewport(-dx, -dy);

                    lastX = e.getX();
                    lastY = e.getY();
                    mapPanel.repaint();
                }

                hideTooltip();
            }

            @Override
            public void mouseMoved(MouseEvent e) {
                int gridX = (e.getX() + viewportX) / TILE_SIZE;
                int gridY = (e.getY() + viewportY) / TILE_SIZE;
                
                if (isPlacingItem && selectedItem != null) {
                    placementLocation = new Point(gridX, gridY);
                    
                    if (placementPreviewPanel != null) {
                        placementPreviewPanel.updatePlacementLocation(placementLocation);
                    }
                    
                    if (mapModel.getTileAt(gridX, gridY) != MapModel.TileType.GRASS) {
                        showTooltip("Items can only be placed on grass tiles!", e.getX(), e.getY());
                    } else {
                        hideTooltip();
                    }
                    
                    mapPanel.repaint();
                } else {
                    hideTooltip();
                }
            }

            private void showTooltip(String text, int x, int y) {
                if (tooltip == null) {
                    tooltip = new JToolTip();
                    tooltip.setComponent(mapPanel);
                }

                tooltip.setTipText(text);
                tooltip.setLocation(x + 10, y + 10);
                tooltip.setVisible(true);
            }

            private void hideTooltip() {
                if (tooltip != null) {
                    tooltip.setVisible(false);
                }
            }

            private void cancelItemPlacement() {
                if (selectedItem != null) {
                    gameStateModel.addMoney(selectedItem.getPrice());
                    gameButtonsView.updateMoneyLabel();  
                    
                    selectedItem = null;
                    isPlacingItem = false;
                    placementPreviewPanel.setVisible(false);
                }
            }
        };

        mapPanel.addMouseListener(mouseAdapter);
        mapPanel.addMouseMotionListener(mouseAdapter);
    }

    private void setupKeyboardListeners() {
        mapPanel.setFocusable(true);
        mapPanel.requestFocus();

        final boolean[] keysPressed = new boolean[4]; // W, A, S, D

        javax.swing.Timer moveTimer = new javax.swing.Timer(16, event -> { // ~60 FPS
            int dx = 0;
            int dy = 0;
            int step = 10; // Pixels to move per update

            if (keysPressed[0]) dy -= step; // W - up
            if (keysPressed[1]) dx -= step; // A - left
            if (keysPressed[2]) dy += step; // S - down
            if (keysPressed[3]) dx += step; // D - right

            if (dx != 0 || dy != 0) {
                updateViewport(dx, dy);
                mapPanel.repaint();
            }
        });
        moveTimer.start(); 

        mapPanel.addKeyListener(new KeyAdapter() {
            @Override
            public void keyPressed(KeyEvent e) {
                switch (e.getKeyCode()) {
                    case KeyEvent.VK_W:
                        keysPressed[0] = true;
                        break;
                    case KeyEvent.VK_A:
                        keysPressed[1] = true;
                        break;
                    case KeyEvent.VK_S:
                        keysPressed[2] = true;
                        break;
                    case KeyEvent.VK_D:
                        keysPressed[3] = true;
                        break;
                    case KeyEvent.VK_ESCAPE:
                        exitPlacementMode();
                        break;
                    case KeyEvent.VK_F11:
                        if (getExtendedState() == JFrame.MAXIMIZED_BOTH) {
                            setExtendedState(JFrame.NORMAL);
                        } else {
                            setExtendedState(JFrame.MAXIMIZED_BOTH);
                        }
                        break;
                }
            }

            @Override
            public void keyReleased(KeyEvent e) {
                switch (e.getKeyCode()) {
                    case KeyEvent.VK_W:
                        keysPressed[0] = false;
                        break;
                    case KeyEvent.VK_A:
                        keysPressed[1] = false;
                        break;
                    case KeyEvent.VK_S:
                        keysPressed[2] = false;
                        break;
                    case KeyEvent.VK_D:
                        keysPressed[3] = false;
                        break;
                }
            }
        });

        // Also handle arrow keys for movement
        InputMap inputMap = mapPanel.getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW);
        ActionMap actionMap = mapPanel.getActionMap();

        inputMap.put(KeyStroke.getKeyStroke(KeyEvent.VK_UP, 0), "up");
        inputMap.put(KeyStroke.getKeyStroke(KeyEvent.VK_DOWN, 0), "down");
        inputMap.put(KeyStroke.getKeyStroke(KeyEvent.VK_LEFT, 0), "left");
        inputMap.put(KeyStroke.getKeyStroke(KeyEvent.VK_RIGHT, 0), "right");

        actionMap.put("up", new AbstractAction() {
            @Override
            public void actionPerformed(java.awt.event.ActionEvent e) {
                updateViewport(0, -20);
                mapPanel.repaint();
            }
        });

        actionMap.put("down", new AbstractAction() {
            @Override
            public void actionPerformed(java.awt.event.ActionEvent e) {
                updateViewport(0, 20);
                mapPanel.repaint();
            }
        });

        actionMap.put("left", new AbstractAction() {
            @Override
            public void actionPerformed(java.awt.event.ActionEvent e) {
                updateViewport(-20, 0);
                mapPanel.repaint();
            }
        });

        actionMap.put("right", new AbstractAction() {
            @Override
            public void actionPerformed(java.awt.event.ActionEvent e) {
                updateViewport(20, 0);
                mapPanel.repaint();
            }
        });
    }

    /**
     * Update the viewport position with boundary checks
     */
    private void updateViewport(int dx, int dy) {
        // Calculate new viewport position
        int newViewportX = viewportX + dx;
        int newViewportY = viewportY + dy;

        // Calculate maximum viewport positions to ensure edges are fully visible
        int maxViewportX = (mapModel.getWidth() * TILE_SIZE) - viewportWidth;
        int maxViewportY = (mapModel.getHeight() * TILE_SIZE) - viewportHeight;

        // Ensure viewport doesn't go out of bounds
        // Allow minimal negative values to show the first tiles fully
        // Reduced from -TILE_SIZE to -TILE_SIZE/4 to minimize top and left contour
        viewportX = Math.max(-TILE_SIZE/4, Math.min(newViewportX, maxViewportX + TILE_SIZE));
        viewportY = Math.max(-TILE_SIZE/4, Math.min(newViewportY, maxViewportY + TILE_SIZE));

        // Update minimap if available
        if (minimapModel != null) {
            minimapModel.updateViewport(viewportX, viewportY, viewportWidth, viewportHeight);
        }
    }

    public void setMapModel(MapModel mapModel) {
        this.mapModel = mapModel;
        // Add extra space to ensure edges are fully visible
        mapWidth = mapModel.getWidth() * TILE_SIZE + TILE_SIZE;
        mapHeight = mapModel.getHeight() * TILE_SIZE + TILE_SIZE;

        // Set the map panel size based on the map dimensions plus buffer
        mapPanel.setPreferredSize(new Dimension(mapWidth, mapHeight));
        mapPanel.setSize(mapWidth, mapHeight);

        // Reset viewport position
        viewportX = 0;
        viewportY = 0;

        // Update the map panel
        mapPanel.revalidate();
        mapPanel.repaint();
    }

    public void repaintMap() {
        mapPanel.repaint();

        // Update minimap
        if (minimapView != null) {
            minimapModel.updateViewport(viewportX, viewportY, viewportWidth, viewportHeight);
            minimapView.updateMinimapImage();
        }
    }

    public GameStateModel getGameStateModel() {
        return gameStateModel;
    }

    public TimerModel getTimerModel() {
        return timerModel;
    }

    public TimerController getTimerController() {
        return timerController;
    }

    public void setSelectedItem(ShopItemModel item) {
        this.selectedItem = item;
        this.isPlacingItem = true;
        gameButtonsView.updateMoneyLabel();  // Only update the buttons view money label

        try {
            selectedItemImage = ImageIO.read(new File(item.getImagePath()));
        } catch (IOException e) {
            e.printStackTrace();
        }

        placementPreviewPanel.setVisible(true);
        placementPreviewPanel.setBounds(0, 0, getWidth(), getHeight());

        placementPreviewPanel.setSelectedItem(item, selectedItemImage);

        repaint();
    }

    private void placeItemOnMap(int gridX, int gridY) {
        if (selectedItem == null) return;
        
        // Check if we're installing a location chip
        if (selectedItem.getId().equals("location_chip")) {
            // Find if there's an animal at this position
            AnimalBase animal = null;
            for (Map.Entry<Point, AnimalBase> entry : mapModel.getAnimalBehaviors().entrySet()) {
                Point pos = entry.getKey();
                if (pos.x == gridX && pos.y == gridY) {
                    animal = entry.getValue();
                    break;
                }
            }
            
            if (animal != null) {
                // Install the location chip
                animal.setLocationChip(true);
                
                // Show success message
                JOptionPane.showMessageDialog(this,
                    "Location chip installed successfully on " + animal.getShopItemModel().getName() + "!",
                    "Installation Complete",
                    JOptionPane.INFORMATION_MESSAGE);
                
                // Exit placement mode
                exitPlacementMode();
            } else {
                // Show error if no animal at this position
                JOptionPane.showMessageDialog(this,
                    "No animal found at this location. Please click on an animal to install the location chip.",
                    "Installation Failed",
                    JOptionPane.WARNING_MESSAGE);
            }
            return;
        }
        
        // Handle other item placements
        // Check if game is over or won
        if (gameStateModel.hasWon() || gameStateModel.hasLost()) {
            JOptionPane.showMessageDialog(this,
                "The game is over! You cannot place any more items.",
                "Game Over",
                JOptionPane.WARNING_MESSAGE);
            return;
        }

        if (selectedItem == null || !isPlacingItem) {
            return;
        }

        // Check if the tile is grass (valid placement location)
        if (mapModel.getTileAt(gridX, gridY) != MapModel.TileType.GRASS) {
            return;
        }

        String category = selectedItem.getCategory();
        boolean placementSuccessful = true;
        
        switch (category) {
            case "Herbivore":
            case "Carnivore":
                mapModel.placeAnimal(gridX, gridY, selectedItem);
                // The animal view will handle its own image loading
                break;
            case "Ranger":
                mapModel.placeRanger(gridX, gridY, selectedItem.getId());
                // The ranger view will handle its own image loading
                break;
            case "Plant":
                if (selectedItem.getName().equals("Tree")) {
                    mapModel.setTileAt(gridX, gridY, MapModel.TileType.TREE);
                    treeImage = selectedItemImage;
                } else if (selectedItem.getName().equals("Bush")) {
                    mapModel.setTileAt(gridX, gridY, MapModel.TileType.BUSH);
                    bushImage = selectedItemImage;
                } else if (selectedItem.getName().equals("Grass Food")) {
                    mapModel.setTileAt(gridX, gridY, MapModel.TileType.GRASS_FOOD);
                    grassFoodImage = selectedItemImage;
                }
                break;
            case "Pond":
                mapModel.setTileAt(gridX, gridY, MapModel.TileType.POND);
                pondImage = selectedItemImage;
                break;
            case "Road":
                // Get the road type from the item ID
                String roadType = selectedItem.getId();
                // Place the road using the road controller
                if (!mapModel.getRoadController().placeRoad(roadType, gridX, gridY)) {
                    JOptionPane.showMessageDialog(this,
                            "Invalid road placement! Roads must connect to other roads or the entrance/exit.",
                            "Invalid Placement",
                            JOptionPane.WARNING_MESSAGE);
                    placementSuccessful = false;
                    return;
                }
                // The road controller will handle its own image loading
                break;
            case "Drone":
                if (!ChargerModel.hasChargers()) {
                    JOptionPane.showMessageDialog(this, 
                            "You must place at least one charger before placing a drone.",
                            "No Chargers",
                            JOptionPane.WARNING_MESSAGE);
                    placementSuccessful = false;
                    return;
                }
                DroneModel droneModel = new DroneModel(gridX, gridY);
                DroneView droneView = new DroneView();
                DroneController droneController = new DroneController(droneModel, droneView, mapModel);
                
                Point pos = new Point(gridX, gridY);
                mapModel.getDroneModels().put(pos, droneModel);
                droneViews.put(pos, droneView);
                droneControllers.put(pos, droneController);
                mapModel.setTileAt(gridX, gridY, MapModel.TileType.GRASS);
                break;
            case "Charger":
                ChargerModel chargerModel = new ChargerModel(gridX, gridY);
                ChargerView chargerView = new ChargerView();
                Point chargerPos = new Point(gridX, gridY);
                chargerViews.put(chargerPos, chargerView);
                mapModel.getChargerModels().put(chargerPos, chargerModel);
                mapModel.setTileAt(gridX, gridY, MapModel.TileType.GRASS);
                break;
        }

        if (placementSuccessful) {
            // Check for lose conditions after successful placement
            if (gameStateModel.checkLoseConditions()) {
                // The lose message will be shown by the lose condition listener
                gameStateModel.setPaused(true);
                if (gameStateModel.getTimerModel() != null) {
                    gameStateModel.getTimerModel().setPaused(true);
                }
            }
        }

        selectedItem = null;
        isPlacingItem = false;
        placementPreviewPanel.setVisible(false);
        mapPanel.repaint();
        exitPlacementMode();
    }

    public void setShopModel(ShopModel shopModel) {
        this.shopModel = shopModel;
    }

    private void exitPlacementMode() {
        isPlacingItem = false;
        selectedItem = null;
        selectedItemImage = null;

        placementPreviewPanel.setVisible(false);
        placementPreviewPanel.clearSelectedItem();

        setCursor(Cursor.getDefaultCursor());

        mapPanel.repaint();
    }

    /**
     * Get the ranger at the specified grid position
     * @param gridX The grid X coordinate
     * @param gridY The grid Y coordinate
     * @return The ranger at the position, or null if no ranger
     */
    private RangerBase getRangerAt(int gridX, int gridY) {
        for (RangerBase ranger : mapModel.getRangers()) {
            Point pos = ranger.getCurrentPosition();
            if (pos.x == gridX && pos.y == gridY) {
                return ranger;
            }
        }
        return null;
    }

    /**
     * Show the context menu for a ranger
     * @param position The grid position of the ranger
     * @param ranger The ranger to show the menu for
     */
    private void showRangerContextMenu(Point position, RangerBase ranger) {
        JPopupMenu contextMenu = new JPopupMenu();
        
        // Add Start Patrol menu item
        JMenuItem startPatrolItem = new JMenuItem("Start Patrol");
        startPatrolItem.addActionListener(e -> {
            // Check if the ranger can start patrol
            if (ranger.canStartPatrol()) {
                ranger.startPatrol();
                repaint();
            } else {
                // Show a message to the user
                JOptionPane.showMessageDialog(this, 
                    "Ranger needs to rest until energy reaches 100 before starting patrol again.",
                    "Ranger Needs Rest",
                    JOptionPane.INFORMATION_MESSAGE);
            }
        });
        contextMenu.add(startPatrolItem);
        
        // Add Stop Patrol menu item
        JMenuItem stopPatrolItem = new JMenuItem("Stop Patrol");
        stopPatrolItem.addActionListener(e -> {
            ranger.stopPatrol();
            repaint();
        });
        contextMenu.add(stopPatrolItem);
        
        // Add menu items for available carnivores
        boolean hasAvailableCarnivores = false;
        for (Map.Entry<Point, AnimalBase> entry : mapModel.getAnimalBehaviors().entrySet()) {
            AnimalBase animal = entry.getValue();
            if (mapModel.isCarnivore(animal.getShopItemModel())) {
                hasAvailableCarnivores = true;
                JMenuItem carnivoreItem = new JMenuItem("Hunt " + animal.getShopItemModel().getName());
                carnivoreItem.addActionListener(e -> {
                    ranger.setTargetCarnivore(animal.getShopItemModel().getId());
                    ranger.stopPatrol();
                    repaint();
                });
                contextMenu.add(carnivoreItem);
            }
        }
        
        if (!hasAvailableCarnivores) {
            JMenuItem noCarnivoresItem = new JMenuItem("No carnivores available");
            noCarnivoresItem.setEnabled(false);
            contextMenu.add(noCarnivoresItem);
        }
        
        contextMenu.show(this, position.x * TILE_SIZE + viewportX, position.y * TILE_SIZE + viewportY);
    }

    /**
     * Draw the map tiles
     * @param g2d The graphics context
     */
    private void drawMapTiles(Graphics2D g2d) {
        // Draw the map tiles
        for (int x = 0; x < mapModel.getGridSize(); x++) {
            for (int y = 0; y < mapModel.getGridSize(); y++) {
                int screenX = x * TILE_SIZE;
                int screenY = y * TILE_SIZE;

                // Always draw grass as the base layer
                g2d.drawImage(grassImage, screenX, screenY, TILE_SIZE, TILE_SIZE, null);

                // Get the tile type
                MapModel.TileType tileType = mapModel.getTileAt(x, y);

                // Skip drawing other tiles that aren't visible at night
                if (dayNightController.getModel().isNight() && 
                    !dayNightController.isVisibleAtNight(x, y) && 
                    tileType != MapModel.TileType.TREE && 
                    tileType != MapModel.TileType.BUSH && 
                    tileType != MapModel.TileType.POND && 
                    tileType != MapModel.TileType.ROAD && 
                    tileType != MapModel.TileType.START && 
                    tileType != MapModel.TileType.EXIT) {
                    continue;
                }

                // Draw the specific tile type on top of the grass
                switch (tileType) {
                    case GRASS:
                        // Grass is already drawn as base layer
                        break;
                    case TREE:
                        g2d.drawImage(treeImage, screenX, screenY, TILE_SIZE, TILE_SIZE, null);
                        break;
                    case BUSH:
                        g2d.drawImage(bushImage, screenX, screenY, TILE_SIZE, TILE_SIZE, null);
                        break;
                    case POND:
                        g2d.drawImage(pondImage, screenX, screenY, TILE_SIZE, TILE_SIZE, null);
                        break;
                    case GRASS_FOOD:
                        g2d.drawImage(grassFoodImage, screenX, screenY, TILE_SIZE, TILE_SIZE, null);
                        break;
                    case START:
                        // Draw entrance marker with transparency
                        g2d.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 0.7f));
                        g2d.setColor(new Color(255, 215, 0)); // Gold color for entrance
                        g2d.fillRect(screenX, screenY, TILE_SIZE, TILE_SIZE);
                        g2d.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 1.0f));
                        break;
                    case EXIT:
                        // Draw exit marker with transparency
                        g2d.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 0.7f));
                        g2d.setColor(new Color(255, 69, 0)); // Red-orange color for exit
                        g2d.fillRect(screenX, screenY, TILE_SIZE, TILE_SIZE);
                        g2d.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 1.0f));
                        break;
                    case ROAD:
                        // Roads are drawn by the RoadController
                        break;
                }
            }
        }
    }

    /**
     * Draw all entities on the map
     * @param g2d The graphics context
     */
    private void drawEntities(Graphics2D g2d) {
        // Draw roads first, regardless of day/night
        mapModel.getRoadController().drawRoads(g2d);
        
        // Create local copies of collections to avoid concurrent modification
        Map<Point, AnimalView> animalViews = new HashMap<>(mapModel.getAnimalViews());
        Map<Point, AnimalBase> animalBehaviors = new HashMap<>(mapModel.getAnimalBehaviors());
        Map<Point, RangerController> rangerControllers = new HashMap<>(mapModel.getRangerControllers());
        List<PoacherBase> poachers = new ArrayList<>(mapModel.getPoachers());
        Map<Point, ChargerView> localChargerViews = new HashMap<>(chargerViews);
        Map<Point, DroneController> localDroneControllers = new HashMap<>(droneControllers);
        
        // Draw animals only if they are visible at night (near a ranger or have location chip)
        for (Map.Entry<Point, AnimalView> entry : animalViews.entrySet()) {
            Point pos = entry.getKey();
            AnimalView view = entry.getValue();
            AnimalBase animal = animalBehaviors.get(pos);
            if (animal != null) {
                // Check if it's night and if the animal is near a ranger or has a location chip
                boolean isVisible = true;
                if (dayNightController.getModel().isNight()) {
                    isVisible = false;
                    // Check if animal has location chip
                    if (animal.hasLocationChip()) {
                        isVisible = true;
                    } else {
                        // Check if near a ranger
                        for (RangerController rangerController : rangerControllers.values()) {
                            RangerBase ranger = rangerController.getRanger();
                            double dx = ranger.getCurrentX() - animal.getCurrentX();
                            double dy = ranger.getCurrentY() - animal.getCurrentY();
                            double distance = Math.sqrt(dx * dx + dy * dy);
                            if (distance <= 5.0) { // Using the same visibility range as in DayNightView
                                isVisible = true;
                                break;
                            }
                        }
                    }
                }
                
                // Draw the animal if it's day or if it's night and visible
                if (!dayNightController.getModel().isNight() || isVisible) {
                    view.draw(g2d, animal, TILE_SIZE);
                }
            }
        }
        
        // Draw rangers
        for (Map.Entry<Point, RangerController> entry : rangerControllers.entrySet()) {
            Point pos = entry.getKey();
            RangerController controller = entry.getValue();
            RangerView view = controller.getView();
            view.draw(g2d, controller.getRanger(), TILE_SIZE);
        }
        
        // Draw poachers only if it's day
        if (!dayNightController.getModel().isNight()) {
            for (PoacherBase poacher : poachers) {
                poacherView.draw(g2d, poacher, TILE_SIZE);
            }
        }
        
        // Draw chargers only if it's day
        if (!dayNightController.getModel().isNight()) {
            for (Map.Entry<Point, ChargerView> entry : localChargerViews.entrySet()) {
                Point pos = entry.getKey();
                ChargerView view = entry.getValue();
                view.draw(g2d, pos.x, pos.y, TILE_SIZE);
            }
        }
        
        // Draw drones only if it's day
        if (!dayNightController.getModel().isNight()) {
            for (Map.Entry<Point, DroneController> entry : localDroneControllers.entrySet()) {
                Point pos = entry.getKey();
                DroneController controller = entry.getValue();
                DroneModel model = controller.getModel();
                DroneView view = controller.getView();
                view.draw(g2d, model, TILE_SIZE);
            }
        }

        // Draw jeeps only if it's day
        if (!dayNightController.getModel().isNight()) {
            Map<Integer, JeepModel> jeeps = new HashMap<>(jeepController.getJeeps());
            Map<Integer, JeepView> jeepViews = new HashMap<>(jeepController.getJeepViews());
            for (Map.Entry<Integer, JeepModel> entry : jeeps.entrySet()) {
                JeepModel jeep = entry.getValue();
                JeepView jeepView = jeepViews.get(entry.getKey());
                if (jeep != null && jeepView != null) {
                    // Draw jeep with adjusted coordinates for viewport
                    Graphics2D adjustedG2d = (Graphics2D) g2d.create();
                    adjustedG2d.translate(-viewportX, -viewportY);
                    jeepView.draw(adjustedG2d, jeep);
                    adjustedG2d.dispose();
                }
            }
        }

        // Draw placement preview if in placement mode
        if (isPlacingItem) {
            drawPlacementPreview(g2d);
        }

        // Apply day/night effect after drawing all entities
        dayNightController.applyDayNightEffect(g2d, TILE_SIZE);
    }

    /**
     * Draw the placement preview
     * @param g2d The graphics context
     */
    private void drawPlacementPreview(Graphics2D g2d) {
        if (selectedItem == null || placementLocation == null) return;

        // Calculate the screen position based on grid coordinates
        int screenX = placementLocation.x * TILE_SIZE;
        int screenY = placementLocation.y * TILE_SIZE;

        // Check if the tile is grass
        boolean isValidPlacement = mapModel.getTileAt(placementLocation.x, placementLocation.y) == MapModel.TileType.GRASS;

        // Draw a semi-transparent preview
        g2d.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 0.5f));

        if (isValidPlacement) {
            // Green tint for valid placement
            g2d.setColor(new Color(0, 255, 0, 50));
            g2d.fillRect(screenX, screenY, TILE_SIZE, TILE_SIZE);

            if (selectedItemImage != null) {
                g2d.drawImage(selectedItemImage, screenX, screenY, TILE_SIZE, TILE_SIZE, null);
            }
        } else {
            // Red tint for invalid placement
            g2d.setColor(new Color(255, 0, 0, 50));
            g2d.fillRect(screenX, screenY, TILE_SIZE, TILE_SIZE);

            // Draw a red X
            g2d.setColor(Color.RED);
            g2d.setStroke(new BasicStroke(2));
            g2d.drawLine(screenX + 5, screenY + 5, screenX + TILE_SIZE - 5, screenY + TILE_SIZE - 5);
            g2d.drawLine(screenX + 5, screenY + TILE_SIZE - 5, screenX + TILE_SIZE - 5, screenY + 5);
        }

        // Reset composite
        g2d.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 1.0f));
    }

    private void updateDrones() {
        for (DroneController controller : droneControllers.values()) {
            controller.update();
        }
    }

    private void updateJeeps() {
        if (jeepController != null) {
            jeepController.update();
        }
    }

    /**
     * Create a new jeep at the start tile
     */
    public void createJeep() {
        if (jeepController != null) {
            jeepController.createNewJeep();
            mapPanel.repaint();
        }
    }

    public void update() {
        // ... existing update code ...
        
        // Update jeeps
        if (jeepController != null) {
            jeepController.update();
        }
        
        // ... existing update code ...
    }

    /**
     * Build a random road from START to EXIT tiles
     */
    public void buildRandomRoad() {
        // Find entrance and exit
        Point entrance = findStartTile();
        Point exit = findExitTile();
        
        if (entrance == null || exit == null) {
            JOptionPane.showMessageDialog(this, 
                "Cannot build road: entrance or exit not found", 
                "Road Building Error", 
                JOptionPane.ERROR_MESSAGE);
            return;
        }
        
        // Define road cost
        int roadCost = 150; // Default cost per tile
        
        // Calculate an approximate cost
        int estimatedRoadTiles = Math.abs(entrance.x - exit.x) + Math.abs(entrance.y - exit.y);
        int estimatedTotalCost = estimatedRoadTiles * roadCost;
        
        // Check if player has enough money
        if (gameStateModel.getMoney() < estimatedTotalCost) {
            JOptionPane.showMessageDialog(this, 
                "You don't have enough money to build this road! Estimated cost: $" + estimatedTotalCost, 
                "Insufficient Funds", 
                JOptionPane.WARNING_MESSAGE);
            return;
        }
        
        // Build the road
        boolean success = buildRoadPath(entrance, exit);
        int roadTilesPlaced = 0;
        
        if (success) {
            // Charge for the road (actual count)
            roadTilesPlaced = estimatedRoadTiles; // In a real implementation, count the actual tiles
            int totalCost = roadTilesPlaced * roadCost;
            gameStateModel.spendMoney(totalCost);
            gameButtonsView.updateMoneyLabel();
            
            JOptionPane.showMessageDialog(this, 
                roadTilesPlaced + " road tiles placed successfully for $" + totalCost + "!", 
                "Road Complete", 
                JOptionPane.INFORMATION_MESSAGE);
        } else {
            JOptionPane.showMessageDialog(this, 
                "Could not build a valid path. Try purchasing roads from the shop and placing them manually.", 
                "Road Building Failed", 
                JOptionPane.WARNING_MESSAGE);
        }
        
        // Refresh the map
        mapPanel.repaint();
    }

    /**
     * Find the start/entrance tile
     * @return The start tile position, or null if not found
     */
    private Point findStartTile() {
        if (mapModel == null) return null;
        
        for (int x = 0; x < mapModel.getWidth(); x++) {
            for (int y = 0; y < mapModel.getHeight(); y++) {
                if (mapModel.getTileAt(x, y) == MapModel.TileType.START) {
                    return new Point(x, y);
                }
            }
        }
        return null;
    }

    /**
     * Find the exit tile
     * @return The exit tile position, or null if not found
     */
    private Point findExitTile() {
        if (mapModel == null) return null;
        
        for (int x = 0; x < mapModel.getWidth(); x++) {
            for (int y = 0; y < mapModel.getHeight(); y++) {
                if (mapModel.getTileAt(x, y) == MapModel.TileType.EXIT) {
                    return new Point(x, y);
                }
            }
        }
        return null;
    }

    /**
     * Build a road path from start to end
     * @param start The starting point
     * @param end The ending point
     * @return true if successful, false if failed
     */
    private boolean buildRoadPath(Point start, Point end) {
        // A simple algorithm to build a path:
        // 1. Move horizontally until we have the same x-coordinate
        // 2. Move vertically until we have the same y-coordinate
        
        List<Point> path = new ArrayList<>();
        Random random = new Random();
        
        // Current position
        int x = start.x;
        int y = start.y;
        
        // Add starting point
        path.add(new Point(x, y));
        
        // Decide whether to go horizontal first or vertical first (50% chance)
        boolean horizontalFirst = random.nextBoolean();
        
        if (horizontalFirst) {
            // Move horizontally first
            while (x != end.x) {
                if (x < end.x) {
                    x++;
                } else {
                    x--;
                }
                
                // Check if this tile is available
                if (!isTileSuitableForRoad(x, y)) {
                    return false; // Path blocked
                }
                
                path.add(new Point(x, y));
            }
            
            // Now move vertically
            while (y != end.y) {
                if (y < end.y) {
                    y++;
                } else {
                    y--;
                }
                
                // Check if this tile is available
                if (!isTileSuitableForRoad(x, y)) {
                    return false; // Path blocked
                }
                
                path.add(new Point(x, y));
            }
        } else {
            // Move vertically first
            while (y != end.y) {
                if (y < end.y) {
                    y++;
                } else {
                    y--;
                }
                
                // Check if this tile is available
                if (!isTileSuitableForRoad(x, y)) {
                    return false; // Path blocked
                }
                
                path.add(new Point(x, y));
            }
            
            // Now move horizontally
            while (x != end.x) {
                if (x < end.x) {
                    x++;
                } else {
                    x--;
                }
                
                // Check if this tile is available
                if (!isTileSuitableForRoad(x, y)) {
                    return false; // Path blocked
                }
                
                path.add(new Point(x, y));
            }
        }
        
        // If we've made it here, we have a complete path
        // Now we need to place the road tiles
        return placeRoadTiles(path);
    }

    /**
     * Check if a tile is suitable for road placement
     * @param x X coordinate
     * @param y Y coordinate
     * @return true if suitable, false if not
     */
    private boolean isTileSuitableForRoad(int x, int y) {
        // Check if in bounds
        if (x < 0 || x >= mapModel.getWidth() || y < 0 || y >= mapModel.getHeight()) {
            return false;
        }
        
        // Check tile type - we can only place roads on grass or exit/start
        MapModel.TileType tileType = mapModel.getTileAt(x, y);
        return tileType == MapModel.TileType.GRASS || 
               tileType == MapModel.TileType.START || 
               tileType == MapModel.TileType.EXIT ||
               tileType == MapModel.TileType.ROAD;
    }

    /**
     * Place road tiles along a path
     * @param path List of points defining the path
     * @return true if all road tiles were placed successfully
     */
    private boolean placeRoadTiles(List<Point> path) {
        if (path.size() < 2) {
            return false; // Path too short
        }
        
        for (int i = 0; i < path.size(); i++) {
            Point current = path.get(i);
            
            // Skip start and end points as they're already START/EXIT tiles
            if (mapModel.getTileAt(current.x, current.y) == MapModel.TileType.START ||
                mapModel.getTileAt(current.x, current.y) == MapModel.TileType.EXIT) {
                continue;
            }
            
            // Determine road type based on neighboring points
            String roadType = determineRoadType(path, i);
            
            // Place the road
            if (roadType != null && !mapModel.getRoadController().placeRoad(roadType, current.x, current.y)) {
                return false;
            }
        }
        
        return true;
    }

    /**
     * Determine road type based on path direction
     * @param path The complete path
     * @param index Current position in the path
     * @return Road type string
     */
    private String determineRoadType(List<Point> path, int index) {
        if (path.size() < 2 || index < 0 || index >= path.size()) {
            return null;
        }
        
        Point current = path.get(index);
        
        // Find previous and next points (if they exist)
        Point prev = (index > 0) ? path.get(index - 1) : null;
        Point next = (index < path.size() - 1) ? path.get(index + 1) : null;
        
        // If we can't determine direction (start/end of path), default to horizontal
        if (prev == null && next == null) {
            return "horizontal";
        }
        
        // Determine the input and output directions
        String inDir = (prev != null) ? getDirection(prev, current) : null;
        String outDir = (next != null) ? getDirection(current, next) : null;
        
        // If only one direction is available, it's a straight road
        if (inDir == null) inDir = outDir;
        if (outDir == null) outDir = inDir;
        
        // Determine road type based on input and output directions
        if ((inDir.equals("left") && outDir.equals("right")) || 
            (inDir.equals("right") && outDir.equals("left"))) {
            return "horizontal";
        } else if ((inDir.equals("up") && outDir.equals("down")) || 
                  (inDir.equals("down") && outDir.equals("up"))) {
            return "vertical";
        } else if ((inDir.equals("right") && outDir.equals("down")) || 
                  (inDir.equals("down") && outDir.equals("right"))) {
            return "topleft";
        } else if ((inDir.equals("left") && outDir.equals("down")) || 
                  (inDir.equals("down") && outDir.equals("left"))) {
            return "topright";
        } else if ((inDir.equals("up") && outDir.equals("right")) || 
                  (inDir.equals("right") && outDir.equals("up"))) {
            return "downleft";
        } else if ((inDir.equals("up") && outDir.equals("left")) || 
                  (inDir.equals("left") && outDir.equals("up"))) {
            return "downright";
        }
        
        // Default to horizontal if we can't determine
        return "horizontal";
    }

    /**
     * Get the direction from point1 to point2
     * @param from Starting point
     * @param to Ending point
     * @return Direction string: "left", "right", "up", or "down"
     */
    private String getDirection(Point from, Point to) {
        if (from.x < to.x) return "right";
        if (from.x > to.x) return "left";
        if (from.y < to.y) return "down";
        if (from.y > to.y) return "up";
        return "right"; // Default
    }

    /**
     * Get the map model
     * @return The map model
     */
    public MapModel getMapModel() {
        return mapModel;
    }

    /**
     * Converts screen coordinates to map grid coordinates
     * @param screenPoint The point in screen coordinates
     * @return The corresponding point in map grid coordinates
     */
    public Point convertScreenToMapCoordinates(Point screenPoint) {
        int gridX = (screenPoint.x + viewportX) / TILE_SIZE;
        int gridY = (screenPoint.y + viewportY) / TILE_SIZE;
        return new Point(gridX, gridY);
    }
} 
