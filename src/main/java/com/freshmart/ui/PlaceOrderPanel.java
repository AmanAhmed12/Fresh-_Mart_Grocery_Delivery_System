package com.freshmart.ui;

import com.freshmart.inventory.InventoryManager;
import com.freshmart.invoice.InvoiceGenerator;
import com.freshmart.model.Customer;
import com.freshmart.model.Invoice;
import com.freshmart.model.Order;
import com.freshmart.model.Product;
import com.freshmart.model.StockStatus;
import com.freshmart.model.TimeSlot;
import com.freshmart.order.OrderManager;
import com.freshmart.order.builder.OrderBuilder;
import com.freshmart.order.builder.OrderValidationException;
import com.freshmart.ui.theme.Alerts;
import com.freshmart.ui.theme.FieldStyler;
import com.freshmart.ui.theme.GlassPanel;
import com.freshmart.ui.theme.PillButton;
import com.freshmart.ui.theme.RoundedComboBox;
import com.freshmart.ui.theme.TableStyler;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JComboBox;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSpinner;
import javax.swing.JTable;
import javax.swing.SpinnerDateModel;
import javax.swing.SpinnerNumberModel;
import javax.swing.SwingUtilities;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.Calendar;
import java.util.Date;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Customer order placement: add in-stock products to a cart, choose delivery
 * details, then confirm. The add-to-cart button anchors in BorderLayout.EAST
 * (which never shrinks below its preferred size) so it can never be squeezed
 * out of the panel at narrow widths.
 */
public class PlaceOrderPanel extends JPanel {

    private final Customer customer;
    private final InventoryManager inventoryManager;
    private final OrderManager orderManager;
    private final InvoiceGenerator invoiceGenerator = new InvoiceGenerator();
    private final Map<String, Integer> cartQuantities = new LinkedHashMap<>();
    private final DefaultTableModel cartTableModel;

    private final JComboBox<Product> productBox = new RoundedComboBox<>();
    private final JSpinner quantitySpinner = FieldStyler.style(new JSpinner(new SpinnerNumberModel(1, 1, 1000, 1)));
    private final JSpinner dateSpinner;
    private final JComboBox<TimeSlot> timeSlotBox = new RoundedComboBox<>(TimeSlot.values());
    private OrderHistoryPanel orderHistoryPanelToRefresh;

    public PlaceOrderPanel(Customer customer, InventoryManager inventoryManager, OrderManager orderManager) {
        this.customer = customer;
        this.inventoryManager = inventoryManager;
        this.orderManager = orderManager;
        setOpaque(false);
        setLayout(new BorderLayout(0, 14));

        Calendar tomorrow = Calendar.getInstance();
        tomorrow.add(Calendar.DAY_OF_MONTH, 1);
        Calendar oneYearOut = Calendar.getInstance();
        oneYearOut.add(Calendar.YEAR, 1);
        SpinnerDateModel dateModel = new SpinnerDateModel(tomorrow.getTime(), tomorrow.getTime(), oneYearOut.getTime(), Calendar.DAY_OF_MONTH);
        dateSpinner = FieldStyler.style(new JSpinner(dateModel));
        dateSpinner.setEditor(new JSpinner.DateEditor(dateSpinner, "yyyy-MM-dd"));

        GlassPanel addCard = new GlassPanel();
        addCard.setLayout(new BorderLayout(10, 0));
        addCard.setBorder(BorderFactory.createEmptyBorder(24, 20, 24, 20));

// Increase the first panel's height
        addCard.setPreferredSize(new Dimension(0, 100));
        productBox.setPreferredSize(new Dimension(320, 48));
        quantitySpinner.setPreferredSize(new Dimension(90, 48));

        // PRODUCT label + combo box take the flexible CENTER slot (the combo
        // shrinks gracefully if the window narrows); QTY label + spinner sit in
        // the fixed EAST slot, which BorderLayout never shrinks below its
        // preferred size, so neither group can ever be pushed out of the card.
        JPanel addFields = new JPanel(new BorderLayout(10, 0));
        addFields.setOpaque(false);
        JPanel productLabelWrap = new JPanel(new GridBagLayout());
        productLabelWrap.setOpaque(false);
        productLabelWrap.add(FieldStyler.label("PRODUCT"));
        addFields.add(productLabelWrap, BorderLayout.WEST);
        addFields.add(productBox, BorderLayout.CENTER);

        JPanel qtyGroup = new JPanel();
        qtyGroup.setOpaque(false);
        qtyGroup.setLayout(new BoxLayout(qtyGroup, BoxLayout.X_AXIS));
        qtyGroup.add(Box.createHorizontalStrut(18));
        qtyGroup.add(FieldStyler.label("QTY"));
        qtyGroup.add(Box.createHorizontalStrut(10));
        qtyGroup.add(quantitySpinner);
        addFields.add(qtyGroup, BorderLayout.EAST);

        addCard.add(addFields, BorderLayout.CENTER);

        PillButton addToCartButton = new PillButton("+ Add to Cart", PillButton.Variant.BRAND);
        addToCartButton.addActionListener(e -> handleAddToCart());
        JPanel addButtonPanel = new JPanel(new BorderLayout());
        addButtonPanel.setOpaque(false);
        addButtonPanel.add(addToCartButton, BorderLayout.CENTER);
        addCard.add(addButtonPanel, BorderLayout.EAST);

        add(addCard, BorderLayout.NORTH);

        cartTableModel = new DefaultTableModel(
                new Object[]{"Product ID", "Name", "Category", "Unit Price (LKR)", "Qty", "Line Total (LKR)"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        JTable cartTable = new JTable(cartTableModel);
        TableStyler.style(cartTable);

        GlassPanel cartCard = new GlassPanel();
        cartCard.setLayout(new BorderLayout());
        cartCard.setBorder(BorderFactory.createEmptyBorder(6, 6, 6, 6));
        JScrollPane cartScroll = new JScrollPane(cartTable);
        cartScroll.setBorder(BorderFactory.createEmptyBorder());
        cartScroll.getViewport().setOpaque(false);
        cartScroll.setOpaque(false);
        cartCard.add(cartScroll, BorderLayout.CENTER);
        add(cartCard, BorderLayout.CENTER);

        GlassPanel deliveryCard = new GlassPanel();
        deliveryCard.setLayout(new BorderLayout(0, 6));
        deliveryCard.setBorder(BorderFactory.createEmptyBorder(14, 20, 14, 20));

        JPanel deliveryFields = new JPanel(new FlowLayout(FlowLayout.LEFT, 12, 6));
        deliveryFields.setOpaque(false);
        deliveryFields.add(FieldStyler.label("DELIVERY DATE"));
        deliveryFields.add(dateSpinner);
        deliveryFields.add(FieldStyler.label("TIME SLOT"));
        deliveryFields.add(timeSlotBox);
        deliveryCard.add(deliveryFields, BorderLayout.NORTH);

        PillButton removeButton = new PillButton("Remove Selected", PillButton.Variant.DANGER);
        removeButton.addActionListener(e -> handleRemoveSelected(cartTable));
        PillButton placeOrderButton = new PillButton("Place Order", PillButton.Variant.PRIMARY);
        placeOrderButton.addActionListener(e -> handlePlaceOrder());

        JPanel actionRow = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 6));
        actionRow.setOpaque(false);
        actionRow.add(removeButton);
        actionRow.add(placeOrderButton);
        deliveryCard.add(actionRow, BorderLayout.SOUTH);

        add(deliveryCard, BorderLayout.SOUTH);

        refreshProductBox();
    }

    public void setOrderHistoryPanelToRefresh(OrderHistoryPanel orderHistoryPanel) {
        this.orderHistoryPanelToRefresh = orderHistoryPanel;
    }

    public void refreshProductBox() {
        productBox.removeAllItems();
        for (Product product : inventoryManager.getAll()) {
            if (product.getStockStatus() == StockStatus.IN_STOCK) {
                productBox.addItem(product);
            }
        }
        refreshCartTable();
    }

    private void handleAddToCart() {
        Product product = (Product) productBox.getSelectedItem();
        if (product == null) {
            showError("No in-stock products available to add.");
            return;
        }
        if (product.getStockStatus() != StockStatus.IN_STOCK) {
            showError("Product " + product.getName() + " is no longer In Stock.");
            refreshProductBox();
            return;
        }
        int quantity = (Integer) quantitySpinner.getValue();
        cartQuantities.merge(product.getProductId(), quantity, Integer::sum);
        refreshCartTable();
    }

    private void handleRemoveSelected(JTable cartTable) {
        int row = cartTable.getSelectedRow();
        if (row < 0) {
            showError("Select a cart row first.");
            return;
        }
        String productId = (String) cartTableModel.getValueAt(row, 0);
        cartQuantities.remove(productId);
        refreshCartTable();
    }

    private void refreshCartTable() {
        cartTableModel.setRowCount(0);
        for (Map.Entry<String, Integer> entry : cartQuantities.entrySet()) {
            inventoryManager.findById(entry.getKey()).ifPresent(product -> {
                int quantity = entry.getValue();
                cartTableModel.addRow(new Object[]{
                        product.getProductId(), product.getName(), product.getCategory(), product.getUnitPrice(),
                        quantity, String.format("%,.2f", product.getUnitPrice() * quantity)
                });
            });
        }
    }

    private void handlePlaceOrder() {
        if (cartQuantities.isEmpty()) {
            showError("Your cart is empty. Add at least one product.");
            return;
        }
        OrderBuilder orderBuilder = new OrderBuilder().forCustomer(customer);
        for (Map.Entry<String, Integer> entry : cartQuantities.entrySet()) {
            inventoryManager.findById(entry.getKey()).ifPresent(product -> orderBuilder.addProduct(product, entry.getValue()));
        }
        Date date = (Date) dateSpinner.getValue();
        LocalDate deliveryDate = date.toInstant().atZone(ZoneId.systemDefault()).toLocalDate();
        orderBuilder.withDeliveryDate(deliveryDate);
        orderBuilder.withTimeSlot((TimeSlot) timeSlotBox.getSelectedItem());

        try {
            Order order = orderManager.placeOrder(orderBuilder);
            cartQuantities.clear();
            refreshCartTable();
            refreshProductBox();
            if (orderHistoryPanelToRefresh != null) {
                orderHistoryPanelToRefresh.refresh();
            }
            Invoice invoice = invoiceGenerator.generate(order);
            Alerts.success(this, "Order Placed", "Order " + order.getOrderId() + " was placed successfully!");
            new InvoiceDialog((Frame) SwingUtilities.getWindowAncestor(this), invoice).setVisible(true);
        } catch (OrderValidationException ex) {
            showError("Order could not be placed:\n- " + String.join("\n- ", ex.getErrors()));
        }
    }

    private void showError(String message) {
        Alerts.error(this, message);
    }
}
