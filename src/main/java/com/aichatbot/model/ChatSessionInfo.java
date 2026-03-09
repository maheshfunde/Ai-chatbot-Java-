package com.aichatbot.model;

import java.time.LocalDateTime;

public class ChatSessionInfo {

    private String sessionId;
    private String title;
    private int messageCount;
    private LocalDateTime lastUpdated;

    public ChatSessionInfo(String sessionId, String title, int messageCount, LocalDateTime lastUpdated) {
        this.sessionId = sessionId;
        this.title = title;
        this.messageCount = messageCount;
        this.lastUpdated = lastUpdated;
    }

    public String getSessionId() {
        return sessionId;
    }

    public String getTitle() {
        return title;
    }

    public int getMessageCount() {
        return messageCount;
    }

    public LocalDateTime getLastUpdated() {
        return lastUpdated;
    }
}
