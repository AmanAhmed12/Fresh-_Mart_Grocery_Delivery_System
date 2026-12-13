package com.freshmart.ui;

import com.freshmart.inventory.InventoryManager;
import com.freshmart.model.Product;
import com.freshmart.model.StockStatus;
import com.freshmart.ui.theme.Alerts;
import com.freshmart.ui.theme.FieldStyler;
import com.freshmart.ui.theme.GlassPanel;
import com.freshmart.ui.theme.PillButton;
import com.freshmart.ui.theme.RoundedComboBox;
import com.freshmart.ui.theme.TableStyler;

import javax.swing.BorderFactory;
import javax.swing.JComboBox;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSpinner;
import javax.swing.JTable;
import javax.swing.SpinnerNumberModel;
import javax.swing.table.DefaultTableModel;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridLayout;

/**
 * Administrator stock management: update quantities and override stock status.
 * The quantity/status rows anchor their action button in BorderLayout.EAST
 * (which never shrinks below its preferred size) so the button can never be
 * squeezed out of the panel at narrow widths.
 */
public class StockManagementPanel extends JPanel {

    private final InventoryManager inventoryManager;
    private final DefaultTableModel tableModel;
    private final JTable table;
    private final JSpinner quantitySpinner = FieldStyler.style(new JSpinner(new SpinnerNumberModel(0, 0, 100000, 1)));
    private final JComboBox<StockStatus> statusBox = new RoundedComboBox<>(StockStatus.values());
    private String selectedProductId;

    public StockManagementPanel(InventoryManager inventoryManager) {
        this.inventoryManager = inventoryManager;
        setOpaque(false);
        setLayout(new BorderLayout(0, 14));

        tableModel = new DefaultTableModel(
                new Object[]{"Product ID", "Name", "Category", "Stock Qty", "Stock Status"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        table = new JTable(tableModel);
        TableStyler.style(table);
        table.getSelectionModel().addListSelectionListener(e -> loadSelected());

        GlassPanel tableCard = new GlassPanel();
        tableCard.setLayout(new BorderLayout());
        tableCard.setBorder(BorderFactory.createEmptyBorder(6, 6, 6, 6));
        JScrollPane tableScroll = new JScrollPane(table);
        tableScroll.setBorder(BorderFactory.createEmptyBorder());
        tableScroll.getViewport().setOpaque(false);
        tableScroll.setOpaque(false);
        tableCard.add(tableScroll, BorderLayout.CENTER);
        add(tableCard, BorderLayout.CENTER);

        GlassPanel controlsCard = new GlassPanel();
        controlsCard.setBorder(BorderFactory.createEmptyBorder(24, 20, 24, 20));
        controlsCard.setLayout(new GridLayout(2, 1, 0, 12));
        JPanel quantityFields = new JPanel(new FlowLayout(FlowLayout.LEFT, 12, 0));
        quantityFields.setOpaque(false);
        quantityFields.add(FieldStyler.label("NEW QUANTITY"));
        quantityFields.add(quantitySpinner);

        PillButton updateQtyButton = new PillButton("Update Quantity", PillButton.Variant.PRIMARY);
        updateQtyButton.addActionListener(e -> handleUpdateQuantity());

        JPanel quantityRow = new JPanel(new BorderLayout(14, 0));
        quantityRow.setOpaque(false);
        quantityRow.add(quantityFields, BorderLayout.CENTER);
        quantityRow.add(updateQtyButton, BorderLayout.EAST);
        controlsCard.add(quantityRow);

        JPanel statusFields = new JPanel(new FlowLayout(FlowLayout.LEFT, 12, 0));
        statusFields.setOpaque(false);
        statusFields.add(FieldStyler.label("OVERRIDE STATUS"));
        statusFields.add(statusBox);

        PillButton overrideButton = new PillButton("Apply Override", PillButton.Variant.BRAND);
        overrideButton.addActionListener(e -> handleOverrideStatus());

        JPanel statusRow = new JPanel(new BorderLayout(14, 0));
        statusRow.setOpaque(false);
        statusRow.add(statusFields, BorderLayout.CENTER);
        statusRow.add(overrideButton, BorderLayout.EAST);
        controlsCard.add(statusRow);

        add(controlsCard, BorderLayout.SOUTH);

        refresh();
    }

    private void loadSelected() {
        int row = table.getSelectedRow();
        if (row < 0) {
            return;
        }
        selectedProductId = (String) tableModel.getValueAt(row, 0);
        quantitySpinner.setValue(tableModel.getValueAt(row, 3));
        statusBox.setSelectedItem(tableModel.getValueAt(row, 4));
    }

    private void handleUpdateQuantity() {
        if (selectedProductId == null) {
            showError("Select a product from the table first.");
            return;
        }
        try {
            inventoryManager.updateStockQuantity(selectedProductId, (Integer) quantitySpinner.getValue());
            refresh();
            Alerts.success(this, "Quantity Updated", "Stock quantity for " + selectedProductId + " was updated successfully.");
        } catch (IllegalArgumentException ex) {
            showError(ex.getMessage());
        }
    }

    private void handleOverrideStatus() {
        if (selectedProductId == null) {
            showError("Select a product from the table first.");
            return;
        }
        try {
            inventoryManager.overrideStockStatus(selectedProductId, (StockStatus) statusBox.getSelectedItem());
            refresh();
            Alerts.success(this, "Status Overridden", "Stock status for " + selectedProductId + " was overridden successfully.");
        } catch (IllegalArgumentException ex) {
            showError(ex.getMessage());
        }
    }

    private void showError(String message) {
        Alerts.error(this, message);
    }

    public void refresh() {
        tableModel.setRowCount(0);
        for (Product product : inventoryManager.getAll()) {
            tableModel.addRow(new Object[]{
                    product.getProductId(), product.getName(), product.getCategory(),
                    product.getStockQuantity(), product.getStockStatus()
            });
        }
    }
}
