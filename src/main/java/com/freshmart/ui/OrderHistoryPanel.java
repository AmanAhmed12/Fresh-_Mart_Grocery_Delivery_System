package com.freshmart.ui;

import com.freshmart.invoice.InvoiceGenerator;
import com.freshmart.model.Customer;
import com.freshmart.model.Invoice;
import com.freshmart.model.Order;
import com.freshmart.ui.theme.Alerts;
import com.freshmart.ui.theme.GlassPanel;
import com.freshmart.ui.theme.PillButton;
import com.freshmart.ui.theme.TableStyler;

import javax.swing.BorderFactory;
import javax.swing.JOptionPane;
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

/** Customer order history: view past orders, their current status, and cancel/view invoice. */
public class OrderHistoryPanel extends JPanel {

    private final Customer customer;
    private final InvoiceGenerator invoiceGenerator = new InvoiceGenerator();
    private final DefaultTableModel tableModel;
    private final JTable table;
    private final List<Order> displayedOrders = new ArrayList<>();

    public OrderHistoryPanel(Customer customer) {
        this.customer = customer;
        setOpaque(false);
        setLayout(new BorderLayout(0, 14));

        tableModel = new DefaultTableModel(
                new Object[]{"Order ID", "Delivery Date", "Time Slot", "Status", "Final Amount (LKR)"}, 0) {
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

        PillButton viewInvoiceButton = new PillButton("View Invoice", PillButton.Variant.PRIMARY);
        viewInvoiceButton.addActionListener(e -> handleViewInvoice());
        PillButton cancelButton = new PillButton("Cancel Order", PillButton.Variant.DANGER);
        cancelButton.addActionListener(e -> handleCancel());
        PillButton refreshButton = new PillButton("Refresh", PillButton.Variant.GHOST);
        refreshButton.addActionListener(e -> refresh());

        GlassPanel buttonCard = new GlassPanel();
        buttonCard.setLayout(new FlowLayout(FlowLayout.LEFT, 10, 8));
        buttonCard.setBorder(BorderFactory.createEmptyBorder(12, 16, 12, 16));
        buttonCard.add(viewInvoiceButton);
        buttonCard.add(cancelButton);
        buttonCard.add(refreshButton);
        add(buttonCard, BorderLayout.SOUTH);

        refresh();
    }

    private void handleViewInvoice() {
        Order order = selectedOrder();
        if (order == null) {
            showError("Select an order first.");
            return;
        }
        Invoice invoice = invoiceGenerator.generate(order);
        new InvoiceDialog((Frame) SwingUtilities.getWindowAncestor(this), invoice).setVisible(true);
    }

    private void handleCancel() {
        Order order = selectedOrder();
        if (order == null) {
            showError("Select an order first.");
            return;
        }
        if (!order.isCancellable()) {
            showError("Order " + order.getOrderId() + " can no longer be cancelled (current status: "
                    + order.getStatus() + "). Orders can only be cancelled before they are Out for Delivery.");
            return;
        }
        int result = JOptionPane.showConfirmDialog(this, "Cancel order " + order.getOrderId() + "?",
                "Confirm Cancellation", JOptionPane.YES_NO_OPTION);
        if (result == JOptionPane.YES_OPTION) {
            try {
                order.cancel();
                refresh();
                Alerts.success(this, "Order Cancelled", "Order " + order.getOrderId() + " has been cancelled.");
            } catch (IllegalStateException ex) {
                showError(ex.getMessage());
            }
        }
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
        for (Order order : customer.getOrderHistory()) {
            displayedOrders.add(order);
            Invoice invoice = invoiceGenerator.generate(order);
            tableModel.addRow(new Object[]{
                    order.getOrderId(), order.getDeliveryDate(), order.getDeliveryTimeSlot(),
                    order.getStatus(), String.format("%,.2f", invoice.getFinalPayableAmount())
            });
        }
    }
}
