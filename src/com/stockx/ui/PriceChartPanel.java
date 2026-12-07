package com.stockx.ui;

import com.stockx.model.Asset;
import com.stockx.model.Candle;

import javax.swing.*;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.geom.Path2D;
import java.util.List;

/**
 * INTERACTIVE STOCK CHART: line or candlestick view of an asset's price history,
 * drawn with Java2D. Hover to see the OHLC values of a bar.
 * (Drop-in replacement point if you prefer JFreeChart — see README.)
 */
public class PriceChartPanel extends JPanel {
    public enum Mode { LINE, CANDLE }

    private static final int PAD_L = 12, PAD_R = 70, PAD_T = 34, PAD_B = 22;

    private Asset asset;
    private Mode mode = Mode.CANDLE;
    private int hoverIndex = -1;

    public PriceChartPanel() {
        setBackground(UI.CARD);
        setPreferredSize(new Dimension(520, 300));
        MouseAdapter ma = new MouseAdapter() {
            @Override
            public void mouseMoved(MouseEvent e) {
                hoverIndex = indexAt(e.getX());
                repaint();
            }

            @Override
            public void mouseExited(MouseEvent e) {
                hoverIndex = -1;
                repaint();
            }
        };
        addMouseMotionListener(ma);
        addMouseListener(ma);
    }

    public void setAsset(Asset asset) {
        this.asset = asset;
        repaint();
    }

    public void setMode(Mode mode) {
        this.mode = mode;
        repaint();
    }

    private int indexAt(int x) {
        if (asset == null) return -1;
        int n = asset.getHistory().size();
        double w = getWidth() - PAD_L - PAD_R;
        if (n == 0 || x < PAD_L || x > PAD_L + w) return -1;
        return Math.min(n - 1, (int) ((x - PAD_L) / (w / n)));
    }

    @Override
    protected void paintComponent(Graphics g0) {
        super.paintComponent(g0);
        Graphics2D g = (Graphics2D) g0.create();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

        if (asset == null) {
            g.setColor(UI.MUTED);
            g.setFont(UI.BODY);
            g.drawString("Select an asset to view its chart", 20, getHeight() / 2);
            g.dispose();
            return;
        }

        List<Candle> data = asset.getHistory();
        int n = data.size();
        int w = getWidth() - PAD_L - PAD_R;
        int h = getHeight() - PAD_T - PAD_B;
        if (n == 0 || w <= 0 || h <= 0) { g.dispose(); return; }

        double min = Double.MAX_VALUE, max = -Double.MAX_VALUE;
        for (Candle c : data) {
            min = Math.min(min, c.getLow());
            max = Math.max(max, c.getHigh());
        }
        double range = Math.max(max - min, max * 0.002);
        min -= range * 0.05;
        max += range * 0.05;

        // title
        g.setFont(UI.H2);
        g.setColor(Color.BLACK);
        g.drawString(asset.getSymbol() + "  ·  " + asset.getName(), PAD_L, 20);
        g.setFont(UI.BODY);
        String price = UI.rupees(asset.getCurrentPrice()) + "  " + UI.pct(asset.getChangePercent());
        g.setColor(UI.colorFor(asset.getChange()));
        g.drawString(price, getWidth() - g.getFontMetrics().stringWidth(price) - 8, 20);

        // grid + y labels
        g.setFont(UI.SMALL);
        for (int i = 0; i <= 4; i++) {
            int y = PAD_T + i * h / 4;
            double v = max - (max - min) * i / 4.0;
            g.setColor(UI.GRID);
            g.drawLine(PAD_L, y, PAD_L + w, y);
            g.setColor(UI.MUTED);
            g.drawString(String.format("%,.2f", v), PAD_L + w + 6, y + 4);
        }

        double slot = (double) w / n;
        final double fMin = min, fMax = max;
        java.util.function.DoubleUnaryOperator yOf = v -> PAD_T + (fMax - v) / (fMax - fMin) * h;

        if (mode == Mode.LINE) {
            Path2D line = new Path2D.Double();
            Path2D area = new Path2D.Double();
            for (int i = 0; i < n; i++) {
                double x = PAD_L + slot * i + slot / 2;
                double y = yOf.applyAsDouble(data.get(i).getClose());
                if (i == 0) { line.moveTo(x, y); area.moveTo(x, PAD_T + h); }
                else line.lineTo(x, y);
                area.lineTo(x, y);
            }
            area.lineTo(PAD_L + slot * (n - 1) + slot / 2, PAD_T + h);
            area.closePath();
            boolean up = data.get(n - 1).getClose() >= data.get(0).getOpen();
            Color base = up ? UI.GREEN : UI.RED;
            g.setPaint(new GradientPaint(0, PAD_T, new Color(base.getRed(), base.getGreen(), base.getBlue(), 70),
                    0, PAD_T + h, new Color(base.getRed(), base.getGreen(), base.getBlue(), 0)));
            g.fill(area);
            g.setColor(base);
            g.setStroke(new BasicStroke(2f));
            g.draw(line);
        } else {
            double bodyW = Math.max(1, slot * 0.65);
            for (int i = 0; i < n; i++) {
                Candle c = data.get(i);
                double cx = PAD_L + slot * i + slot / 2;
                g.setColor(c.isBullish() ? UI.GREEN : UI.RED);
                g.setStroke(new BasicStroke(1f));
                g.drawLine((int) cx, (int) yOf.applyAsDouble(c.getHigh()), (int) cx, (int) yOf.applyAsDouble(c.getLow()));
                double top = yOf.applyAsDouble(Math.max(c.getOpen(), c.getClose()));
                double bot = yOf.applyAsDouble(Math.min(c.getOpen(), c.getClose()));
                g.fillRect((int) (cx - bodyW / 2), (int) top, (int) Math.ceil(bodyW), (int) Math.max(1, bot - top));
            }
        }

        // last price marker
        double lastY = yOf.applyAsDouble(asset.getCurrentPrice());
        g.setColor(UI.ACCENT);
        g.setStroke(new BasicStroke(1f, BasicStroke.CAP_BUTT, BasicStroke.JOIN_MITER, 10, new float[]{4, 4}, 0));
        g.drawLine(PAD_L, (int) lastY, PAD_L + w, (int) lastY);
        g.fillRoundRect(PAD_L + w + 2, (int) lastY - 9, PAD_R - 6, 18, 6, 6);
        g.setColor(Color.WHITE);
        g.drawString(String.format("%,.2f", asset.getCurrentPrice()), PAD_L + w + 6, (int) lastY + 4);

        // hover tooltip
        if (hoverIndex >= 0 && hoverIndex < n) {
            Candle c = data.get(hoverIndex);
            int hx = (int) (PAD_L + slot * hoverIndex + slot / 2);
            g.setColor(new Color(0, 0, 0, 60));
            g.setStroke(new BasicStroke(1f));
            g.drawLine(hx, PAD_T, hx, PAD_T + h);
            String[] lines = {
                    String.format("O %,.2f", c.getOpen()), String.format("H %,.2f", c.getHigh()),
                    String.format("L %,.2f", c.getLow()), String.format("C %,.2f", c.getClose())};
            int bx = Math.min(hx + 8, PAD_L + w - 100), by = PAD_T + 6;
            g.setColor(new Color(15, 27, 51, 220));
            g.fillRoundRect(bx, by, 96, 64, 8, 8);
            g.setColor(Color.WHITE);
            for (int i = 0; i < lines.length; i++) g.drawString(lines[i], bx + 8, by + 15 + i * 14);
        }

        g.setColor(UI.MUTED);
        g.drawString(asset.isTradable() ? "" : "HALTED by circuit breaker (±20% limit) — reopens shortly", PAD_L, getHeight() - 6);
        g.dispose();
    }
}
