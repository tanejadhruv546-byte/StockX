package com.stockx.model;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * ABSTRACTION: identity/credentials shared by every kind of user.
 * Concrete subclasses define their role and trading privileges.
 */
public abstract class User implements Serializable {
    private static final long serialVersionUID = 1L;

    private final String username;
    private final String fullName;
    private final String passwordHash;
    private final LocalDateTime joinedAt;

    protected User(String username, String fullName, String passwordHash) {
        this.username = username;
        this.fullName = fullName;
        this.passwordHash = passwordHash;
        this.joinedAt = LocalDateTime.now();
    }

    public abstract String getRole();

    /** Largest value a single order may have. */
    public abstract double getMaxOrderValue();

    public String getUsername() { return username; }
    public String getFullName() { return fullName; }
    public LocalDateTime getJoinedAt() { return joinedAt; }

    public boolean checkPassword(String hash) {
        return passwordHash.equals(hash);
    }
}
