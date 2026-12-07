package com.stockx.model;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.UUID;

/** Concrete, serializable implementation of {@link Transaction}. */
public class TradeRecord implements Transaction, Serializable {
    private static final long serialVersionUID = 1L;
    public static final DateTimeFormatter FMT = DateTimeFormatter.ofPattern("dd-MM-yyyy HH:mm:ss");

    private final String id;
    private final Type type;
    private final String symbol;
    private final int quantity;
    private final double price;
    private final double fee;
    private final double realizedPnL; // only meaningful for SELL
    private final LocalDateTime timestamp;

    public TradeRecord(Type type, String symbol, int quantity, double price, double fee, double realizedPnL) {
        this.id = UUID.randomUUID().toString().substring(0, 8).toUpperCase();
        this.type = type;
        this.symbol = symbol;
        this.quantity = quantity;
        this.price = price;
        this.fee = fee;
        this.realizedPnL = realizedPnL;
        this.timestamp = LocalDateTime.now();
    }

    @Override public String getId() { return id; }
    @Override public Type getType() { return type; }
    @Override public String getSymbol() { return symbol; }
    @Override public int getQuantity() { return quantity; }
    @Override public double getPrice() { return price; }
    @Override public double getFee() { return fee; }
    @Override public LocalDateTime getTimestamp() { return timestamp; }
    public double getRealizedPnL() { return realizedPnL; }
    public double getGrossValue() { return price * quantity; }

    @Override
    public double getNetAmount() {
        return type == Type.BUY ? -(getGrossValue() + fee) : getGrossValue() - fee;
    }

    @Override
    public String toCsv(String username) {
        return String.join(",", id, username, timestamp.format(FMT), type.name(), symbol,
                String.valueOf(quantity), String.format("%.2f", price), String.format("%.2f", fee),
                String.format("%.2f", getNetAmount()));
    }
}
