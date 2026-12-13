package com.freshmart.ui;

import com.freshmart.ui.theme.FieldStyler;
import com.freshmart.ui.theme.GlassPanel;
import com.freshmart.ui.theme.GradientBackgroundPanel;
import com.freshmart.ui.theme.LogoBadge;
import com.freshmart.ui.theme.PillButton;
import com.freshmart.ui.theme.RoundedPasswordField;
import com.freshmart.ui.theme.RoundedTextField;
import com.freshmart.ui.theme.Theme;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;

import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Frame;
import java.awt.GridLayout;

/** Modal login dialog for the administrator role; credential checking happens in {@link LoginFrame}. */
public class AdminLoginDialog extends JDialog {

    private final JTextField usernameField = new RoundedTextField();
    private final JPasswordField passwordField = new RoundedPasswordField();
    private boolean submitted = false;

    public AdminLoginDialog(Frame owner) {
        super(owner, "Administrator Login", true);
        setSize(460, 560);
        setLocationRelativeTo(owner);

        GradientBackgroundPanel background = new GradientBackgroundPanel();
        background.setLayout(new BorderLayout());
        background.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        setContentPane(background);

        GlassPanel card = new GlassPanel();
        card.setLayout(new BorderLayout());
        card.setBorder(BorderFactory.createEmptyBorder(28, 30, 26, 30));
        background.add(card, BorderLayout.CENTER);

        LogoBadge badge = new LogoBadge("A", Theme.PRIMARY_START, Theme.PRIMARY_END, 48);
        badge.setAlignmentX(0f);

        JLabel title = new JLabel("Administrator Access");
        title.setFont(Theme.bold(20f));
        title.setForeground(Theme.TEXT_DARK);
        title.setAlignmentX(0f);
        title.setBorder(BorderFactory.createEmptyBorder(0, 0, 0, 8));

        JLabel subtitle = new JLabel("Sign in to manage products, stock and orders.");
        subtitle.setFont(Theme.regular(12.5f));
        subtitle.setForeground(Theme.TEXT_MUTED);
        subtitle.setAlignmentX(0f);
        subtitle.setBorder(BorderFactory.createEmptyBorder(0, 0, 0, 8));

        JPanel headerPanel = new JPanel();
        headerPanel.setOpaque(false);
        headerPanel.setLayout(new BoxLayout(headerPanel, BoxLayout.Y_AXIS));
        headerPanel.add(badge);
        headerPanel.add(Box.createVerticalStrut(6));
        headerPanel.add(title);
        headerPanel.add(Box.createVerticalStrut(2));
        headerPanel.add(subtitle);
        headerPanel.setBorder(BorderFactory.createEmptyBorder(0, 0, 20, 0));
        card.add(headerPanel, BorderLayout.NORTH);

        JPanel fieldsPanel = new JPanel(new GridLayout(4, 1, 0, 6));
        fieldsPanel.setOpaque(false);
        fieldsPanel.add(FieldStyler.label("USERNAME"));
        fieldsPanel.add(usernameField);
        fieldsPanel.add(FieldStyler.label("PASSWORD"));
        fieldsPanel.add(passwordField);
        card.add(fieldsPanel, BorderLayout.CENTER);

        PillButton signInButton = new PillButton("Sign In", PillButton.Variant.PRIMARY);
        signInButton.setPreferredSize(new Dimension(0, 42));
        signInButton.addActionListener(e -> {
            submitted = true;
            dispose();
        });

        PillButton cancelButton = new PillButton("Cancel", PillButton.Variant.GHOST);
        cancelButton.addActionListener(e -> dispose());

        JPanel footerPanel = new JPanel(new BorderLayout(10, 10));
        footerPanel.setOpaque(false);
        footerPanel.setBorder(BorderFactory.createEmptyBorder(18, 0, 0, 0));

        JPanel hintRow = new JPanel(new FlowLayoutLeft());
        hintRow.setOpaque(false);
        JLabel hint = new JLabel("Demo credentials: admin / admin123");
        hint.setFont(Theme.regular(11f));
        hint.setForeground(Theme.TEXT_MUTED);
        hint.setBorder(BorderFactory.createEmptyBorder(0, 0, 0, 8));
        hintRow.add(hint);
        footerPanel.add(hintRow, BorderLayout.NORTH);

        JPanel actionRow = new JPanel(new GridLayout(1, 2, 10, 0));
        actionRow.setOpaque(false);
        actionRow.setBorder(BorderFactory.createEmptyBorder(10, 0, 0, 0));
        actionRow.add(cancelButton);
        actionRow.add(signInButton);
        footerPanel.add(actionRow, BorderLayout.SOUTH);

        card.add(footerPanel, BorderLayout.SOUTH);

        getRootPane().setDefaultButton(signInButton);
    }

    public boolean isSubmitted() {
        return submitted;
    }

    public String getUsername() {
        return usernameField.getText().trim();
    }

    public String getPassword() {
        return new String(passwordField.getPassword());
    }

    private static class FlowLayoutLeft extends FlowLayout {
        FlowLayoutLeft() {
            super(FlowLayout.LEFT, 0, 0);
        }
    }
}
