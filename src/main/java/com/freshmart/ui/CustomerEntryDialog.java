package com.freshmart.ui;

import com.freshmart.ui.theme.GlassPanel;
import com.freshmart.ui.theme.GradientBackgroundPanel;
import com.freshmart.ui.theme.LogoBadge;
import com.freshmart.ui.theme.PillButton;
import com.freshmart.ui.theme.Theme;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JComponent;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JPanel;

import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Frame;
import java.awt.GridLayout;

/** Entry point dialog offering a customer a choice between logging in or registering. */
public class CustomerEntryDialog extends JDialog {

    public enum Choice { LOGIN, REGISTER, CANCEL }

    private Choice choice = Choice.CANCEL;

    public CustomerEntryDialog(Frame owner) {
        super(owner, "Customer Access", true);
        setSize(460, 460);
        setLocationRelativeTo(owner);

        GradientBackgroundPanel background = new GradientBackgroundPanel();
        background.setLayout(new BorderLayout());
        background.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        setContentPane(background);

        GlassPanel card = new GlassPanel();
        card.setLayout(new BorderLayout(0, 18));
        card.setBorder(BorderFactory.createEmptyBorder(30, 30, 26, 30));
        background.add(card, BorderLayout.CENTER);

        LogoBadge badge = new LogoBadge("C", Theme.BRAND_GREEN_START, Theme.BRAND_GREEN_END, 48);

        JLabel title = new JLabel("Welcome to FreshMart");
        title.setFont(Theme.bold(20f));
        title.setForeground(Theme.TEXT_DARK);
        title.setBorder(BorderFactory.createEmptyBorder(0, 0, 0, 8));

        JLabel subtitle = new JLabel("Do you already have a FreshMart account?");
        subtitle.setFont(Theme.regular(12.5f));
        subtitle.setForeground(Theme.TEXT_MUTED);
        subtitle.setBorder(BorderFactory.createEmptyBorder(0, 0, 0, 8));

        JPanel headerPanel = new JPanel();
        headerPanel.setOpaque(false);
        headerPanel.setLayout(new BoxLayout(headerPanel, BoxLayout.Y_AXIS));
        for (Component c : new Component[]{badge, title, subtitle}) {
            ((JComponent) c).setAlignmentX(0f);
            headerPanel.add(c);
            headerPanel.add(Box.createVerticalStrut(4));
        }
        card.add(headerPanel, BorderLayout.NORTH);

        PillButton loginButton = new PillButton("Login with my NIC", PillButton.Variant.PRIMARY);
        loginButton.setPreferredSize(new Dimension(0, 48));
        loginButton.addActionListener(e -> {
            choice = Choice.LOGIN;
            dispose();
        });

        PillButton registerButton = new PillButton("Create a new account", PillButton.Variant.BRAND);
        registerButton.setPreferredSize(new Dimension(0, 48));
        registerButton.addActionListener(e -> {
            choice = Choice.REGISTER;
            dispose();
        });

        JPanel buttonPanel = new JPanel(new GridLayout(2, 1, 0, 12));
        buttonPanel.setOpaque(false);
        buttonPanel.add(loginButton);
        buttonPanel.add(registerButton);
        card.add(buttonPanel, BorderLayout.CENTER);

        PillButton cancelButton = new PillButton("Cancel", PillButton.Variant.GHOST);
        cancelButton.addActionListener(e -> dispose());
        JPanel cancelPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 0, 0));
        cancelPanel.setOpaque(false);
        cancelPanel.add(cancelButton);
        card.add(cancelPanel, BorderLayout.SOUTH);
    }

    public Choice getChoice() {
        return choice;
    }
}
