package com.freshmart.ui.theme;

import javax.swing.BorderFactory;
import javax.swing.JTextField;
import java.awt.BasicStroke;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.event.FocusAdapter;
import java.awt.event.FocusEvent;
import java.awt.geom.RoundRectangle2D;

/** A self-painting text field that always presents the rounded "glass" look. */
public class RoundedTextField extends JTextField {

    private boolean focused = false;

    public RoundedTextField() {
        this(0);
    }

    public RoundedTextField(int columns) {
        super(columns);
        setOpaque(false);
        setFont(Theme.regular(14f));
        setForeground(Theme.TEXT_DARK);
        setCaretColor(Theme.TEXT_DARK);
        setBorder(BorderFactory.createEmptyBorder(13, 16, 13, 16));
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
