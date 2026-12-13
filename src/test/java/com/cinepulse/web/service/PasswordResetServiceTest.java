package com.cinepulse.web.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.cinepulse.web.domain.Account;
import com.cinepulse.web.domain.AccountRole;
import com.cinepulse.web.domain.PasswordResetToken;
import com.cinepulse.web.repository.AccountRepository;
import com.cinepulse.web.repository.PasswordResetTokenRepository;
import java.time.LocalDateTime;
import java.util.Optional;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.server.ResponseStatusException;

@ExtendWith(MockitoExtension.class)
class PasswordResetServiceTest {
    @Mock
    private AccountRepository accounts;

    @Mock
    private PasswordResetTokenRepository tokens;

    @Mock
    private PasswordResetEmailSender emailSender;

    @Mock
    private PasswordEncoder passwordEncoder;

    @Test
    void resetRequestUsesSameResponseForUnknownEmail() {
        PasswordResetService service = service(true, "no-reply@example.com");
        when(accounts.findByEmailIgnoreCase("missing@example.com")).thenReturn(Optional.empty());

        assertEquals(
                "If an account exists for that email, password reset instructions will be sent.",
                service.requestReset("missing@example.com").get("message"));
        verify(emailSender, never()).send(anyString(), anyString(), anyString(), anyString());
    }

    @Test
    void resetRequestFailsBeforeCheckingEmailWhenMailIsNotConfigured() {
        PasswordResetService service = service(false, "");

        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> service.requestReset("viewer@example.com"));

        assertEquals(HttpStatus.SERVICE_UNAVAILABLE, exception.getStatusCode());
        verify(accounts, never()).findByEmailIgnoreCase(anyString());
    }

    @Test
    void resetRequestEmailsARawLinkButStoresOnlyItsHash() {
        PasswordResetService service = service(true, "no-reply@example.com");
        Account account = new Account("Viewer", "viewer@example.com", "old-hash", AccountRole.USER);
        when(accounts.findByEmailIgnoreCase("viewer@example.com")).thenReturn(Optional.of(account));
        when(tokens.save(any(PasswordResetToken.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        service.requestReset("viewer@example.com");

        ArgumentCaptor<String> textCaptor = ArgumentCaptor.forClass(String.class);
        ArgumentCaptor<PasswordResetToken> tokenCaptor = ArgumentCaptor.forClass(PasswordResetToken.class);
        verify(emailSender).send(
                eq("no-reply@example.com"),
                eq("viewer@example.com"),
                eq("Reset your CinePulse password"),
                textCaptor.capture());
        verify(tokens).save(tokenCaptor.capture());
        Matcher tokenMatcher = Pattern.compile("resetToken=([A-Za-z0-9_-]+)")
                .matcher(textCaptor.getValue());
        assertTrue(tokenMatcher.find());
        assertNotEquals(tokenMatcher.group(1), tokenCaptor.getValue().getTokenHash());
        assertTrue(tokenCaptor.getValue().getExpiresAt().isAfter(LocalDateTime.now().plusMinutes(19)));
    }

    @Test
    void validResetChangesPasswordAndInvalidatesResetTokens() {
        PasswordResetService service = service(true, "no-reply@example.com");
        Account account = new Account("Viewer", "viewer@example.com", "old-hash", AccountRole.USER);
        PasswordResetToken resetToken = new PasswordResetToken(
                account, "stored-hash", LocalDateTime.now().plusMinutes(20));
        when(tokens.findByTokenHashAndExpiresAtAfter(anyString(), any()))
                .thenReturn(Optional.of(resetToken));
        when(passwordEncoder.encode("a-new-secure-password")).thenReturn("new-hash");

        service.resetPassword("single-use-token", "a-new-secure-password");

        assertEquals("new-hash", account.getPassword());
        verify(accounts).save(account);
        verify(tokens).deleteAllByAccount_Id(account.getId());
    }

    @Test
    void expiredOrUnknownTokenCannotResetPassword() {
        PasswordResetService service = service(true, "no-reply@example.com");
        when(tokens.findByTokenHashAndExpiresAtAfter(anyString(), any()))
                .thenReturn(Optional.empty());

        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> service.resetPassword("expired-token", "a-new-secure-password"));

        assertEquals(HttpStatus.BAD_REQUEST, exception.getStatusCode());
        verify(accounts, never()).save(any(Account.class));
    }

    private PasswordResetService service(boolean mailEnabled, String mailFrom) {
        return new PasswordResetService(
                accounts, tokens, emailSender, passwordEncoder, mailEnabled,
                mailFrom, "test-api-key",
                "https://cinepulse.example");
    }
}
