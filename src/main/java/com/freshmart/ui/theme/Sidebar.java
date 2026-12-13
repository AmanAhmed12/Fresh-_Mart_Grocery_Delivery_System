package com.freshmart.ui.theme;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GradientPaint;
import java.awt.RenderingHints;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;

/** Dark gradient navigation rail used on the admin and customer dashboards. */
public class Sidebar extends JPanel {

    private final JPanel itemsPanel;
    private final List<NavButton> buttons = new ArrayList<>();
    private Consumer<String> onSelect;

    public Sidebar(String title, String subtitle) {
        setLayout(new BorderLayout());
        setPreferredSize(new Dimension(230, 0));
        setOpaque(false);

        JPanel headerPanel = new JPanel();
        headerPanel.setOpaque(false);
        headerPanel.setLayout(new BorderLayout());
        headerPanel.setBorder(BorderFactory.createEmptyBorder(28, 24, 24, 24));

        JLabel titleLabel = new JLabel(title);
        titleLabel.setFont(Theme.bold(20f));
        titleLabel.setForeground(Color.WHITE);
        // See FieldStyler.label(): JLabel sizes to the exact text width with no
        // margin, and the antialiased custom font can render a touch wider than
        // FontMetrics predicts, clipping the last character. Pad for safety.
        titleLabel.setBorder(BorderFactory.createEmptyBorder(0, 0, 0, 8));

        JLabel subtitleLabel = new JLabel(subtitle);
        subtitleLabel.setFont(Theme.regular(11.5f));
        subtitleLabel.setForeground(new Color(255, 255, 255, 160));
        subtitleLabel.setBorder(BorderFactory.createEmptyBorder(0, 0, 0, 8));

        JPanel titleBlock = new JPanel();
        titleBlock.setOpaque(false);
        titleBlock.setLayout(new BoxLayout(titleBlock, BoxLayout.Y_AXIS));
        titleLabel.setAlignmentX(0f);
        subtitleLabel.setAlignmentX(0f);
        titleBlock.add(titleLabel);
        titleBlock.add(Box.createVerticalStrut(2));
        titleBlock.add(subtitleLabel);
        headerPanel.add(titleBlock, BorderLayout.WEST);
        add(headerPanel, BorderLayout.NORTH);

        itemsPanel = new JPanel();
        itemsPanel.setOpaque(false);
        itemsPanel.setLayout(new BoxLayout(itemsPanel, BoxLayout.Y_AXIS));
        itemsPanel.setBorder(BorderFactory.createEmptyBorder(8, 14, 14, 14));
        add(itemsPanel, BorderLayout.CENTER);
    }

    public void addItem(String id, String label) {
        NavButton button = new NavButton(label);
        button.addActionListener(e -> select(id));
        button.putClientProperty("navId", id);
        buttons.add(button);
        itemsPanel.add(button);
        itemsPanel.add(Box.createVerticalStrut(6));
        if (buttons.size() == 1) {
            button.markActive(true);
        }
    }

    public void onSelect(Consumer<String> listener) {
        this.onSelect = listener;
    }

    public void selectItem(String id) {
        select(id);
    }

    private void select(String id) {
        for (NavButton button : buttons) {
            button.markActive(id.equals(button.getClientProperty("navId")));
        }
        if (onSelect != null) {
            onSelect.accept(id);
        }
    }

    public void addFooterButton(JButton button) {
        button.setAlignmentX(0f);
        JPanel footerPanel = new JPanel(new BorderLayout());
        footerPanel.setOpaque(false);
        footerPanel.setBorder(BorderFactory.createEmptyBorder(10, 18, 20, 18));
        footerPanel.add(button, BorderLayout.CENTER);
        add(footerPanel, BorderLayout.SOUTH);
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setPaint(new GradientPaint(0, 0, Theme.SIDEBAR_TOP, 0, getHeight(), Theme.SIDEBAR_BOTTOM));
        g2.fillRect(0, 0, getWidth(), getHeight());
        g2.dispose();
        super.paintComponent(g);
    }

    private static class NavButton extends JButton {
        private boolean selected = false;
        private boolean hover = false;

        NavButton(String text) {
            super(text);
            setFont(Theme.medium(14f));
            setForeground(Color.WHITE);
            setHorizontalAlignment(2);
            setContentAreaFilled(false);
            setBorderPainted(false);
            setFocusPainted(false);
            setOpaque(false);
            setCursor(new Cursor(Cursor.HAND_CURSOR));
            setBorder(BorderFactory.createEmptyBorder(12, 18, 12, 14));
            setMaximumSize(new Dimension(Integer.MAX_VALUE, 44));
            addMouseListener(new MouseAdapter() {
                @Override
                public void mouseEntered(MouseEvent e) {
                    hover = true;
                    repaint();
                }

                @Override
                public void mouseExited(MouseEvent e) {
                    hover = false;
                    repaint();
                }
            });
        }

        void markActive(boolean selected) {
            this.selected = selected;
            setForeground(selected ? Color.WHITE : new Color(255, 255, 255, 205));
            setFont(selected ? Theme.semiBold(14f) : Theme.medium(14f));
            repaint();
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            if (selected) {
                g2.setColor(Theme.SIDEBAR_SELECTED);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 14, 14);
                g2.setColor(Theme.BLOB_SKY);
                g2.fillRoundRect(0, 6, 4, getHeight() - 12, 4, 4);
            } else if (hover) {
                g2.setColor(Theme.SIDEBAR_HOVER);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 14, 14);
            }
            g2.dispose();
            super.paintComponent(g);
        }
    }
}
