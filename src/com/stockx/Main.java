package com.stockx;

import com.stockx.service.AppContext;
import com.stockx.ui.LoginFrame;

import javax.swing.*;

/**
 * StockX — Virtual Stock Market Trading Simulator.
 * Entry point: sets the look-and-feel and opens the login window.
 */
public class Main {
    public static void main(String[] args) {
        String dataDir = args.length > 0 ? args[0] : "data";
        SwingUtilities.invokeLater(() -> {
            try {
                for (UIManager.LookAndFeelInfo info : UIManager.getInstalledLookAndFeels()) {
                    if ("Nimbus".equals(info.getName())) {
                        UIManager.setLookAndFeel(info.getClassName());
                        break;
                    }
                }
            } catch (Exception ignored) {
                // fall back to the default look-and-feel
            }
            AppContext ctx = new AppContext(dataDir);
            new LoginFrame(ctx).setVisible(true);
        });
    }
}
