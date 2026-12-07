package com.stockx.model;

/**
 * INHERITANCE: a commodity contract (gold, silver, crude...).
 * Fee = flat ₹25 per trade regardless of size.
 */
public class Commodity extends Asset {
    private final String unit;

    public Commodity(String symbol, String name, double price, double volatility, String unit) {
        super(symbol, name, "Commodity", price, volatility);
        this.unit = unit;
    }

    public String getUnit() {
        return unit;
    }

    @Override
    public String getAssetType() {
        return "Commodity";
    }

    @Override
    public double getTransactionFee(double tradeValue) {
        return 25.0;
    }
}
