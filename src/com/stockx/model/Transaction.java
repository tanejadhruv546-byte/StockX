package com.stockx.model;

import java.time.LocalDateTime;

/**
 * INTERFACE: a completed, immutable record of a trade.
 */
public interface Transaction {
    enum Type { BUY, SELL }

    String getId();

    Type getType();

    String getSymbol();

    int getQuantity();

    double getPrice();

    double getFee();

    LocalDateTime getTimestamp();

    /** Net cash impact: negative for buys, positive for sells. */
    double getNetAmount();

    /** One line for the CSV transaction log. */
    String toCsv(String username);
}
