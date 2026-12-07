package com.stockx.model;

/**
 * INHERITANCE: an equity share of a single company.
 * Fee = 0.10% brokerage + flat ₹10 (capped at ₹20 minimum structure kept simple).
 */
public class Stock extends Asset {
    private final double dividendYield;

    public Stock(String symbol, String name, String sector, double price, double volatility, double dividendYield) {
        super(symbol, name, sector, price, volatility);
        this.dividendYield = dividendYield;
    }

    public double getDividendYield() {
        return dividendYield;
    }

    @Override
    public String getAssetType() {
        return "Stock";
    }

    @Override
    public double getTransactionFee(double tradeValue) {
        return Math.round((tradeValue * 0.001 + 10) * 100.0) / 100.0;
    }
}
