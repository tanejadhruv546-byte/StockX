package com.stockx.service;

import com.stockx.model.Asset;
import com.stockx.model.MarketNews;

import java.util.List;
import java.util.Random;

/**
 * MARKET NEWS SIMULATION: produces fictional headlines that move prices.
 */
public class NewsGenerator {
    private static final String[] POSITIVE_COMPANY = {
            "%s reports record quarterly profit, beats estimates",
            "%s wins a major government contract",
            "Analysts upgrade %s to 'Strong Buy'",
            "%s announces share buyback programme",
            "%s launches flagship product to strong demand"
    };
    private static final String[] NEGATIVE_COMPANY = {
            "%s misses earnings estimates, margins shrink",
            "Regulator opens inquiry into %s",
            "%s CEO resigns unexpectedly",
            "Analysts downgrade %s on weak guidance",
            "Fire at %s plant disrupts production"
    };
    private static final String[] POSITIVE_SECTOR = {
            "Government announces incentives for the %s sector",
            "Strong global demand lifts %s stocks",
            "Foreign investors pour money into %s"
    };
    private static final String[] NEGATIVE_SECTOR = {
            "New tax on %s companies spooks investors",
            "Slowdown fears weigh on %s stocks",
            "Supply chain issues hit the %s sector"
    };
    private static final String[] POSITIVE_MARKET = {
            "Central bank cuts interest rates — markets rally",
            "GDP growth beats expectations",
            "Inflation cools more than expected"
    };
    private static final String[] NEGATIVE_MARKET = {
            "Central bank hikes interest rates unexpectedly",
            "Global sell-off drags markets lower",
            "Crude oil spikes on geopolitical tension"
    };

    private final Random rnd;

    public NewsGenerator(Random rnd) {
        this.rnd = rnd;
    }

    public MarketNews generate(List<Asset> assets) {
        boolean positive = rnd.nextBoolean();
        double magnitude = 0.01 + rnd.nextDouble() * 0.04; // 1%–5%
        double impact = positive ? magnitude : -magnitude;
        double roll = rnd.nextDouble();
        // company & sector headlines only make sense for stocks; ETFs/commodities move with the market
        List<Asset> stocks = new java.util.ArrayList<>();
        for (Asset x : assets) if (x instanceof com.stockx.model.Stock) stocks.add(x);

        if (roll < 0.6) { // company specific
            Asset a = stocks.get(rnd.nextInt(stocks.size()));
            String tpl = pick(positive ? POSITIVE_COMPANY : NEGATIVE_COMPANY);
            return new MarketNews(String.format(tpl, a.getName()), a.getSymbol(), impact);
        } else if (roll < 0.85) { // sector
            Asset a = stocks.get(rnd.nextInt(stocks.size()));
            String tpl = pick(positive ? POSITIVE_SECTOR : NEGATIVE_SECTOR);
            return new MarketNews(String.format(tpl, a.getSector()), a.getSector(), impact * 0.7);
        } else { // whole market
            String tpl = pick(positive ? POSITIVE_MARKET : NEGATIVE_MARKET);
            return new MarketNews(tpl, "MARKET", impact * 0.5);
        }
    }

    private String pick(String[] arr) {
        return arr[rnd.nextInt(arr.length)];
    }
}
