package com.cinepulse.web.api;

import com.cinepulse.web.api.ApiDtos.AccountView;
import com.cinepulse.web.api.ApiDtos.AdminAccountView;
import com.cinepulse.web.api.ApiDtos.ChangePasswordRequest;
import com.cinepulse.web.api.ApiDtos.LoginRequest;
import com.cinepulse.web.api.ApiDtos.PasswordResetConfirmRequest;
import com.cinepulse.web.api.ApiDtos.PasswordResetRequest;
import com.cinepulse.web.api.ApiDtos.ProfileUpdateRequest;
import com.cinepulse.web.api.ApiDtos.RegisterRequest;
import com.cinepulse.web.domain.Account;
import com.cinepulse.web.domain.AccountRole;
import com.cinepulse.web.repository.AccountRepository;
import com.cinepulse.web.service.PasswordResetService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import java.util.Map;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.authentication.logout.SecurityContextLogoutHandler;
import org.springframework.security.web.authentication.session.SessionAuthenticationStrategy;
import org.springframework.security.web.context.SecurityContextRepository;
import org.springframework.security.web.csrf.CsrfToken;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/api")
public class AuthController {
    private final AccountRepository accounts;
    private final PasswordEncoder passwordEncoder;
    private final AuthenticationManager authenticationManager;
    private final SecurityContextRepository securityContextRepository;
    private final SessionAuthenticationStrategy sessionAuthenticationStrategy;
    private final PasswordResetService passwordResetService;

    public AuthController(
            AccountRepository accounts,
            PasswordEncoder passwordEncoder,
            AuthenticationManager authenticationManager,
            SecurityContextRepository securityContextRepository,
            SessionAuthenticationStrategy sessionAuthenticationStrategy,
            PasswordResetService passwordResetService) {
        this.accounts = accounts;
        this.passwordEncoder = passwordEncoder;
        this.authenticationManager = authenticationManager;
        this.securityContextRepository = securityContextRepository;
        this.sessionAuthenticationStrategy = sessionAuthenticationStrategy;
        this.passwordResetService = passwordResetService;
    }

    @GetMapping("/csrf")
    Map<String, String> csrf(CsrfToken csrfToken) {
        return Map.of("token", csrfToken.getToken());
    }

    @PostMapping("/auth/register")
    AccountView register(@Valid @RequestBody RegisterRequest request) {
        String email = request.email().trim().toLowerCase();
        if (accounts.findByEmailIgnoreCase(email).isPresent()) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "An account with this email already exists.");
        }
        Account account = accounts.save(new Account(
                request.displayName().trim(),
                email,
                normalizeMobile(request.mobileNumber()),
                request.preferredLanguage(),
                passwordEncoder.encode(request.password()),
                AccountRole.USER));
        return toView(account);
    }

    @PostMapping("/auth/login")
    AccountView login(
            @Valid @RequestBody LoginRequest request,
            HttpServletRequest servletRequest,
            HttpServletResponse servletResponse) {
        Authentication authentication;
        try {
            authentication = authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(request.email().trim().toLowerCase(), request.password()));
        } catch (AuthenticationException exception) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Email or password is incorrect, or this account is disabled.");
        }

        SecurityContext context = SecurityContextHolder.createEmptyContext();
        context.setAuthentication(authentication);
        sessionAuthenticationStrategy.onAuthentication(authentication, servletRequest, servletResponse);
        SecurityContextHolder.setContext(context);
        securityContextRepository.saveContext(context, servletRequest, servletResponse);
        return toView((Account) authentication.getPrincipal());
    }

    @GetMapping("/auth/me")
    AccountView me(Authentication authentication) {
        return toView(accountFor(authentication));
    }

    @PutMapping("/auth/profile")
    AccountView updateProfile(
            Authentication authentication,
            @Valid @RequestBody ProfileUpdateRequest request) {
        Account account = accountFor(authentication);
        account.setDisplayName(request.displayName().trim());
        account.setMobileNumber(normalizeMobile(request.mobileNumber()));
        account.setPreferredLanguage(request.preferredLanguage());
        return toView(accounts.save(account));
    }

    @PostMapping("/auth/change-password")
    Map<String, String> changePassword(
            Authentication authentication,
            @Valid @RequestBody ChangePasswordRequest request) {
        Account account = accountFor(authentication);
        if (!passwordEncoder.matches(request.currentPassword(), account.getPassword())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Current password is incorrect.");
        }
        account.setPasswordHash(passwordEncoder.encode(request.newPassword()));
        accounts.save(account);
        return Map.of("message", "Password updated.");
    }

    @PostMapping("/auth/password-reset/request")
    ResponseEntity<Map<String, String>> requestPasswordReset(
            @Valid @RequestBody PasswordResetRequest request) {
        return ResponseEntity.accepted().body(passwordResetService.requestReset(request.email()));
    }

    @PostMapping("/auth/password-reset/confirm")
    Map<String, String> confirmPasswordReset(
            @Valid @RequestBody PasswordResetConfirmRequest request) {
        passwordResetService.resetPassword(request.token(), request.newPassword());
        return Map.of("message", "Password reset. You can now sign in.");
    }

    @PostMapping("/auth/logout")
    Map<String, String> logout(
            HttpServletRequest request,
            HttpServletResponse response,
            Authentication authentication) {
        new SecurityContextLogoutHandler().logout(request, response, authentication);
        return Map.of("message", "Signed out.");
    }

    static Account accountFor(Authentication authentication) {
        if (authentication == null || !(authentication.getPrincipal() instanceof Account account)) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Sign in required.");
        }
        return account;
    }

    static AccountView toView(Account account) {
        return new AccountView(
                account.getId(),
                account.getDisplayName(),
                account.getEmail(),
                account.getMobileNumber(),
                account.getPreferredLanguage(),
                account.getRole().name(),
                account.isEnabled(),
                account.hasActiveSubscription(),
                account.getSubscriptionExpiresAt());
    }

    static AdminAccountView toAdminView(Account account) {
        return new AdminAccountView(
                account.getId(),
                account.getDisplayName(),
                account.getEmail(),
                account.getRole().name(),
                account.isEnabled(),
                account.hasActiveSubscription(),
                account.getCreatedAt(),
                account.getSubscriptionExpiresAt());
    }

    private static String normalizeMobile(String mobileNumber) {
        if (mobileNumber == null || mobileNumber.isBlank()) {
            return null;
        }
        return mobileNumber.trim();
    }
}
