package com.cinepulse.model.user;

import java.util.Objects;

public abstract class BaseUser {
    private final String userId;
    private String displayName;
    private String email;
    private String passwordHash;

    protected BaseUser(String userId, String displayName, String email, String passwordHash) {
        this.userId = Objects.requireNonNull(userId, "userId cannot be null");
        this.displayName = displayName;
        this.email = email;
        this.passwordHash = passwordHash;
    }

    public abstract String getRoleLabel();

    public abstract boolean canAccessAdminPanel();

    public String getUserId() {
        return userId;
    }

    public String getDisplayName() {
        return displayName;
    }

    public void setDisplayName(String displayName) {
        this.displayName = displayName;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getPasswordHash() {
        return passwordHash;
    }

    public boolean verifyPassword(String rawPassword) {
        return passwordHash.equals(rawPassword);
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) {
            return true;
        }
        if (!(obj instanceof BaseUser)) {
            return false;
        }
        BaseUser other = (BaseUser) obj;
        return userId.equals(other.userId);
    }

    @Override
    public int hashCode() {
        return userId.hashCode();
    }

    @Override
    public String toString() {
        return displayName + " (" + getRoleLabel() + ")";
    }
}
