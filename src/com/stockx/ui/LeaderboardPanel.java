package com.stockx.ui;

import com.stockx.model.Investor;
import com.stockx.service.AppContext;
import com.stockx.service.LeaderboardService;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.AbstractTableModel;
import java.awt.*;
import java.util.ArrayList;
import java.util.List;

/** LEADERBOARD / TRADING COMPETITION (UI). */
public class LeaderboardPanel extends JPanel implements Refreshable {
    private final AppContext ctx;
    private final Investor investor;
    private final Model model = new Model();
    private List<LeaderboardService.Entry> rows = new ArrayList<>();
    private final JLabel podium = UI.label(" ", UI.H2, Color.BLACK);

    public LeaderboardPanel(AppContext ctx, Investor investor) {
        super(new BorderLayout(10, 10));
        this.ctx = ctx;
        this.investor = investor;
        setBackground(UI.BG);
        setBorder(new EmptyBorder(10, 10, 10, 10));

        JTable table = new JTable(model) {
            @Override
            public Component prepareRenderer(javax.swing.table.TableCellRenderer r, int row, int col) {
                Component c = super.prepareRenderer(r, row, col);
                boolean me = row < rows.size() && rows.get(row).username.equals(investor.getUsername());
                if (!isRowSelected(row)) c.setBackground(me ? new Color(0xFEF3C7) : Color.WHITE);
                c.setFont(c.getFont().deriveFont(me ? Font.BOLD : Font.PLAIN));
                return c;
            }
        };
        UI.styleTable(table);
        table.setAutoCreateRowSorter(false);
        table.setRowSorter(null); // rank order is fixed
        table.setRowHeight(30);
        table.getColumnModel().getColumn(0).setMaxWidth(60);
        table.getColumnModel().getColumn(3).setCellRenderer(new UI.NumberRenderer(UI.NumberRenderer.Style.RUPEES, false));
        table.getColumnModel().getColumn(4).setCellRenderer(new UI.NumberRenderer(UI.NumberRenderer.Style.PERCENT, true));

        JPanel card = UI.card();
        JPanel top = new JPanel(new BorderLayout());
        top.setOpaque(false);
        top.add(UI.label("🏆 Trading Competition — ranked by net worth", UI.H2, Color.BLACK), BorderLayout.NORTH);
        top.add(podium, BorderLayout.SOUTH);
        card.add(top, BorderLayout.NORTH);
        card.add(new JScrollPane(table), BorderLayout.CENTER);
        card.add(UI.label("Everyone starts with ₹1,00,000. Bots (\"_bot\") trade automatically — can you beat them?",
                UI.SMALL, UI.MUTED), BorderLayout.SOUTH);
        add(card);
        refresh();
    }

    @Override
    public void refresh() {
        rows = ctx.getLeaderboard().getRankings();
        model.fireTableDataChanged();
        StringBuilder sb = new StringBuilder();
        String[] medals = {"🥇", "🥈", "🥉"};
        for (int i = 0; i < Math.min(3, rows.size()); i++) {
            LeaderboardService.Entry e = rows.get(i);
            sb.append(medals[i]).append(' ').append(e.fullName).append(" (").append(UI.pct(e.returnPercent)).append(")      ");
        }
        podium.setText(sb.toString());
    }

    private class Model extends AbstractTableModel {
        private final String[] cols = {"Rank", "Name", "Username", "Net worth", "Return", "Trades", "Holdings"};

        @Override public int getRowCount() { return rows.size(); }
        @Override public int getColumnCount() { return cols.length; }
        @Override public String getColumnName(int c) { return cols[c]; }
        @Override public Class<?> getColumnClass(int c) { return c == 3 || c == 4 ? Double.class : Object.class; }

        @Override
        public Object getValueAt(int r, int c) {
            LeaderboardService.Entry e = rows.get(r);
            switch (c) {
                case 0: return "#" + e.rank;
                case 1: return e.fullName;
                case 2: return e.username;
                case 3: return e.netWorth;
                case 4: return e.returnPercent;
                case 5: return e.trades;
                default: return e.holdings;
            }
        }
    }
}
