package com.stockx.service;

import com.stockx.exception.StockXException;
import com.stockx.model.Asset;
import com.stockx.model.Investor;
import com.stockx.model.TradeRecord;
import com.stockx.trading.BuyOrder;
import com.stockx.trading.SellOrder;
import com.stockx.trading.Trade;

/**
 * STOCK BUYING AND SELLING MODULE: builds orders and runs them,
 * then persists the result. The engine only knows the abstract {@link Trade}
 * type — BUY/SELL behaviour is resolved polymorphically.
 */
public class TradingEngine {
    private final MarketSimulator market;
    private final AuthService auth;
    private final DataStore store;

    public TradingEngine(MarketSimulator market, AuthService auth, DataStore store) {
        this.market = market;
        this.auth = auth;
        this.store = store;
    }

    public Trade prepareBuy(Investor investor, String symbol, int qty) {
        return new BuyOrder(investor, market.getAsset(symbol), qty);
    }

    public Trade prepareSell(Investor investor, String symbol, int qty) {
        return new SellOrder(investor, market.getAsset(symbol), qty);
    }

    public TradeRecord execute(Investor investor, Trade trade) throws StockXException {
        TradeRecord rec = trade.execute();
        store.appendTransaction(investor.getUsername(), rec);
        auth.save();
        store.savePrices(market.getAssets());
        return rec;
    }

    public TradeRecord buy(Investor investor, String symbol, int qty) throws StockXException {
        return execute(investor, prepareBuy(investor, symbol, qty));
    }

    public TradeRecord sell(Investor investor, String symbol, int qty) throws StockXException {
        return execute(investor, prepareSell(investor, symbol, qty));
    }

    /** Max units affordable right now, including fees. */
    public int maxAffordable(Investor investor, String symbol) {
        Asset a = market.getAsset(symbol);
        if (a == null || a.getCurrentPrice() <= 0) return 0;
        double price = a.getCurrentPrice();
        double cash = investor.getCashBalance();
        double budget = Math.min(cash, investor.getMaxOrderValue());
        int qty = (int) Math.floor(budget / price);
        while (qty > 0 && price * qty + a.getTransactionFee(price * qty) > cash) {
            qty--;
        }
        return qty;
    }
}
