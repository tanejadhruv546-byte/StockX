package com.stockx.exception;

/** Thrown for malformed trades: zero/negative quantity, unknown symbol, halted asset, etc. */
public class InvalidTradeException extends StockXException {
    public InvalidTradeException(String message) {
        super(message);
    }
}
