package com.stockx;

import com.stockx.exception.*;
import com.stockx.model.*;
import com.stockx.service.*;

import java.io.File;
import java.nio.file.Files;

/** Plain-Java self test: run with  java -cp out:test-out com.stockx.SelfTest  */
public class SelfTest {
    static int passed, failed;

    static void check(String name, boolean ok) {
        System.out.println((ok ? "PASS  " : "FAIL  ") + name);
        if (ok) passed++; else failed++;
    }

    static void expect(String name, Class<? extends Exception> type, ThrowingRunnable r) {
        try { r.run(); check(name + " (no exception thrown)", false); }
        catch (Exception e) { check(name + " -> " + e.getClass().getSimpleName() + ": " + e.getMessage(), type.isInstance(e)); }
    }

    interface ThrowingRunnable { void run() throws Exception; }

    public static void main(String[] args) throws Exception {
        File dir = Files.createTempDirectory("stockx-test").toFile();
        AppContext ctx = new AppContext(dir.getPath());
        TradingEngine eng = ctx.getEngine();

        Investor u = ctx.getAuth().register("tester", "Test User", "secret1", "secret1");
        check("new user starts with 1,00,000", u.getCashBalance() == 100_000);
        expect("duplicate username", AuthenticationException.class, () -> ctx.getAuth().register("tester", "X", "secret1", "secret1"));
        expect("short password", AuthenticationException.class, () -> ctx.getAuth().register("abc", "X", "123", "123"));
        expect("wrong password", AuthenticationException.class, () -> ctx.getAuth().login("tester", "nope"));
        check("correct login", ctx.getAuth().login("TESTER", "secret1") == u);

        Asset a = ctx.getMarket().getAsset("GNGB");
        double p = a.getCurrentPrice();
        TradeRecord buy = eng.buy(u, "GNGB", 10);
        double expectedCash = Math.round((100_000 - (p * 10 + a.getTransactionFee(p * 10))) * 100) / 100.0;
        check("cash debited incl. fee", Math.abs(u.getCashBalance() - expectedCash) < 0.01);
        check("holding added", u.getPortfolio().getQuantity("GNGB") == 10);
        check("transaction recorded", u.getTransactions().size() == 1 && buy.getType() == Transaction.Type.BUY);

        expect("sell more than owned", InsufficientHoldingsException.class, () -> eng.sell(u, "GNGB", 11));
        expect("zero quantity", InvalidTradeException.class, () -> eng.buy(u, "GNGB", 0));
        expect("unknown symbol", InvalidTradeException.class, () -> eng.buy(u, "NOPE", 1));
        expect("order above per-order limit", InvalidTradeException.class, () -> eng.buy(u, "GOLD", 10));

        // drain cash to trigger InsufficientBalanceException
        while (u.getCashBalance() > 45_000) eng.buy(u, "KVFD", (int) (40_000 / ctx.getMarket().getAsset("KVFD").getCurrentPrice()));
        int tooMany = (int) (u.getCashBalance() / ctx.getMarket().getAsset("INDE").getCurrentPrice()) + 1;
        expect("insufficient balance", InsufficientBalanceException.class, () -> eng.buy(u, "INDE", tooMany));

        for (int i = 0; i < 50; i++) ctx.getMarket().tick();
        TradeRecord sell = eng.sell(u, "GNGB", 4);
        check("partial sell keeps remaining", u.getPortfolio().getQuantity("GNGB") == 6);
        double expectedPnl = (sell.getPrice() - buy.getPrice()) * 4 - sell.getFee();
        check("realized P&L computed", Math.abs(sell.getRealizedPnL() - expectedPnl) < 0.01);
        eng.sell(u, "GNGB", 6);
        check("full sell removes holding", u.getPortfolio().getHolding("GNGB") == null);

        PortfolioAnalytics an = new PortfolioAnalytics(u, ctx.getMarket());
        check("net worth = cash + holdings", Math.abs(an.getNetWorth() - u.getNetWorth(ctx.getMarket().getPriceMap())) < 0.01);
        check("leaderboard contains user", ctx.getLeaderboard().getRankOf("tester") > 0);
        check("leaderboard sorted", isSorted(ctx));

        check("watchlist add", u.addToWatchlist("BINF") && !u.addToWatchlist("BINF"));

        for (int i = 0; i < 300; i++) { ctx.getMarket().tick(); ctx.runBots(); }
        check("news generated", !ctx.getMarket().getNewsFeed().isEmpty());
        check("prices positive", ctx.getMarket().getAssets().stream().allMatch(x -> x.getCurrentPrice() > 0));

        // persistence round-trip
        ctx.saveAll();
        AppContext ctx2 = new AppContext(dir.getPath());
        Investor u2 = ctx2.getAuth().login("tester", "secret1");
        check("user persisted", Math.abs(u2.getCashBalance() - u.getCashBalance()) < 0.01
                && u2.getTransactions().size() == u.getTransactions().size()
                && u2.getWatchlist().contains("BINF"));
        check("prices persisted", Math.abs(ctx2.getMarket().getAsset("GNGB").getCurrentPrice()
                - ctx.getMarket().getAsset("GNGB").getCurrentPrice()) < 0.01);
        check("transaction CSV written", new File(dir, "transactions.csv").length() > 0);

        System.out.println("\n" + passed + " passed, " + failed + " failed");
        System.exit(failed == 0 ? 0 : 1);
    }

    static boolean isSorted(AppContext ctx) {
        java.util.List<LeaderboardService.Entry> l = ctx.getLeaderboard().getRankings();
        for (int i = 1; i < l.size(); i++) if (l.get(i).netWorth > l.get(i - 1).netWorth) return false;
        return true;
    }
}
