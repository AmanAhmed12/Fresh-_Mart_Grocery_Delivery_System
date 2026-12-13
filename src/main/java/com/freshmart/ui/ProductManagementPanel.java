package com.freshmart.ui;

import com.freshmart.inventory.InventoryManager;
import com.freshmart.model.Category;
import com.freshmart.model.Product;
import com.freshmart.ui.theme.Alerts;
import com.freshmart.ui.theme.FieldStyler;
import com.freshmart.ui.theme.GlassPanel;
import com.freshmart.ui.theme.PillButton;
import com.freshmart.ui.theme.RoundedComboBox;
import com.freshmart.ui.theme.RoundedTextField;
import com.freshmart.ui.theme.TableStyler;

import javax.swing.BorderFactory;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.table.DefaultTableModel;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridLayout;

/** Administrator product CRUD: add, update, remove products from the catalogue. */
public class ProductManagementPanel extends JPanel {

    private final InventoryManager inventoryManager;
    private final DefaultTableModel tableModel;
    private final JTable table;

    private final JTextField idField = new RoundedTextField();
    private final JTextField nameField = new RoundedTextField();
    private final JComboBox<Category> categoryBox = new RoundedComboBox<>(Category.values());
    private final JTextField priceField = new RoundedTextField();
    private final JTextField stockField = new RoundedTextField();

    public ProductManagementPanel(InventoryManager inventoryManager) {
        this.inventoryManager = inventoryManager;
        setOpaque(false);
        setLayout(new BorderLayout(0, 14));

        tableModel = new DefaultTableModel(
                new Object[]{"Product ID", "Name", "Category", "Unit Price (LKR)", "Stock Qty", "Stock Status"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        table = new JTable(tableModel);
        TableStyler.style(table);
        table.getSelectionModel().addListSelectionListener(e -> loadSelectedIntoForm());

        GlassPanel tableCard = new GlassPanel();
        tableCard.setLayout(new BorderLayout());
        tableCard.setBorder(BorderFactory.createEmptyBorder(6, 6, 6, 6));
        JScrollPane tableScroll = new JScrollPane(table);
        tableScroll.setBorder(BorderFactory.createEmptyBorder());
        tableScroll.getViewport().setOpaque(false);
        tableScroll.setOpaque(false);
        tableCard.add(tableScroll, BorderLayout.CENTER);
        add(tableCard, BorderLayout.CENTER);

        GlassPanel formCard = new GlassPanel();
        formCard.setLayout(new BorderLayout(0, 10));
        formCard.setBorder(BorderFactory.createEmptyBorder(18, 20, 18, 20));

        idField.setEditable(false);
        JPanel fieldsPanel = new JPanel(new GridLayout(2, 5, 14, 4));
        fieldsPanel.setOpaque(false);
        fieldsPanel.add(fieldBlock("PRODUCT ID", idField));
        fieldsPanel.add(fieldBlock("NAME", nameField));
        fieldsPanel.add(fieldBlock("CATEGORY", categoryBox));
        fieldsPanel.add(fieldBlock("UNIT PRICE (LKR)", priceField));
        fieldsPanel.add(fieldBlock("STOCK QTY", stockField));
        formCard.add(fieldsPanel, BorderLayout.CENTER);

        PillButton addButton = new PillButton("+ Add Product", PillButton.Variant.BRAND);
        PillButton updateButton = new PillButton("Update Selected", PillButton.Variant.PRIMARY);
        PillButton removeButton = new PillButton("Remove Selected", PillButton.Variant.DANGER);
        PillButton clearButton = new PillButton("Clear Form", PillButton.Variant.GHOST);
        addButton.addActionListener(e -> handleAdd());
        updateButton.addActionListener(e -> handleUpdate());
        removeButton.addActionListener(e -> handleRemove());
        clearButton.addActionListener(e -> clearForm());

        JPanel buttonRow = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        buttonRow.setOpaque(false);
        buttonRow.add(clearButton);
        buttonRow.add(removeButton);
        buttonRow.add(updateButton);
        buttonRow.add(addButton);
        formCard.add(buttonRow, BorderLayout.SOUTH);

        add(formCard, BorderLayout.SOUTH);

        refresh();
    }

    private JPanel fieldBlock(String labelText, JComponent field) {
        JPanel block = new JPanel(new BorderLayout(0, 4));
        block.setOpaque(false);
        block.add(FieldStyler.label(labelText), BorderLayout.NORTH);
        block.add(field, BorderLayout.CENTER);
        return block;
    }

    private void loadSelectedIntoForm() {
        int row = table.getSelectedRow();
        if (row < 0) {
            return;
        }
        idField.setText((String) tableModel.getValueAt(row, 0));
        nameField.setText((String) tableModel.getValueAt(row, 1));
        categoryBox.setSelectedItem(tableModel.getValueAt(row, 2));
        priceField.setText(String.valueOf(tableModel.getValueAt(row, 3)));
        stockField.setText(String.valueOf(tableModel.getValueAt(row, 4)));
    }

    private void handleAdd() {
        try {
            double price = Double.parseDouble(priceField.getText().trim());
            int quantity = Integer.parseInt(stockField.getText().trim());
            String name = nameField.getText().trim();
            inventoryManager.addProduct(name, (Category) categoryBox.getSelectedItem(), price, quantity);
            clearForm();
            refresh();
            Alerts.success(this, "Product Added", "\"" + name + "\" was added to the catalogue successfully.");
        } catch (NumberFormatException ex) {
            showError("Unit price and stock quantity must be valid numbers.");
        } catch (IllegalArgumentException ex) {
            showError(ex.getMessage());
        }
    }

    private void handleUpdate() {
        if (idField.getText().isEmpty()) {
            showError("Select a product from the table first.");
            return;
        }
        try {
            double price = Double.parseDouble(priceField.getText().trim());
            inventoryManager.updateProduct(idField.getText(), nameField.getText().trim(), (Category) categoryBox.getSelectedItem(), price);
            refresh();
            Alerts.success(this, "Product Updated", "Product " + idField.getText() + " was updated successfully.");
        } catch (NumberFormatException ex) {
            showError("Unit price must be a valid number.");
        } catch (IllegalArgumentException ex) {
            showError(ex.getMessage());
        }
    }

    private void handleRemove() {
        if (idField.getText().isEmpty()) {
            showError("Select a product from the table first.");
            return;
        }
        int result = JOptionPane.showConfirmDialog(this, "Remove product " + idField.getText() + "?",
                "Confirm Removal", JOptionPane.YES_NO_OPTION);
        if (result == JOptionPane.YES_OPTION) {
            String removedId = idField.getText();
            inventoryManager.removeProduct(removedId);
            clearForm();
            refresh();
            Alerts.success(this, "Product Removed", "Product " + removedId + " was removed from the catalogue.");
        }
    }

    private void clearForm() {
        idField.setText("");
        nameField.setText("");
        priceField.setText("");
        stockField.setText("");
        table.clearSelection();
    }

    private void showError(String message) {
        Alerts.error(this, message);
    }

    public void refresh() {
        tableModel.setRowCount(0);
        for (Product product : inventoryManager.getAll()) {
            tableModel.addRow(new Object[]{
                    product.getProductId(), product.getName(), product.getCategory(),
                    product.getUnitPrice(), product.getStockQuantity(), product.getStockStatus()
            });
        }
    }
}
