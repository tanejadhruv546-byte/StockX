package com.stockx.model;

import java.time.LocalDateTime;

/** A piece of fictional market news and its price impact. */
public class MarketNews {
    private final String headline;
    private final String target;      // symbol, sector or "MARKET"
    private final double impact;      // e.g. +0.03 = +3%
    private final LocalDateTime time = LocalDateTime.now();

    public MarketNews(String headline, String target, double impact) {
        this.headline = headline;
        this.target = target;
        this.impact = impact;
    }

    public String getHeadline() { return headline; }
    public String getTarget() { return target; }
    public double getImpact() { return impact; }
    public LocalDateTime getTime() { return time; }
    public boolean isPositive() { return impact >= 0; }
}
