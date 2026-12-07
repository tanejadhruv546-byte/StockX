package com.stockx.model;

import com.stockx.exception.InsufficientHoldingsException;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * COLLECTIONS: a HashMap from symbol to Holding gives O(1) lookups.
 */
public class Portfolio implements Serializable {
    private static final long serialVersionUID = 1L;

    private final Map<String, Holding> holdings = new HashMap<>();

    void addUnits(String symbol, int qty, double price) {
        holdings.computeIfAbsent(symbol, Holding::new).add(qty, price);
    }

    void removeUnits(String symbol, int qty) throws InsufficientHoldingsException {
        Holding h = holdings.get(symbol);
        int owned = h == null ? 0 : h.getQuantity();
        if (qty > owned) throw new InsufficientHoldingsException(symbol, qty, owned);
        h.remove(qty);
        if (h.getQuantity() == 0) holdings.remove(symbol);
    }

    public Holding getHolding(String symbol) {
        return holdings.get(symbol);
    }

    public int getQuantity(String symbol) {
        Holding h = holdings.get(symbol);
        return h == null ? 0 : h.getQuantity();
    }

    public List<Holding> getHoldings() {
        return new ArrayList<>(holdings.values());
    }

    public boolean isEmpty() {
        return holdings.isEmpty();
    }
}
