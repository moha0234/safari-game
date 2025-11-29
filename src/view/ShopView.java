package view;

import java.awt.*;
import java.awt.datatransfer.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.util.List;
import javax.imageio.ImageIO;
import javax.swing.*;
import model.ShopItemModel;
import model.ShopModel;

/**
 * ShopView - Displays the shop window with items for purchase
 * This class follows the MVC pattern as the View component
 */
public class ShopView extends JDialog {
    private ShopModel shopModel;
    private JPanel mainPanel;
    private JTabbedPane tabbedPane;
    private JLabel moneyLabel;
    private ActionListener purchaseListener;
    private ShopItemModel draggedItem;
    private JLabel draggedLabel;
    private Point dragOffset;
    private boolean isDragging = false;
    private JFrame parentFrame;

    public ShopView(JFrame parent, ShopModel shopModel) {
        super(parent, "Shop", false);
        this.shopModel = shopModel;
        this.parentFrame = parent;
        setupUI();
        pack();
        
        // Set the size to 600x500
        setSize(600, 500);
        setResizable(false);
        
        // Center the dialog on the parent frame
        setLocationRelativeTo(parent);

        // Add window listener to handle focus
        addWindowListener(new java.awt.event.WindowAdapter() {
            @Override
            public void windowDeactivated(java.awt.event.WindowEvent e) {
                // When shop loses focus, bring it to front
                setAlwaysOnTop(true);
                toFront();
                requestFocus();
            }
        });

        // Add money change listener
        shopModel.getGameStateModel().addMoneyChangeListener(money ->
                SwingUtilities.invokeLater(() -> moneyLabel.setText("Money: $" + money)));
    }

    private void setupUI() {
        setLayout(new BorderLayout());

        // Create main panel
        mainPanel = new JPanel(new BorderLayout(5, 5));
        mainPanel.setBorder(BorderFactory.createEmptyBorder(5, 5, 5, 5));

        // Create money label
        moneyLabel = new JLabel("Money: $" + shopModel.getGameStateModel().getMoney());
        moneyLabel.setFont(new Font("Arial", Font.BOLD, 16));
        mainPanel.add(moneyLabel, BorderLayout.NORTH);

        // Create tabbed pane for categories
        tabbedPane = new JTabbedPane();
        tabbedPane.setFont(new Font("Arial", Font.BOLD, 12));

        // Add tabs for each category
        addCategoryTab("Equipment", shopModel.getItemsByCategory("Equipment"));
        addCategoryTab("Ranger", shopModel.getItemsByCategory("Ranger"));
        addCategoryTab("Pond", shopModel.getItemsByCategory("Pond"));
        addCategoryTab("Plant", shopModel.getItemsByCategory("Plant"));
        addCategoryTab("Road", shopModel.getItemsByCategory("Road"));
        addCategoryTab("Jeep", shopModel.getItemsByCategory("Jeep"));
        addCategoryTab("Charger", shopModel.getItemsByCategory("Charger"));
        addCategoryTab("Drone", shopModel.getItemsByCategory("Drone"));
        addCategoryTab("Herbivore", shopModel.getItemsByCategory("Herbivore"));
        addCategoryTab("Carnivore", shopModel.getItemsByCategory("Carnivore"));

        mainPanel.add(tabbedPane, BorderLayout.CENTER);

        // Add close button
        JButton closeButton = new JButton("Close");
        closeButton.setFont(new Font("Arial", Font.BOLD, 12));
        closeButton.setPreferredSize(new Dimension(80, 30));
        closeButton.addActionListener(e -> dispose());
        mainPanel.add(closeButton, BorderLayout.SOUTH);

        add(mainPanel);
    }

    private void addCategoryTab(String category, List<ShopItemModel> items) {
        JPanel panel = new JPanel(new GridLayout(0, 2, 10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        for (ShopItemModel item : items) {
            panel.add(createItemPanel(item));
        }

        JScrollPane scrollPane = new JScrollPane(panel);
        tabbedPane.addTab(category, scrollPane);
    }

    private JPanel createItemPanel(ShopItemModel item) {
        JPanel panel = new JPanel(new BorderLayout(5, 5));
        panel.setBorder(BorderFactory.createEtchedBorder());

        // Create a panel for item details
        JPanel detailsPanel = new JPanel(new BorderLayout(5, 5));
        detailsPanel.setBorder(BorderFactory.createEmptyBorder(5, 5, 5, 5));

        // Add item name
        JLabel nameLabel = new JLabel(item.getName());
        nameLabel.setFont(new Font("Arial", Font.BOLD, 12));
        nameLabel.setHorizontalAlignment(SwingConstants.CENTER);
        detailsPanel.add(nameLabel, BorderLayout.NORTH);

        // Add item price
        JLabel priceLabel = new JLabel("$" + item.getPrice());
        priceLabel.setFont(new Font("Arial", Font.BOLD, 14));
        priceLabel.setForeground(new Color(0, 100, 0)); // Dark green color for price
        priceLabel.setHorizontalAlignment(SwingConstants.CENTER);
        detailsPanel.add(priceLabel, BorderLayout.SOUTH);

        // Load and display item image
        try {
            BufferedImage image = ImageIO.read(new File(item.getImagePath()));
            ImageIcon icon = new ImageIcon(image.getScaledInstance(80, 80, Image.SCALE_SMOOTH));
            JLabel imageLabel = new JLabel(icon);

            // Make the image label draggable
            imageLabel.setTransferHandler(new TransferHandler() {
                @Override
                public int getSourceActions(JComponent c) {
                    return TransferHandler.COPY;
                }

                @Override
                protected Transferable createTransferable(JComponent c) {
                    return new Transferable() {
                        @Override
                        public DataFlavor[] getTransferDataFlavors() {
                            return new DataFlavor[] { DataFlavor.stringFlavor };
                        }

                        @Override
                        public boolean isDataFlavorSupported(DataFlavor flavor) {
                            return flavor.equals(DataFlavor.stringFlavor);
                        }

                        @Override
                        public Object getTransferData(DataFlavor flavor) throws UnsupportedFlavorException {
                            if (flavor.equals(DataFlavor.stringFlavor)) {
                                return item.getId();
                            }
                            throw new UnsupportedFlavorException(flavor);
                        }
                    };
                }
            });

            // Add mouse listener for visual feedback and drag initiation
            imageLabel.addMouseListener(new MouseAdapter() {
                @Override
                public void mousePressed(MouseEvent e) {
                    if (e.getButton() == MouseEvent.BUTTON1) {
                        // Create a ghost image
                        try {
                            BufferedImage originalImage = ImageIO.read(new File(item.getImagePath()));
                            BufferedImage ghostImage = new BufferedImage(
                                    originalImage.getWidth(),
                                    originalImage.getHeight(),
                                    BufferedImage.TYPE_INT_ARGB
                            );
                            Graphics2D g2d = ghostImage.createGraphics();
                            g2d.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 0.5f));
                            g2d.drawImage(originalImage, 0, 0, null);
                            g2d.dispose();

                            // Set the ghost image as the drag image
                            imageLabel.getTransferHandler().exportAsDrag(imageLabel, e, TransferHandler.COPY);
                        } catch (IOException ex) {
                            ex.printStackTrace();
                        }
                    }
                }
            });

            // Add the image label to the panel
            panel.add(imageLabel, BorderLayout.CENTER);

            // Add the details panel
            panel.add(detailsPanel, BorderLayout.NORTH);

            // Modify buy button to initiate drag mode
            JButton buyButton = new JButton("Buy");
            buyButton.setFont(new Font("Arial", Font.BOLD, 12));
            buyButton.setPreferredSize(new Dimension(70, 25));
            buyButton.addActionListener(e -> {
                if (purchaseListener != null) {
                    purchaseListener.actionPerformed(new ActionEvent(item, 0, "purchase"));
                    // Start drag operation after purchase
                    imageLabel.getTransferHandler().exportAsDrag(imageLabel,
                            new MouseEvent(imageLabel, MouseEvent.MOUSE_PRESSED,
                                    System.currentTimeMillis(), 0, 0, 0, 1, false),
                            TransferHandler.COPY);
                }
            });

            // Add the buy button to the panel
            panel.add(buyButton, BorderLayout.SOUTH);
        } catch (IOException e) {
            JLabel placeholder = new JLabel("No Image");
            placeholder.setPreferredSize(new Dimension(80, 80));
            placeholder.setHorizontalAlignment(SwingConstants.CENTER);
            panel.add(placeholder, BorderLayout.CENTER);
        }

        return panel;
    }

    public void setPurchaseListener(ActionListener listener) {
        this.purchaseListener = listener;
    }

    public void updateMoneyDisplay() {
        SwingUtilities.invokeLater(() ->
                moneyLabel.setText("Money: $" + shopModel.getGameStateModel().getMoney()));
    }

    public void showInsufficientFundsDialog() {
        JOptionPane.showMessageDialog(
                this,
                "Insufficient funds to purchase this item!",
                "Purchase Failed",
                JOptionPane.WARNING_MESSAGE
        );
    }

    public void showPurchaseSuccessDialog(ShopItemModel item) {
        JOptionPane.showMessageDialog(
                this,
                "Successfully purchased " + item.getName() + "!",
                "Purchase Successful",
                JOptionPane.INFORMATION_MESSAGE
        );
    }
}