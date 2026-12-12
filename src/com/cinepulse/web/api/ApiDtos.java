package com.cinepulse.web.api;

import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public final class ApiDtos {
    private ApiDtos() {
    }

    public record RegisterRequest(
            @NotBlank @Size(max = 80) String displayName,
            @NotBlank @Email @Size(max = 254) String email,
            @NotBlank @Size(min = 10, max = 72) String password) {
    }

    public record LoginRequest(
            @NotBlank @Email @Size(max = 254) String email,
            @NotBlank String password) {
    }

    public record AccountView(
            Long id,
            String displayName,
            String email,
            String role,
            boolean enabled,
            boolean subscribed,
            java.time.LocalDateTime subscriptionExpiresAt) {
    }

    public record MovieRequest(
            @NotBlank @Size(max = 160) String title,
            @NotBlank @Size(max = 80) String genre,
            @NotBlank @Size(max = 4000) String synopsis,
            @Min(1888) @Max(2100) int releaseYear,
            @Min(1) @Max(86400) int durationSeconds,
            @DecimalMin("0.0") @DecimalMax("10.0") double rating,
            @NotBlank @Size(max = 2048) @Size(min = 9) String streamUrl,
            @Size(max = 2048) String posterUrl,
            @Size(max = 2048) String backdropUrl,
            boolean premium,
            boolean active) {
    }

    public record MovieView(
            String id,
            String title,
            String genre,
            String synopsis,
            int releaseYear,
            int durationSeconds,
            double rating,
            String posterUrl,
            String backdropUrl,
            boolean premium,
            boolean favorite) {
    }

    public record AdminMovieView(
            String id,
            String title,
            String genre,
            String synopsis,
            int releaseYear,
            int durationSeconds,
            double rating,
            String streamUrl,
            String posterUrl,
            String backdropUrl,
            boolean premium,
            boolean active,
            long favoriteCount) {
    }

    public record AccountStatusRequest(@NotNull Boolean enabled) {
    }

    public record HeartbeatRequest(boolean playing) {
    }

    public record PaymentVerificationRequest(
            @NotBlank String razorpayOrderId,
            @NotBlank String razorpayPaymentId,
            @NotBlank String razorpaySignature) {
    }
}
