package view;

import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.LayoutManager;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;

// the colors and styles used throughout the gui
public final class Theme {

    public static final Color BACKGROUND = Color.decode("#F7F8FA");
    public static final Color SURFACE = Color.WHITE;
    public static final Color ACCENT = Color.decode("#315FCA");
    public static final Color O_COLOR = Color.decode("#C65D32");
    public static final Color TEXT = Color.decode("#1F2937");
    public static final Color MUTED = Color.decode("#667085");
    public static final Color BORDER = Color.decode("#DCE2EA");

    private Theme() {}

    // makes a panel with the main background color
    public static JPanel panel(LayoutManager layout) {
        JPanel p = new JPanel(layout);
        p.setBackground(BACKGROUND);
        return p;
    }

    // makes a panel with a white background
    public static JPanel card(LayoutManager layout) {
        JPanel p = new JPanel(layout);
        p.setBackground(SURFACE);
        return p;
    }

    // makes a label with the given size and color
    public static JLabel label(String text, int size, Color color) {
        JLabel label = new JLabel(text);

        label.setFont(new Font("SansSerif", Font.PLAIN, size));
        label.setForeground(color);

        return label;
    }

    // makes a button using the main accent color
    public static JButton button(String text) {
        JButton b = new JButton(text);

        b.setFont(new Font("SansSerif", Font.BOLD, 14));
        b.setBackground(ACCENT);
        b.setForeground(Color.WHITE);
        b.setOpaque(true);
        b.setBorderPainted(false);
        b.setFocusPainted(false);
        b.setBorder(BorderFactory.createEmptyBorder(12, 16, 12, 16));
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));

        return b;
    }

    // makes a secondary button
    public static JButton secondaryButton(String text) {
        JButton b = button(text);

        b.setBackground(SURFACE);
        b.setForeground(TEXT);
        b.setBorderPainted(true);
        b.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(BORDER),
            BorderFactory.createEmptyBorder(10, 16, 10, 16)
        ));

        return b;
    }

    // makes a square for the tic tac toe board
    public static JButton squareButton() {
        JButton b = secondaryButton("");

        b.setFont(new Font("SansSerif", Font.BOLD, 36));
        b.setPreferredSize(new Dimension(88, 88));

        return b;
    }
}