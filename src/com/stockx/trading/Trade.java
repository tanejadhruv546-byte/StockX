package com.stockx.trading;

import com.stockx.exception.InvalidTradeException;
import com.stockx.exception.StockXException;
import com.stockx.model.Asset;
import com.stockx.model.Investor;
import com.stockx.model.TradeRecord;

/**
 * ABSTRACTION (Template Method pattern): every trade goes through the same
 * validate -> execute pipeline, but BUY and SELL implement the steps differently.
 */
public abstract class Trade {
    protected final Investor investor;
    protected final Asset asset;
    protected final int quantity;
    protected final double price;

    protected Trade(Investor investor, Asset asset, int quantity) {
        this.investor = investor;
        this.asset = asset;
        this.quantity = quantity;
        this.price = asset == null ? 0 : asset.getCurrentPrice();
    }

    /** Final so the order of checks can never be skipped by a subclass. */
    public final TradeRecord execute() throws StockXException {
        validateCommon();
        validate();
        return perform();
    }

    private void validateCommon() throws InvalidTradeException {
        if (asset == null) throw new InvalidTradeException("Unknown symbol.");
        if (quantity <= 0) throw new InvalidTradeException("Quantity must be at least 1.");
        if (!asset.isTradable())
            throw new InvalidTradeException(asset.getSymbol() + " is halted by the circuit breaker. Try again shortly.");
        if (getGrossValue() > investor.getMaxOrderValue())
            throw new InvalidTradeException(String.format("Order value ₹%,.2f exceeds the per-order limit of ₹%,.0f.",
                    getGrossValue(), investor.getMaxOrderValue()));
    }

    protected abstract void validate() throws StockXException;

    protected abstract TradeRecord perform() throws StockXException;

    public abstract String describe();

    public double getGrossValue() {
        return price * quantity;
    }

    public double getFee() {
        return asset.getTransactionFee(getGrossValue());
    }
}
