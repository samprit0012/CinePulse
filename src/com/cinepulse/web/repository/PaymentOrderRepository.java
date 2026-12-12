package com.cinepulse.web.repository;

import com.cinepulse.web.domain.PaymentOrder;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PaymentOrderRepository extends JpaRepository<PaymentOrder, Long> {
    Optional<PaymentOrder> findByRazorpayOrderIdAndAccountId(String razorpayOrderId, Long accountId);
}
