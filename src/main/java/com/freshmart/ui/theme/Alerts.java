package com.freshmart.ui.theme;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JComponent;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTextArea;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dialog;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.Window;
import java.awt.geom.Ellipse2D;

/**
 * Styled success/failure popups used after every CRUD operation, in place of
 * the plain default-look JOptionPane, so confirmations read consistently with
 * the rest of the "liquid glass" design system.
 */
public final class Alerts {

    public enum Type { SUCCESS, ERROR }

    private Alerts() {
    }

    public static void success(java.awt.Component parent, String message) {
        show(parent, Type.SUCCESS, "Success", message);
    }

    public static void success(java.awt.Component parent, String title, String message) {
        show(parent, Type.SUCCESS, title, message);
    }

    public static void error(java.awt.Component parent, String message) {
        show(parent, Type.ERROR, "Something went wrong", message);
    }

    public static void error(java.awt.Component parent, String title, String message) {
        show(parent, Type.ERROR, title, message);
    }

    private static void show(java.awt.Component parent, Type type, String title, String message) {
        Window owner = parent != null ? SwingUtilities.getWindowAncestor(parent) : null;
        JDialog dialog = new JDialog(owner, title, Dialog.ModalityType.APPLICATION_MODAL);
        dialog.setResizable(false);
        dialog.setUndecorated(true);

        boolean success = type == Type.SUCCESS;
        Color accentStart = success ? Theme.BRAND_GREEN_START : Theme.DANGER_START;
        Color accentEnd = success ? Theme.BRAND_GREEN_END : Theme.DANGER_END;

        GlassPanel card = new GlassPanel();
        card.setLayout(new BorderLayout(0, 16));
        card.setBorder(BorderFactory.createEmptyBorder(28, 28, 24, 28));

        IconBadge badge = new IconBadge(success, accentStart, accentEnd);
        JPanel badgeWrap = new JPanel(new FlowLayout(FlowLayout.CENTER, 0, 0));
        badgeWrap.setOpaque(false);
        badgeWrap.add(badge);

        JLabel titleLabel = new JLabel(title, SwingConstants.CENTER);
        titleLabel.setFont(Theme.bold(18f));
        titleLabel.setForeground(Theme.TEXT_DARK);
        titleLabel.setBorder(BorderFactory.createEmptyBorder(0, 8, 0, 8));
        titleLabel.setAlignmentX(JComponent.CENTER_ALIGNMENT);

        JTextArea messageArea = new JTextArea(message);
        messageArea.setEditable(false);
        messageArea.setFocusable(false);
        messageArea.setOpaque(false);
        messageArea.setLineWrap(true);
        messageArea.setWrapStyleWord(true);
        messageArea.setFont(Theme.regular(13.5f));
        messageArea.setForeground(Theme.TEXT_MUTED);
        messageArea.setAlignmentX(JComponent.CENTER_ALIGNMENT);
        messageArea.setBorder(BorderFactory.createEmptyBorder(0, 6, 0, 10));
        messageArea.setMaximumSize(new Dimension(280, Integer.MAX_VALUE));
        // Seed a concrete width before the first layout pass: JTextArea can't
        // report a correct WRAPPED preferred height until it knows how wide it
        // will be, so without this, pack() measures the unwrapped (too-short)
        // height on its first pass and the dialog ends up undersized, clipping
        // content - most visibly the icon badge above it.
        messageArea.setSize(280, Short.MAX_VALUE);

        JPanel headerPanel = new JPanel();
        headerPanel.setOpaque(false);
        headerPanel.setLayout(new BoxLayout(headerPanel, BoxLayout.Y_AXIS));
        badgeWrap.setAlignmentX(JComponent.CENTER_ALIGNMENT);
        headerPanel.add(badgeWrap);
        headerPanel.add(Box.createVerticalStrut(14));
        headerPanel.add(titleLabel);
        headerPanel.add(Box.createVerticalStrut(8));
        headerPanel.add(messageArea);

        PillButton okButton = new PillButton("OK", success ? PillButton.Variant.BRAND : PillButton.Variant.DANGER);
        okButton.setPreferredSize(new Dimension(120, 44));
        okButton.addActionListener(e -> dialog.dispose());
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 0, 0));
        buttonPanel.setOpaque(false);
        buttonPanel.add(okButton);

        card.add(headerPanel, BorderLayout.CENTER);
        card.add(buttonPanel, BorderLayout.SOUTH);

        GradientBackgroundPanel background = new GradientBackgroundPanel();
        background.setLayout(new BorderLayout());
        background.setBorder(BorderFactory.createEmptyBorder(14, 14, 14, 14));
        background.add(card, BorderLayout.CENTER);

        dialog.setContentPane(background);
        dialog.getRootPane().setDefaultButton(okButton);
        // pack() twice: the first pass measures messageArea's preferred size
        // before it has an assigned width, so word-wrapping isn't resolved yet
        // and the reported height is too small. The second pass now has a real
        // width to wrap against and reports the correct wrapped height.
        dialog.pack();
        Dimension packed = dialog.getSize();
        dialog.setSize(Math.max(400, packed.width), Math.max(290, packed.height));
        dialog.setLocationRelativeTo(owner);
        dialog.setVisible(true);
    }

    private static class IconBadge extends JComponent {
        private final boolean success;
        private final Color start;
        private final Color end;

        IconBadge(boolean success, Color start, Color end) {
            this.success = success;
            this.start = start;
            this.end = end;
            setPreferredSize(new Dimension(64, 64));
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            int size = Math.min(getWidth(), getHeight());
            g2.setPaint(new java.awt.GradientPaint(0, 0, start, size, size, end));
            g2.fill(new Ellipse2D.Double(0, 0, size, size));

            g2.setColor(Color.WHITE);
            g2.setStroke(new java.awt.BasicStroke(4f, java.awt.BasicStroke.CAP_ROUND, java.awt.BasicStroke.JOIN_ROUND));
            if (success) {
                int[] xs = {(int) (size * 0.28), (int) (size * 0.44), (int) (size * 0.74)};
                int[] ys = {(int) (size * 0.52), (int) (size * 0.68), (int) (size * 0.34)};
                g2.drawPolyline(xs, ys, 3);
            } else {
                int pad = (int) (size * 0.30);
                g2.drawLine(pad, pad, size - pad, size - pad);
                g2.drawLine(size - pad, pad, pad, size - pad);
            }
            g2.dispose();
        }

        @Override
        public Dimension getPreferredSize() {
            return new Dimension(64, 64);
        }
    }
}
