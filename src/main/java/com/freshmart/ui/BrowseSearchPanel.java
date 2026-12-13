package com.freshmart.ui;

import com.freshmart.inventory.InventoryManager;
import com.freshmart.model.Category;
import com.freshmart.model.Product;
import com.freshmart.model.StockStatus;
import com.freshmart.ui.theme.FieldStyler;
import com.freshmart.ui.theme.GlassPanel;
import com.freshmart.ui.theme.PillButton;
import com.freshmart.ui.theme.RoundedComboBox;
import com.freshmart.ui.theme.RoundedTextField;
import com.freshmart.ui.theme.TableStyler;
import com.freshmart.ui.theme.Theme;

import javax.swing.BorderFactory;
import javax.swing.JComboBox;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.ArrayList;
import java.util.List;

/**
 * Customer-facing read-only catalogue browse and search, with colour-coded
 * stock status. The search row anchors its buttons in BorderLayout.EAST so
 * they can never be squeezed out of the panel at narrow widths.
 */
public class BrowseSearchPanel extends JPanel {

    private static final String ALL_CATEGORIES = "All Categories";
    private static final Color LOW_STOCK_COLOR = new Color(217, 119, 6);
    private static final Color OUT_OF_STOCK_COLOR = new Color(220, 38, 38);

    private final InventoryManager inventoryManager;
    private final DefaultTableModel tableModel;
    private final JComboBox<String> categoryFilter;
    private final JTextField searchField = new RoundedTextField(16);

    public BrowseSearchPanel(InventoryManager inventoryManager) {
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
        filterCard.setLayout(new GridLayout(2, 1, 0, 12));
        filterCard.setBorder(
                BorderFactory.createEmptyBorder(24, 20, 24, 20)
        );
        JPanel categoryRow = new JPanel(new BorderLayout(12, 0));
        categoryRow.setOpaque(false);
        JPanel categoryLabelWrap = new JPanel(new GridBagLayout());
        categoryLabelWrap.setOpaque(false);
        categoryLabelWrap.add(FieldStyler.label("CATEGORY"));
        categoryRow.add(categoryLabelWrap, BorderLayout.WEST);
        categoryRow.add(categoryFilter, BorderLayout.CENTER);
        filterCard.add(categoryRow);

        JPanel searchFields = new JPanel(new BorderLayout(12, 0));
        searchFields.setOpaque(false);
        JPanel searchLabelWrap = new JPanel(new GridBagLayout());
        searchLabelWrap.setOpaque(false);
        searchLabelWrap.add(FieldStyler.label("SEARCH (NAME OR PRODUCT ID)"));
        searchFields.add(searchLabelWrap, BorderLayout.WEST);
        searchFields.add(searchField, BorderLayout.CENTER);

        PillButton searchButton = new PillButton("Search", PillButton.Variant.PRIMARY);
        searchButton.addActionListener(e -> refresh());
        PillButton clearButton = new PillButton("Clear", PillButton.Variant.GHOST);
        clearButton.addActionListener(e -> {
            searchField.setText("");
            categoryFilter.setSelectedIndex(0);
            refresh();
        });
        JPanel searchButtons = new JPanel(new GridLayout(1, 2, 8, 0));
        searchButtons.setOpaque(false);
        searchButtons.add(searchButton);
        searchButtons.add(clearButton);

        JPanel searchRow = new JPanel(new BorderLayout(10, 0));
        searchRow.setOpaque(false);
        searchRow.add(searchFields, BorderLayout.CENTER);
        searchRow.add(searchButtons, BorderLayout.EAST);
        filterCard.add(searchRow);

        add(filterCard, BorderLayout.NORTH);

        tableModel = new DefaultTableModel(
                new Object[]{"Product ID", "Name", "Category", "Unit Price (LKR)", "Stock Status"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        JTable table = new JTable(tableModel);
        TableStyler.style(table);
        table.getColumnModel().getColumn(4).setCellRenderer(new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected,
                                                             boolean hasFocus, int row, int column) {
                Component c = super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
                setFont(Theme.semiBold(12.5f));
                if (!isSelected) {
                    if (StockStatus.OUT_OF_STOCK.equals(value)) {
                        c.setForeground(OUT_OF_STOCK_COLOR);
                    } else if (StockStatus.LOW_STOCK.equals(value)) {
                        c.setForeground(LOW_STOCK_COLOR);
                    } else {
                        c.setForeground(Theme.BRAND_GREEN_END);
                    }
                }
                return c;
            }
        });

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
        String selectedCategory = (String) categoryFilter.getSelectedItem();
        String query = searchField.getText().trim();

        List<Product> products;
        if (!query.isEmpty()) {
            products = inventoryManager.searchByNameOrId(query);
        } else if (selectedCategory == null || ALL_CATEGORIES.equals(selectedCategory)) {
            products = inventoryManager.getAll();
        } else {
            products = inventoryManager.getByCategory(categoryFromDisplayName(selectedCategory));
        }

        if (!query.isEmpty() && selectedCategory != null && !ALL_CATEGORIES.equals(selectedCategory)) {
            Category category = categoryFromDisplayName(selectedCategory);
            products.removeIf(product -> product.getCategory() != category);
        }

        for (Product product : products) {
            tableModel.addRow(new Object[]{
                    product.getProductId(), product.getName(), product.getCategory(),
                    product.getUnitPrice(), product.getStockStatus()
            });
        }
    }

    private Category categoryFromDisplayName(String displayName) {
        for (Category category : Category.values()) {
            if (category.getDisplayName().equals(displayName)) {
                return category;
            }
        }
        return Category.VEGETABLES;
    }
}
