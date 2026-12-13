package com.freshmart.ui;

import com.freshmart.model.Invoice;
import com.freshmart.model.Order;
import com.freshmart.model.OrderItem;
import com.freshmart.ui.theme.GlassPanel;
import com.freshmart.ui.theme.GradientBackgroundPanel;
import com.freshmart.ui.theme.PillButton;
import com.freshmart.ui.theme.Theme;

import javax.swing.BorderFactory;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;

import java.awt.BorderLayout;
import java.awt.Dialog;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.Frame;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

/** Modal dialog rendering a full, itemized invoice for an order. */
public class InvoiceDialog extends JDialog {

    public InvoiceDialog(Dialog owner, Invoice invoice) {
        super(owner, "Invoice " + invoice.getInvoiceId(), true);
        build(invoice);
    }

    public InvoiceDialog(Frame owner, Invoice invoice) {
        super(owner, "Invoice " + invoice.getInvoiceId(), true);
        build(invoice);
    }

    private void build(Invoice invoice) {
        setSize(840, 680);
        setLocationRelativeTo(getOwner());

        GradientBackgroundPanel background = new GradientBackgroundPanel();
        background.setLayout(new BorderLayout());
        background.setBorder(BorderFactory.createEmptyBorder(18, 18, 18, 18));
        setContentPane(background);

        GlassPanel card = new GlassPanel();
        card.setLayout(new BorderLayout(0, 12));
        card.setBorder(BorderFactory.createEmptyBorder(22, 24, 20, 24));
        background.add(card, BorderLayout.CENTER);

        JLabel title = new JLabel("Invoice " + invoice.getInvoiceId());
        title.setFont(Theme.bold(19f));
        title.setForeground(Theme.TEXT_DARK);
        title.setBorder(BorderFactory.createEmptyBorder(0, 0, 0, 8));
        card.add(title, BorderLayout.NORTH);

        JTextArea textArea = new JTextArea(renderInvoice(invoice));
        textArea.setEditable(false);
        textArea.setOpaque(false);
        textArea.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 12));
        textArea.setForeground(Theme.TEXT_DARK);
        textArea.setBorder(BorderFactory.createEmptyBorder(6, 2, 6, 2));

        JScrollPane scroll = new JScrollPane(textArea);
        scroll.setOpaque(false);
        scroll.getViewport().setOpaque(false);
        scroll.setBorder(BorderFactory.createEmptyBorder());
        card.add(scroll, BorderLayout.CENTER);

        PillButton closeButton = new PillButton("Close", PillButton.Variant.PRIMARY);
        closeButton.addActionListener(e -> dispose());
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        buttonPanel.setOpaque(false);
        buttonPanel.setBorder(BorderFactory.createEmptyBorder(8, 0, 0, 0));
        buttonPanel.add(closeButton);
        card.add(buttonPanel, BorderLayout.SOUTH);
    }

    private String renderInvoice(Invoice invoice) {
        Order order = invoice.getOrder();
        StringBuilder sb = new StringBuilder();
        sb.append("================ FRESHMART INVOICE ================\n");
        sb.append("Invoice ID : ").append(invoice.getInvoiceId()).append('\n');
        sb.append("Order ID   : ").append(order.getOrderId()).append('\n');
        sb.append("Order Date : ").append(order.getPlacedAt().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm"))).append('\n');
        sb.append("Delivery   : ").append(order.getDeliveryDate()).append(" - ").append(order.getDeliveryTimeSlot()).append('\n');
        sb.append("Status     : ").append(order.getStatus()).append('\n');
        sb.append("-----------------------------------------------------\n");
        sb.append("Customer Details\n");
        sb.append("  Name     : ").append(order.getCustomer().getFullName()).append('\n');
        sb.append("  NIC      : ").append(order.getCustomer().getNic()).append('\n');
        sb.append("  Contact  : ").append(order.getCustomer().getContactNumber()).append('\n');
        sb.append("  Address  : ").append(order.getCustomer().getDeliveryAddress()).append('\n');
        sb.append("  Email    : ").append(order.getCustomer().getEmail()).append('\n');
        sb.append("-----------------------------------------------------\n");
        sb.append("Product Details\n");
        sb.append(String.format(Locale.US, "  %-6s %-28s %-14s %10s %5s %12s%n", "ID", "Name", "Category", "Unit Price", "Qty", "Line Total"));
        for (OrderItem item : order.getItems()) {
            sb.append(String.format(Locale.US, "  %-6s %-28s %-14s %10.2f %5d %12.2f%n",
                    item.getProduct().getProductId(), item.getProduct().getName(), item.getProduct().getCategory(),
                    item.getProduct().getUnitPrice(), item.getQuantity(), item.lineTotal()));
        }
        sb.append("-----------------------------------------------------\n");
        sb.append("Per-Category Bill Breakdown (Decorator chain: Total -> Discount -> Delivery Fee -> Tax)\n");
        for (Invoice.CategoryBreakdown breakdown : invoice.getCategoryBreakdowns()) {
            sb.append("  ").append(breakdown.getCategory()).append(":\n");
            sb.append(String.format(Locale.US, "    Subtotal      : LKR %,.2f%n", breakdown.getSubtotal()));
            sb.append(String.format(Locale.US, "    Discount      : -LKR %,.2f%n", breakdown.getDiscountAmount()));
            sb.append(String.format(Locale.US, "    Delivery Fee  : +LKR %,.2f%n", breakdown.getDeliveryFee()));
            sb.append(String.format(Locale.US, "    Tax           : +LKR %,.2f%n", breakdown.getTaxAmount()));
            sb.append(String.format(Locale.US, "    Category Total: LKR %,.2f%n", breakdown.getCategoryFinalAmount()));
        }
        sb.append("-----------------------------------------------------\n");
        sb.append(String.format(Locale.US, "Product Total          : LKR %,.2f%n", invoice.getProductTotal()));
        sb.append(String.format(Locale.US, "Total Discount Applied : -LKR %,.2f%n", invoice.getTotalDiscount()));
        sb.append(String.format(Locale.US, "Total Delivery Fee     : +LKR %,.2f%n", invoice.getTotalDeliveryFee()));
        sb.append(String.format(Locale.US, "Total Tax Added        : +LKR %,.2f%n", invoice.getTotalTax()));
        sb.append("=======================================================\n");
        sb.append(String.format(Locale.US, "FINAL PAYABLE AMOUNT   : LKR %,.2f%n", invoice.getFinalPayableAmount()));
        sb.append("=======================================================\n");
        return sb.toString();
    }
}
