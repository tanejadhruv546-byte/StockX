package com.stockx.exception;

/** Thrown when a user tries to sell more units than they own. */
public class InsufficientHoldingsException extends StockXException {
    public InsufficientHoldingsException(String symbol, int requested, int owned) {
        super(String.format("Cannot sell %d units of %s: you own only %d.", requested, symbol, owned));
    }
}
