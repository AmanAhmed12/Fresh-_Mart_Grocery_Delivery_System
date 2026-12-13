package com.freshmart.ui;

import com.freshmart.customer.CustomerManager;
import com.freshmart.model.Customer;
import com.freshmart.ui.theme.Alerts;
import com.freshmart.ui.theme.FieldStyler;
import com.freshmart.ui.theme.GlassPanel;
import com.freshmart.ui.theme.GradientBackgroundPanel;
import com.freshmart.ui.theme.PillButton;
import com.freshmart.ui.theme.RoundedTextField;
import com.freshmart.ui.theme.Theme;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTextField;

import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.Frame;
import java.awt.GridLayout;

/** Modal dialog for registering a new customer account. */
public class RegisterDialog extends JDialog {

    private final CustomerManager customerManager;
    private final JTextField nicField = new RoundedTextField();
    private final JTextField nameField = new RoundedTextField();
    private final JTextField contactField = new RoundedTextField();
    private final JTextField addressField = new RoundedTextField();
    private final JTextField emailField = new RoundedTextField();
    private Customer registeredCustomer;

    public RegisterDialog(Frame owner, CustomerManager customerManager) {
        super(owner, "Customer Registration", true);
        this.customerManager = customerManager;
        setSize(480, 680);
        setLocationRelativeTo(owner);

        GradientBackgroundPanel background = new GradientBackgroundPanel();
        background.setLayout(new BorderLayout());
        background.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        setContentPane(background);

        GlassPanel card = new GlassPanel();
        card.setLayout(new BorderLayout(0, 16));
        card.setBorder(BorderFactory.createEmptyBorder(26, 30, 24, 30));
        background.add(card, BorderLayout.CENTER);

        JLabel title = new JLabel("Create your FreshMart account");
        title.setFont(Theme.bold(19f));
        title.setForeground(Theme.TEXT_DARK);
        title.setBorder(BorderFactory.createEmptyBorder(0, 0, 0, 8));

        JLabel subtitle = new JLabel("All fields are required to place delivery orders.");
        subtitle.setFont(Theme.regular(12f));
        subtitle.setForeground(Theme.TEXT_MUTED);
        subtitle.setBorder(BorderFactory.createEmptyBorder(0, 0, 0, 8));

        JPanel headerPanel = new JPanel();
        headerPanel.setOpaque(false);
        headerPanel.setLayout(new BoxLayout(headerPanel, BoxLayout.Y_AXIS));
        title.setAlignmentX(0f);
        subtitle.setAlignmentX(0f);
        headerPanel.add(title);
        headerPanel.add(Box.createVerticalStrut(3));
        headerPanel.add(subtitle);
        card.add(headerPanel, BorderLayout.NORTH);

        JPanel fieldsPanel = new JPanel(new GridLayout(5, 1, 0, 8));
        fieldsPanel.setOpaque(false);
        fieldsPanel.add(fieldBlock("NIC", nicField));
        fieldsPanel.add(fieldBlock("FULL NAME", nameField));
        fieldsPanel.add(fieldBlock("CONTACT NUMBER", contactField));
        fieldsPanel.add(fieldBlock("DELIVERY ADDRESS", addressField));
        fieldsPanel.add(fieldBlock("EMAIL ADDRESS", emailField));
        card.add(fieldsPanel, BorderLayout.CENTER);

        PillButton registerButton = new PillButton("Register", PillButton.Variant.BRAND);
        registerButton.setPreferredSize(new Dimension(0, 44));
        registerButton.addActionListener(e -> handleRegister());

        PillButton cancelButton = new PillButton("Cancel", PillButton.Variant.GHOST);
        cancelButton.addActionListener(e -> dispose());

        JPanel buttonPanel = new JPanel(new GridLayout(1, 2, 10, 0));
        buttonPanel.setOpaque(false);
        buttonPanel.setBorder(BorderFactory.createEmptyBorder(6, 0, 0, 0));
        buttonPanel.add(cancelButton);
        buttonPanel.add(registerButton);
        card.add(buttonPanel, BorderLayout.SOUTH);

        getRootPane().setDefaultButton(registerButton);
    }

    private JPanel fieldBlock(String labelText, Component field) {
        JPanel block = new JPanel(new BorderLayout(0, 4));
        block.setOpaque(false);
        block.add(FieldStyler.label(labelText), BorderLayout.NORTH);
        block.add(field, BorderLayout.CENTER);
        return block;
    }

    private void handleRegister() {
        try {
            registeredCustomer = customerManager.register(nicField.getText(), nameField.getText(),
                    contactField.getText(), addressField.getText(), emailField.getText());
            dispose();
        } catch (IllegalArgumentException ex) {
            Alerts.error(this, "Registration Failed", ex.getMessage());
        }
    }

    public Customer getRegisteredCustomer() {
        return registeredCustomer;
    }
}
