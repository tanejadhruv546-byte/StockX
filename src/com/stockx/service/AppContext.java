package com.stockx.service;

import com.stockx.exception.StockXException;
import com.stockx.model.Asset;
import com.stockx.model.Investor;

import java.util.List;
import java.util.Random;

/**
 * Wires all services together (simple dependency container) and seeds demo
 * competitors on first launch so the leaderboard has someone to beat.
 */
public class AppContext {
    private final DataStore store;
    private final MarketSimulator market;
    private final AuthService auth;
    private final TradingEngine engine;
    private final LeaderboardService leaderboard;

    public AppContext(String dataDir) {
        store = new DataStore(dataDir);
        market = new MarketSimulator();
        market.restorePrices(store.loadPrices());
        auth = new AuthService(store);
        engine = new TradingEngine(market, auth, store);
        leaderboard = new LeaderboardService(auth, market);
        if (!auth.hasUsers()) seedDemoUsers();
    }

    private void seedDemoUsers() {
        String[][] demo = {
                {"demo", "Demo Trader"},
                {"aarav_bot", "Aarav (Bot)"},
                {"diya_bot", "Diya (Bot)"},
                {"kabir_bot", "Kabir (Bot)"}
        };
        Random rnd = market.random();
        List<Asset> assets = market.getAssets();
        for (String[] d : demo) {
            Investor inv = auth.createIfAbsent(d[0], d[1], "demo123");
            if (d[0].equals("demo")) continue; // leave the demo account clean
            for (int i = 0; i < 4; i++) {
                Asset a = assets.get(rnd.nextInt(assets.size()));
                int qty = Math.max(1, (int) (8000 / a.getCurrentPrice()));
                try {
                    engine.buy(inv, a.getSymbol(), qty);
                } catch (StockXException ignored) {
                    // a random pick may be unaffordable — just skip it
                }
            }
        }
        auth.save();
    }

    /**
     * TRADING COMPETITION: bot competitors occasionally trade so the
     * leaderboard keeps moving. Called once per market tick.
     */
    public void runBots() {
        Random rnd = market.random();
        List<Asset> assets = market.getAssets();
        for (Investor bot : auth.getAllUsers()) {
            if (!bot.getUsername().endsWith("_bot") || rnd.nextDouble() > 0.03) continue;
            try {
                List<com.stockx.model.Holding> held = bot.getPortfolio().getHoldings();
                if (!held.isEmpty() && rnd.nextBoolean()) {
                    com.stockx.model.Holding h = held.get(rnd.nextInt(held.size()));
                    Asset a = market.getAsset(h.getSymbol());
                    // take profit when up, cut losses when down a lot
                    if (a != null && (a.getCurrentPrice() > h.getAvgBuyPrice() * 1.02
                            || a.getCurrentPrice() < h.getAvgBuyPrice() * 0.95)) {
                        engine.sell(bot, h.getSymbol(), Math.max(1, h.getQuantity() / 2));
                    }
                } else {
                    Asset a = assets.get(rnd.nextInt(assets.size()));
                    int qty = (int) Math.min(engine.maxAffordable(bot, a.getSymbol()), 6000 / a.getCurrentPrice());
                    if (qty > 0) engine.buy(bot, a.getSymbol(), qty);
                }
            } catch (StockXException ignored) {
                // bots silently skip invalid trades (halted asset, etc.)
            }
        }
    }

    /** Persist everything — called on logout and window close. */
    public void saveAll() {
        auth.save();
        store.savePrices(market.getAssets());
    }

    public DataStore getStore() { return store; }
    public MarketSimulator getMarket() { return market; }
    public AuthService getAuth() { return auth; }
    public TradingEngine getEngine() { return engine; }
    public LeaderboardService getLeaderboard() { return leaderboard; }
}
