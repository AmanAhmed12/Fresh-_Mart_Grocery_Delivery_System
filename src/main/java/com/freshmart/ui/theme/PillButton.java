package com.freshmart.ui.theme;

import javax.swing.JButton;
import javax.swing.SwingConstants;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GradientPaint;
import java.awt.RenderingHints;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.geom.RoundRectangle2D;

/**
 * A rounded, gradient-filled "pill" button with a hover/press glow, used
 * throughout the app instead of the default flat Swing button so primary
 * actions (place order, register, save) read clearly as the main call to action.
 */
public class PillButton extends JButton {

    public enum Variant { PRIMARY, BRAND, DANGER, NEUTRAL, GHOST }

    private final Variant variant;
    private boolean hover = false;
    private boolean pressedDown = false;

    public PillButton(String text, Variant variant) {
        super(text);
        this.variant = variant;
        setFont(Theme.semiBold(14f));
        setForeground(variant == Variant.GHOST ? Theme.TEXT_DARK : Color.WHITE);
        setFocusPainted(false);
        setBorderPainted(false);
        setContentAreaFilled(false);
        setOpaque(false);
        setCursor(new Cursor(Cursor.HAND_CURSOR));
        setHorizontalAlignment(SwingConstants.CENTER);
        setBorder(javax.swing.BorderFactory.createEmptyBorder(13, 26, 13, 26));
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

            @Override
            public void mousePressed(MouseEvent e) {
                pressedDown = true;
                repaint();
            }

            @Override
            public void mouseReleased(MouseEvent e) {
                pressedDown = false;
                repaint();
            }
        });
    }

    public PillButton(String text) {
        this(text, Variant.PRIMARY);
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        int w = getWidth();
        int h = getHeight();

        if (variant == Variant.GHOST) {
            if (pressedDown) {
                g2.setColor(new Color(0, 0, 0, 38));
                g2.fill(new RoundRectangle2D.Double(0, 0, w, h, Theme.BUTTON_RADIUS, Theme.BUTTON_RADIUS));
            } else if (hover) {
                g2.setColor(new Color(0, 0, 0, 18));
                g2.fill(new RoundRectangle2D.Double(0, 0, w, h, Theme.BUTTON_RADIUS, Theme.BUTTON_RADIUS));
            }
        } else {
            Color start = startColor();
            Color end = endColor();
            if (!isEnabled()) {
                start = Theme.NEUTRAL_START;
                end = Theme.NEUTRAL_END;
            } else if (pressedDown) {
                start = start.darker();
                end = end.darker();
            } else if (hover) {
                start = brighten(start);
                end = brighten(end);
            }
            g2.setPaint(new GradientPaint(0, 0, start, w, h, end));
            g2.fill(new RoundRectangle2D.Double(0, 0, w, h, Theme.BUTTON_RADIUS, Theme.BUTTON_RADIUS));

            if (hover && isEnabled()) {
                g2.setColor(new Color(255, 255, 255, 40));
                g2.fill(new RoundRectangle2D.Double(1, 1, w - 2, h / 2.0, Theme.BUTTON_RADIUS, Theme.BUTTON_RADIUS));
            }
        }
        g2.dispose();
        super.paintComponent(g);
    }

    private static Color brighten(Color c) {
        return new Color(Math.min(255, c.getRed() + 18), Math.min(255, c.getGreen() + 18), Math.min(255, c.getBlue() + 18));
    }

    private Color startColor() {
        switch (variant) {
            case BRAND: return Theme.BRAND_GREEN_START;
            case DANGER: return Theme.DANGER_START;
            case NEUTRAL: return Theme.NEUTRAL_START;
            default: return Theme.PRIMARY_START;
        }
    }

    private Color endColor() {
        switch (variant) {
            case BRAND: return Theme.BRAND_GREEN_END;
            case DANGER: return Theme.DANGER_END;
            case NEUTRAL: return Theme.NEUTRAL_END;
            default: return Theme.PRIMARY_END;
        }
    }
}
