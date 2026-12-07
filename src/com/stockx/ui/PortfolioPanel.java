package com.stockx.ui;

import com.stockx.model.Asset;
import com.stockx.model.Holding;
import com.stockx.model.Investor;
import com.stockx.service.AppContext;
import com.stockx.service.PortfolioAnalytics;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.AbstractTableModel;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.ArrayList;
import java.util.List;

/** PORTFOLIO MANAGEMENT + PROFIT/LOSS MODULE (UI). */
public class PortfolioPanel extends JPanel implements Refreshable {
    private final AppContext ctx;
    private final Investor investor;
    private final PortfolioAnalytics analytics;
    private final HoldingsModel model = new HoldingsModel();
    private final JTable table = new JTable(model);
    private List<Holding> rows = new ArrayList<>();

    private final JLabel invested = new JLabel();
    private final JLabel current = new JLabel();
    private final JLabel pnl = new JLabel();
    private final JLabel cash = new JLabel();

    public PortfolioPanel(AppContext ctx, Investor investor, MainFrame main) {
        super(new BorderLayout(10, 10));
        this.ctx = ctx;
        this.investor = investor;
        this.analytics = new PortfolioAnalytics(investor, ctx.getMarket());
        setBackground(UI.BG);
        setBorder(new EmptyBorder(10, 10, 10, 10));

        JPanel tiles = new JPanel(new GridLayout(1, 4, 10, 10));
        tiles.setOpaque(false);
        tiles.add(UI.statTile("Total invested", invested));
        tiles.add(UI.statTile("Current value", current));
        tiles.add(UI.statTile("Unrealized P&L", pnl));
        tiles.add(UI.statTile("Available cash", cash));
        add(tiles, BorderLayout.NORTH);

        UI.styleTable(table);
        table.getColumnModel().getColumn(2).setCellRenderer(new UI.NumberRenderer(UI.NumberRenderer.Style.RUPEES, false));
        table.getColumnModel().getColumn(3).setCellRenderer(new UI.NumberRenderer(UI.NumberRenderer.Style.RUPEES, false));
        table.getColumnModel().getColumn(4).setCellRenderer(new UI.NumberRenderer(UI.NumberRenderer.Style.RUPEES, false));
        table.getColumnModel().getColumn(5).setCellRenderer(new UI.NumberRenderer(UI.NumberRenderer.Style.RUPEES, false));
        table.getColumnModel().getColumn(6).setCellRenderer(new UI.NumberRenderer(UI.NumberRenderer.Style.SIGNED_RUPEES, true));
        table.getColumnModel().getColumn(7).setCellRenderer(new UI.NumberRenderer(UI.NumberRenderer.Style.PERCENT, true));
        table.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                int r = table.getSelectedRow();
                if (e.getClickCount() == 2 && r >= 0) {
                    main.openInMarket(rows.get(table.convertRowIndexToModel(r)).getSymbol());
                }
            }
        });

        JPanel card = UI.card();
        card.add(UI.label("Holdings  (double-click a row to trade it)", UI.H2, Color.BLACK), BorderLayout.NORTH);
        card.add(new JScrollPane(table), BorderLayout.CENTER);
        add(card, BorderLayout.CENTER);
        refresh();
    }

    @Override
    public void refresh() {
        List<Holding> fresh = investor.getPortfolio().getHoldings();
        fresh.sort((a, b) -> a.getSymbol().compareTo(b.getSymbol()));
        boolean structureChanged = fresh.size() != rows.size();
        rows = fresh;
        if (structureChanged) model.fireTableDataChanged();
        else if (!rows.isEmpty()) model.fireTableRowsUpdated(0, rows.size() - 1);

        invested.setText(UI.rupees(analytics.getTotalInvested()));
        current.setText(UI.rupees(analytics.getCurrentValue()));
        double u = analytics.getUnrealizedPnL();
        pnl.setText(UI.signedRupees(u) + "  (" + UI.pct(analytics.getUnrealizedPnLPercent()) + ")");
        pnl.setForeground(UI.colorFor(u));
        cash.setText(UI.rupees(investor.getCashBalance()));
    }

    private class HoldingsModel extends AbstractTableModel {
        private final String[] cols = {"Symbol", "Qty", "Avg cost", "LTP", "Invested", "Current value", "P&L", "P&L %"};

        @Override public int getRowCount() { return rows.size(); }
        @Override public int getColumnCount() { return cols.length; }
        @Override public String getColumnName(int c) { return cols[c]; }
        @Override public Class<?> getColumnClass(int c) { return c == 0 ? String.class : c == 1 ? Integer.class : Double.class; }

        @Override
        public Object getValueAt(int r, int c) {
            Holding h = rows.get(r);
            Asset a = ctx.getMarket().getAsset(h.getSymbol());
            double ltp = a == null ? h.getAvgBuyPrice() : a.getCurrentPrice();
            switch (c) {
                case 0: return h.getSymbol();
                case 1: return h.getQuantity();
                case 2: return h.getAvgBuyPrice();
                case 3: return ltp;
                case 4: return h.getInvestedValue();
                case 5: return h.getCurrentValue(ltp);
                case 6: return h.getProfitLoss(ltp);
                default: return h.getProfitLossPercent(ltp);
            }
        }
    }
}
