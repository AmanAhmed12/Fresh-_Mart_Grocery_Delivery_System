package com.freshmart.ui;

import com.freshmart.customer.CustomerManager;
import com.freshmart.inventory.InventoryManager;
import com.freshmart.order.OrderManager;
import com.freshmart.ui.theme.GradientBackgroundPanel;
import com.freshmart.ui.theme.PillButton;
import com.freshmart.ui.theme.Sidebar;
import com.freshmart.ui.theme.Theme;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;

import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Color;
import java.awt.Dimension;

/** Administrator dashboard: product management, stock, inventory view and order management tabs. */
public class AdminDashboardFrame extends JFrame {

    private final Sidebar sidebar;
    private final ProductManagementPanel productPanel;
    private final StockManagementPanel stockPanel;
    private final InventoryViewPanel inventoryViewPanel;
    private final AdminOrdersPanel ordersPanel;

    public AdminDashboardFrame(InventoryManager inventoryManager, CustomerManager customerManager, OrderManager orderManager) {
        super("FreshMart - Administrator Dashboard");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1180, 800);
        setMinimumSize(new Dimension(1000, 780));
        setLocationRelativeTo(null);

        GradientBackgroundPanel background = new GradientBackgroundPanel();
        background.setLayout(new BorderLayout());
        setContentPane(background);

        sidebar = new Sidebar("FreshMart", "Administrator Console");
        sidebar.addItem("products", "Product Management");
        sidebar.addItem("stock", "Stock Management");
        sidebar.addItem("inventory", "Inventory by Category");
        sidebar.addItem("orders", "Order Management");

        PillButton logoutButton = new PillButton("Log Out", PillButton.Variant.GHOST);
        logoutButton.setForeground(Color.WHITE);
        logoutButton.addActionListener(e -> {
            dispose();
            new LoginFrame(inventoryManager, customerManager, orderManager).setVisible(true);
        });
        sidebar.addFooterButton(logoutButton);
        background.add(sidebar, BorderLayout.WEST);

        JPanel contentPanel = new JPanel(new CardLayout());
        contentPanel.setOpaque(false);
        contentPanel.setBorder(BorderFactory.createEmptyBorder(18, 18, 18, 18));

        productPanel = new ProductManagementPanel(inventoryManager);
        stockPanel = new StockManagementPanel(inventoryManager);
        inventoryViewPanel = new InventoryViewPanel(inventoryManager);
        ordersPanel = new AdminOrdersPanel(orderManager);

        contentPanel.add(wrap("Product Management", "Add, update and remove product records.", productPanel), "products");
        contentPanel.add(wrap("Stock Management", "Update stock quantities and stock status.", stockPanel), "stock");
        contentPanel.add(wrap("Inventory by Category", "Browse the full catalogue filtered by category.", inventoryViewPanel), "inventory");
        contentPanel.add(wrap("Order Management", "Advance, deliver or cancel customer orders.", ordersPanel), "orders");

        CardLayout cardLayout = (CardLayout) contentPanel.getLayout();
        sidebar.onSelect(id -> {
            cardLayout.show(contentPanel, id);
            productPanel.refresh();
            stockPanel.refresh();
            inventoryViewPanel.refresh();
            ordersPanel.refresh();
        });

        background.add(contentPanel, BorderLayout.CENTER);
    }

    public void showSection(String id) {
        sidebar.selectItem(id);
    }

    public ProductManagementPanel getProductPanel() {
        return productPanel;
    }

    public StockManagementPanel getStockPanel() {
        return stockPanel;
    }

    public InventoryViewPanel getInventoryViewPanel() {
        return inventoryViewPanel;
    }

    public AdminOrdersPanel getOrdersPanel() {
        return ordersPanel;
    }

    private JPanel wrap(String heading, String description, JPanel content) {
        JPanel wrapper = new JPanel(new BorderLayout(0, 14));
        wrapper.setOpaque(false);

        JLabel headingLabel = new JLabel(heading);
        headingLabel.setFont(Theme.bold(24f));
        headingLabel.setForeground(Theme.TEXT_DARK);
        // See FieldStyler.label(): JLabel sizes to the exact text width with no
        // margin, and the antialiased custom font can render a touch wider than
        // FontMetrics predicts, clipping the last character. Pad for safety.
        headingLabel.setBorder(BorderFactory.createEmptyBorder(0, 0, 0, 10));

        JLabel descriptionLabel = new JLabel(description);
        descriptionLabel.setFont(Theme.regular(13f));
        descriptionLabel.setForeground(Theme.TEXT_MUTED);
        descriptionLabel.setBorder(BorderFactory.createEmptyBorder(0, 0, 0, 10));

        JPanel headerPanel = new JPanel();
        headerPanel.setOpaque(false);
        headerPanel.setLayout(new BoxLayout(headerPanel, BoxLayout.Y_AXIS));
        headingLabel.setAlignmentX(0f);
        descriptionLabel.setAlignmentX(0f);
        headerPanel.add(headingLabel);
        headerPanel.add(Box.createVerticalStrut(2));
        headerPanel.add(descriptionLabel);

        wrapper.add(headerPanel, BorderLayout.NORTH);
        wrapper.add(content, BorderLayout.CENTER);
        return wrapper;
    }
}
