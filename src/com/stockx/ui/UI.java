package com.stockx.ui;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.JTableHeader;
import java.awt.*;
import java.text.NumberFormat;
import java.util.Locale;

/** Shared colours, fonts, number formatting and small widget factories. */
public final class UI {
    private UI() { }

    public static final Color BG = new Color(0xF4F6FA);
    public static final Color CARD = Color.WHITE;
    public static final Color NAVY = new Color(0x0F1B33);
    public static final Color NAVY_LIGHT = new Color(0x1C2B4A);
    public static final Color ACCENT = new Color(0x2F6FED);
    public static final Color GREEN = new Color(0x0E9F6E);
    public static final Color RED = new Color(0xE02424);
    public static final Color MUTED = new Color(0x6B7280);
    public static final Color BORDER = new Color(0xE5E7EB);
    public static final Color GRID = new Color(0xEEF0F4);

    public static final Font TITLE = new Font("SansSerif", Font.BOLD, 20);
    public static final Font H2 = new Font("SansSerif", Font.BOLD, 15);
    public static final Font BODY = new Font("SansSerif", Font.PLAIN, 13);
    public static final Font SMALL = new Font("SansSerif", Font.PLAIN, 11);
    public static final Font BIG_NUMBER = new Font("SansSerif", Font.BOLD, 22);

    private static final NumberFormat INR;

    static {
        INR = NumberFormat.getNumberInstance(new Locale("en", "IN")); // 1,00,000 grouping
        INR.setMinimumFractionDigits(2);
        INR.setMaximumFractionDigits(2);
    }

    public static String rupees(double v) {
        return (v < 0 ? "-₹" : "₹") + INR.format(Math.abs(v));
    }

    public static String signedRupees(double v) {
        return (v >= 0 ? "+" : "") + rupees(v);
    }

    public static String pct(double v) {
        return String.format("%+.2f%%", v);
    }

    public static Color colorFor(double v) {
        return v > 0.0001 ? GREEN : v < -0.0001 ? RED : MUTED;
    }

    public static JPanel card() {
        JPanel p = new JPanel(new BorderLayout(8, 8));
        p.setBackground(CARD);
        p.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER), new EmptyBorder(12, 14, 12, 14)));
        return p;
    }

    public static JLabel label(String text, Font font, Color color) {
        JLabel l = new JLabel(text);
        l.setFont(font);
        l.setForeground(color);
        return l;
    }

    public static JButton button(String text, Color bg) {
        JButton b = new JButton(text);
        b.setFont(BODY.deriveFont(Font.BOLD));
        b.setBackground(bg);
        b.setForeground(Color.WHITE);
        b.setFocusPainted(false);
        b.setOpaque(true);
        b.setBorderPainted(false);
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        b.setBorder(new EmptyBorder(8, 16, 8, 16));
        return b;
    }

    /** A small "stat tile": caption on top, big value below. */
    public static JPanel statTile(String caption, JLabel value) {
        JPanel p = card();
        p.setLayout(new BorderLayout(2, 4));
        p.add(label(caption, SMALL, MUTED), BorderLayout.NORTH);
        value.setFont(H2.deriveFont(17f));
        p.add(value, BorderLayout.CENTER);
        return p;
    }

    public static void styleTable(JTable t) {
        t.setRowHeight(26);
        t.setFont(BODY);
        t.setShowVerticalLines(false);
        t.setGridColor(GRID);
        t.setSelectionBackground(new Color(0xDCE7FD));
        t.setSelectionForeground(Color.BLACK);
        t.setFillsViewportHeight(true);
        t.setAutoCreateRowSorter(true);
        JTableHeader h = t.getTableHeader();
        h.setFont(BODY.deriveFont(Font.BOLD));
        h.setReorderingAllowed(false);
    }

    /** Renders numeric values right-aligned; optionally green/red by sign, with a formatter. */
    public static class NumberRenderer extends DefaultTableCellRenderer {
        public enum Style { RUPEES, SIGNED_RUPEES, PERCENT, PLAIN }

        private final Style style;
        private final boolean colored;

        public NumberRenderer(Style style, boolean colored) {
            this.style = style;
            this.colored = colored;
            setHorizontalAlignment(RIGHT);
        }

        @Override
        public Component getTableCellRendererComponent(JTable table, Object value, boolean sel, boolean focus, int row, int col) {
            super.getTableCellRendererComponent(table, value, sel, focus, row, col);
            if (value instanceof Number) {
                double v = ((Number) value).doubleValue();
                switch (style) {
                    case RUPEES: setText(rupees(v)); break;
                    case SIGNED_RUPEES: setText(signedRupees(v)); break;
                    case PERCENT: setText(pct(v)); break;
                    default: setText(value instanceof Integer ? String.valueOf(value) : String.format("%,.2f", v));
                }
                setForeground(colored ? colorFor(v) : Color.BLACK);
            } else {
                setForeground(Color.BLACK);
            }
            return this;
        }
    }
}
