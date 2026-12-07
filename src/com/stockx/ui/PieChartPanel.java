package com.stockx.ui;

import javax.swing.*;
import java.awt.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/** Donut chart with legend, used for portfolio allocation. */
public class PieChartPanel extends JPanel {
    private static final Color[] PALETTE = {
            new Color(0x2F6FED), new Color(0x0E9F6E), new Color(0xF59E0B), new Color(0x8B5CF6),
            new Color(0xEC4899), new Color(0x14B8A6), new Color(0xEF4444), new Color(0x64748B),
            new Color(0x84CC16), new Color(0x06B6D4)
    };

    private final String title;
    private List<Map.Entry<String, Double>> data = new ArrayList<>();

    public PieChartPanel(String title) {
        this.title = title;
        setBackground(UI.CARD);
        setPreferredSize(new Dimension(340, 260));
    }

    public void setData(Map<String, Double> values) {
        data = new ArrayList<>(values.entrySet());
        data.sort((a, b) -> Double.compare(b.getValue(), a.getValue()));
        repaint();
    }

    @Override
    protected void paintComponent(Graphics g0) {
        super.paintComponent(g0);
        Graphics2D g = (Graphics2D) g0.create();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        g.setFont(UI.H2);
        g.setColor(Color.BLACK);
        g.drawString(title, 12, 22);

        double total = data.stream().mapToDouble(Map.Entry::getValue).sum();
        if (total <= 0) {
            g.setFont(UI.BODY);
            g.setColor(UI.MUTED);
            g.drawString("No data yet — buy something!", 12, 60);
            g.dispose();
            return;
        }

        int size = Math.min(getHeight() - 50, getWidth() / 2 - 20);
        int x = 16, y = 36;
        double start = 90;
        for (int i = 0; i < data.size(); i++) {
            double ang = data.get(i).getValue() / total * 360.0;
            g.setColor(PALETTE[i % PALETTE.length]);
            g.fillArc(x, y, size, size, (int) Math.round(start), (int) Math.ceil(-ang));
            start -= ang;
        }
        int hole = (int) (size * 0.55);
        g.setColor(getBackground());
        g.fillOval(x + (size - hole) / 2, y + (size - hole) / 2, hole, hole);

        // legend
        g.setFont(UI.SMALL);
        int lx = x + size + 20, ly = y + 6;
        for (int i = 0; i < data.size() && ly < getHeight() - 10; i++) {
            Map.Entry<String, Double> e = data.get(i);
            g.setColor(PALETTE[i % PALETTE.length]);
            g.fillRoundRect(lx, ly, 10, 10, 3, 3);
            g.setColor(Color.DARK_GRAY);
            g.drawString(String.format("%s  %.1f%%", e.getKey(), e.getValue() / total * 100), lx + 16, ly + 10);
            ly += 18;
        }
        g.dispose();
    }
}
