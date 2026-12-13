package com.freshmart.ui.theme;

import javax.swing.JComponent;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FontMetrics;
import java.awt.GradientPaint;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.geom.Ellipse2D;

/** A small circular gradient badge with a monogram, used in place of an emoji logo. */
public class LogoBadge extends JComponent {

    private final String letters;
    private final Color start;
    private final Color end;
    private final int diameter;

    public LogoBadge(String letters, Color start, Color end, int diameter) {
        this.letters = letters;
        this.start = start;
        this.end = end;
        this.diameter = diameter;
        setPreferredSize(new Dimension(diameter, diameter));
        setMinimumSize(new Dimension(diameter, diameter));
        setMaximumSize(new Dimension(diameter, diameter));
        setOpaque(false);
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        g2.setPaint(new GradientPaint(0, 0, start, diameter, diameter, end));
        g2.fill(new Ellipse2D.Double(0, 0, diameter, diameter));

        g2.setColor(Color.WHITE);
        g2.setFont(Theme.bold(diameter * 0.34f));
        FontMetrics fm = g2.getFontMetrics();
        int textX = (diameter - fm.stringWidth(letters)) / 2;
        int textY = (diameter - fm.getHeight()) / 2 + fm.getAscent();
        g2.drawString(letters, textX, textY);

        g2.dispose();
    }
}
