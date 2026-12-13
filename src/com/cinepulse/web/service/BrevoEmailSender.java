package com.cinepulse.web.service;

import java.util.List;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

@Component
public class BrevoEmailSender implements PasswordResetEmailSender {
    private static final String SEND_EMAIL_URL = "https://api.brevo.com/v3/smtp/email";

    private final RestClient restClient;
    private final String apiKey;

    public BrevoEmailSender(
            RestClient.Builder restClientBuilder,
            @Value("${cinepulse.mail.api-key:}") String apiKey) {
        this.restClient = restClientBuilder.build();
        this.apiKey = apiKey;
    }

    @Override
    public void send(String from, String to, String subject, String text) {
        BrevoEmailRequest request = new BrevoEmailRequest(
                new Sender("CinePulse", from),
                List.of(new Recipient(to)),
                subject,
                text);
        restClient.post()
                .uri(SEND_EMAIL_URL)
                .header("api-key", apiKey)
                .contentType(MediaType.APPLICATION_JSON)
                .body(request)
                .retrieve()
                .toBodilessEntity();
    }

    private record BrevoEmailRequest(Sender sender, List<Recipient> to, String subject, String textContent) {}

    private record Sender(String name, String email) {}

    private record Recipient(String email) {}
}
