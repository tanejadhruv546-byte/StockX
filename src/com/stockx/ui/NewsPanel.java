package com.stockx.ui;

import com.stockx.model.MarketNews;
import com.stockx.service.AppContext;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.time.format.DateTimeFormatter;
import java.util.List;

/** MARKET NEWS SIMULATION (UI): live feed of fictional headlines and their impact. */
public class NewsPanel extends JPanel implements Refreshable {
    private static final DateTimeFormatter TIME = DateTimeFormatter.ofPattern("HH:mm:ss");

    private final AppContext ctx;
    private final DefaultListModel<MarketNews> listModel = new DefaultListModel<>();
    private int lastSize = -1;
    private MarketNews lastTop;

    public NewsPanel(AppContext ctx) {
        super(new BorderLayout(10, 10));
        this.ctx = ctx;
        setBackground(UI.BG);
        setBorder(new EmptyBorder(10, 10, 10, 10));

        JList<MarketNews> list = new JList<>(listModel);
        list.setCellRenderer((lst, n, idx, sel, focus) -> {
            JPanel row = new JPanel(new BorderLayout(10, 2));
            row.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createMatteBorder(0, 4, 1, 0, n.isPositive() ? UI.GREEN : UI.RED),
                    new EmptyBorder(8, 10, 8, 10)));
            row.setBackground(sel ? new Color(0xDCE7FD) : Color.WHITE);
            row.add(UI.label(n.getHeadline(), UI.BODY.deriveFont(Font.BOLD), Color.BLACK), BorderLayout.CENTER);
            String meta = n.getTime().format(TIME) + "  ·  affects " +
                    (n.getTarget().equals("MARKET") ? "whole market" : n.getTarget());
            row.add(UI.label(meta, UI.SMALL, UI.MUTED), BorderLayout.SOUTH);
            row.add(UI.label((n.isPositive() ? "▲ " : "▼ ") + UI.pct(n.getImpact() * 100), UI.H2,
                    n.isPositive() ? UI.GREEN : UI.RED), BorderLayout.EAST);
            return row;
        });

        JPanel card = UI.card();
        card.add(UI.label("📰 Market news (fictional — moves simulated prices)", UI.H2, Color.BLACK), BorderLayout.NORTH);
        card.add(new JScrollPane(list), BorderLayout.CENTER);
        add(card);
        refresh();
    }

    @Override
    public void refresh() {
        List<MarketNews> feed = ctx.getMarket().getNewsFeed();
        MarketNews top = feed.isEmpty() ? null : feed.get(0);
        if (feed.size() == lastSize && top == lastTop) return;
        lastSize = feed.size();
        lastTop = top;
        listModel.clear();
        for (MarketNews n : feed) listModel.addElement(n);
    }
}
