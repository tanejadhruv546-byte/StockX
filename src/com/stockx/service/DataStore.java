package com.stockx.service;

import com.stockx.model.Asset;
import com.stockx.model.Investor;
import com.stockx.model.TradeRecord;

import java.io.*;
import java.nio.charset.StandardCharsets;
import java.util.Collection;
import java.util.HashMap;
import java.util.Map;

/**
 * FILE HANDLING: persists users (object serialization), a human-readable
 * transaction log (CSV) and the last market prices (CSV).
 */
public class DataStore {
    private final File dir;
    private final File usersFile;
    private final File txLogFile;
    private final File marketFile;

    public DataStore(String directory) {
        this.dir = new File(directory);
        this.usersFile = new File(dir, "users.dat");
        this.txLogFile = new File(dir, "transactions.csv");
        this.marketFile = new File(dir, "market.csv");
        if (!dir.exists() && !dir.mkdirs()) {
            System.err.println("Could not create data directory " + dir.getAbsolutePath());
        }
    }

    // ---------------- users ----------------

    @SuppressWarnings("unchecked")
    public Map<String, Investor> loadUsers() {
        if (!usersFile.exists()) return new HashMap<>();
        try (ObjectInputStream in = new ObjectInputStream(new BufferedInputStream(new FileInputStream(usersFile)))) {
            return (Map<String, Investor>) in.readObject();
        } catch (IOException | ClassNotFoundException | ClassCastException e) {
            System.err.println("Could not read users file, starting fresh: " + e.getMessage());
            return new HashMap<>();
        }
    }

    public synchronized void saveUsers(Map<String, Investor> users) {
        // write to a temp file first so a crash never corrupts the real file
        File tmp = new File(dir, "users.dat.tmp");
        try (ObjectOutputStream out = new ObjectOutputStream(new BufferedOutputStream(new FileOutputStream(tmp)))) {
            out.writeObject(new HashMap<>(users));
        } catch (IOException e) {
            System.err.println("Failed to save users: " + e.getMessage());
            return;
        }
        if (usersFile.exists() && !usersFile.delete()) {
            System.err.println("Could not replace users file.");
        }
        if (!tmp.renameTo(usersFile)) {
            System.err.println("Could not rename temp users file.");
        }
    }

    // ---------------- transaction log ----------------

    public synchronized void appendTransaction(String username, TradeRecord tx) {
        boolean newFile = !txLogFile.exists();
        try (PrintWriter pw = new PrintWriter(new OutputStreamWriter(
                new FileOutputStream(txLogFile, true), StandardCharsets.UTF_8))) {
            if (newFile) pw.println("id,username,timestamp,type,symbol,quantity,price,fee,net_amount");
            pw.println(tx.toCsv(username));
        } catch (IOException e) {
            System.err.println("Failed to log transaction: " + e.getMessage());
        }
    }

    /** Exports one user's history to a CSV the user chooses. */
    public void exportTransactions(Investor investor, File target) throws IOException {
        try (PrintWriter pw = new PrintWriter(new OutputStreamWriter(new FileOutputStream(target), StandardCharsets.UTF_8))) {
            pw.println("id,username,timestamp,type,symbol,quantity,price,fee,net_amount");
            for (TradeRecord tx : investor.getTransactions()) pw.println(tx.toCsv(investor.getUsername()));
        }
    }

    // ---------------- market prices ----------------

    public Map<String, Double> loadPrices() {
        Map<String, Double> prices = new HashMap<>();
        if (!marketFile.exists()) return prices;
        try (BufferedReader br = new BufferedReader(new InputStreamReader(new FileInputStream(marketFile), StandardCharsets.UTF_8))) {
            String line;
            while ((line = br.readLine()) != null) {
                String[] parts = line.split(",");
                if (parts.length == 2) {
                    try {
                        prices.put(parts[0].trim(), Double.parseDouble(parts[1].trim()));
                    } catch (NumberFormatException ignored) {
                        // skip malformed line
                    }
                }
            }
        } catch (IOException e) {
            System.err.println("Could not read market file: " + e.getMessage());
        }
        return prices;
    }

    public synchronized void savePrices(Collection<Asset> assets) {
        try (PrintWriter pw = new PrintWriter(new OutputStreamWriter(new FileOutputStream(marketFile), StandardCharsets.UTF_8))) {
            for (Asset a : assets) pw.println(a.getSymbol() + "," + a.getCurrentPrice());
        } catch (IOException e) {
            System.err.println("Failed to save prices: " + e.getMessage());
        }
    }
}
