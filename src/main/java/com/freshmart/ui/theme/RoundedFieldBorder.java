package com.freshmart.ui.theme;

import javax.swing.border.AbstractBorder;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Component;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Insets;
import java.awt.RenderingHints;
import java.awt.geom.RoundRectangle2D;

/**
 * Rounded border used by plain Swing fields styled via {@link FieldStyler}.
 * Focus state is toggled externally (by whoever attaches the border) rather
 * than queried from the component, since AbstractBorder has no component
 * reference until paint time.
 */
public class RoundedFieldBorder extends AbstractBorder {

    private final int radius;
    private boolean focused = false;

    public RoundedFieldBorder(int radius) {
        this.radius = radius;
    }

    public void setFocused(boolean focused) {
        this.focused = focused;
    }

    @Override
    public void paintBorder(Component c, Graphics g, int x, int y, int width, int height) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        g2.setColor(Theme.FIELD_FILL);
        g2.fill(new RoundRectangle2D.Double(x, y, width - 1, height - 1, radius, radius));

        Color borderColor = focused ? Theme.FIELD_BORDER_FOCUS : Theme.FIELD_BORDER;
        g2.setColor(borderColor);
        g2.setStroke(new BasicStroke(focused ? 1.8f : 1.2f));
        g2.draw(new RoundRectangle2D.Double(x + 0.5, y + 0.5, width - 1.5, height - 1.5, radius, radius));

        g2.dispose();
    }

    @Override
    public Insets getBorderInsets(Component c) {
        return new Insets(13, 14, 13, 10);
    }

    @Override
    public Insets getBorderInsets(Component c, Insets insets) {
        insets.set(13, 14, 13, 10);
        return insets;
    }

    @Override
    public boolean isBorderOpaque() {
        return false;
    }
}
