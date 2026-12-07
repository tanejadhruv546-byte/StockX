package com.stockx.ui;

import com.stockx.model.Investor;
import com.stockx.model.TradeRecord;
import com.stockx.model.Transaction;
import com.stockx.service.AppContext;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.AbstractTableModel;
import javax.swing.table.DefaultTableCellRenderer;
import java.awt.*;
import java.io.File;
import java.io.IOException;
import java.util.List;

/** TRANSACTION HISTORY MODULE (UI) with CSV export. */
public class TransactionsPanel extends JPanel implements Refreshable {
    private final Investor investor;
    private final Model model = new Model();
    private int lastCount = -1;

    public TransactionsPanel(AppContext ctx, Investor investor) {
        super(new BorderLayout(10, 10));
        this.investor = investor;
        setBackground(UI.BG);
        setBorder(new EmptyBorder(10, 10, 10, 10));

        JTable table = new JTable(model);
        UI.styleTable(table);
        table.getColumnModel().getColumn(4).setCellRenderer(new UI.NumberRenderer(UI.NumberRenderer.Style.RUPEES, false));
        table.getColumnModel().getColumn(5).setCellRenderer(new UI.NumberRenderer(UI.NumberRenderer.Style.RUPEES, false));
        table.getColumnModel().getColumn(6).setCellRenderer(new UI.NumberRenderer(UI.NumberRenderer.Style.SIGNED_RUPEES, true));
        table.getColumnModel().getColumn(7).setCellRenderer(new UI.NumberRenderer(UI.NumberRenderer.Style.SIGNED_RUPEES, true));
        table.getColumnModel().getColumn(2).setCellRenderer(new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable t, Object v, boolean s, boolean f, int r, int c) {
                super.getTableCellRendererComponent(t, v, s, f, r, c);
                setForeground("BUY".equals(v) ? UI.GREEN : UI.RED);
                setFont(getFont().deriveFont(Font.BOLD));
                return this;
            }
        });

        JButton export = UI.button("Export to CSV…", UI.ACCENT);
        export.addActionListener(e -> {
            JFileChooser fc = new JFileChooser();
            fc.setSelectedFile(new File(investor.getUsername() + "_transactions.csv"));
            if (fc.showSaveDialog(this) == JFileChooser.APPROVE_OPTION) {
                try {
                    ctx.getStore().exportTransactions(investor, fc.getSelectedFile());
                    JOptionPane.showMessageDialog(this, "Exported to " + fc.getSelectedFile().getAbsolutePath());
                } catch (IOException ex) {
                    JOptionPane.showMessageDialog(this, "Export failed: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
                }
            }
        });
        JPanel south = new JPanel(new FlowLayout(FlowLayout.LEFT));
        south.setOpaque(false);
        south.add(export);

        JPanel card = UI.card();
        card.add(UI.label("Transaction history (newest first)", UI.H2, Color.BLACK), BorderLayout.NORTH);
        card.add(new JScrollPane(table), BorderLayout.CENTER);
        card.add(south, BorderLayout.SOUTH);
        add(card);
        refresh();
    }

    @Override
    public void refresh() {
        int n = investor.getTransactions().size();
        if (n != lastCount) {
            lastCount = n;
            model.fireTableDataChanged();
        }
    }

    private class Model extends AbstractTableModel {
        private final String[] cols = {"Time", "Order ID", "Type", "Symbol", "Price", "Fee", "Net amount", "Realized P&L", "Qty"};

        @Override public int getRowCount() { return investor.getTransactions().size(); }
        @Override public int getColumnCount() { return cols.length; }
        @Override public String getColumnName(int c) { return cols[c]; }

        @Override
        public Class<?> getColumnClass(int c) {
            return c >= 4 && c <= 7 ? Double.class : c == 8 ? Integer.class : String.class;
        }

        @Override
        public Object getValueAt(int r, int c) {
            List<TradeRecord> txs = investor.getTransactions();
            TradeRecord t = txs.get(txs.size() - 1 - r); // newest first
            switch (c) {
                case 0: return t.getTimestamp().format(TradeRecord.FMT);
                case 1: return t.getId();
                case 2: return t.getType().name();
                case 3: return t.getSymbol();
                case 4: return t.getPrice();
                case 5: return t.getFee();
                case 6: return t.getNetAmount();
                case 7: return t.getType() == Transaction.Type.SELL ? t.getRealizedPnL() : null;
                default: return t.getQuantity();
            }
        }
    }
}
