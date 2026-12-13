package com.freshmart.ui;

import com.freshmart.customer.CustomerManager;
import com.freshmart.inventory.InventoryManager;
import com.freshmart.model.Customer;
import com.freshmart.order.OrderManager;
import com.freshmart.ui.theme.Alerts;
import com.freshmart.ui.theme.GlassPanel;
import com.freshmart.ui.theme.GradientBackgroundPanel;
import com.freshmart.ui.theme.LogoBadge;
import com.freshmart.ui.theme.PillButton;
import com.freshmart.ui.theme.Theme;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingConstants;

import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.Frame;
import java.awt.GridLayout;
import java.util.Optional;

/** The landing screen offering Administrator or Customer entry points. */
public class LoginFrame extends JFrame {

    private static final String ADMIN_USERNAME = "admin";
    private static final String ADMIN_PASSWORD = "admin123";

    private final InventoryManager inventoryManager;
    private final CustomerManager customerManager;
    private final OrderManager orderManager;

    public LoginFrame(InventoryManager inventoryManager, CustomerManager customerManager, OrderManager orderManager) {
        super("FreshMart Grocery Delivery System");
        this.inventoryManager = inventoryManager;
        this.customerManager = customerManager;
        this.orderManager = orderManager;

        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(560, 640);
        setMinimumSize(new Dimension(480, 560));
        setLocationRelativeTo(null);

        GradientBackgroundPanel background = new GradientBackgroundPanel();
        background.setLayout(new BorderLayout());
        background.setBorder(BorderFactory.createEmptyBorder(60, 60, 60, 60));
        setContentPane(background);

        GlassPanel card = new GlassPanel();
        card.setLayout(new BorderLayout());
        card.setBorder(BorderFactory.createEmptyBorder(44, 44, 40, 44));
        background.add(card, BorderLayout.CENTER);

        LogoBadge badge = new LogoBadge("FM", Theme.PRIMARY_START, Theme.PRIMARY_END, 64);
        badge.setAlignmentX(0.5f);

        JLabel title = new JLabel("FreshMart", SwingConstants.CENTER);
        title.setFont(Theme.bold(34f));
        title.setForeground(Theme.TEXT_DARK);
        title.setAlignmentX(0.5f);
        title.setBorder(BorderFactory.createEmptyBorder(0, 6, 0, 6));

        JLabel subtitle = new JLabel("Grocery Delivery System", SwingConstants.CENTER);
        subtitle.setFont(Theme.medium(14f));
        subtitle.setForeground(Theme.TEXT_MUTED);
        subtitle.setAlignmentX(0.5f);
        subtitle.setBorder(BorderFactory.createEmptyBorder(0, 6, 0, 6));

        JPanel headerPanel = new JPanel();
        headerPanel.setOpaque(false);
        headerPanel.setLayout(new BoxLayout(headerPanel, BoxLayout.Y_AXIS));
        headerPanel.add(badge);
        headerPanel.add(Box.createVerticalStrut(10));
        headerPanel.add(title);
        headerPanel.add(Box.createVerticalStrut(4));
        headerPanel.add(subtitle);
        headerPanel.add(Box.createVerticalStrut(36));
        card.add(headerPanel, BorderLayout.NORTH);

        JPanel buttonPanel = new JPanel(new GridLayout(2, 1, 0, 16));
        buttonPanel.setOpaque(false);

        PillButton adminButton = new PillButton("Administrator Login", PillButton.Variant.PRIMARY);
        adminButton.setPreferredSize(new Dimension(0, 56));
        adminButton.addActionListener(e -> handleAdminLogin());

        PillButton customerButton = new PillButton("Customer Login / Register", PillButton.Variant.BRAND);
        customerButton.setPreferredSize(new Dimension(0, 56));
        customerButton.addActionListener(e -> handleCustomerEntry());

        buttonPanel.add(adminButton);
        buttonPanel.add(customerButton);
        card.add(buttonPanel, BorderLayout.CENTER);

        JLabel hint = new JLabel("Demo admin credentials:  admin  /  admin123", SwingConstants.CENTER);
        hint.setFont(Theme.regular(11.5f));
        hint.setForeground(Theme.TEXT_MUTED);
        hint.setBorder(BorderFactory.createEmptyBorder(30, 6, 0, 6));
        card.add(hint, BorderLayout.SOUTH);
    }

    private void handleAdminLogin() {
        AdminLoginDialog dialog = new AdminLoginDialog(this);
        dialog.setVisible(true);
        if (!dialog.isSubmitted()) {
            return;
        }
        if (ADMIN_USERNAME.equals(dialog.getUsername()) && ADMIN_PASSWORD.equals(dialog.getPassword())) {
            new AdminDashboardFrame(inventoryManager, customerManager, orderManager).setVisible(true);
            dispose();
        } else {
            Alerts.error(this, "Login Failed", "Invalid administrator credentials.");
        }
    }

    private void handleCustomerEntry() {
        CustomerEntryDialog dialog = new CustomerEntryDialog(this);
        dialog.setVisible(true);
        switch (dialog.getChoice()) {
            case LOGIN:
                handleCustomerLogin();
                break;
            case REGISTER:
                handleCustomerRegister();
                break;
            default:
                break;
        }
    }

    private void handleCustomerLogin() {
        NicLoginDialog dialog = new NicLoginDialog(this);
        dialog.setVisible(true);
        if (!dialog.isSubmitted() || dialog.getNic().isEmpty()) {
            return;
        }
        Optional<Customer> customer = customerManager.login(dialog.getNic());
        if (customer.isPresent()) {
            openCustomerDashboard(customer.get());
        } else {
            Alerts.error(this, "Login Failed", "No customer account found for NIC: " + dialog.getNic());
        }
    }

    private void handleCustomerRegister() {
        RegisterDialog dialog = new RegisterDialog((Frame) this, customerManager);
        dialog.setVisible(true);
        Customer customer = dialog.getRegisteredCustomer();
        if (customer != null) {
            Alerts.success(this, "Welcome to FreshMart", "Registration successful! Your Customer ID is " + customer.getCustomerId() + ".");
            openCustomerDashboard(customer);
        }
    }

    private void openCustomerDashboard(Customer customer) {
        new CustomerDashboardFrame(customer, inventoryManager, customerManager, orderManager).setVisible(true);
        dispose();
    }
}
