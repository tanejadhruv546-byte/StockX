package com.stockx.model;

import com.stockx.exception.InsufficientBalanceException;
import com.stockx.exception.InsufficientHoldingsException;
import com.stockx.exception.InvalidTradeException;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;

/**
 * INHERITANCE: a regular trading user with a wallet, portfolio,
 * watchlist and transaction history.
 */
public class Investor extends User {
    private static final long serialVersionUID = 1L;

    private final Wallet wallet = new Wallet();
    private final Portfolio portfolio = new Portfolio();
    private final List<String> watchlist = new ArrayList<>();
    private final List<TradeRecord> transactions = new ArrayList<>();

    public Investor(String username, String fullName, String passwordHash) {
        super(username, fullName, passwordHash);
    }

    @Override
    public String getRole() {
        return "Investor";
    }

    @Override
    public double getMaxOrderValue() {
        return 50_000; // risk control: no single order above ₹50k
    }

    // ---- mutators used by the trading engine (com.stockx.trading) ----
    public void debit(double amount) throws InsufficientBalanceException, InvalidTradeException {
        wallet.withdraw(amount);
    }

    public void credit(double amount) throws InvalidTradeException {
        wallet.deposit(amount);
    }

    public void addUnits(String symbol, int qty, double price) {
        portfolio.addUnits(symbol, qty, price);
    }

    public void removeUnits(String symbol, int qty) throws InsufficientHoldingsException {
        portfolio.removeUnits(symbol, qty);
    }

    public void record(TradeRecord tx) {
        transactions.add(tx);
    }

    // ---- watchlist ----
    public boolean addToWatchlist(String symbol) {
        if (watchlist.contains(symbol)) return false;
        watchlist.add(symbol);
        return true;
    }

    public boolean removeFromWatchlist(String symbol) {
        return watchlist.remove(symbol);
    }

    // ---- read-only views ----
    public double getCashBalance() { return wallet.getBalance(); }
    public Wallet getWallet() { return wallet; }
    public Portfolio getPortfolio() { return portfolio; }
    public List<String> getWatchlist() { return Collections.unmodifiableList(watchlist); }
    public List<TradeRecord> getTransactions() { return Collections.unmodifiableList(transactions); }

    /** Current market value of all holdings. */
    public double getHoldingsValue(Map<String, Double> prices) {
        double total = 0;
        for (Holding h : portfolio.getHoldings()) {
            Double p = prices.get(h.getSymbol());
            total += h.getQuantity() * (p == null ? h.getAvgBuyPrice() : p);
        }
        return total;
    }

    /** Cash + holdings, the number the leaderboard ranks on. */
    public double getNetWorth(Map<String, Double> prices) {
        return getCashBalance() + getHoldingsValue(prices);
    }

    public double getTotalReturnPercent(Map<String, Double> prices) {
        return (getNetWorth(prices) - Wallet.INITIAL_BALANCE) / Wallet.INITIAL_BALANCE * 100.0;
    }
}
