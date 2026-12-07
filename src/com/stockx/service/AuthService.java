package com.stockx.service;

import com.stockx.exception.AuthenticationException;
import com.stockx.model.Investor;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * USER AUTHENTICATION MODULE: registration + login.
 * Passwords are never stored in plain text — only a salted SHA-256 hash.
 */
public class AuthService {
    private static final String SALT = "StockX::";

    private final Map<String, Investor> users;
    private final DataStore store;

    public AuthService(DataStore store) {
        this.store = store;
        this.users = store.loadUsers();
    }

    public Investor register(String username, String fullName, String password, String confirm)
            throws AuthenticationException {
        username = username == null ? "" : username.trim().toLowerCase();
        fullName = fullName == null ? "" : fullName.trim();

        if (!username.matches("[a-z0-9_]{3,20}"))
            throw new AuthenticationException("Username must be 3-20 characters: letters, digits or underscore.");
        if (fullName.isEmpty())
            throw new AuthenticationException("Please enter your full name.");
        if (password == null || password.length() < 6)
            throw new AuthenticationException("Password must be at least 6 characters.");
        if (!password.equals(confirm))
            throw new AuthenticationException("Passwords do not match.");
        if (users.containsKey(username))
            throw new AuthenticationException("Username '" + username + "' is already taken.");

        Investor inv = new Investor(username, fullName, hash(password));
        users.put(username, inv);
        save();
        return inv;
    }

    public Investor login(String username, String password) throws AuthenticationException {
        username = username == null ? "" : username.trim().toLowerCase();
        Investor inv = users.get(username);
        if (inv == null || password == null || !inv.checkPassword(hash(password)))
            throw new AuthenticationException("Invalid username or password.");
        return inv;
    }

    /** Used to create demo competitors on first launch. */
    Investor createIfAbsent(String username, String fullName, String password) {
        return users.computeIfAbsent(username, u -> new Investor(u, fullName, hash(password)));
    }

    public List<Investor> getAllUsers() {
        return new ArrayList<>(users.values());
    }

    public boolean hasUsers() {
        return !users.isEmpty();
    }

    public void save() {
        store.saveUsers(users);
    }

    static String hash(String password) {
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            byte[] bytes = md.digest((SALT + password).getBytes(StandardCharsets.UTF_8));
            StringBuilder sb = new StringBuilder();
            for (byte b : bytes) sb.append(String.format("%02x", b));
            return sb.toString();
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException("SHA-256 not available", e);
        }
    }
}
