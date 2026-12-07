package com.stockx.trading;

import com.stockx.exception.InsufficientBalanceException;
import com.stockx.exception.StockXException;
import com.stockx.model.Asset;
import com.stockx.model.Investor;
import com.stockx.model.TradeRecord;
import com.stockx.model.Transaction;

/** POLYMORPHISM: buying debits cash (price + fee) and adds units. */
public class BuyOrder extends Trade {

    public BuyOrder(Investor investor, Asset asset, int quantity) {
        super(investor, asset, quantity);
    }

    @Override
    protected void validate() throws StockXException {
        double total = getGrossValue() + getFee();
        if (!investor.getWallet().canAfford(total)) {
            throw new InsufficientBalanceException(total, investor.getCashBalance());
        }
    }

    @Override
    protected TradeRecord perform() throws StockXException {
        double fee = getFee();
        investor.debit(getGrossValue() + fee);
        investor.addUnits(asset.getSymbol(), quantity, price);
        TradeRecord rec = new TradeRecord(Transaction.Type.BUY, asset.getSymbol(), quantity, price, fee, 0);
        investor.record(rec);
        return rec;
    }

    @Override
    public String describe() {
        return String.format("BUY %d × %s @ ₹%,.2f  (fee ₹%,.2f)  total ₹%,.2f",
                quantity, asset.getSymbol(), price, getFee(), getGrossValue() + getFee());
    }
}
