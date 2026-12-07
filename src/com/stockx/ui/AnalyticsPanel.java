package com.stockx.ui;

import com.stockx.model.Holding;
import com.stockx.model.Investor;
import com.stockx.service.AppContext;
import com.stockx.service.PortfolioAnalytics;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;

/** PORTFOLIO ANALYTICS / MARKET ANALYTICS MODULE (UI). */
public class AnalyticsPanel extends JPanel implements Refreshable {
    private final AppContext ctx;
    private final Investor investor;
    private final PortfolioAnalytics analytics;

    private final JLabel netWorth = new JLabel();
    private final JLabel totalReturn = new JLabel();
    private final JLabel realized = new JLabel();
    private final JLabel unrealized = new JLabel();
    private final JLabel best = new JLabel();
    private final JLabel worst = new JLabel();
    private final JLabel fees = new JLabel();
    private final JLabel winRate = new JLabel();
    private final JLabel rank = new JLabel();
    private final JLabel marketMood = new JLabel();

    private final PieChartPanel byType = new PieChartPanel("Allocation by asset class");
    private final PieChartPanel bySector = new PieChartPanel("Allocation by sector");

    public AnalyticsPanel(AppContext ctx, Investor investor) {
        super(new BorderLayout(10, 10));
        this.ctx = ctx;
        this.investor = investor;
        this.analytics = new PortfolioAnalytics(investor, ctx.getMarket());
        setBackground(UI.BG);
        setBorder(new EmptyBorder(10, 10, 10, 10));

        JPanel tiles = new JPanel(new GridLayout(2, 5, 10, 10));
        tiles.setOpaque(false);
        tiles.add(UI.statTile("Net worth", netWorth));
        tiles.add(UI.statTile("Total return (vs ₹1L)", totalReturn));
        tiles.add(UI.statTile("Realized P&L", realized));
        tiles.add(UI.statTile("Unrealized P&L", unrealized));
        tiles.add(UI.statTile("Leaderboard rank", rank));
        tiles.add(UI.statTile("Best performer", best));
        tiles.add(UI.statTile("Worst performer", worst));
        tiles.add(UI.statTile("Fees paid", fees));
        tiles.add(UI.statTile("Win rate (profitable sells)", winRate));
        tiles.add(UI.statTile("Market mood (avg change)", marketMood));
        add(tiles, BorderLayout.NORTH);

        JPanel charts = new JPanel(new GridLayout(1, 2, 10, 10));
        charts.setOpaque(false);
        JPanel c1 = UI.card();
        c1.add(byType);
        JPanel c2 = UI.card();
        c2.add(bySector);
        charts.add(c1);
        charts.add(c2);
        add(charts, BorderLayout.CENTER);
        refresh();
    }

    @Override
    public void refresh() {
        netWorth.setText(UI.rupees(analytics.getNetWorth()));
        double ret = analytics.getOverallReturnPercent();
        totalReturn.setText(UI.pct(ret));
        totalReturn.setForeground(UI.colorFor(ret));
        double r = analytics.getRealizedPnL();
        realized.setText(UI.signedRupees(r));
        realized.setForeground(UI.colorFor(r));
        double u = analytics.getUnrealizedPnL();
        unrealized.setText(UI.signedRupees(u));
        unrealized.setForeground(UI.colorFor(u));

        Holding b = analytics.getBestPerformer();
        Holding w = analytics.getWorstPerformer();
        setPerformer(best, b);
        setPerformer(worst, w);

        fees.setText(UI.rupees(analytics.getTotalFeesPaid()));
        winRate.setText(String.format("%.0f%%  (%d trades)", analytics.getWinRatePercent(), analytics.getTradeCount()));
        int total = ctx.getAuth().getAllUsers().size();
        rank.setText("#" + ctx.getLeaderboard().getRankOf(investor.getUsername()) + " of " + total);
        double mood = ctx.getMarket().getMarketChangePercent();
        marketMood.setText((mood >= 0 ? "Bullish " : "Bearish ") + UI.pct(mood));
        marketMood.setForeground(UI.colorFor(mood));

        byType.setData(analytics.getAllocationByType());
        bySector.setData(analytics.getAllocationBySector());
    }

    private void setPerformer(JLabel l, Holding h) {
        if (h == null) {
            l.setText("—");
            l.setForeground(UI.MUTED);
        } else {
            double p = analytics.getHoldingPnLPercent(h);
            l.setText(h.getSymbol() + "  " + UI.pct(p));
            l.setForeground(UI.colorFor(p));
        }
    }
}
