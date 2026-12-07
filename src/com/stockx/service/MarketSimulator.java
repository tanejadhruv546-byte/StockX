package com.stockx.service;

import com.stockx.model.*;

import java.util.*;
import java.util.concurrent.CopyOnWriteArrayList;

/**
 * STOCK MARKET SIMULATION MODULE.
 * Holds every listed asset and moves prices on each tick. All instruments are fictional.
 * Call {@link #tick()} from a single thread (the UI uses a Swing Timer on the EDT).
 */
public class MarketSimulator {
    public interface MarketListener {
        void onMarketUpdate();

        default void onNews(MarketNews news) { }
    }

    private final Map<String, Asset> assets = new LinkedHashMap<>();
    private final List<MarketNews> newsFeed = new ArrayList<>();
    private final List<MarketListener> listeners = new CopyOnWriteArrayList<>();
    private final Random rnd = new Random();
    private final NewsGenerator newsGenerator = new NewsGenerator(rnd);
    private long tickCount;

    public MarketSimulator() {
        // ---- Stocks: symbol, name, sector, price, volatility, dividend yield ----
        add(new Stock("ARYM", "Arya Motors", "Automobile", 842.50, 0.006, 1.2));
        add(new Stock("BINF", "Bharat Infotech", "IT", 1540.00, 0.005, 2.1));
        add(new Stock("GNGB", "Ganga Bank", "Banking", 612.30, 0.005, 1.5));
        add(new Stock("HMPH", "Himalaya Pharma", "Pharma", 1120.75, 0.006, 0.9));
        add(new Stock("INDE", "Indus Energy", "Energy", 2310.00, 0.007, 3.0));
        add(new Stock("KVFD", "Kaveri Foods", "FMCG", 455.20, 0.004, 1.8));
        add(new Stock("LTTC", "Lotus Telecom", "Telecom", 278.90, 0.008, 0.5));
        add(new Stock("NVST", "Nova Steel", "Metals", 156.40, 0.009, 2.4));
        add(new Stock("SHCM", "Sahyadri Cement", "Infrastructure", 980.00, 0.006, 1.1));
        add(new Stock("VAYU", "Vayu Airlines", "Aviation", 98.60, 0.012, 0.0));
        add(new Stock("QNTM", "Quantum AI Labs", "IT", 3420.00, 0.011, 0.0));
        add(new Stock("SURY", "Surya Solar", "Energy", 64.25, 0.013, 0.0));
        // ---- ETFs ----
        add(new ETF("SX50", "StockX 50 ETF", 245.00, 0.003, 0.05, "ARYM", "BINF", "GNGB", "INDE", "KVFD"));
        add(new ETF("BNKX", "StockX Bank ETF", 512.00, 0.004, 0.15, "GNGB"));
        add(new ETF("TECX", "StockX Tech ETF", 389.00, 0.005, 0.20, "BINF", "QNTM", "LTTC"));
        // ---- Commodities ----
        add(new Commodity("GOLD", "Gold (1 g)", 7250.00, 0.003, "gram"));
        add(new Commodity("SILV", "Silver (10 g)", 905.00, 0.005, "10 grams"));

        for (Asset a : assets.values()) a.seedHistory(rnd, 60);
    }

    private void add(Asset a) {
        assets.put(a.getSymbol(), a);
    }

    /** Restore prices saved from the previous session so P&L stays meaningful. */
    public void restorePrices(Map<String, Double> saved) {
        for (Map.Entry<String, Double> e : saved.entrySet()) {
            Asset a = assets.get(e.getKey());
            if (a != null) {
                a.restorePrice(e.getValue());
                a.seedHistory(rnd, 60);
            }
        }
    }

    public void tick() {
        tickCount++;
        double marketDrift = rnd.nextGaussian() * 0.001; // shared market mood
        for (Asset a : assets.values()) a.tick(rnd, marketDrift);

        // a news story roughly every 8 ticks
        if (rnd.nextDouble() < 0.12) publish(newsGenerator.generate(getAssets()));

        for (MarketListener l : listeners) l.onMarketUpdate();
    }

    private void publish(MarketNews news) {
        for (Asset a : assets.values()) {
            if (news.getTarget().equals("MARKET")
                    || news.getTarget().equals(a.getSymbol())
                    || news.getTarget().equals(a.getSector())) {
                a.applyNewsImpact(news.getImpact());
            }
        }
        newsFeed.add(0, news);
        if (newsFeed.size() > 100) newsFeed.remove(newsFeed.size() - 1);
        for (MarketListener l : listeners) l.onNews(news);
    }

    public void addListener(MarketListener l) { listeners.add(l); }
    public void removeListener(MarketListener l) { listeners.remove(l); }

    public Asset getAsset(String symbol) { return assets.get(symbol); }
    public List<Asset> getAssets() { return new ArrayList<>(assets.values()); }
    public List<MarketNews> getNewsFeed() { return Collections.unmodifiableList(newsFeed); }
    public long getTickCount() { return tickCount; }

    /** Snapshot of symbol → price, used for valuations and the leaderboard. */
    public Map<String, Double> getPriceMap() {
        Map<String, Double> m = new HashMap<>();
        for (Asset a : assets.values()) m.put(a.getSymbol(), a.getCurrentPrice());
        return m;
    }

    /** Simple equal-weighted index of all stocks, for the header ticker. */
    public double getMarketChangePercent() {
        double sum = 0;
        int n = 0;
        for (Asset a : assets.values()) {
            sum += a.getChangePercent();
            n++;
        }
        return n == 0 ? 0 : sum / n;
    }

    /** Used for demo seeding. */
    Random random() { return rnd; }
}
