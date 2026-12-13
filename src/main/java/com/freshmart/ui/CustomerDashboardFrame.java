package com.freshmart.ui;

import com.freshmart.customer.CustomerManager;
import com.freshmart.inventory.InventoryManager;
import com.freshmart.model.Customer;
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

/** Customer dashboard: account, browse/search, place order, order history and notifications tabs. */
public class CustomerDashboardFrame extends JFrame {

    private final Sidebar sidebar;
    private final MyAccountPanel accountPanel;
    private final BrowseSearchPanel browsePanel;
    private final PlaceOrderPanel placeOrderPanel;
    private final OrderHistoryPanel historyPanel;
    private final NotificationsPanel notificationsPanel;

    public CustomerDashboardFrame(Customer customer, InventoryManager inventoryManager,
                                   CustomerManager customerManager, OrderManager orderManager) {
        super("FreshMart - Welcome, " + customer.getFullName());
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1180, 800);
        setMinimumSize(new Dimension(1000, 780));
        setLocationRelativeTo(null);

        GradientBackgroundPanel background = new GradientBackgroundPanel();
        background.setLayout(new BorderLayout());
        setContentPane(background);

        sidebar = new Sidebar(customer.getFullName(), "Customer ID: " + customer.getCustomerId());
        sidebar.addItem("account", "My Account");
        sidebar.addItem("browse", "Browse / Search");
        sidebar.addItem("order", "Place Order");
        sidebar.addItem("history", "Order History");
        sidebar.addItem("notify", "Notifications");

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

        accountPanel = new MyAccountPanel(customer, customerManager);
        browsePanel = new BrowseSearchPanel(inventoryManager);
        placeOrderPanel = new PlaceOrderPanel(customer, inventoryManager, orderManager);
        historyPanel = new OrderHistoryPanel(customer);
        notificationsPanel = new NotificationsPanel(customer);
        placeOrderPanel.setOrderHistoryPanelToRefresh(historyPanel);

        contentPanel.add(wrap("My Account", "View and update your registered details.", accountPanel), "account");
        contentPanel.add(wrap("Browse / Search Products", "Filter by category or search by name / product ID.", browsePanel), "browse");
        contentPanel.add(wrap("Place a Delivery Order", "Build your cart, choose a delivery slot, then confirm.", placeOrderPanel), "order");
        contentPanel.add(wrap("Order History", "Track status and cancel eligible orders.", historyPanel), "history");
        contentPanel.add(wrap("Notifications", "Live updates whenever an order's status changes.", notificationsPanel), "notify");

        CardLayout cardLayout = (CardLayout) contentPanel.getLayout();
        sidebar.onSelect(id -> {
            cardLayout.show(contentPanel, id);
            browsePanel.refresh();
            placeOrderPanel.refreshProductBox();
            historyPanel.refresh();
            notificationsPanel.refresh();
        });

        background.add(contentPanel, BorderLayout.CENTER);
    }

    public void showSection(String id) {
        sidebar.selectItem(id);
    }

    public MyAccountPanel getAccountPanel() {
        return accountPanel;
    }

    public BrowseSearchPanel getBrowsePanel() {
        return browsePanel;
    }

    public PlaceOrderPanel getPlaceOrderPanel() {
        return placeOrderPanel;
    }

    public OrderHistoryPanel getHistoryPanel() {
        return historyPanel;
    }

    public NotificationsPanel getNotificationsPanel() {
        return notificationsPanel;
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
