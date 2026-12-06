package com.error404.ui;

import javax.swing.*;
import javax.swing.border.BevelBorder;
import javax.swing.border.Border;
import javax.swing.border.TitledBorder;
import java.awt.*;

public class Theme {

    // ── Win95 palette — strict per skill spec ─────────────────────────────────
    public static final Color CHROME       = new Color(0xC0, 0xC0, 0xC0); // #C0C0C0
    public static final Color CHROME_LIGHT = new Color(0xDF, 0xDF, 0xDF); // inner bevel highlight
    public static final Color TITLE_BLUE   = new Color(0x00, 0x00, 0x80); // #000080 active title
    public static final Color WHITE        = Color.WHITE;
    public static final Color BLACK        = Color.BLACK;
    public static final Color GREY         = new Color(0x80, 0x80, 0x80); // #808080 disabled/shadow
    public static final Color SELECTION    = new Color(0x00, 0x00, 0x80); // same navy for selections

    // ── Semantic colours — dark readable values on light backgrounds ──────────
    public static final Color RED     = new Color(0xCC, 0x00, 0x00);
    public static final Color GREEN   = new Color(0x00, 0x77, 0x00);
    public static final Color ORANGE  = new Color(0xC0, 0x60, 0x00);
    public static final Color BLUE    = new Color(0x00, 0x00, 0xB8);
    public static final Color MAGENTA = new Color(0xA0, 0x00, 0x80);

    // ── Fonts — per skill: Dialog (maps to Tahoma/MS Sans Serif on Windows) ───
    public static Font mono(int style, int size) {
        return new Font("Monospaced", style, size);
    }

    public static Font sans(int style, int size) {
        return new Font("Dialog", style, size);
    }

    // ── Borders — exact Win95 bevel colours ──────────────────────────────────

    /**
     * Raised bevel: white/light on top-left, grey/black on bottom-right.
     * Used for buttons, toolbar areas, stat cards.
     */
    public static Border bevelRaised() {
        return BorderFactory.createBevelBorder(
                BevelBorder.RAISED,
                Color.WHITE,                     // outer top-left highlight
                new Color(0xDF, 0xDF, 0xDF),     // inner top-left highlight
                new Color(0x40, 0x40, 0x40),     // inner bottom-right shadow
                new Color(0x80, 0x80, 0x80));    // outer bottom-right shadow
    }

    /**
     * Sunken bevel: dark on top-left, light on bottom-right.
     * Used for text fields, tables, scroll panes.
     */
    public static Border bevelLowered() {
        return BorderFactory.createBevelBorder(
                BevelBorder.LOWERED,
                new Color(0x80, 0x80, 0x80),     // outer top-left shadow
                new Color(0x40, 0x40, 0x40),     // inner top-left shadow
                Color.WHITE,                     // inner bottom-right highlight
                new Color(0xDF, 0xDF, 0xDF));    // outer bottom-right highlight
    }

    public static Border padding(int px) {
        return BorderFactory.createEmptyBorder(px, px, px, px);
    }

    // ── Severity / status colour mappings ────────────────────────────────────

    public static Color severityColor(String severity) {
        if (severity == null) return GREY;
        return switch (severity) {
            case "Minor"            -> BLUE;
            case "Major"            -> ORANGE;
            case "Critical"         -> RED;
            case "Reality Collapse" -> MAGENTA;
            default                 -> GREY;
        };
    }

    public static Color statusColor(String status) {
        if (status == null) return GREY;
        return switch (status) {
            case "Reported"      -> ORANGE;
            case "Investigating" -> BLUE;
            case "Resolved"      -> GREEN;
            default              -> GREY;
        };
    }

    // ── Component factories ───────────────────────────────────────────────────

    /**
     * Standard Win95-style button: silver background, raised bevel border.
     * The accent parameter is accepted for API compatibility but not used
     * — all buttons are silver per the Win95 spec.
     */
    public static JButton button(String label, Color accent) {
        JButton btn = new JButton(label);
        btn.setFont(sans(Font.BOLD, 12));
        btn.setForeground(BLACK);
        btn.setBackground(CHROME);
        btn.setFocusPainted(true);
        btn.setBorder(BorderFactory.createCompoundBorder(
                bevelRaised(),
                BorderFactory.createEmptyBorder(8, 16, 8, 16)));
        return btn;
    }

    public static JLabel monoLabel(String text, Color color, int size) {
        JLabel lbl = new JLabel(text);
        lbl.setFont(mono(Font.PLAIN, size));
        lbl.setForeground(color);
        return lbl;
    }

    public static JLabel sansLabel(String text, Color color, int size) {
        JLabel lbl = new JLabel(text);
        lbl.setFont(sans(Font.BOLD, size));
        lbl.setForeground(color);
        return lbl;
    }

    public static JTextField textField(int columns) {
        JTextField tf = new JTextField(columns);
        tf.setFont(mono(Font.PLAIN, 12));
        tf.setForeground(BLACK);
        tf.setBackground(Color.WHITE);
        tf.setBorder(BorderFactory.createCompoundBorder(
                bevelLowered(),
                BorderFactory.createEmptyBorder(2, 4, 2, 4)));
        return tf;
    }

    public static JLabel formLabel(String text, boolean required) {
        if (required) {
            JLabel lbl = new JLabel(
                    "<html>" + text + " <font color='#CC0000'>*</font></html>");
            lbl.setFont(sans(Font.BOLD, 11));
            lbl.setForeground(BLACK);
            return lbl;
        }
        JLabel lbl = new JLabel(text + " :");
        lbl.setFont(sans(Font.BOLD, 11));
        lbl.setForeground(BLACK);
        return lbl;
    }

    public static String formatTimestamp(String raw) {
        if (raw == null) return "";
        try {
            java.time.LocalDateTime dt = java.time.LocalDateTime.parse(
                    raw.trim(),
                    java.time.format.DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
            return dt.format(
                    java.time.format.DateTimeFormatter.ofPattern("dd MMM yyyy  HH:mm"));
        } catch (Exception e) {
            return raw;
        }
    }

    public static String truncate(String text, int maxChars) {
        if (text == null) return "";
        String t = text.replaceAll("\\s+", " ").trim();
        if (t.length() <= maxChars) return t;
        return t.substring(0, maxChars - 3).trim() + "...";
    }

    private Theme() {}
}
