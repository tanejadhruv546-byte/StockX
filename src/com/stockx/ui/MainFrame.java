package com.stockx.ui;

import com.stockx.model.Investor;
import com.stockx.model.MarketNews;
import com.stockx.service.AppContext;
import com.stockx.service.MarketSimulator;
import com.stockx.service.PortfolioAnalytics;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.util.ArrayList;
import java.util.List;

/** Main application window: header with wallet summary, tabs, news ticker. */
public class MainFrame extends JFrame implements MarketSimulator.MarketListener {
    private static final int TICK_MS = 1500;

    private final AppContext ctx;
    private final Investor investor;
    private final PortfolioAnalytics analytics;
    private final List<Refreshable> tabs = new ArrayList<>();
    private final JTabbedPane tabPane = new JTabbedPane();
    private final MarketPanel marketPanel;
    private final Timer timer;

    private final JLabel lblCash = UI.label("", UI.H2, Color.WHITE);
    private final JLabel lblNetWorth = UI.label("", UI.H2, Color.WHITE);
    private final JLabel lblPnl = UI.label("", UI.H2, Color.WHITE);
    private final JLabel lblMarket = UI.label("", UI.H2, Color.WHITE);
    private final JLabel ticker = UI.label("Market is open — news headlines will appear here.", UI.BODY, Color.WHITE);
    private final JToggleButton pauseBtn = new JToggleButton("Pause market");

    public MainFrame(AppContext ctx, Investor investor) {
        super("StockX — " + investor.getFullName());
        this.ctx = ctx;
        this.investor = investor;
        this.analytics = new PortfolioAnalytics(investor, ctx.getMarket());
        setSize(1280, 800);
        setMinimumSize(new Dimension(1050, 650));
        setLocationRelativeTo(null);
        setDefaultCloseOperation(DO_NOTHING_ON_CLOSE);
        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                shutdown();
                System.exit(0);
            }
        });

        getContentPane().setBackground(UI.BG);
        setLayout(new BorderLayout());
        add(buildHeader(), BorderLayout.NORTH);

        marketPanel = new MarketPanel(ctx, investor, this);
        addTab("📊 Market", marketPanel);
        addTab("💼 Portfolio", new PortfolioPanel(ctx, investor, this));
        addTab("📈 Analytics", new AnalyticsPanel(ctx, investor));
        addTab("⭐ Watchlist", new WatchlistPanel(ctx, investor, this));
        addTab("🧾 Transactions", new TransactionsPanel(ctx, investor));
        addTab("🏆 Leaderboard", new LeaderboardPanel(ctx, investor));
        addTab("📰 News", new NewsPanel(ctx));
        tabPane.setFont(UI.BODY.deriveFont(Font.BOLD));
        tabPane.addChangeListener(e -> refreshAll());
        add(tabPane, BorderLayout.CENTER);

        JPanel tickerBar = new JPanel(new BorderLayout());
        tickerBar.setBackground(UI.NAVY_LIGHT);
        tickerBar.setBorder(new EmptyBorder(6, 12, 6, 12));
        tickerBar.add(ticker, BorderLayout.CENTER);
        add(tickerBar, BorderLayout.SOUTH);

        ctx.getMarket().addListener(this);
        timer = new Timer(TICK_MS, e -> {
            ctx.getMarket().tick();
            ctx.runBots();
        });
        timer.start();
        refreshAll();
    }

    private void addTab(String title, JPanel panel) {
        tabPane.addTab(title, panel);
        tabs.add((Refreshable) panel);
    }

    private JPanel buildHeader() {
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(UI.NAVY);
        header.setBorder(new EmptyBorder(12, 18, 12, 18));

        JPanel left = new JPanel();
        left.setOpaque(false);
        left.setLayout(new BoxLayout(left, BoxLayout.Y_AXIS));
        left.add(UI.label("📈 StockX", UI.TITLE, Color.WHITE));
        left.add(UI.label("Hi, " + investor.getFullName() + "  (@" + investor.getUsername() + ")", UI.SMALL, new Color(0x93C5FD)));
        header.add(left, BorderLayout.WEST);

        JPanel stats = new JPanel(new FlowLayout(FlowLayout.CENTER, 26, 0));
        stats.setOpaque(false);
        stats.add(headerStat("Cash", lblCash));
        stats.add(headerStat("Net worth", lblNetWorth));
        stats.add(headerStat("Overall P&L", lblPnl));
        stats.add(headerStat("Market", lblMarket));
        header.add(stats, BorderLayout.CENTER);

        JPanel right = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        right.setOpaque(false);
        pauseBtn.setFocusPainted(false);
        pauseBtn.addActionListener(e -> {
            if (pauseBtn.isSelected()) { timer.stop(); pauseBtn.setText("Resume market"); }
            else { timer.start(); pauseBtn.setText("Pause market"); }
        });
        JButton logout = UI.button("Logout", UI.RED);
        logout.addActionListener(e -> {
            shutdown();
            dispose();
            new LoginFrame(ctx).setVisible(true);
        });
        right.add(pauseBtn);
        right.add(logout);
        header.add(right, BorderLayout.EAST);
        return header;
    }

    private JPanel headerStat(String caption, JLabel value) {
        JPanel p = new JPanel();
        p.setOpaque(false);
        p.setLayout(new BoxLayout(p, BoxLayout.Y_AXIS));
        p.add(UI.label(caption, UI.SMALL, new Color(0x93C5FD)));
        p.add(value);
        return p;
    }

    /** Refresh the header plus whichever tab is visible (cheap enough to call every tick). */
    public void refreshAll() {
        lblCash.setText(UI.rupees(investor.getCashBalance()));
        lblNetWorth.setText(UI.rupees(analytics.getNetWorth()));
        double ret = analytics.getNetWorth() - com.stockx.model.Wallet.INITIAL_BALANCE;
        lblPnl.setText(UI.signedRupees(ret) + " (" + UI.pct(analytics.getOverallReturnPercent()) + ")");
        lblPnl.setForeground(ret >= 0 ? new Color(0x6EE7B7) : new Color(0xFCA5A5));
        double mood = ctx.getMarket().getMarketChangePercent();
        lblMarket.setText(UI.pct(mood));
        lblMarket.setForeground(mood >= 0 ? new Color(0x6EE7B7) : new Color(0xFCA5A5));

        int idx = tabPane.getSelectedIndex();
        if (idx >= 0 && idx < tabs.size()) tabs.get(idx).refresh();
    }

    public void openInMarket(String symbol) {
        tabPane.setSelectedIndex(0);
        marketPanel.selectSymbol(symbol);
    }

    @Override
    public void onMarketUpdate() {
        refreshAll();
    }

    @Override
    public void onNews(MarketNews news) {
        ticker.setText((news.isPositive() ? "▲ " : "▼ ") + news.getTime().format(java.time.format.DateTimeFormatter.ofPattern("HH:mm:ss"))
                + "   " + news.getHeadline() + "   (" + UI.pct(news.getImpact() * 100) + ")");
        ticker.setForeground(news.isPositive() ? new Color(0x6EE7B7) : new Color(0xFCA5A5));
    }

    private void shutdown() {
        timer.stop();
        ctx.getMarket().removeListener(this);
        ctx.saveAll();
    }
}
