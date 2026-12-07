package com.stockx.service;

import com.stockx.model.Asset;
import com.stockx.model.Holding;
import com.stockx.model.Investor;
import com.stockx.model.TradeRecord;
import com.stockx.model.Transaction;
import com.stockx.model.Wallet;

import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * PROFIT AND LOSS CALCULATION + MARKET ANALYTICS MODULE.
 * Pure calculations over an investor's state and current prices.
 */
public class PortfolioAnalytics {
    private final Investor investor;
    private final MarketSimulator market;

    public PortfolioAnalytics(Investor investor, MarketSimulator market) {
        this.investor = investor;
        this.market = market;
    }

    private double priceOf(Holding h) {
        Asset a = market.getAsset(h.getSymbol());
        return a == null ? h.getAvgBuyPrice() : a.getCurrentPrice();
    }

    public double getTotalInvested() {
        double sum = 0;
        for (Holding h : investor.getPortfolio().getHoldings()) sum += h.getInvestedValue();
        return sum;
    }

    public double getCurrentValue() {
        double sum = 0;
        for (Holding h : investor.getPortfolio().getHoldings()) sum += h.getCurrentValue(priceOf(h));
        return sum;
    }

    public double getUnrealizedPnL() {
        return getCurrentValue() - getTotalInvested();
    }

    public double getUnrealizedPnLPercent() {
        double inv = getTotalInvested();
        return inv == 0 ? 0 : getUnrealizedPnL() / inv * 100.0;
    }

    public double getRealizedPnL() {
        double sum = 0;
        for (TradeRecord t : investor.getTransactions())
            if (t.getType() == Transaction.Type.SELL) sum += t.getRealizedPnL();
        return sum;
    }

    public double getTotalFeesPaid() {
        double sum = 0;
        for (TradeRecord t : investor.getTransactions()) sum += t.getFee();
        return sum;
    }

    public double getNetWorth() {
        return investor.getCashBalance() + getCurrentValue();
    }

    public double getOverallReturnPercent() {
        return (getNetWorth() - Wallet.INITIAL_BALANCE) / Wallet.INITIAL_BALANCE * 100.0;
    }

    public Holding getBestPerformer() {
        return investor.getPortfolio().getHoldings().stream()
                .max(Comparator.comparingDouble(h -> h.getProfitLossPercent(priceOf(h))))
                .orElse(null);
    }

    public Holding getWorstPerformer() {
        return investor.getPortfolio().getHoldings().stream()
                .min(Comparator.comparingDouble(h -> h.getProfitLossPercent(priceOf(h))))
                .orElse(null);
    }

    public double getHoldingPnLPercent(Holding h) {
        return h.getProfitLossPercent(priceOf(h));
    }

    /** Current value per asset class (Stock / ETF / Commodity) for the allocation chart. */
    public Map<String, Double> getAllocationByType() {
        Map<String, Double> m = new LinkedHashMap<>();
        for (Holding h : investor.getPortfolio().getHoldings()) {
            Asset a = market.getAsset(h.getSymbol());
            String type = a == null ? "Other" : a.getAssetType();
            m.merge(type, h.getCurrentValue(priceOf(h)), Double::sum);
        }
        if (investor.getCashBalance() > 0) m.put("Cash", investor.getCashBalance());
        return m;
    }

    /** Current value per sector for the allocation chart. */
    public Map<String, Double> getAllocationBySector() {
        Map<String, Double> m = new LinkedHashMap<>();
        for (Holding h : investor.getPortfolio().getHoldings()) {
            Asset a = market.getAsset(h.getSymbol());
            String sector = a == null ? "Other" : a.getSector();
            m.merge(sector, h.getCurrentValue(priceOf(h)), Double::sum);
        }
        return m;
    }

    public int getTradeCount() {
        return investor.getTransactions().size();
    }

    public double getWinRatePercent() {
        List<TradeRecord> txs = investor.getTransactions();
        long sells = txs.stream().filter(t -> t.getType() == Transaction.Type.SELL).count();
        if (sells == 0) return 0;
        long wins = txs.stream().filter(t -> t.getType() == Transaction.Type.SELL && t.getRealizedPnL() > 0).count();
        return wins * 100.0 / sells;
    }
}
