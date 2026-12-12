package com.cinepulse.web.domain;

import java.time.LocalDateTime;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;

@Entity
@Table(name = "cinepulse_payment_orders")
public class PaymentOrder {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 80)
    private String razorpayOrderId;

    @Column(nullable = false)
    private Long accountId;

    @Column(nullable = false)
    private int amountPaise;

    @Column(nullable = false, length = 20)
    private String status;

    @Column(length = 80)
    private String razorpayPaymentId;

    @Column(nullable = false, updatable = false)
    private LocalDateTime createdAt;

    protected PaymentOrder() {
    }

    public PaymentOrder(String razorpayOrderId, Long accountId, int amountPaise) {
        this.razorpayOrderId = razorpayOrderId;
        this.accountId = accountId;
        this.amountPaise = amountPaise;
        this.status = "PENDING";
    }

    @PrePersist
    void setCreatedAt() {
        if (createdAt == null) {
            createdAt = LocalDateTime.now();
        }
    }

    public String getRazorpayOrderId() { return razorpayOrderId; }
    public Long getAccountId() { return accountId; }
    public int getAmountPaise() { return amountPaise; }
    public String getStatus() { return status; }
    public void markPaid(String paymentId) {
        this.status = "PAID";
        this.razorpayPaymentId = paymentId;
    }
}
