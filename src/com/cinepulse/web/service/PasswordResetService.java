package com.cinepulse.web.service;

import com.cinepulse.web.domain.Account;
import com.cinepulse.web.domain.PasswordResetToken;
import com.cinepulse.web.repository.AccountRepository;
import com.cinepulse.web.repository.PasswordResetTokenRepository;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.time.LocalDateTime;
import java.util.Base64;
import java.util.HexFormat;
import java.util.Map;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.web.client.RestClientException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
public class PasswordResetService {
    private static final Logger LOGGER = LoggerFactory.getLogger(PasswordResetService.class);
    private static final SecureRandom RANDOM = new SecureRandom();
    private static final int TOKEN_BYTES = 32;
    private static final int TOKEN_LIFETIME_MINUTES = 20;
    private static final int REQUEST_COOLDOWN_SECONDS = 60;
    private static final String GENERIC_MESSAGE =
            "If an account exists for that email, password reset instructions will be sent.";

    private final AccountRepository accounts;
    private final PasswordResetTokenRepository tokens;
    private final PasswordResetEmailSender emailSender;
    private final PasswordEncoder passwordEncoder;
    private final boolean mailEnabled;
    private final String mailFrom;
    private final String mailApiKey;
    private final String appBaseUrl;

    public PasswordResetService(
            AccountRepository accounts,
            PasswordResetTokenRepository tokens,
            PasswordResetEmailSender emailSender,
            PasswordEncoder passwordEncoder,
            @Value("${cinepulse.mail.enabled:false}") boolean mailEnabled,
            @Value("${cinepulse.mail.from:}") String mailFrom,
            @Value("${cinepulse.mail.api-key:}") String mailApiKey,
            @Value("${cinepulse.app.base-url:http://localhost:8080}") String appBaseUrl) {
        this.accounts = accounts;
        this.tokens = tokens;
        this.emailSender = emailSender;
        this.passwordEncoder = passwordEncoder;
        this.mailEnabled = mailEnabled;
        this.mailFrom = mailFrom;
        this.mailApiKey = mailApiKey;
        this.appBaseUrl = appBaseUrl;
    }

    @Transactional
    public Map<String, String> requestReset(String email) {
        ensureMailConfigured();
        accounts.findByEmailIgnoreCase(email.trim()).filter(Account::isEnabled).ifPresent(account -> {
            LocalDateTime now = LocalDateTime.now();
            boolean inCooldown = tokens.findTopByAccount_IdOrderByCreatedAtDesc(account.getId())
                    .map(last -> last.getCreatedAt().isAfter(now.minusSeconds(REQUEST_COOLDOWN_SECONDS)))
                    .orElse(false);
            if (inCooldown) {
                return;
            }

            tokens.deleteAllByAccount_Id(account.getId());
            byte[] randomToken = new byte[TOKEN_BYTES];
            RANDOM.nextBytes(randomToken);
            String rawToken = Base64.getUrlEncoder().withoutPadding().encodeToString(randomToken);
            tokens.save(new PasswordResetToken(
                    account,
                    hashToken(rawToken),
                    now.plusMinutes(TOKEN_LIFETIME_MINUTES)));
            try {
                sendResetEmail(account, rawToken);
            } catch (RestClientException exception) {
                LOGGER.error("Could not deliver a password reset email.", exception);
            }
        });
        return Map.of("message", GENERIC_MESSAGE);
    }

    @Transactional
    public void resetPassword(String rawToken, String newPassword) {
        PasswordResetToken resetToken = tokens.findByTokenHashAndExpiresAtAfter(hashToken(rawToken), LocalDateTime.now())
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.BAD_REQUEST, "This password reset link is invalid or has expired."));
        Account account = resetToken.getAccount();
        if (!account.isEnabled()) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST, "This password reset link is invalid or has expired.");
        }
        account.setPasswordHash(passwordEncoder.encode(newPassword));
        accounts.save(account);
        tokens.deleteAllByAccount_Id(account.getId());
    }

    private void ensureMailConfigured() {
        if (!mailEnabled || mailFrom.isBlank() || mailApiKey.isBlank() || appBaseUrl.isBlank()) {
            throw new ResponseStatusException(
                    HttpStatus.SERVICE_UNAVAILABLE,
                    "Password recovery is not configured yet. Contact the CinePulse administrator.");
        }
    }

    private void sendResetEmail(Account account, String rawToken) {
        String baseUrl = appBaseUrl.replaceAll("/+$", "");
        String resetUrl = baseUrl + "/#resetToken=" + rawToken;
        String text = """
                Hello %s,

                Use this secure link to choose a new CinePulse password:
                %s

                This link expires in %d minutes and can only be used once.
                If you did not request a password reset, you can ignore this email.
                """.formatted(account.getDisplayName(), resetUrl, TOKEN_LIFETIME_MINUTES);
        emailSender.send(mailFrom, account.getEmail(), "Reset your CinePulse password", text);
    }

    private static String hashToken(String token) {
        try {
            byte[] digest = MessageDigest.getInstance("SHA-256")
                    .digest(token.getBytes(StandardCharsets.UTF_8));
            return HexFormat.of().formatHex(digest);
        } catch (NoSuchAlgorithmException exception) {
            throw new IllegalStateException("SHA-256 is unavailable.", exception);
        }
    }
}
