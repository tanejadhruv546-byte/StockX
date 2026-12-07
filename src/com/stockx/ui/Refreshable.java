package com.stockx.ui;

/** Implemented by every tab that needs updating on each market tick. */
public interface Refreshable {
    void refresh();
}
