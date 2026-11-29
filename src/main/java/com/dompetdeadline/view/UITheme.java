package com.dompetdeadline.view;

import com.formdev.flatlaf.FlatDarkLaf;
import com.formdev.flatlaf.FlatLightLaf;

import javax.swing.*;
import javax.swing.border.Border;
import javax.swing.table.JTableHeader;
import java.awt.*;
import java.util.prefs.Preferences;

public class UITheme {
    private static final Preferences PREFS = Preferences.userNodeForPackage(UITheme.class);
    private static final String KEY_DARK_MODE = "dark_mode";

    // Palet Warna Utama: Royal Maroon & Warm Gold
    public static final Color PRIMARY = new Color(136, 19, 55);        // Deep Royal Maroon (#881337)
    public static final Color PRIMARY_DARK = new Color(96, 14, 39);      // Dark Velvet Maroon (#600E27)
    public static final Color ACCENT = new Color(180, 83, 9);          // Warm Champagne Gold (#B45309)
    public static final Color SUCCESS = new Color(21, 128, 61);        // Forest Emerald (#15803D)
    public static final Color WARNING = new Color(217, 119, 6);        // Rich Amber (#D97706)
    public static final Color DANGER = new Color(220, 38, 38);         // Crimson Red (#DC2626)
    public static final Color NEUTRAL_BTN = new Color(87, 83, 78);     // Warm Stone Slate (#57534E)

    // Tipografi Modern & Tajam (Segoe UI dengan fallback otomatis)
    private static final String FONT_FAMILY = pilihFontTerbaik();
    public static final Font FONT_TITLE = new Font(FONT_FAMILY, Font.BOLD, 19);
    public static final Font FONT_SUBTITLE = new Font(FONT_FAMILY, Font.BOLD, 14);
    public static final Font FONT_BODY = new Font(FONT_FAMILY, Font.PLAIN, 13);
    public static final Font FONT_BOLD = new Font(FONT_FAMILY, Font.BOLD, 13);
    public static final Font FONT_KPI = new Font(FONT_FAMILY, Font.BOLD, 25);

    private static String pilihFontTerbaik() {
        String[] kandidat = {"Segoe UI", "Inter", "SF Pro Display", "Roboto", "SansSerif"};
        String[] tersedia = GraphicsEnvironment.getLocalGraphicsEnvironment().getAvailableFontFamilyNames();
        for (String k : kandidat) {
            for (String t : tersedia) {
                if (t.equalsIgnoreCase(k)) return t;
            }
        }
        return "SansSerif";
    }

    public static boolean isDarkMode() {
        return PREFS.getBoolean(KEY_DARK_MODE, false);
    }

    public static void applySavedTheme() {
        applyTheme(isDarkMode());
    }

    public static void applyTheme(boolean dark) {
        PREFS.putBoolean(KEY_DARK_MODE, dark);
        try {
            if (dark) {
                FlatDarkLaf.setup();
            } else {
                FlatLightLaf.setup();
            }
            // Terapkan font global FlatLaf & aksen Maroon
            UIManager.put("defaultFont", FONT_BODY);
            UIManager.put("Component.accentColor", dark ? new Color(244, 63, 94) : PRIMARY);
            UIManager.put("Component.focusColor", new Color(159, 18, 57, 85));
            UIManager.put("TabbedPane.selectedBackground", dark ? new Color(45, 24, 33) : new Color(255, 241, 242));
            UIManager.put("TabbedPane.underlineColor", dark ? new Color(251, 113, 133) : PRIMARY);
            UIManager.put("Button.arc", 10);
            UIManager.put("Component.arc", 10);
            UIManager.put("TextComponent.arc", 10);
        } catch (Exception ignored) {}
    }

    public static Border createCardBorder(String title) {
        Color borderColor = UIManager.getColor("Component.borderColor");
        if (borderColor == null) borderColor = new Color(214, 211, 209);
        Border line = BorderFactory.createLineBorder(borderColor, 1);
        Border pad = BorderFactory.createEmptyBorder(11, 14, 11, 14);
        if (title == null || title.isEmpty()) {
            return BorderFactory.createCompoundBorder(line, pad);
        }
        Color titleColor = isDarkMode() ? new Color(253, 164, 175) : PRIMARY;
        return BorderFactory.createCompoundBorder(
                BorderFactory.createTitledBorder(line, " " + title + " ",
                        0, 0, FONT_SUBTITLE, titleColor),
                pad
        );
    }

    public static JButton createButton(String text, Color bgColor) {
        JButton btn = new JButton(text);
        btn.setFont(FONT_BOLD);
        btn.setForeground(Color.WHITE);
        btn.setBackground(bgColor);
        btn.setFocusPainted(false);
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        return btn;
    }

    public static void styleTable(JTable table) {
        table.setFont(FONT_BODY);
        table.setRowHeight(33);
        table.setShowHorizontalLines(true);
        table.setSelectionBackground(new Color(136, 19, 55, 45));
        JTableHeader header = table.getTableHeader();
        header.setFont(FONT_BOLD);
        header.setPreferredSize(new Dimension(header.getWidth(), 36));
    }
}
