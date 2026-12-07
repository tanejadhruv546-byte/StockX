# 📈 StockX — Virtual Stock Market Trading Simulator

A Java Swing desktop application that simulates stock market trading with virtual money.
Every user starts with **₹1,00,000** of virtual cash and can buy and sell simulated stocks, ETFs and commodities.
They can track their portfolio and P&L, keep a watchlist, and compete on a leaderboard.
**No real money is involved, and every company and ticker in the app is fictional.**

---

## 1. How to run

**Requirements:** Java 8 or newer (JDK if you want to recompile). There are no external libraries.

| Option | Steps |
|---|---|
| **IntelliJ IDEA** | *File → Open* → select the `StockX` folder → right-click `src` → *Mark Directory as → Sources Root* → open `src/com/stockx/Main.java` → ▶ Run |
| **Eclipse** | *File → New → Java Project* → uncheck "default location" → choose the `StockX` folder → Finish → run `com.stockx.Main` |
| **Command line (Linux/macOS)** | `./build.sh` then `java -jar StockX.jar` |
| **Command line (Windows)** | `build.bat` then `java -jar StockX.jar` |

**Demo login:** `demo` / `demo123`. You can also create a new account.
Three bot competitors (`aarav_bot`, `diya_bot`, `kabir_bot`) are created on first launch and trade automatically.

Data is stored in a `data/` folder next to where you run the app. Delete that folder to reset everything.

### Running the self-test
```bash
javac -cp out -d test-out test/com/stockx/SelfTest.java
java -cp out:test-out com.stockx.SelfTest      # Windows: use ; instead of :
```
It runs 25 checks covering registration, login, buy, sell, fees, all exception cases, P&L, the leaderboard, news, and saving and reloading data.

---

## 2. Features

| Feature | Where in the app |
|---|---|
| User registration and login (hashed passwords) | Login window |
| Virtual wallet with ₹1 lakh starting balance | Header bar (Cash) |
| Simulated changing prices (ticks every 1.5 s) | Market tab |
| Buy and sell with brokerage fees and confirmation | Market tab → order ticket |
| Portfolio with average cost, LTP and P&L | Portfolio tab |
| Profit/loss, both realized and unrealized | Portfolio and Analytics tabs |
| Watchlist | ☆ Watch button on the Market tab, Watchlist tab |
| Leaderboard ranked by net worth | Leaderboard tab |
| Transaction history with CSV export | Transactions tab |
| **Interactive charts** (candlestick or line, hover shows OHLC) | Market tab |
| **Portfolio analytics** (best and worst performer, win rate, fees, allocation donuts) | Analytics tab |
| **Trading competition** (bots trade live, your row is highlighted) | Leaderboard tab |
| **Market news simulation** (headlines that move prices) | News tab and the ticker bar at the bottom |
| Circuit breaker (asset halts at ±20% from session open) | Market chart |
| Per-order risk limit (₹50,000) | Order validation |
| Pause or resume the market | Header button |

---

## 3. Project structure

```
StockX/
├── src/com/stockx/
│   ├── Main.java                      ← entry point
│   ├── model/                         ← domain classes
│   │   ├── Tradable.java              (interface)
│   │   ├── Asset.java                 (abstract) ─┬─ Stock.java
│   │   │                                          ├─ ETF.java
│   │   │                                          └─ Commodity.java
│   │   ├── Candle.java                OHLC bar for charts
│   │   ├── User.java                  (abstract) ── Investor.java
│   │   ├── Wallet.java                private balance (encapsulation)
│   │   ├── Holding.java, Portfolio.java   (HashMap<String, Holding>)
│   │   ├── Transaction.java           (interface) ── TradeRecord.java
│   │   └── MarketNews.java
│   ├── trading/
│   │   ├── Trade.java                 (abstract, template method)
│   │   ├── BuyOrder.java              ← polymorphic buy behaviour
│   │   └── SellOrder.java             ← polymorphic sell behaviour
│   ├── exception/
│   │   ├── StockXException.java       (base)
│   │   ├── InsufficientBalanceException.java
│   │   ├── InsufficientHoldingsException.java
│   │   ├── InvalidTradeException.java
│   │   └── AuthenticationException.java
│   ├── service/
│   │   ├── AppContext.java            wires services, seeds demo users and bots
│   │   ├── AuthService.java           registration and login
│   │   ├── MarketSimulator.java       price engine
│   │   ├── NewsGenerator.java         fictional news
│   │   ├── TradingEngine.java         executes trades
│   │   ├── PortfolioAnalytics.java    P&L and statistics
│   │   ├── LeaderboardService.java    rankings
│   │   └── DataStore.java             file handling
│   └── ui/                            Swing screens
│       ├── LoginFrame.java, MainFrame.java
│       ├── MarketPanel.java, PortfolioPanel.java, AnalyticsPanel.java
│       ├── WatchlistPanel.java, TransactionsPanel.java
│       ├── LeaderboardPanel.java, NewsPanel.java
│       ├── PriceChartPanel.java       candlestick and line chart (Java2D)
│       ├── PieChartPanel.java         allocation donut chart
│       ├── Refreshable.java           (interface)
│       └── UI.java                    theme and formatting helpers
├── test/com/stockx/SelfTest.java
├── build.sh / build.bat
└── README.md
```

---

## 4. OOP concepts: where to find them

| Concept | Implementation |
|---|---|
| **Encapsulation** | `Wallet.balance` is private and only changes through validated `withdraw()`/`deposit()`. `Asset` price fields have no public setters. `Portfolio` mutators are package-private. |
| **Inheritance** | `Stock`, `ETF` and `Commodity` extend `Asset`. `Investor` extends `User`. `BuyOrder` and `SellOrder` extend `Trade`. All custom exceptions extend `StockXException`. |
| **Polymorphism** | `getTransactionFee()` differs per asset: Stock is 0.1% + ₹10, ETF is 0.05%, Commodity is a flat ₹25. `Trade.validate()`/`perform()` behave differently for buy and sell, and `TradingEngine.execute(Trade)` doesn't know which one it has. |
| **Abstraction** | `abstract class User`, `abstract class Asset`, and `abstract class Trade`, whose `execute()` is a final template method. |
| **Interfaces** | `Tradable` (implemented by every asset), `Transaction` (implemented by `TradeRecord`), `Refreshable` (UI tabs), `MarketSimulator.MarketListener` (observer pattern). |
| **Collections** | `HashMap<String, Holding>` for the portfolio, `HashMap<String, Investor>` for users, `ArrayList` for transactions, watchlist and news, `LinkedHashMap` for market assets, `CopyOnWriteArrayList` for listeners. Streams and `Comparator` are used for best/worst performer and the leaderboard. |
| **Exception handling** | `InsufficientBalanceException`, `InsufficientHoldingsException`, `InvalidTradeException` (zero quantity, unknown symbol, halted asset, over the order limit), `AuthenticationException`. Each is shown to the user in a dialog. |
| **File handling** | `DataStore`: users are saved with object serialization (`users.dat`, written atomically through a temp file), every trade is appended to `transactions.csv`, last prices go to `market.csv`, and each user can export their history to CSV. |

Design patterns worth mentioning in the viva: **Template Method** (`Trade`), **Observer** (`MarketListener`), and a simple **Dependency Container** (`AppContext`).

---

## 5. Module ↔ class map

| Module | Classes |
|---|---|
| User Authentication | `AuthService`, `User`, `Investor`, `LoginFrame` |
| Stock Market Simulation | `MarketSimulator`, `Asset` (+ subclasses), `Candle`, `NewsGenerator` |
| Virtual Wallet Management | `Wallet`, `MainFrame` header |
| Stock Buying and Selling | `TradingEngine`, `Trade`, `BuyOrder`, `SellOrder`, `MarketPanel` |
| Portfolio Management | `Portfolio`, `Holding`, `PortfolioPanel` |
| Profit and Loss Calculation | `PortfolioAnalytics`, `Holding.getProfitLoss()`, `TradeRecord.realizedPnL` |
| Transaction History | `Transaction`, `TradeRecord`, `DataStore`, `TransactionsPanel` |
| Leaderboard | `LeaderboardService`, `LeaderboardPanel`, bots in `AppContext.runBots()` |
| Market Analytics | `PortfolioAnalytics`, `AnalyticsPanel`, `PieChartPanel`, `PriceChartPanel` |

---

## 6. Suggested team split (3 members)

| Member | Owns |
|---|---|
| **Member 1** (login, registration, wallet) | `model/User`, `model/Investor`, `model/Wallet`, `service/AuthService`, `service/DataStore`, `ui/LoginFrame`, the `exception` package |
| **Member 2** (market, price simulation, trading) | `model/Asset`, `Stock`, `ETF`, `Commodity`, `Candle`, `MarketNews`, `service/MarketSimulator`, `NewsGenerator`, `TradingEngine`, the `trading` package, `ui/MarketPanel`, `ui/PriceChartPanel`, `ui/NewsPanel` |
| **Member 3** (portfolio, analytics, leaderboard) | `model/Portfolio`, `Holding`, `Transaction`, `TradeRecord`, `service/PortfolioAnalytics`, `LeaderboardService`, `ui/PortfolioPanel`, `AnalyticsPanel`, `PieChartPanel`, `WatchlistPanel`, `TransactionsPanel`, `LeaderboardPanel` |

---

## 7. Notes on the technology stack

* **Charts:** the candlestick, line and donut charts are drawn with plain Java2D, so the project runs with no downloads.
  To use **JFreeChart** instead, add `jfreechart-1.5.x.jar` to the classpath and replace `PriceChartPanel` with a `ChartPanel` built from an `OHLCDataset` made from `asset.getHistory()`.
* **Database:** file handling is used, so no setup is needed. To switch to **MySQL**, write a `MySqlDataStore` with the same methods as `DataStore` (`loadUsers`, `saveUsers`, `appendTransaction`, `loadPrices`, `savePrices`) using JDBC, and create it in `AppContext`. No other class needs to change.

Suggested tables if you add MySQL:
```sql
CREATE TABLE users (username VARCHAR(20) PRIMARY KEY, full_name VARCHAR(80), password_hash CHAR(64), cash DECIMAL(14,2), joined_at DATETIME);
CREATE TABLE holdings (username VARCHAR(20), symbol VARCHAR(10), quantity INT, avg_price DECIMAL(12,2), PRIMARY KEY (username, symbol));
CREATE TABLE transactions (id CHAR(8) PRIMARY KEY, username VARCHAR(20), ts DATETIME, type ENUM('BUY','SELL'), symbol VARCHAR(10), quantity INT, price DECIMAL(12,2), fee DECIMAL(10,2), realized_pnl DECIMAL(12,2));
CREATE TABLE watchlist (username VARCHAR(20), symbol VARCHAR(10), PRIMARY KEY (username, symbol));
```
