package com.cinepulse.web.service;

public interface PasswordResetEmailSender {
    void send(String from, String to, String subject, String text);
}
