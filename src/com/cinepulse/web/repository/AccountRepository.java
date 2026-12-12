package com.cinepulse.web.repository;

import com.cinepulse.web.domain.Account;
import com.cinepulse.web.domain.AccountRole;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface AccountRepository extends JpaRepository<Account, Long> {
    Optional<Account> findByEmailIgnoreCase(String email);
    List<Account> findAllByRoleOrderByCreatedAtDesc(AccountRole role);
    long countByRole(AccountRole role);
    long countByRoleAndEnabledTrue(AccountRole role);
}
