package com.stockx.service;

import com.stockx.model.Investor;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;

/**
 * LEADERBOARD MODULE / TRADING COMPETITION: ranks every user by net worth.
 */
public class LeaderboardService {

    public static class Entry {
        public final int rank;
        public final String username;
        public final String fullName;
        public final double netWorth;
        public final double returnPercent;
        public final int trades;
        public final int holdings;

        Entry(int rank, Investor inv, Map<String, Double> prices) {
            this.rank = rank;
            this.username = inv.getUsername();
            this.fullName = inv.getFullName();
            this.netWorth = inv.getNetWorth(prices);
            this.returnPercent = inv.getTotalReturnPercent(prices);
            this.trades = inv.getTransactions().size();
            this.holdings = inv.getPortfolio().getHoldings().size();
        }
    }

    private final AuthService auth;
    private final MarketSimulator market;

    public LeaderboardService(AuthService auth, MarketSimulator market) {
        this.auth = auth;
        this.market = market;
    }

    public List<Entry> getRankings() {
        Map<String, Double> prices = market.getPriceMap();
        List<Investor> users = auth.getAllUsers();
        users.sort(Comparator.comparingDouble((Investor i) -> i.getNetWorth(prices)).reversed()
                .thenComparing(Investor::getUsername));
        List<Entry> out = new ArrayList<>();
        for (int i = 0; i < users.size(); i++) out.add(new Entry(i + 1, users.get(i), prices));
        return out;
    }

    public int getRankOf(String username) {
        for (Entry e : getRankings()) if (e.username.equals(username)) return e.rank;
        return -1;
    }
}
