package com.stockx.exception;

/** Thrown when a user tries to spend more virtual cash than the wallet holds. */
public class InsufficientBalanceException extends StockXException {
    private final double required;
    private final double available;

    public InsufficientBalanceException(double required, double available) {
        super(String.format("Insufficient balance: need ₹%,.2f but only ₹%,.2f available.", required, available));
        this.required = required;
        this.available = available;
    }

    public double getRequired() { return required; }
    public double getAvailable() { return available; }
}
