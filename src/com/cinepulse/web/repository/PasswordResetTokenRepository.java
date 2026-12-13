package com.cinepulse.web.repository;

import com.cinepulse.web.domain.PasswordResetToken;
import java.time.LocalDateTime;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PasswordResetTokenRepository extends JpaRepository<PasswordResetToken, Long> {
    Optional<PasswordResetToken> findByTokenHashAndExpiresAtAfter(String tokenHash, LocalDateTime now);
    Optional<PasswordResetToken> findTopByAccount_IdOrderByCreatedAtDesc(Long accountId);
    void deleteAllByAccount_Id(Long accountId);
}
