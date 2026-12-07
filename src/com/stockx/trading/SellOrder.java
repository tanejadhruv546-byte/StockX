package com.stockx.trading;

import com.stockx.exception.InsufficientHoldingsException;
import com.stockx.exception.StockXException;
import com.stockx.model.Asset;
import com.stockx.model.Holding;
import com.stockx.model.Investor;
import com.stockx.model.TradeRecord;
import com.stockx.model.Transaction;

/** POLYMORPHISM: selling removes units, credits cash (price - fee) and books realized P&L. */
public class SellOrder extends Trade {

    public SellOrder(Investor investor, Asset asset, int quantity) {
        super(investor, asset, quantity);
    }

    @Override
    protected void validate() throws StockXException {
        int owned = investor.getPortfolio().getQuantity(asset.getSymbol());
        if (quantity > owned) {
            throw new InsufficientHoldingsException(asset.getSymbol(), quantity, owned);
        }
        if (getGrossValue() <= getFee()) {
            throw new com.stockx.exception.InvalidTradeException("Sale value does not cover the transaction fee.");
        }
    }

    @Override
    protected TradeRecord perform() throws StockXException {
        Holding h = investor.getPortfolio().getHolding(asset.getSymbol());
        double fee = getFee();
        double realized = (price - h.getAvgBuyPrice()) * quantity - fee;
        investor.removeUnits(asset.getSymbol(), quantity);
        investor.credit(getGrossValue() - fee);
        TradeRecord rec = new TradeRecord(Transaction.Type.SELL, asset.getSymbol(), quantity, price, fee, realized);
        investor.record(rec);
        return rec;
    }

    @Override
    public String describe() {
        return String.format("SELL %d × %s @ ₹%,.2f  (fee ₹%,.2f)  you receive ₹%,.2f",
                quantity, asset.getSymbol(), price, getFee(), getGrossValue() - getFee());
    }
}
