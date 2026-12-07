package com.stockx.model;

/** One OHLC bar used by the line and candlestick charts. */
public class Candle {
    private final double open;
    private double high;
    private double low;
    private double close;

    public Candle(double open) {
        this.open = open;
        this.high = open;
        this.low = open;
        this.close = open;
    }

    public Candle(double open, double high, double low, double close) {
        this.open = open;
        this.high = high;
        this.low = low;
        this.close = close;
    }

    /** Feed a new price tick into this (still open) candle. */
    void update(double price) {
        close = price;
        if (price > high) high = price;
        if (price < low) low = price;
    }

    public double getOpen() { return open; }
    public double getHigh() { return high; }
    public double getLow() { return low; }
    public double getClose() { return close; }
    public boolean isBullish() { return close >= open; }
}
