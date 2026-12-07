package com.stockx.model;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Random;

/**
 * ABSTRACTION + ENCAPSULATION: common state/behaviour of every market instrument.
 * Concrete asset classes (Stock, ETF, Commodity) decide their fee structure,
 * volatility profile and type label.
 */
public abstract class Asset implements Tradable {
    public static final int MAX_CANDLES = 120;
    public static final int TICKS_PER_CANDLE = 5;
    /** Circuit breaker: trading halts if price moves more than this from day-open. */
    public static final double CIRCUIT_LIMIT = 0.20;

    private final String symbol;
    private final String name;
    private final String sector;
    private final double volatility;      // std-dev of per-tick % move
    private double currentPrice;
    private double previousClose;         // reference for "day change"
    private double sentiment;             // news-driven drift, decays every tick
    private boolean halted;
    private int ticksInCandle;
    private final List<Candle> history = new ArrayList<>();

    protected Asset(String symbol, String name, String sector, double price, double volatility) {
        this.symbol = symbol;
        this.name = name;
        this.sector = sector;
        this.currentPrice = price;
        this.previousClose = price;
        this.volatility = volatility;
    }

    // ---------- abstract hooks for subclasses (polymorphism) ----------
    public abstract String getAssetType();

    @Override
    public abstract double getTransactionFee(double tradeValue);

    // ---------- simulation ----------

    /** Generates some fake history so charts are not empty on first launch. */
    public void seedHistory(Random rnd, int candles) {
        history.clear();
        double p = currentPrice;
        // walk backwards then reverse so the series ends at the current price
        List<Candle> tmp = new ArrayList<>();
        for (int i = 0; i < candles; i++) {
            double close = p;
            double open = close / (1 + rnd.nextGaussian() * volatility * 2);
            double high = Math.max(open, close) * (1 + Math.abs(rnd.nextGaussian()) * volatility);
            double low = Math.min(open, close) * (1 - Math.abs(rnd.nextGaussian()) * volatility);
            tmp.add(new Candle(open, high, low, close));
            p = open;
        }
        Collections.reverse(tmp);
        history.addAll(tmp);
        previousClose = currentPrice; // day change is measured from session open
        ticksInCandle = TICKS_PER_CANDLE; // next tick starts a new candle
    }

    /** One simulated price movement: random walk + news sentiment. */
    public void tick(Random rnd, double marketDrift) {
        if (halted) {
            // a halted asset slowly reopens
            if (rnd.nextDouble() < 0.1) halted = false;
            return;
        }
        double pct = rnd.nextGaussian() * volatility * 0.6 + marketDrift + sentiment;
        double newPrice = Math.max(1.0, currentPrice * (1 + pct));
        sentiment *= 0.85; // news impact fades
        if (Math.abs(newPrice - previousClose) / previousClose > CIRCUIT_LIMIT) {
            halted = true;
            newPrice = previousClose * (1 + Math.signum(newPrice - previousClose) * CIRCUIT_LIMIT);
        }
        currentPrice = round2(newPrice);

        if (ticksInCandle >= TICKS_PER_CANDLE || history.isEmpty()) {
            double open = history.isEmpty() ? currentPrice : history.get(history.size() - 1).getClose();
            Candle c = new Candle(open);
            c.update(currentPrice);
            history.add(c);
            if (history.size() > MAX_CANDLES) history.remove(0);
            ticksInCandle = 1;
        } else {
            history.get(history.size() - 1).update(currentPrice);
            ticksInCandle++;
        }
    }

    /** Market news nudges the asset (e.g. +0.02 = +2% bias spread over the next few ticks). */
    public void applyNewsImpact(double impact) {
        this.sentiment += impact * 0.15; // fades by 15%/tick, so total effect ≈ impact
    }

    /** Used when restoring the last saved price from disk. */
    public void restorePrice(double price) {
        if (price > 0) {
            this.currentPrice = price;
        }
    }

    private static double round2(double v) {
        return Math.round(v * 100.0) / 100.0;
    }

    // ---------- getters (encapsulation: no public setters for price) ----------
    @Override public String getSymbol() { return symbol; }
    @Override public String getName() { return name; }
    @Override public double getCurrentPrice() { return currentPrice; }
    @Override public boolean isTradable() { return !halted; }

    public String getSector() { return sector; }
    public double getVolatility() { return volatility; }
    public double getPreviousClose() { return previousClose; }
    public double getChange() { return currentPrice - previousClose; }
    public double getChangePercent() { return previousClose == 0 ? 0 : getChange() / previousClose * 100.0; }
    public List<Candle> getHistory() { return Collections.unmodifiableList(history); }

    @Override
    public String toString() {
        return symbol + " - " + name;
    }
}
