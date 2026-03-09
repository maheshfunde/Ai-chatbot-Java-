package com.aichatbot.model;

import java.time.LocalDateTime;

public class ChatMessage {

    public enum Role {
        USER, ASSISTANT
    }

    private Role role;
    private String content;
    private LocalDateTime timestamp;

    public ChatMessage(Role role, String content) {
        this.role = role;
        this.content = content;
        this.timestamp = LocalDateTime.now();
    }

    // Getters
    public Role getRole() { return role; }
    public String getContent() { return content; }
    public LocalDateTime getTimestamp() { return timestamp; }
}