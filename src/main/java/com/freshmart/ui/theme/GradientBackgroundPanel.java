package com.freshmart.ui.theme;

import javax.swing.JPanel;
import java.awt.Color;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GradientPaint;
import java.awt.RadialGradientPaint;
import java.awt.RenderingHints;
import java.awt.geom.Ellipse2D;
import java.awt.geom.Point2D;

/**
 * Paints the soft "mesh gradient" backdrop used behind every screen: a base
 * diagonal gradient plus several large, softly-edged colour blobs, which is
 * what makes the translucent glass panels drawn on top look frosted.
 */
public class GradientBackgroundPanel extends JPanel {

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        int w = getWidth();
        int h = getHeight();

        g2.setPaint(new GradientPaint(0, 0, Theme.BG_TOP, w, h, Theme.BG_BOTTOM));
        g2.fillRect(0, 0, w, h);

        drawBlob(g2, w * 0.08, h * 0.05, w * 0.55, Theme.BLOB_TEAL, 70);
        drawBlob(g2, w * 0.85, h * 0.10, w * 0.45, Theme.BLOB_INDIGO, 70);
        drawBlob(g2, w * 0.75, h * 0.85, w * 0.55, Theme.BLOB_VIOLET, 65);
        drawBlob(g2, w * 0.10, h * 0.90, w * 0.40, Theme.BLOB_PINK, 55);
        drawBlob(g2, w * 0.50, h * 0.45, w * 0.35, Theme.BLOB_SKY, 40);

        g2.dispose();
    }

    private void drawBlob(Graphics2D g2, double cx, double cy, double radius, Color color, int alpha) {
        if (radius <= 0) {
            return;
        }
        Color edge = new Color(color.getRed(), color.getGreen(), color.getBlue(), 0);
        Color core = new Color(color.getRed(), color.getGreen(), color.getBlue(), alpha);
        float[] fractions = {0f, 1f};
        Color[] colors = {core, edge};
        RadialGradientPaint paint = new RadialGradientPaint(
                new Point2D.Double(cx, cy), (float) radius, fractions, colors);
        g2.setPaint(paint);
        g2.fill(new Ellipse2D.Double(cx - radius, cy - radius, radius * 2, radius * 2));
    }
}
