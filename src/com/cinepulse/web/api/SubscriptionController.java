package com.cinepulse.web.api;

import com.cinepulse.web.api.ApiDtos.PaymentVerificationRequest;
import com.cinepulse.web.domain.Account;
import com.cinepulse.web.service.RazorpayPaymentService;
import jakarta.validation.Valid;
import java.util.Map;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/subscription")
public class SubscriptionController {
    private final RazorpayPaymentService paymentService;
    private final int amountPaise;

    public SubscriptionController(
            RazorpayPaymentService paymentService,
            @Value("${cinepulse.subscription.monthly-price-paise:19900}") int amountPaise) {
        this.paymentService = paymentService;
        this.amountPaise = amountPaise;
    }

    @GetMapping("/plan")
    Map<String, Object> plan(Authentication authentication) {
        Account account = AuthController.accountFor(authentication);
        return Map.of(
                "name", "CinePulse Premium",
                "amountPaise", amountPaise,
                "currency", "INR",
                "monthlyPriceRupees", amountPaise / 100.0,
                "subscribed", account.hasActiveSubscription(),
                "expiresAt", account.getSubscriptionExpiresAt() == null ? "" : account.getSubscriptionExpiresAt().toString());
    }

    @PostMapping("/order")
    Map<String, Object> createOrder(Authentication authentication) {
        return paymentService.createOrder(AuthController.accountFor(authentication));
    }

    @PostMapping("/verify")
    ApiDtos.AccountView verify(Authentication authentication, @Valid @RequestBody PaymentVerificationRequest request) {
        Account account = paymentService.verifyPayment(
                AuthController.accountFor(authentication),
                request.razorpayOrderId(),
                request.razorpayPaymentId(),
                request.razorpaySignature());
        return AuthController.toView(account);
    }
}
