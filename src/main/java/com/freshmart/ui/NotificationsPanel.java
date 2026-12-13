package com.freshmart.ui;

import com.freshmart.model.Customer;
import com.freshmart.ui.theme.GlassPanel;
import com.freshmart.ui.theme.PillButton;
import com.freshmart.ui.theme.Theme;

import javax.swing.BorderFactory;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.Timer;

import java.awt.BorderLayout;
import java.awt.FlowLayout;

/** Customer notifications feed, populated via the Observer pattern on order status changes. */
public class NotificationsPanel extends JPanel {

    private final Customer customer;
    private final JTextArea logArea = new JTextArea();
    private int lastRenderedCount = 0;

    public NotificationsPanel(Customer customer) {
        this.customer = customer;
        setOpaque(false);
        setLayout(new BorderLayout(0, 14));

        GlassPanel card = new GlassPanel();
        card.setLayout(new BorderLayout());
        card.setBorder(BorderFactory.createEmptyBorder(16, 18, 16, 18));

        logArea.setEditable(false);
        logArea.setOpaque(false);
        logArea.setFont(Theme.regular(13f));
        logArea.setForeground(Theme.TEXT_DARK);
        logArea.setLineWrap(true);
        logArea.setWrapStyleWord(true);

        JScrollPane scroll = new JScrollPane(logArea);
        scroll.setBorder(BorderFactory.createEmptyBorder());
        scroll.setOpaque(false);
        scroll.getViewport().setOpaque(false);
        card.add(scroll, BorderLayout.CENTER);
        add(card, BorderLayout.CENTER);

        PillButton refreshButton = new PillButton("Refresh Notifications", PillButton.Variant.GHOST);
        refreshButton.addActionListener(e -> refresh());
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        buttonPanel.setOpaque(false);
        buttonPanel.add(refreshButton);
        add(buttonPanel, BorderLayout.SOUTH);

        refresh();

        Timer timer = new Timer(2000, e -> refresh());
        timer.start();
    }

    public void refresh() {
        if (customer.getNotifications().size() == lastRenderedCount) {
            return;
        }
        StringBuilder sb = new StringBuilder();
        if (customer.getNotifications().isEmpty()) {
            sb.append("No notifications yet. You'll see an update here as soon as one of your\n")
                    .append("orders is placed, goes out for delivery, is delivered or is cancelled.");
        }
        for (String notification : customer.getNotifications()) {
            sb.append("•  ").append(notification).append('\n');
        }
        logArea.setText(sb.toString());
        lastRenderedCount = customer.getNotifications().size();
    }
}
