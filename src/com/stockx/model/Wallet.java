package com.stockx.model;

import com.stockx.exception.InsufficientBalanceException;
import com.stockx.exception.InvalidTradeException;

import java.io.Serializable;

/**
 * ENCAPSULATION: the balance is private and can only change through
 * validated deposit/withdraw operations.
 */
public class Wallet implements Serializable {
    private static final long serialVersionUID = 1L;
    public static final double INITIAL_BALANCE = 100_000.0;

    private double balance;

    public Wallet() {
        this.balance = INITIAL_BALANCE;
    }

    public double getBalance() {
        return balance;
    }

    void deposit(double amount) throws InvalidTradeException {
        if (amount <= 0) throw new InvalidTradeException("Deposit amount must be positive.");
        balance = round2(balance + amount);
    }

    void withdraw(double amount) throws InsufficientBalanceException, InvalidTradeException {
        if (amount <= 0) throw new InvalidTradeException("Withdrawal amount must be positive.");
        if (amount > balance + 1e-9) throw new InsufficientBalanceException(amount, balance);
        balance = round2(balance - amount);
    }

    public boolean canAfford(double amount) {
        return amount <= balance + 1e-9;
    }

    private static double round2(double v) {
        return Math.round(v * 100.0) / 100.0;
    }
}
