package com.freshmart.ui.theme;

import javax.swing.JPanel;
import java.awt.Color;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.geom.RoundRectangle2D;

/**
 * A translucent, rounded "frosted glass" card: soft drop shadow, a
 * semi-transparent fill that lets the gradient backdrop show through at the
 * edges, and a light top border to suggest a glossy highlight.
 */
public class GlassPanel extends JPanel {

    private final int radius;
    private final Color fill;
    private boolean shadow = true;

    public GlassPanel() {
        this(Theme.CARD_RADIUS, Theme.GLASS_FILL);
    }

    public GlassPanel(int radius, Color fill) {
        this.radius = radius;
        this.fill = fill;
        setOpaque(false);
    }

    public void setShadowEnabled(boolean shadow) {
        this.shadow = shadow;
        repaint();
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        int shadowPad = shadow ? 10 : 0;
        int x = shadowPad;
        int y = shadowPad - 4;
        int w = getWidth() - shadowPad * 2;
        int h = getHeight() - shadowPad * 2 - 4;

        if (shadow) {
            for (int i = 8; i > 0; i--) {
                g2.setColor(new Color(0x1E, 0x29, 0x3B, 7));
                g2.fill(new RoundRectangle2D.Double(x - i * 0.4, y + i * 0.9, w + i * 0.8, h + i * 0.8, radius, radius));
            }
        }

        g2.setColor(fill);
        g2.fill(new RoundRectangle2D.Double(x, y, w, h, radius, radius));

        g2.setColor(Theme.GLASS_BORDER);
        g2.setStroke(new java.awt.BasicStroke(1.3f));
        g2.draw(new RoundRectangle2D.Double(x + 0.5, y + 0.5, w - 1, h - 1, radius, radius));

        g2.dispose();
        super.paintComponent(g);
    }
}
