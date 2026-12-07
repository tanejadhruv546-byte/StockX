package com.stockx.ui;

import com.stockx.exception.StockXException;
import com.stockx.model.*;
import com.stockx.service.AppContext;
import com.stockx.trading.Trade;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.AbstractTableModel;
import javax.swing.table.TableRowSorter;
import java.awt.*;
import java.util.List;

/** STOCK MARKET + BUY/SELL MODULE (UI): browse assets, view charts, place orders. */
public class MarketPanel extends JPanel implements Refreshable {
    private final AppContext ctx;
    private final Investor investor;
    private final MainFrame main;
    private final List<Asset> assets;

    private final MarketTableModel model;
    private final JTable table;
    private final TableRowSorter<MarketTableModel> sorter;
    private final JTextField search = new JTextField(14);
    private final JComboBox<String> typeFilter = new JComboBox<>(new String[]{"All", "Stock", "ETF", "Commodity"});

    private final PriceChartPanel chart = new PriceChartPanel();
    private final JLabel lblDetails = UI.label(" ", UI.SMALL, UI.MUTED);
    private final JLabel lblOwned = UI.label(" ", UI.BODY, Color.BLACK);
    private final JLabel lblEstimate = UI.label(" ", UI.BODY, Color.BLACK);
    private final JSpinner qty = new JSpinner(new SpinnerNumberModel(1, 1, 100_000, 1));
    private final JToggleButton watchBtn = new JToggleButton("☆ Watch");

    private Asset selected;

    public MarketPanel(AppContext ctx, Investor investor, MainFrame main) {
        super(new BorderLayout(10, 10));
        this.ctx = ctx;
        this.investor = investor;
        this.main = main;
        this.assets = ctx.getMarket().getAssets();
        setBackground(UI.BG);
        setBorder(new EmptyBorder(10, 10, 10, 10));

        model = new MarketTableModel();
        table = new JTable(model);
        UI.styleTable(table);
        sorter = new TableRowSorter<>(model);
        table.setRowSorter(sorter);
        table.getColumnModel().getColumn(0).setMaxWidth(30);
        table.getColumnModel().getColumn(1).setPreferredWidth(60);
        table.getColumnModel().getColumn(2).setPreferredWidth(150);
        table.getColumnModel().getColumn(5).setCellRenderer(new UI.NumberRenderer(UI.NumberRenderer.Style.RUPEES, false));
        table.getColumnModel().getColumn(6).setCellRenderer(new UI.NumberRenderer(UI.NumberRenderer.Style.SIGNED_RUPEES, true));
        table.getColumnModel().getColumn(7).setCellRenderer(new UI.NumberRenderer(UI.NumberRenderer.Style.PERCENT, true));
        table.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                int r = table.getSelectedRow();
                if (r >= 0) select(assets.get(table.convertRowIndexToModel(r)));
            }
        });

        // ---- left: filter + table ----
        JPanel left = UI.card();
        JPanel filters = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 0));
        filters.setOpaque(false);
        filters.add(UI.label("Search", UI.SMALL, UI.MUTED));
        filters.add(search);
        filters.add(UI.label("Type", UI.SMALL, UI.MUTED));
        filters.add(typeFilter);
        left.add(filters, BorderLayout.NORTH);
        left.add(new JScrollPane(table), BorderLayout.CENTER);
        search.getDocument().addDocumentListener(new DocumentListener() {
            public void insertUpdate(DocumentEvent e) { applyFilter(); }
            public void removeUpdate(DocumentEvent e) { applyFilter(); }
            public void changedUpdate(DocumentEvent e) { applyFilter(); }
        });
        typeFilter.addActionListener(e -> applyFilter());

        // ---- right: chart + order ticket ----
        JPanel right = new JPanel(new BorderLayout(10, 10));
        right.setOpaque(false);
        JPanel chartCard = UI.card();
        JPanel chartBar = new JPanel(new FlowLayout(FlowLayout.RIGHT, 4, 0));
        chartBar.setOpaque(false);
        JToggleButton candleBtn = new JToggleButton("Candles", true);
        JToggleButton lineBtn = new JToggleButton("Line");
        ButtonGroup bg = new ButtonGroup();
        bg.add(candleBtn);
        bg.add(lineBtn);
        candleBtn.addActionListener(e -> chart.setMode(PriceChartPanel.Mode.CANDLE));
        lineBtn.addActionListener(e -> chart.setMode(PriceChartPanel.Mode.LINE));
        chartBar.add(candleBtn);
        chartBar.add(lineBtn);
        chartCard.add(chartBar, BorderLayout.NORTH);
        chartCard.add(chart, BorderLayout.CENTER);
        right.add(chartCard, BorderLayout.CENTER);
        right.add(buildOrderTicket(), BorderLayout.SOUTH);

        JSplitPane split = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT, left, right);
        split.setResizeWeight(0.48);
        split.setBorder(null);
        add(split, BorderLayout.CENTER);

        table.setRowSelectionInterval(0, 0);
    }

    private JPanel buildOrderTicket() {
        JPanel ticket = UI.card();
        ticket.setLayout(new GridBagLayout());
        GridBagConstraints c = new GridBagConstraints();
        c.anchor = GridBagConstraints.WEST;
        c.insets = new Insets(3, 4, 3, 4);

        c.gridx = 0; c.gridy = 0; c.gridwidth = 5;
        ticket.add(UI.label("Place order", UI.H2, Color.BLACK), c);
        c.gridy = 1;
        ticket.add(lblDetails, c);
        c.gridy = 2;
        ticket.add(lblOwned, c);

        c.gridwidth = 1; c.gridy = 3;
        c.gridx = 0;
        ticket.add(UI.label("Quantity", UI.SMALL, UI.MUTED), c);
        c.gridx = 1;
        qty.setPreferredSize(new Dimension(90, 28));
        ticket.add(qty, c);
        c.gridx = 2;
        JButton max = new JButton("Max");
        max.addActionListener(e -> {
            if (selected != null) qty.setValue(Math.max(1, ctx.getEngine().maxAffordable(investor, selected.getSymbol())));
        });
        ticket.add(max, c);
        c.gridx = 3;
        c.gridwidth = 2;
        ticket.add(lblEstimate, c);

        c.gridy = 4; c.gridx = 0; c.gridwidth = 1;
        JButton buy = UI.button("BUY", UI.GREEN);
        JButton sell = UI.button("SELL", UI.RED);
        buy.addActionListener(e -> placeOrder(true));
        sell.addActionListener(e -> placeOrder(false));
        ticket.add(buy, c);
        c.gridx = 1;
        ticket.add(sell, c);
        c.gridx = 2;
        c.gridwidth = 2;
        watchBtn.addActionListener(e -> toggleWatch());
        ticket.add(watchBtn, c);

        // filler column pushes everything to the left
        c.gridx = 5; c.gridy = 0; c.weightx = 1; c.gridwidth = 1;
        ticket.add(Box.createHorizontalGlue(), c);

        qty.addChangeListener(e -> updateTicket());
        return ticket;
    }

    private void applyFilter() {
        String text = search.getText().trim().toLowerCase();
        String type = (String) typeFilter.getSelectedItem();
        sorter.setRowFilter(new RowFilter<MarketTableModel, Integer>() {
            @Override
            public boolean include(Entry<? extends MarketTableModel, ? extends Integer> entry) {
                Asset a = assets.get(entry.getIdentifier());
                boolean typeOk = "All".equals(type) || a.getAssetType().equals(type);
                boolean textOk = text.isEmpty() || a.getSymbol().toLowerCase().contains(text)
                        || a.getName().toLowerCase().contains(text) || a.getSector().toLowerCase().contains(text);
                return typeOk && textOk;
            }
        });
    }

    /** Called by other tabs (watchlist / portfolio) to jump to an asset. */
    public void selectSymbol(String symbol) {
        search.setText("");
        typeFilter.setSelectedIndex(0);
        for (int i = 0; i < assets.size(); i++) {
            if (assets.get(i).getSymbol().equals(symbol)) {
                int view = table.convertRowIndexToView(i);
                if (view >= 0) {
                    table.setRowSelectionInterval(view, view);
                    table.scrollRectToVisible(table.getCellRect(view, 0, true));
                }
                return;
            }
        }
    }

    private void select(Asset a) {
        selected = a;
        chart.setAsset(a);
        updateTicket();
    }

    private void updateTicket() {
        if (selected == null) return;
        String extra;
        if (selected instanceof Stock) {
            extra = String.format("Dividend yield %.1f%%", ((Stock) selected).getDividendYield());
        } else if (selected instanceof ETF) {
            ETF etf = (ETF) selected;
            extra = "Tracks " + String.join(", ", etf.getUnderlying()) + String.format(" · expense %.2f%%", etf.getExpenseRatio());
        } else if (selected instanceof Commodity) {
            extra = "Unit: " + ((Commodity) selected).getUnit();
        } else {
            extra = "";
        }
        lblDetails.setText(selected.getSymbol() + " · " + selected.getAssetType() + " · " + selected.getSector() + " · " + extra);

        Holding h = investor.getPortfolio().getHolding(selected.getSymbol());
        if (h == null) {
            lblOwned.setText("You own 0 units  ·  Cash " + UI.rupees(investor.getCashBalance()));
        } else {
            lblOwned.setText(String.format("You own %d @ avg %s  ·  P&L %s  ·  Cash %s", h.getQuantity(),
                    UI.rupees(h.getAvgBuyPrice()), UI.signedRupees(h.getProfitLoss(selected.getCurrentPrice())),
                    UI.rupees(investor.getCashBalance())));
        }
        int q = (Integer) qty.getValue();
        double value = selected.getCurrentPrice() * q;
        lblEstimate.setText(String.format("≈ %s + fee %s", UI.rupees(value), UI.rupees(selected.getTransactionFee(value))));
        boolean watched = investor.getWatchlist().contains(selected.getSymbol());
        watchBtn.setSelected(watched);
        watchBtn.setText(watched ? "★ Watching" : "☆ Watch");
    }

    private void placeOrder(boolean isBuy) {
        if (selected == null) return;
        int q = (Integer) qty.getValue();
        Trade trade = isBuy
                ? ctx.getEngine().prepareBuy(investor, selected.getSymbol(), q)
                : ctx.getEngine().prepareSell(investor, selected.getSymbol(), q);
        int ok = JOptionPane.showConfirmDialog(this, trade.describe() + "\n\nConfirm this order?",
                isBuy ? "Confirm purchase" : "Confirm sale", JOptionPane.OK_CANCEL_OPTION);
        if (ok != JOptionPane.OK_OPTION) return;
        try {
            TradeRecord rec = ctx.getEngine().execute(investor, trade);
            String msg = String.format("%s %d × %s @ %s executed.", rec.getType(), rec.getQuantity(),
                    rec.getSymbol(), UI.rupees(rec.getPrice()));
            if (rec.getType() == Transaction.Type.SELL) msg += "\nRealized P&L: " + UI.signedRupees(rec.getRealizedPnL());
            JOptionPane.showMessageDialog(this, msg, "Order filled", JOptionPane.INFORMATION_MESSAGE);
            main.refreshAll();
        } catch (StockXException ex) {
            // EXCEPTION HANDLING: insufficient balance, invalid trades, etc.
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Order rejected", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void toggleWatch() {
        if (selected == null) return;
        if (watchBtn.isSelected()) investor.addToWatchlist(selected.getSymbol());
        else investor.removeFromWatchlist(selected.getSymbol());
        ctx.getAuth().save();
        main.refreshAll();
    }

    @Override
    public void refresh() {
        model.fireTableRowsUpdated(0, assets.size() - 1);
        chart.repaint();
        updateTicket();
    }

    private class MarketTableModel extends AbstractTableModel {
        private final String[] cols = {"★", "Symbol", "Name", "Type", "Sector", "Price", "Change", "Change %"};

        @Override public int getRowCount() { return assets.size(); }
        @Override public int getColumnCount() { return cols.length; }
        @Override public String getColumnName(int c) { return cols[c]; }

        @Override
        public Class<?> getColumnClass(int c) {
            return c >= 5 ? Double.class : String.class;
        }

        @Override
        public Object getValueAt(int r, int c) {
            Asset a = assets.get(r);
            switch (c) {
                case 0: return investor.getWatchlist().contains(a.getSymbol()) ? "★" : "";
                case 1: return a.getSymbol();
                case 2: return a.getName();
                case 3: return a.getAssetType();
                case 4: return a.getSector();
                case 5: return a.getCurrentPrice();
                case 6: return a.getChange();
                default: return a.getChangePercent();
            }
        }
    }
}
