package com.freshmart.ui;

import com.freshmart.ui.theme.FieldStyler;
import com.freshmart.ui.theme.GlassPanel;
import com.freshmart.ui.theme.GradientBackgroundPanel;
import com.freshmart.ui.theme.PillButton;
import com.freshmart.ui.theme.RoundedTextField;
import com.freshmart.ui.theme.Theme;

import javax.swing.BorderFactory;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTextField;

import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.Frame;
import java.awt.GridLayout;

/** Modal dialog that logs an existing customer in by their NIC number. */
public class NicLoginDialog extends JDialog {

    private final JTextField nicField = new RoundedTextField();
    private boolean submitted = false;

    public NicLoginDialog(Frame owner) {
        super(owner, "Customer Login", true);
        setSize(440, 380);
        setLocationRelativeTo(owner);

        GradientBackgroundPanel background = new GradientBackgroundPanel();
        background.setLayout(new BorderLayout());
        background.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        setContentPane(background);

        GlassPanel card = new GlassPanel();
        card.setLayout(new BorderLayout(0, 18));
        card.setBorder(BorderFactory.createEmptyBorder(28, 30, 26, 30));
        background.add(card, BorderLayout.CENTER);

        JLabel title = new JLabel("Enter your NIC to log in");
        title.setFont(Theme.bold(18f));
        title.setForeground(Theme.TEXT_DARK);
        title.setBorder(BorderFactory.createEmptyBorder(0, 0, 0, 8));
        card.add(title, BorderLayout.NORTH);

        JPanel fieldsPanel = new JPanel(new GridLayout(2, 1, 0, 6));
        fieldsPanel.setOpaque(false);
        fieldsPanel.add(FieldStyler.label("NATIONAL IDENTITY CARD (NIC)"));
        fieldsPanel.add(nicField);
        card.add(fieldsPanel, BorderLayout.CENTER);

        PillButton continueButton = new PillButton("Continue", PillButton.Variant.PRIMARY);
        continueButton.setPreferredSize(new Dimension(0, 42));
        continueButton.addActionListener(e -> {
            submitted = true;
            dispose();
        });

        PillButton cancelButton = new PillButton("Cancel", PillButton.Variant.GHOST);
        cancelButton.addActionListener(e -> dispose());

        JPanel buttonPanel = new JPanel(new GridLayout(1, 2, 10, 0));
        buttonPanel.setOpaque(false);
        buttonPanel.setBorder(BorderFactory.createEmptyBorder(16, 0, 0, 0));
        buttonPanel.add(cancelButton);
        buttonPanel.add(continueButton);
        card.add(buttonPanel, BorderLayout.SOUTH);

        getRootPane().setDefaultButton(continueButton);
    }

    public boolean isSubmitted() {
        return submitted;
    }

    public String getNic() {
        return nicField.getText().trim();
    }
}
