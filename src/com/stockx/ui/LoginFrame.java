package com.stockx.ui;

import com.stockx.exception.AuthenticationException;
import com.stockx.model.Investor;
import com.stockx.service.AppContext;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;

/** USER AUTHENTICATION MODULE (UI): login + registration tabs. */
public class LoginFrame extends JFrame {
    private final AppContext ctx;

    public LoginFrame(AppContext ctx) {
        super("StockX — Virtual Trading");
        this.ctx = ctx;
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(860, 520);
        setLocationRelativeTo(null);
        setLayout(new GridLayout(1, 2));

        add(buildBrandPanel());

        JTabbedPane tabs = new JTabbedPane();
        tabs.setFont(UI.BODY.deriveFont(Font.BOLD));
        tabs.addTab("Login", buildLoginForm());
        tabs.addTab("Create account", buildRegisterForm());
        JPanel right = new JPanel(new BorderLayout());
        right.setBorder(new EmptyBorder(40, 36, 40, 36));
        right.setBackground(UI.BG);
        right.add(tabs);
        add(right);
    }

    private JPanel buildBrandPanel() {
        JPanel p = new JPanel(new GridBagLayout()) {
            @Override
            protected void paintComponent(Graphics g0) {
                Graphics2D g = (Graphics2D) g0;
                g.setPaint(new GradientPaint(0, 0, UI.NAVY, getWidth(), getHeight(), new Color(0x1E3A8A)));
                g.fillRect(0, 0, getWidth(), getHeight());
            }
        };
        JPanel inner = new JPanel();
        inner.setOpaque(false);
        inner.setLayout(new BoxLayout(inner, BoxLayout.Y_AXIS));
        JLabel logo = UI.label("📈 StockX", new Font("SansSerif", Font.BOLD, 38), Color.WHITE);
        JLabel tag = UI.label("Trade like a pro. Risk nothing.", UI.H2, new Color(0xBFDBFE));
        inner.add(logo);
        inner.add(Box.createVerticalStrut(10));
        inner.add(tag);
        inner.add(Box.createVerticalStrut(28));
        for (String s : new String[]{
                "✓  ₹1,00,000 virtual starting balance",
                "✓  Live-simulated prices & market news",
                "✓  Candlestick charts & portfolio analytics",
                "✓  Compete on the leaderboard"}) {
            inner.add(UI.label(s, UI.BODY, Color.WHITE));
            inner.add(Box.createVerticalStrut(8));
        }
        inner.add(Box.createVerticalStrut(20));
        inner.add(UI.label("Demo login:  demo / demo123", UI.SMALL, new Color(0x93C5FD)));
        p.add(inner);
        return p;
    }

    private JPanel buildLoginForm() {
        JTextField user = new JTextField(18);
        JPasswordField pass = new JPasswordField(18);
        JButton login = UI.button("Login", UI.ACCENT);
        JLabel status = UI.label(" ", UI.SMALL, UI.RED);

        Runnable doLogin = () -> {
            try {
                Investor inv = ctx.getAuth().login(user.getText(), new String(pass.getPassword()));
                openMain(inv);
            } catch (AuthenticationException ex) {
                status.setText(ex.getMessage());
                pass.setText("");
            }
        };
        login.addActionListener(e -> doLogin.run());
        pass.addActionListener(e -> doLogin.run());

        return form(new String[]{"Username", "Password"}, new JComponent[]{user, pass}, login, status);
    }

    private JPanel buildRegisterForm() {
        JTextField name = new JTextField(18);
        JTextField user = new JTextField(18);
        JPasswordField pass = new JPasswordField(18);
        JPasswordField confirm = new JPasswordField(18);
        JButton register = UI.button("Create account & start trading", UI.GREEN);
        JLabel status = UI.label(" ", UI.SMALL, UI.RED);

        register.addActionListener(e -> {
            try {
                Investor inv = ctx.getAuth().register(user.getText(), name.getText(),
                        new String(pass.getPassword()), new String(confirm.getPassword()));
                JOptionPane.showMessageDialog(this,
                        "Welcome, " + inv.getFullName() + "!\nYour wallet has been credited with "
                                + UI.rupees(inv.getCashBalance()) + " of virtual money.",
                        "Account created", JOptionPane.INFORMATION_MESSAGE);
                openMain(inv);
            } catch (AuthenticationException ex) {
                status.setText("<html>" + ex.getMessage() + "</html>");
            }
        });

        return form(new String[]{"Full name", "Username", "Password", "Confirm password"},
                new JComponent[]{name, user, pass, confirm}, register, status);
    }

    private JPanel form(String[] labels, JComponent[] fields, JButton action, JLabel status) {
        JPanel p = new JPanel(new GridBagLayout());
        p.setBackground(UI.CARD);
        p.setBorder(new EmptyBorder(16, 20, 16, 20));
        GridBagConstraints c = new GridBagConstraints();
        c.gridx = 0;
        c.fill = GridBagConstraints.HORIZONTAL;
        c.weightx = 1;
        int row = 0;
        for (int i = 0; i < labels.length; i++) {
            c.gridy = row++;
            c.insets = new Insets(8, 0, 2, 0);
            p.add(UI.label(labels[i], UI.SMALL, UI.MUTED), c);
            c.gridy = row++;
            c.insets = new Insets(0, 0, 0, 0);
            fields[i].setFont(UI.BODY);
            p.add(fields[i], c);
        }
        c.gridy = row++;
        c.insets = new Insets(18, 0, 6, 0);
        p.add(action, c);
        c.gridy = row;
        c.insets = new Insets(0, 0, 0, 0);
        p.add(status, c);
        return p;
    }

    private void openMain(Investor inv) {
        MainFrame main = new MainFrame(ctx, inv);
        main.setVisible(true);
        dispose();
    }
}
