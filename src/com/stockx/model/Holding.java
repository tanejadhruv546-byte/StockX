package com.stockx.model;

import java.io.Serializable;

/** A position in one asset: how many units and at what average cost. */
public class Holding implements Serializable {
    private static final long serialVersionUID = 1L;

    private final String symbol;
    private int quantity;
    private double avgBuyPrice;

    public Holding(String symbol) {
        this.symbol = symbol;
    }

    void add(int qty, double price) {
        double totalCost = avgBuyPrice * quantity + price * qty;
        quantity += qty;
        avgBuyPrice = totalCost / quantity;
    }

    void remove(int qty) {
        quantity -= qty;
        if (quantity == 0) avgBuyPrice = 0;
    }

    public String getSymbol() { return symbol; }
    public int getQuantity() { return quantity; }
    public double getAvgBuyPrice() { return avgBuyPrice; }
    public double getInvestedValue() { return avgBuyPrice * quantity; }

    public double getCurrentValue(double marketPrice) { return marketPrice * quantity; }
    public double getProfitLoss(double marketPrice) { return getCurrentValue(marketPrice) - getInvestedValue(); }

    public double getProfitLossPercent(double marketPrice) {
        double inv = getInvestedValue();
        return inv == 0 ? 0 : getProfitLoss(marketPrice) / inv * 100.0;
    }
}
