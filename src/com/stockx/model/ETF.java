package com.stockx.model;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

/**
 * INHERITANCE: an Exchange Traded Fund that tracks a basket of assets.
 * Lower volatility and a cheaper fee (0.05%, no flat charge).
 */
public class ETF extends Asset {
    private final List<String> underlying;
    private final double expenseRatio;

    public ETF(String symbol, String name, double price, double volatility, double expenseRatio, String... underlying) {
        super(symbol, name, "Index Fund", price, volatility);
        this.expenseRatio = expenseRatio;
        this.underlying = Arrays.asList(underlying);
    }

    public List<String> getUnderlying() {
        return Collections.unmodifiableList(underlying);
    }

    public double getExpenseRatio() {
        return expenseRatio;
    }

    @Override
    public String getAssetType() {
        return "ETF";
    }

    @Override
    public double getTransactionFee(double tradeValue) {
        return Math.round(tradeValue * 0.0005 * 100.0) / 100.0;
    }
}
