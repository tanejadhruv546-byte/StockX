package com.stockx.model;

/**
 * INTERFACE: anything that can be bought or sold on StockX.
 */
public interface Tradable {
    String getSymbol();

    String getName();

    double getCurrentPrice();

    /** Brokerage / fee charged for a trade of the given value. Each asset class decides its own. */
    double getTransactionFee(double tradeValue);

    /** Whether trading is currently allowed (e.g. not halted by a circuit breaker). */
    boolean isTradable();
}
