package com.freshmart.ui.theme;

import java.awt.Color;
import java.awt.Font;
import java.awt.GraphicsEnvironment;
import java.io.IOException;
import java.io.InputStream;
import javax.swing.UIManager;
import javax.swing.plaf.FontUIResource;

/**
 * Central design-system constants for the "liquid glass" visual theme:
 * palette, spacing, corner radii and the embedded Poppins font family.
 * Loading fonts and colours from one place keeps every screen visually
 * consistent without repeating magic numbers across the UI package.
 */
public final class Theme {

    private Theme() {
    }

    // ----- Palette -----
    public static final Color BG_TOP = new Color(0xEE, 0xF3, 0xFB);
    public static final Color BG_BOTTOM = new Color(0xE3, 0xEC, 0xFA);

    public static final Color BLOB_TEAL = new Color(0x14, 0xB8, 0xA6);
    public static final Color BLOB_INDIGO = new Color(0x63, 0x66, 0xF1);
    public static final Color BLOB_VIOLET = new Color(0xA8, 0x55, 0xF7);
    public static final Color BLOB_PINK = new Color(0xEC, 0x48, 0x99);
    public static final Color BLOB_SKY = new Color(0x0E, 0xA5, 0xE9);

    public static final Color GLASS_FILL = new Color(0xFF, 0xFF, 0xFF, 215);
    public static final Color GLASS_FILL_STRONG = new Color(0xFF, 0xFF, 0xFF, 238);
    public static final Color GLASS_BORDER = new Color(0xFF, 0xFF, 0xFF, 160);
    public static final Color GLASS_SHADOW = new Color(0x1E, 0x29, 0x3B, 40);

    public static final Color PRIMARY_START = new Color(0x06, 0xB6, 0xD4);
    public static final Color PRIMARY_END = new Color(0x63, 0x66, 0xF1);
    public static final Color BRAND_GREEN_START = new Color(0x10, 0xB9, 0x81);
    public static final Color BRAND_GREEN_END = new Color(0x05, 0x96, 0x69);
    public static final Color DANGER_START = new Color(0xF4, 0x3F, 0x5E);
    public static final Color DANGER_END = new Color(0xE1, 0x1D, 0x48);
    public static final Color NEUTRAL_START = new Color(0xCB, 0xD5, 0xE1);
    public static final Color NEUTRAL_END = new Color(0xA8, 0xB6, 0xC9);

    public static final Color TEXT_DARK = new Color(0x1E, 0x29, 0x3B);
    public static final Color TEXT_MUTED = new Color(0x5B, 0x6B, 0x82);
    public static final Color TEXT_ON_DARK = new Color(0xF8, 0xFA, 0xFC);

    public static final Color SIDEBAR_TOP = new Color(0x1E, 0x1B, 0x4B);
    public static final Color SIDEBAR_BOTTOM = new Color(0x2B, 0x22, 0x66);
    public static final Color SIDEBAR_SELECTED = new Color(0xFF, 0xFF, 0xFF, 36);
    public static final Color SIDEBAR_HOVER = new Color(0xFF, 0xFF, 0xFF, 18);

    public static final Color FIELD_BORDER = new Color(0xCB, 0xD5, 0xE1);
    public static final Color FIELD_BORDER_FOCUS = PRIMARY_END;
    public static final Color FIELD_FILL = new Color(0xFF, 0xFF, 0xFF, 235);

    public static final Color TABLE_HEADER = new Color(0x27, 0x29, 0x4D);
    public static final Color TABLE_STRIPE = new Color(0xF2, 0xF5, 0xFB);
    public static final Color TABLE_SELECTION = new Color(0xDB, 0xE6, 0xFE);

    // ----- Geometry -----
    public static final int CARD_RADIUS = 22;
    public static final int FIELD_RADIUS = 12;
    public static final int BUTTON_RADIUS = 14;
    public static final int PAD = 18;

    // ----- Fonts -----
    private static Font poppinsLight;
    private static Font poppinsRegular;
    private static Font poppinsMedium;
    private static Font poppinsSemiBold;
    private static Font poppinsBold;
    private static boolean fontsLoaded = false;

    public static synchronized void installFonts() {
        if (fontsLoaded) {
            return;
        }
        fontsLoaded = true;
        poppinsLight = loadFont("Poppins-Light.ttf", 14f);
        poppinsRegular = loadFont("Poppins-Regular.ttf", 14f);
        poppinsMedium = loadFont("Poppins-Medium.ttf", 14f);
        poppinsSemiBold = loadFont("Poppins-SemiBold.ttf", 14f);
        poppinsBold = loadFont("Poppins-Bold.ttf", 14f);
        applyGlobalDefaults();
    }

    /**
     * Unifies the typography of plain, un-themed Swing chrome (JOptionPane
     * alerts/confirmations, default JButtons/JLabels inside them, tooltips)
     * so the whole app reads as one consistent design system even where a
     * screen still falls back to a stock dialog.
     */
    private static void applyGlobalDefaults() {
        FontUIResource bodyFont = new FontUIResource(regular(13.5f));
        FontUIResource semiBoldFont = new FontUIResource(semiBold(13.5f));
        String[] fontKeys = {
                "OptionPane.messageFont", "OptionPane.buttonFont",
                "Button.font", "Label.font", "TextField.font", "PasswordField.font",
                "TextArea.font", "ComboBox.font", "CheckBox.font", "RadioButton.font",
                "Panel.font", "TabbedPane.font", "Table.font", "TableHeader.font",
                "List.font", "ScrollPane.font", "Spinner.font", "ToolTip.font",
        };
        for (String key : fontKeys) {
            UIManager.put(key, bodyFont);
        }
        UIManager.put("TitledBorder.font", semiBoldFont);
        UIManager.put("OptionPane.background", new Color(0xF4, 0xF7, 0xFC));
        UIManager.put("Panel.background", new Color(0xF4, 0xF7, 0xFC));
        UIManager.put("Button.arc", 10);
        UIManager.put("Component.arc", 10);
    }

    private static Font loadFont(String resourceName, float size) {
        try (InputStream in = Theme.class.getResourceAsStream("/fonts/" + resourceName)) {
            if (in == null) {
                return new Font("SansSerif", Font.PLAIN, (int) size);
            }
            Font font = Font.createFont(Font.TRUETYPE_FONT, in).deriveFont(size);
            GraphicsEnvironment.getLocalGraphicsEnvironment().registerFont(font);
            return font;
        } catch (IOException | java.awt.FontFormatException e) {
            return new Font("SansSerif", Font.PLAIN, (int) size);
        }
    }

    public static Font light(float size) {
        return poppinsLight != null ? poppinsLight.deriveFont(size) : new Font("SansSerif", Font.PLAIN, (int) size);
    }

    public static Font regular(float size) {
        return poppinsRegular != null ? poppinsRegular.deriveFont(size) : new Font("SansSerif", Font.PLAIN, (int) size);
    }

    public static Font medium(float size) {
        return poppinsMedium != null ? poppinsMedium.deriveFont(size) : new Font("SansSerif", Font.PLAIN, (int) size);
    }

    public static Font semiBold(float size) {
        return poppinsSemiBold != null ? poppinsSemiBold.deriveFont(size) : new Font("SansSerif", Font.BOLD, (int) size);
    }

    public static Font bold(float size) {
        return poppinsBold != null ? poppinsBold.deriveFont(size) : new Font("SansSerif", Font.BOLD, (int) size);
    }
}
