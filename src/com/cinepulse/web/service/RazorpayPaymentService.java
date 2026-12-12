package com.cinepulse.web.service;

import com.cinepulse.web.domain.Account;
import com.cinepulse.web.domain.PaymentOrder;
import com.cinepulse.web.repository.AccountRepository;
import com.cinepulse.web.repository.PaymentOrderRepository;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.time.Duration;
import java.util.Base64;
import java.util.HashMap;
import java.util.Map;
import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
public class RazorpayPaymentService {
    private final PaymentOrderRepository orders;
    private final AccountRepository accounts;
    private final ObjectMapper objectMapper;
    private final String keyId;
    private final String keySecret;
    private final int amountPaise;
    private final HttpClient httpClient = HttpClient.newBuilder()
            .connectTimeout(Duration.ofSeconds(15))
            .build();

    public RazorpayPaymentService(
            PaymentOrderRepository orders,
            AccountRepository accounts,
            ObjectMapper objectMapper,
            @Value("${cinepulse.razorpay.key-id:}") String keyId,
            @Value("${cinepulse.razorpay.key-secret:}") String keySecret,
            @Value("${cinepulse.subscription.monthly-price-paise:19900}") int amountPaise) {
        this.orders = orders;
        this.accounts = accounts;
        this.objectMapper = objectMapper;
        this.keyId = keyId;
        this.keySecret = keySecret;
        this.amountPaise = amountPaise;
    }

    @Transactional
    public Map<String, Object> createOrder(Account account) {
        requireCredentials();
        Map<String, Object> payload = new HashMap<>();
        payload.put("amount", amountPaise);
        payload.put("currency", "INR");
        payload.put("receipt", "cinepulse-" + account.getId() + "-" + System.currentTimeMillis());
        payload.put("notes", Map.of("accountId", account.getId(), "product", "CinePulse monthly subscription"));

        JsonNode response = sendOrder(payload);
        String orderId = response.path("id").asText("");
        if (orderId.isBlank() || response.path("amount").asInt(-1) != amountPaise
                || !"INR".equals(response.path("currency").asText())) {
            throw new ResponseStatusException(HttpStatus.BAD_GATEWAY, "Payment provider returned an invalid order.");
        }
        orders.save(new PaymentOrder(orderId, account.getId(), amountPaise));
        return Map.of(
                "keyId", keyId,
                "orderId", orderId,
                "amount", amountPaise,
                "currency", "INR",
                "planName", "CinePulse Premium",
                "monthlyPriceRupees", amountPaise / 100.0);
    }

    @Transactional
    public Account verifyPayment(Account account, String orderId, String paymentId, String signature) {
        requireCredentials();
        PaymentOrder order = orders.findByRazorpayOrderIdAndAccountId(orderId, account.getId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Payment order not found."));
        if ("PAID".equals(order.getStatus())) {
            return account;
        }

        String expectedSignature = hmacSha256(orderId + "|" + paymentId, keySecret);
        if (!constantTimeEquals(expectedSignature, signature)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Payment signature verification failed.");
        }

        Account persistedAccount = accounts.findById(account.getId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Account no longer exists."));
        order.markPaid(paymentId);
        persistedAccount.extendSubscription(30);
        return persistedAccount;
    }

    private JsonNode sendOrder(Map<String, Object> payload) {
        try {
            String credentials = Base64.getEncoder().encodeToString(
                    (keyId + ":" + keySecret).getBytes(StandardCharsets.UTF_8));
            HttpRequest request = HttpRequest.newBuilder(URI.create("https://api.razorpay.com/v1/orders"))
                    .timeout(Duration.ofSeconds(25))
                    .header("Authorization", "Basic " + credentials)
                    .header("Content-Type", "application/json")
                    .POST(HttpRequest.BodyPublishers.ofString(objectMapper.writeValueAsString(payload)))
                    .build();
            HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());
            if (response.statusCode() < 200 || response.statusCode() >= 300) {
                throw new ResponseStatusException(HttpStatus.BAD_GATEWAY,
                        "Razorpay could not create the order. Check the provider configuration.");
            }
            return objectMapper.readTree(response.body());
        } catch (ResponseStatusException exception) {
            throw exception;
        } catch (InterruptedException exception) {
            Thread.currentThread().interrupt();
            throw new ResponseStatusException(HttpStatus.BAD_GATEWAY, "Payment provider request was interrupted.");
        } catch (Exception exception) {
            throw new ResponseStatusException(HttpStatus.BAD_GATEWAY, "Payment provider request failed.");
        }
    }

    private void requireCredentials() {
        if (keyId.isBlank() || keySecret.isBlank()) {
            throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE,
                    "Payments are not configured. Set RAZORPAY_KEY_ID and RAZORPAY_KEY_SECRET on the server.");
        }
    }

    private static String hmacSha256(String value, String secret) {
        try {
            Mac mac = Mac.getInstance("HmacSHA256");
            mac.init(new SecretKeySpec(secret.getBytes(StandardCharsets.UTF_8), "HmacSHA256"));
            return HexFormatUpper.toHex(mac.doFinal(value.getBytes(StandardCharsets.UTF_8)));
        } catch (Exception exception) {
            throw new IllegalStateException("Could not verify the payment signature.", exception);
        }
    }

    private static boolean constantTimeEquals(String left, String right) {
        if (right == null) {
            return false;
        }
        return MessageDigest.isEqual(
                left.getBytes(StandardCharsets.US_ASCII),
                right.getBytes(StandardCharsets.US_ASCII));
    }

    private static final class HexFormatUpper {
        private static String toHex(byte[] bytes) {
            StringBuilder output = new StringBuilder(bytes.length * 2);
            for (byte value : bytes) {
                output.append(String.format("%02x", value & 0xff));
            }
            return output.toString();
        }
    }
}
