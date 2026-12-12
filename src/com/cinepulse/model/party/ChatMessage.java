package com.cinepulse.model.party;

import java.time.LocalTime;
import java.time.format.DateTimeFormatter;

public class ChatMessage {
    private final String senderUserId;
    private final String senderName;
    private final String content;
    private final LocalTime sentAt;

    public ChatMessage(String senderUserId, String senderName, String content) {
        this.senderUserId = senderUserId;
        this.senderName = senderName;
        this.content = content;
        this.sentAt = LocalTime.now();
    }

    public String getSenderUserId() {
        return senderUserId;
    }

    public String getSenderName() {
        return senderName;
    }

    public String getContent() {
        return content;
    }

    public String getFormattedLine() {
        return "[" + sentAt.format(DateTimeFormatter.ofPattern("HH:mm")) + "] " + senderName + ": " + content;
    }
}
