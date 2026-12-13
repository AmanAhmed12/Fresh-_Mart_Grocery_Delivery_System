package com.freshmart.ui;

import com.freshmart.customer.CustomerManager;
import com.freshmart.model.Customer;
import com.freshmart.ui.theme.Alerts;
import com.freshmart.ui.theme.FieldStyler;
import com.freshmart.ui.theme.GlassPanel;
import com.freshmart.ui.theme.PillButton;
import com.freshmart.ui.theme.RoundedTextField;

import javax.swing.BorderFactory;
import javax.swing.JComponent;
import javax.swing.JPanel;
import javax.swing.JTextField;

import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.GridLayout;

/** Customer account details screen: view and update profile information. */
public class MyAccountPanel extends JPanel {

    private final Customer customer;
    private final CustomerManager customerManager;

    private final JTextField customerIdField = new RoundedTextField();
    private final JTextField nicField = new RoundedTextField();
    private final JTextField nameField = new RoundedTextField();
    private final JTextField contactField = new RoundedTextField();
    private final JTextField addressField = new RoundedTextField();
    private final JTextField emailField = new RoundedTextField();

    public MyAccountPanel(Customer customer, CustomerManager customerManager) {
        this.customer = customer;
        this.customerManager = customerManager;
        setOpaque(false);
        setLayout(new BorderLayout());

        GlassPanel card = new GlassPanel();
        card.setLayout(new BorderLayout(0, 18));
        card.setBorder(BorderFactory.createEmptyBorder(28, 36, 28, 36));

        JPanel fieldsPanel = new JPanel(new GridLayout(6, 1, 0, 2));
        fieldsPanel.setOpaque(false);
        customerIdField.setEditable(false);
        nicField.setEditable(false);
        fieldsPanel.add(fieldBlock("CUSTOMER ID", customerIdField));
        fieldsPanel.add(fieldBlock("NIC", nicField));
        fieldsPanel.add(fieldBlock("FULL NAME", nameField));
        fieldsPanel.add(fieldBlock("CONTACT NUMBER", contactField));
        fieldsPanel.add(fieldBlock("DELIVERY ADDRESS", addressField));
        fieldsPanel.add(fieldBlock("EMAIL ADDRESS", emailField));
        card.add(fieldsPanel, BorderLayout.CENTER);

        PillButton saveButton = new PillButton("Save Changes", PillButton.Variant.BRAND);
        saveButton.setPreferredSize(new Dimension(saveButton.getPreferredSize().width, 44));
        saveButton.addActionListener(e -> handleSave());
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        buttonPanel.setOpaque(false);
        buttonPanel.add(saveButton);
        card.add(buttonPanel, BorderLayout.SOUTH);

        JPanel outerPanel = new JPanel(new BorderLayout());
        outerPanel.setOpaque(false);
        outerPanel.setBorder(BorderFactory.createEmptyBorder(10, 0, 10, 0));
        outerPanel.add(card, BorderLayout.NORTH);
        add(outerPanel, BorderLayout.CENTER);

        loadFromCustomer();
    }

    private JPanel fieldBlock(String labelText, JComponent field) {
        JPanel block = new JPanel(new BorderLayout(0, 5));
        block.setOpaque(false);
        block.setBorder(BorderFactory.createEmptyBorder(6, 0, 6, 0));
        block.add(FieldStyler.label(labelText), BorderLayout.NORTH);
        block.add(field, BorderLayout.CENTER);
        return block;
    }

    private void loadFromCustomer() {
        customerIdField.setText(customer.getCustomerId());
        nicField.setText(customer.getNic());
        nameField.setText(customer.getFullName());
        contactField.setText(customer.getContactNumber());
        addressField.setText(customer.getDeliveryAddress());
        emailField.setText(customer.getEmail());
    }

    private void handleSave() {
        try {
            customerManager.updateAccount(customer, nameField.getText(), contactField.getText(),
                    addressField.getText(), emailField.getText());
            Alerts.success(this, "Account Updated", "Your account details were updated successfully.");
        } catch (IllegalArgumentException ex) {
            Alerts.error(this, ex.getMessage());
        }
    }
}
