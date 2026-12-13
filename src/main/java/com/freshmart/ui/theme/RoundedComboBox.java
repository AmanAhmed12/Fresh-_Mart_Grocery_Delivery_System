package com.freshmart.ui.theme;

import javax.swing.BorderFactory;
import javax.swing.DefaultListCellRenderer;
import javax.swing.JComboBox;
import javax.swing.JList;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Component;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.event.FocusAdapter;
import java.awt.event.FocusEvent;
import java.awt.geom.RoundRectangle2D;

/** A self-painting combo box that always presents the rounded "glass" look. */
public class RoundedComboBox<T> extends JComboBox<T> {

    private boolean focused = false;

    public RoundedComboBox() {
        init();
    }

    public RoundedComboBox(T[] items) {
        super(items);
        init();
    }

    private void init() {
        setOpaque(false);
        setFont(Theme.regular(14f));
        setForeground(Theme.TEXT_DARK);
        setBorder(BorderFactory.createEmptyBorder(7, 14, 7, 8));
        setRenderer(new DefaultListCellRenderer() {
            @Override
            public Component getListCellRendererComponent(JList<?> list, Object value, int index,
                                                            boolean isSelected, boolean cellHasFocus) {
                Component c = super.getListCellRendererComponent(list, value, index, isSelected, cellHasFocus);
                c.setFont(Theme.regular(14f));
                c.setBackground(isSelected ? Theme.TABLE_SELECTION : Color.WHITE);
                c.setForeground(Theme.TEXT_DARK);
                setBorder(BorderFactory.createEmptyBorder(4, 10, 4, 10));
                return c;
            }
        });
        addFocusListener(new FocusAdapter() {
            @Override
            public void focusGained(FocusEvent e) {
                focused = true;
                repaint();
            }

            @Override
            public void focusLost(FocusEvent e) {
                focused = false;
                repaint();
            }
        });
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setColor(Theme.FIELD_FILL);
        g2.fill(new RoundRectangle2D.Double(0, 0, getWidth() - 1, getHeight() - 1, 12, 12));
        g2.dispose();
        super.paintComponent(g);
    }

    @Override
    protected void paintBorder(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setColor(focused ? Theme.FIELD_BORDER_FOCUS : Theme.FIELD_BORDER);
        g2.setStroke(new BasicStroke(focused ? 1.8f : 1.2f));
        g2.draw(new RoundRectangle2D.Double(0.5, 0.5, getWidth() - 2, getHeight() - 2, 12, 12));
        g2.dispose();
    }
}
