package com.stockx.ui;

import com.stockx.model.Asset;
import com.stockx.model.Investor;
import com.stockx.service.AppContext;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.AbstractTableModel;
import java.awt.*;
import java.util.ArrayList;
import java.util.List;

/** WATCHLIST (UI): favourite symbols with live prices. */
public class WatchlistPanel extends JPanel implements Refreshable {
    private final AppContext ctx;
    private final Investor investor;
    private final Model model = new Model();
    private final JTable table = new JTable(model);
    private List<String> rows = new ArrayList<>();

    public WatchlistPanel(AppContext ctx, Investor investor, MainFrame main) {
        super(new BorderLayout(10, 10));
        this.ctx = ctx;
        this.investor = investor;
        setBackground(UI.BG);
        setBorder(new EmptyBorder(10, 10, 10, 10));

        UI.styleTable(table);
        table.getColumnModel().getColumn(2).setCellRenderer(new UI.NumberRenderer(UI.NumberRenderer.Style.RUPEES, false));
        table.getColumnModel().getColumn(3).setCellRenderer(new UI.NumberRenderer(UI.NumberRenderer.Style.SIGNED_RUPEES, true));
        table.getColumnModel().getColumn(4).setCellRenderer(new UI.NumberRenderer(UI.NumberRenderer.Style.PERCENT, true));
        table.getColumnModel().getColumn(5).setCellRenderer(new UI.NumberRenderer(UI.NumberRenderer.Style.PLAIN, false));

        JButton trade = UI.button("Trade selected", UI.ACCENT);
        JButton remove = UI.button("Remove", UI.MUTED);
        trade.addActionListener(e -> {
            String s = selectedSymbol();
            if (s != null) main.openInMarket(s);
        });
        remove.addActionListener(e -> {
            String s = selectedSymbol();
            if (s != null) {
                investor.removeFromWatchlist(s);
                ctx.getAuth().save();
                main.refreshAll();
            }
        });
        JPanel actions = new JPanel(new FlowLayout(FlowLayout.LEFT));
        actions.setOpaque(false);
        actions.add(trade);
        actions.add(remove);
        actions.add(UI.label("Tip: add symbols with the ☆ Watch button on the Market tab.", UI.SMALL, UI.MUTED));

        JPanel card = UI.card();
        card.add(UI.label("My watchlist", UI.H2, Color.BLACK), BorderLayout.NORTH);
        card.add(new JScrollPane(table), BorderLayout.CENTER);
        card.add(actions, BorderLayout.SOUTH);
        add(card);
        refresh();
    }

    private String selectedSymbol() {
        int r = table.getSelectedRow();
        return r < 0 ? null : rows.get(table.convertRowIndexToModel(r));
    }

    @Override
    public void refresh() {
        List<String> fresh = new ArrayList<>(investor.getWatchlist());
        boolean changed = !fresh.equals(rows);
        rows = fresh;
        if (changed) model.fireTableDataChanged();
        else if (!rows.isEmpty()) model.fireTableRowsUpdated(0, rows.size() - 1);
    }

    private class Model extends AbstractTableModel {
        private final String[] cols = {"Symbol", "Name", "Price", "Change", "Change %", "Units owned"};

        @Override public int getRowCount() { return rows.size(); }
        @Override public int getColumnCount() { return cols.length; }
        @Override public String getColumnName(int c) { return cols[c]; }
        @Override public Class<?> getColumnClass(int c) { return c < 2 ? String.class : c == 5 ? Integer.class : Double.class; }

        @Override
        public Object getValueAt(int r, int c) {
            String sym = rows.get(r);
            Asset a = ctx.getMarket().getAsset(sym);
            if (a == null) return c == 0 ? sym : null;
            switch (c) {
                case 0: return sym;
                case 1: return a.getName();
                case 2: return a.getCurrentPrice();
                case 3: return a.getChange();
                case 4: return a.getChangePercent();
                default: return investor.getPortfolio().getQuantity(sym);
            }
        }
    }
}
