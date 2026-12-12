package com.cinepulse.ui;

import java.awt.Color;
import java.awt.Cursor;
import java.awt.Font;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JTextField;
import javax.swing.border.EmptyBorder;

public final class CinePulseTheme {
    public static final Color BG_DARK = new Color(11, 14, 20);
    public static final Color BG_SURFACE = new Color(20, 26, 36);
    public static final Color BG_CARD = new Color(26, 34, 48);
    public static final Color BG_INPUT = new Color(16, 21, 30);
    public static final Color BORDER_SUBTLE = new Color(46, 58, 80);

    public static final Color ACCENT_CRIMSON = new Color(229, 9, 20);
    public static final Color ACCENT_TEAL = new Color(0, 210, 160);
    public static final Color ACCENT_VIOLET = new Color(139, 92, 246);
    public static final Color ACCENT_GOLD = new Color(245, 158, 11);
    public static final Color ACCENT_BLUE = new Color(59, 130, 246);

    public static final Color TEXT_PRIMARY = new Color(241, 245, 249);
    public static final Color TEXT_SECONDARY = new Color(148, 163, 184);

    public static final Font FONT_BRAND = new Font("SansSerif", Font.BOLD, 22);
    public static final Font FONT_TITLE = new Font("SansSerif", Font.BOLD, 18);
    public static final Font FONT_SUBTITLE = new Font("SansSerif", Font.BOLD, 14);
    public static final Font FONT_BODY = new Font("SansSerif", Font.PLAIN, 13);
    public static final Font FONT_SMALL = new Font("SansSerif", Font.PLAIN, 11);
    public static final Font FONT_BADGE = new Font("SansSerif", Font.BOLD, 11);

    private CinePulseTheme() {
    }

    public static JButton createPrimaryButton(String text) {
        return createStyledButton(text, ACCENT_CRIMSON, Color.WHITE);
    }

    public static JButton createSecondaryButton(String text) {
        return createStyledButton(text, BG_CARD, TEXT_PRIMARY);
    }

    public static JButton createStyledButton(String text, Color bg, Color fg) {
        JButton btn = new JButton(text);
        btn.setBackground(bg);
        btn.setForeground(fg);
        btn.setFont(new Font("SansSerif", Font.BOLD, 12));
        btn.setFocusPainted(false);
        btn.setOpaque(true);
        btn.setBorderPainted(true);
        btn.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(bg.brighter(), 1),
                new EmptyBorder(7, 14, 7, 14)));
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return btn;
    }

    public static JTextField createTextField(int columns) {
        JTextField field = new JTextField(columns);
        field.setBackground(BG_INPUT);
        field.setForeground(TEXT_PRIMARY);
        field.setCaretColor(TEXT_PRIMARY);
        field.setFont(FONT_BODY);
        field.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER_SUBTLE, 1),
                new EmptyBorder(6, 10, 6, 10)));
        return field;
    }

    public static <T> JComboBox<T> createComboBox(T[] items) {
        JComboBox<T> box = new JComboBox<>(items);
        box.setBackground(BG_INPUT);
        box.setForeground(TEXT_PRIMARY);
        box.setFont(FONT_BODY);
        return box;
    }

    public static Color formatBadgeColor(String formatLabel) {
        if ("INTERACTIVE".equalsIgnoreCase(formatLabel)) {
            return ACCENT_VIOLET;
        }
        if ("LIVE PREMIERE".equalsIgnoreCase(formatLabel)) {
            return ACCENT_CRIMSON;
        }
        if ("SERIES".equalsIgnoreCase(formatLabel)) {
            return ACCENT_BLUE;
        }
        return ACCENT_TEAL;
    }
}
