package com.cinepulse.web.domain;

import java.time.LocalDateTime;
import java.util.Collection;
import java.util.List;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;

@Entity
@Table(name = "cinepulse_accounts")
public class Account implements UserDetails {
    private static final long serialVersionUID = 1L;

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 80)
    private String displayName;

    @Column(nullable = false, unique = true, length = 254)
    private String email;

    @Column(length = 24)
    private String mobileNumber;

    @Column(length = 8)
    private String preferredLanguage = "en";

    @Column(nullable = false, length = 100)
    private String passwordHash;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 12)
    private AccountRole role = AccountRole.USER;

    @Column(nullable = false)
    private boolean enabled = true;

    private LocalDateTime subscriptionExpiresAt;

    @Column(nullable = false, updatable = false)
    private LocalDateTime createdAt;

    protected Account() {
    }

    public Account(String displayName, String email, String passwordHash, AccountRole role) {
        this.displayName = displayName;
        this.email = email;
        this.passwordHash = passwordHash;
        this.role = role;
        this.enabled = true;
    }

    public Account(
            String displayName,
            String email,
            String mobileNumber,
            String preferredLanguage,
            String passwordHash,
            AccountRole role) {
        this(displayName, email, passwordHash, role);
        this.mobileNumber = mobileNumber;
        this.preferredLanguage = preferredLanguage;
    }

    @PrePersist
    void setCreatedAt() {
        if (createdAt == null) {
            createdAt = LocalDateTime.now();
        }
    }

    public Long getId() {
        return id;
    }

    public String getDisplayName() {
        return displayName;
    }

    public String getEmail() {
        return email;
    }

    public String getMobileNumber() {
        return mobileNumber;
    }

    public String getPreferredLanguage() {
        return preferredLanguage == null ? "en" : preferredLanguage;
    }

    public void setDisplayName(String displayName) {
        this.displayName = displayName;
    }

    public void setMobileNumber(String mobileNumber) {
        this.mobileNumber = mobileNumber;
    }

    public void setPreferredLanguage(String preferredLanguage) {
        this.preferredLanguage = preferredLanguage;
    }

    public void setPasswordHash(String passwordHash) {
        this.passwordHash = passwordHash;
    }

    public AccountRole getRole() {
        return role;
    }

    public void setEnabled(boolean enabled) {
        this.enabled = enabled;
    }

    public LocalDateTime getSubscriptionExpiresAt() {
        return subscriptionExpiresAt;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public boolean hasActiveSubscription() {
        return subscriptionExpiresAt != null && subscriptionExpiresAt.isAfter(LocalDateTime.now());
    }

    public void extendSubscription(int days) {
        LocalDateTime now = LocalDateTime.now();
        LocalDateTime base = hasActiveSubscription() ? subscriptionExpiresAt : now;
        subscriptionExpiresAt = base.plusDays(days);
    }

    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        return List.of(new SimpleGrantedAuthority("ROLE_" + role.name()));
    }

    @Override
    public String getPassword() {
        return passwordHash;
    }

    @Override
    public String getUsername() {
        return email;
    }

    @Override
    public boolean isAccountNonExpired() {
        return true;
    }

    @Override
    public boolean isAccountNonLocked() {
        return enabled;
    }

    @Override
    public boolean isCredentialsNonExpired() {
        return true;
    }

    @Override
    public boolean isEnabled() {
        return enabled;
    }
}
