package com.freshmart.ui;

import com.freshmart.inventory.InventoryManager;
import com.freshmart.model.Category;
import com.freshmart.model.Product;
import com.freshmart.ui.theme.FieldStyler;
import com.freshmart.ui.theme.GlassPanel;
import com.freshmart.ui.theme.PillButton;
import com.freshmart.ui.theme.RoundedComboBox;
import com.freshmart.ui.theme.TableStyler;

import javax.swing.BorderFactory;
import javax.swing.JComboBox;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.table.DefaultTableModel;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.util.ArrayList;
import java.util.List;

/** Read-only inventory view filterable by category. */
public class InventoryViewPanel extends JPanel {

    private static final String ALL_CATEGORIES = "All Categories";

    private final InventoryManager inventoryManager;
    private final DefaultTableModel tableModel;
    private final JComboBox<String> categoryFilter;

    public InventoryViewPanel(InventoryManager inventoryManager) {
        this.inventoryManager = inventoryManager;
        setOpaque(false);
        setLayout(new BorderLayout(0, 14));

        List<String> options = new ArrayList<>();
        options.add(ALL_CATEGORIES);
        for (Category category : Category.values()) {
            options.add(category.getDisplayName());
        }
        categoryFilter = new RoundedComboBox<>(options.toArray(new String[0]));
        categoryFilter.addActionListener(e -> refresh());

        GlassPanel filterCard = new GlassPanel();
        filterCard.setLayout(new FlowLayout(FlowLayout.LEFT, 12, 6));
        filterCard.setBorder(BorderFactory.createEmptyBorder(14, 20, 14, 20));
        filterCard.add(FieldStyler.label("FILTER BY CATEGORY"));
        filterCard.add(categoryFilter);

        PillButton refreshButton = new PillButton("Refresh", PillButton.Variant.NEUTRAL);
        refreshButton.addActionListener(e -> {
            categoryFilter.setSelectedIndex(0);
            refresh();
        });
        filterCard.add(refreshButton);

        add(filterCard, BorderLayout.NORTH);

        tableModel = new DefaultTableModel(
                new Object[]{"Product ID", "Name", "Category", "Unit Price (LKR)", "Stock Qty", "Stock Status"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        JTable table = new JTable(tableModel);
        TableStyler.style(table);

        GlassPanel tableCard = new GlassPanel();
        tableCard.setLayout(new BorderLayout());
        tableCard.setBorder(BorderFactory.createEmptyBorder(6, 6, 6, 6));
        JScrollPane tableScroll = new JScrollPane(table);
        tableScroll.setBorder(BorderFactory.createEmptyBorder());
        tableScroll.getViewport().setOpaque(false);
        tableScroll.setOpaque(false);
        tableCard.add(tableScroll, BorderLayout.CENTER);
        add(tableCard, BorderLayout.CENTER);

        refresh();
    }

    public void refresh() {
        tableModel.setRowCount(0);
        String selected = (String) categoryFilter.getSelectedItem();
        List<Product> products;
        if (selected == null || ALL_CATEGORIES.equals(selected)) {
            products = inventoryManager.getAll();
        } else {
            Category category = Category.VEGETABLES;
            for (Category c : Category.values()) {
                if (c.getDisplayName().equals(selected)) {
                    category = c;
                    break;
                }
            }
            products = inventoryManager.getByCategory(category);
        }
        for (Product product : products) {
            tableModel.addRow(new Object[]{
                    product.getProductId(), product.getName(), product.getCategory(),
                    product.getUnitPrice(), product.getStockQuantity(), product.getStockStatus()
            });
        }
    }
}
