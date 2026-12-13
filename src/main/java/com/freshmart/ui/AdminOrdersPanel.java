package com.freshmart.ui;

import com.freshmart.invoice.InvoiceGenerator;
import com.freshmart.model.Invoice;
import com.freshmart.model.Order;
import com.freshmart.model.OrderStatusType;
import com.freshmart.order.OrderManager;
import com.freshmart.ui.theme.Alerts;
import com.freshmart.ui.theme.GlassPanel;
import com.freshmart.ui.theme.PillButton;
import com.freshmart.ui.theme.TableStyler;

import javax.swing.BorderFactory;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.SwingUtilities;
import javax.swing.table.DefaultTableModel;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.Frame;
import java.util.ArrayList;
import java.util.List;

/** Administrator order management: view all orders and progress their delivery lifecycle. */
public class AdminOrdersPanel extends JPanel {

    private enum Transition { OUT_FOR_DELIVERY, DELIVERED, CANCELLED }

    private final OrderManager orderManager;
    private final InvoiceGenerator invoiceGenerator = new InvoiceGenerator();
    private final DefaultTableModel tableModel;
    private final JTable table;
    private final List<Order> displayedOrders = new ArrayList<>();

    public AdminOrdersPanel(OrderManager orderManager) {
        this.orderManager = orderManager;
        setOpaque(false);
        setLayout(new BorderLayout(0, 14));

        tableModel = new DefaultTableModel(
                new Object[]{"Order ID", "Customer", "Delivery Date", "Time Slot", "Status", "Final Amount (LKR)"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        table = new JTable(tableModel);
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

        PillButton outForDeliveryButton = new PillButton("Mark Out for Delivery", PillButton.Variant.PRIMARY);
        PillButton deliveredButton = new PillButton("Mark Delivered", PillButton.Variant.BRAND);
        PillButton cancelButton = new PillButton("Cancel Order", PillButton.Variant.DANGER);
        PillButton viewInvoiceButton = new PillButton("View Invoice", PillButton.Variant.GHOST);
        PillButton refreshButton = new PillButton("Refresh", PillButton.Variant.GHOST);
        outForDeliveryButton.addActionListener(e -> transition(Transition.OUT_FOR_DELIVERY));
        deliveredButton.addActionListener(e -> transition(Transition.DELIVERED));
        cancelButton.addActionListener(e -> transition(Transition.CANCELLED));
        viewInvoiceButton.addActionListener(e -> viewInvoice());
        refreshButton.addActionListener(e -> refresh());

        GlassPanel buttonCard = new GlassPanel();
        buttonCard.setLayout(new FlowLayout(FlowLayout.LEFT, 10, 8));
        buttonCard.setBorder(BorderFactory.createEmptyBorder(12, 16, 12, 16));
        buttonCard.add(outForDeliveryButton);
        buttonCard.add(deliveredButton);
        buttonCard.add(cancelButton);
        buttonCard.add(viewInvoiceButton);
        buttonCard.add(refreshButton);
        add(buttonCard, BorderLayout.SOUTH);

        refresh();
    }

    private void transition(Transition transition) {
        Order order = selectedOrder();
        if (order == null) {
            showError("Select an order from the table first.");
            return;
        }
        OrderStatusType previousStatus = order.getStatus();
        try {
            switch (transition) {
                case OUT_FOR_DELIVERY:
                    orderManager.advanceToOutForDelivery(order);
                    break;
                case DELIVERED:
                    orderManager.markDelivered(order);
                    break;
                case CANCELLED:
                    orderManager.cancelOrder(order);
                    break;
            }
            refresh();
            List<String> notifications = order.getCustomer().getNotifications();
            String lastNotification = notifications.isEmpty() ? "" : notifications.get(notifications.size() - 1);
            Alerts.success(this, "Status Updated",
                    "Order " + order.getOrderId() + " moved from " + previousStatus + " to " + order.getStatus()
                            + ".\n\nNotification sent to " + order.getCustomer().getFullName() + ":\n" + lastNotification);
        } catch (IllegalStateException ex) {
            showError(ex.getMessage());
        }
    }

    private void viewInvoice() {
        Order order = selectedOrder();
        if (order == null) {
            showError("Select an order from the table first.");
            return;
        }
        Invoice invoice = invoiceGenerator.generate(order);
        new InvoiceDialog((Frame) SwingUtilities.getWindowAncestor(this), invoice).setVisible(true);
    }

    private Order selectedOrder() {
        int row = table.getSelectedRow();
        if (row < 0 || row >= displayedOrders.size()) {
            return null;
        }
        return displayedOrders.get(row);
    }

    private void showError(String message) {
        Alerts.error(this, message);
    }

    public void refresh() {
        tableModel.setRowCount(0);
        displayedOrders.clear();
        for (Order order : orderManager.getAllOrders()) {
            displayedOrders.add(order);
            Invoice invoice = invoiceGenerator.generate(order);
            tableModel.addRow(new Object[]{
                    order.getOrderId(), order.getCustomer().getFullName(), order.getDeliveryDate(),
                    order.getDeliveryTimeSlot(), order.getStatus(),
                    String.format("%,.2f", invoice.getFinalPayableAmount())
            });
        }
    }
}
