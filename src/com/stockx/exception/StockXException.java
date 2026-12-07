package com.stockx.exception;

/**
 * Base checked exception for all business-rule violations in StockX.
 */
public class StockXException extends Exception {
    public StockXException(String message) {
        super(message);
    }
}
