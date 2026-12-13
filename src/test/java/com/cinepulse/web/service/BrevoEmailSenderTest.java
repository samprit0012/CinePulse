package com.cinepulse.web.service;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.content;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.header;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.jsonPath;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.method;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.requestTo;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withStatus;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withSuccess;

import org.junit.jupiter.api.Test;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.test.web.client.MockRestServiceServer;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientResponseException;

class BrevoEmailSenderTest {
    @Test
    void sendsPasswordResetEmailThroughBrevoApi() {
        RestClient.Builder builder = RestClient.builder();
        MockRestServiceServer server = MockRestServiceServer.bindTo(builder).build();
        BrevoEmailSender sender = new BrevoEmailSender(builder, "test-api-key");
        server.expect(requestTo("https://api.brevo.com/v3/smtp/email"))
                .andExpect(method(HttpMethod.POST))
                .andExpect(header("api-key", "test-api-key"))
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.sender.name").value("CinePulse"))
                .andExpect(jsonPath("$.sender.email").value("no-reply@example.com"))
                .andExpect(jsonPath("$.to[0].email").value("viewer@example.com"))
                .andExpect(jsonPath("$.subject").value("Reset your CinePulse password"))
                .andExpect(jsonPath("$.textContent").value("Reset link text"))
                .andRespond(withSuccess());

        sender.send(
                "no-reply@example.com",
                "viewer@example.com",
                "Reset your CinePulse password",
                "Reset link text");

        server.verify();
    }

    @Test
    void reportsBrevoApiErrors() {
        RestClient.Builder builder = RestClient.builder();
        MockRestServiceServer server = MockRestServiceServer.bindTo(builder).build();
        BrevoEmailSender sender = new BrevoEmailSender(builder, "test-api-key");
        server.expect(requestTo("https://api.brevo.com/v3/smtp/email"))
                .andRespond(withStatus(HttpStatus.UNAUTHORIZED));

        assertThrows(
                RestClientResponseException.class,
                () -> sender.send(
                        "no-reply@example.com",
                        "viewer@example.com",
                        "Reset your CinePulse password",
                        "Reset link text"));

        server.verify();
    }
}
