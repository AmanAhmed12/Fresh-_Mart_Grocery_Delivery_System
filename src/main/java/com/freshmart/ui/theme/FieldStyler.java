package com.freshmart.ui.theme;

import javax.swing.BorderFactory;
import javax.swing.DefaultListCellRenderer;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JSpinner;
import javax.swing.text.JTextComponent;
import java.awt.Color;
import java.awt.Component;
import java.awt.event.FocusAdapter;
import java.awt.event.FocusEvent;

/** Applies the shared rounded-field look to plain text fields, combo boxes and spinners. */
public final class FieldStyler {

    private FieldStyler() {
    }

    public static <T extends JTextComponent> T style(T field) {
        field.setFont(Theme.regular(14f));
        field.setForeground(Theme.TEXT_DARK);
        field.setCaretColor(Theme.TEXT_DARK);
        field.setOpaque(false);
        RoundedFieldBorder border = new RoundedFieldBorder(12);
        field.setBorder(border);
        field.addFocusListener(new FocusAdapter() {
            @Override
            public void focusGained(FocusEvent e) {
                border.setFocused(true);
                field.repaint();
            }

            @Override
            public void focusLost(FocusEvent e) {
                border.setFocused(false);
                field.repaint();
            }
        });
        return field;
    }

    public static <T> JComboBox<T> style(JComboBox<T> comboBox) {
        comboBox.setFont(Theme.regular(14f));
        comboBox.setForeground(Theme.TEXT_DARK);
        comboBox.setBackground(Color.WHITE);
        comboBox.setBorder(new RoundedFieldBorder(12));
        comboBox.setOpaque(false);
        comboBox.setRenderer(new DefaultListCellRenderer() {
            @Override
            public Component getListCellRendererComponent(JList<?> list, Object value, int index,
                                                            boolean isSelected, boolean cellHasFocus) {
                Component c = super.getListCellRendererComponent(list, value, index, isSelected, cellHasFocus);
                c.setFont(Theme.regular(14f));
                if (isSelected) {
                    c.setBackground(Theme.TABLE_SELECTION);
                    c.setForeground(Theme.TEXT_DARK);
                } else {
                    c.setBackground(Color.WHITE);
                    c.setForeground(Theme.TEXT_DARK);
                }
                setBorder(BorderFactory.createEmptyBorder(4, 10, 4, 10));
                return c;
            }
        });
        return comboBox;
    }

    public static JSpinner style(JSpinner spinner) {
        spinner.setFont(Theme.regular(14f));
        spinner.setBorder(new RoundedFieldBorder(12));
        spinner.setOpaque(false);
        for (Component c : spinner.getComponents()) {
            if (c instanceof JComponent) {
                ((JComponent) c).setOpaque(false);
            }
        }
        return spinner;
    }

    public static JLabel label(String text) {
        JLabel label = new JLabel(text);
        label.setFont(Theme.medium(13f));
        label.setForeground(Theme.TEXT_MUTED);
        // JLabel sizes itself to the exact pixel width FontMetrics reports for
        // the text, with zero margin. The custom embedded TTF font renders with
        // antialiasing/fractional metrics that can advance glyphs slightly wider
        // than that integer estimate, clipping the trailing character(s) at the
        // component's edge. A few px of right/bottom padding gives it slack.
        label.setBorder(BorderFactory.createEmptyBorder(0, 0, 2, 6));
        return label;
    }
}
