package wallet.util;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;

public class UITheme {

    // ── Paleta ────────────────────────────────────────────────────────────────
    public static final Color BG_DARK       = new Color(13,  17,  23);
    public static final Color BG_CARD       = new Color(22,  27,  34);
    public static final Color BG_FIELD      = new Color(30,  37,  46);
    public static final Color ACCENT        = new Color(88, 166, 255);   // azul eléctrico
    public static final Color ACCENT_GREEN  = new Color(63, 185, 80);
    public static final Color ACCENT_RED    = new Color(248, 81, 73);
    public static final Color TEXT_PRIMARY  = new Color(230, 237, 243);
    public static final Color TEXT_MUTED    = new Color(110, 118, 129);
    public static final Color BORDER        = new Color(48,  54,  61);

    // ── Fuentes ───────────────────────────────────────────────────────────────
    public static final Font FONT_TITLE  = new Font("SansSerif", Font.BOLD, 22);
    public static final Font FONT_HEAD   = new Font("SansSerif", Font.BOLD, 14);
    public static final Font FONT_BODY   = new Font("SansSerif", Font.PLAIN, 13);
    public static final Font FONT_SMALL  = new Font("SansSerif", Font.PLAIN, 11);
    public static final Font FONT_MONO   = new Font("Monospaced", Font.BOLD, 28);

    // ── Helpers ───────────────────────────────────────────────────────────────

    public static JLabel label(String text, Font font, Color color) {
        JLabel l = new JLabel(text);
        l.setFont(font);
        l.setForeground(color);
        return l;
    }

    public static JTextField field(int cols) {
        JTextField f = new JTextField(cols);
        f.setBackground(BG_FIELD);
        f.setForeground(TEXT_PRIMARY);
        f.setCaretColor(ACCENT);
        f.setFont(FONT_BODY);
        f.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER, 1, true),
                new EmptyBorder(6, 10, 6, 10)));
        return f;
    }

    public static JPasswordField passField(int cols) {
        JPasswordField f = new JPasswordField(cols);
        f.setBackground(BG_FIELD);
        f.setForeground(TEXT_PRIMARY);
        f.setCaretColor(ACCENT);
        f.setFont(FONT_BODY);
        f.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER, 1, true),
                new EmptyBorder(6, 10, 6, 10)));
        return f;
    }

    public static JButton button(String text, Color bg) {
        JButton b = new JButton(text);
        b.setBackground(bg);
        b.setForeground(Color.WHITE);
        b.setFont(FONT_HEAD);
        b.setFocusPainted(false);
        b.setBorderPainted(false);
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        b.setBorder(new EmptyBorder(10, 24, 10, 24));
        return b;
    }

    public static JPanel card() {
        JPanel p = new JPanel();
        p.setBackground(BG_CARD);
        p.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER, 1, true),
                new EmptyBorder(20, 24, 20, 24)));
        return p;
    }

    public static void applyGlobalDefaults() {
        UIManager.put("Panel.background",          BG_DARK);
        UIManager.put("Label.foreground",          TEXT_PRIMARY);
        UIManager.put("ComboBox.background",       BG_FIELD);
        UIManager.put("ComboBox.foreground",       TEXT_PRIMARY);
        UIManager.put("ComboBox.selectionBackground", ACCENT);
        UIManager.put("ComboBox.selectionForeground", Color.WHITE);
        UIManager.put("List.background",           BG_CARD);
        UIManager.put("List.foreground",           TEXT_PRIMARY);
        UIManager.put("ScrollPane.background",     BG_DARK);
        UIManager.put("ScrollBar.thumb",           BORDER);
        UIManager.put("ScrollBar.track",           BG_DARK);
        UIManager.put("Table.background",          BG_CARD);
        UIManager.put("Table.foreground",          TEXT_PRIMARY);
        UIManager.put("Table.gridColor",           BORDER);
        UIManager.put("Table.selectionBackground", ACCENT);
        UIManager.put("Table.selectionForeground", Color.WHITE);
        UIManager.put("TableHeader.background",    BG_DARK);
        UIManager.put("TableHeader.foreground",    TEXT_MUTED);
        UIManager.put("OptionPane.background",     BG_CARD);
        UIManager.put("OptionPane.messageForeground", TEXT_PRIMARY);
        UIManager.put("Button.background",         ACCENT);
        UIManager.put("Button.foreground",         Color.WHITE);
    }
}
