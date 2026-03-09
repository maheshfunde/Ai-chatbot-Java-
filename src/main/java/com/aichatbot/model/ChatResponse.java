package com.aichatbot.model;

import java.time.LocalDateTime;

public class ChatResponse {

    private String message;
    private String sessionId;
    private LocalDateTime timestamp;
    private boolean success;
    private String error;

    // Static factory methods
    public static ChatResponse success(String message, String sessionId) {
        ChatResponse response = new ChatResponse();
        response.message = message;
        response.sessionId = sessionId;
        response.timestamp = LocalDateTime.now();
        response.success = true;
        return response;
    }

    public static ChatResponse error(String errorMessage) {
        ChatResponse response = new ChatResponse();
        response.error = errorMessage;
        response.timestamp = LocalDateTime.now();
        response.success = false;
        return response;
    }

    // Getters and Setters
    public String getMessage() { return message; }
    public void setMessage(String message) { this.message = message; }

    public String getSessionId() { return sessionId; }
    public void setSessionId(String sessionId) { this.sessionId = sessionId; }

    public LocalDateTime getTimestamp() { return timestamp; }
    public void setTimestamp(LocalDateTime timestamp) { this.timestamp = timestamp; }

    public boolean isSuccess() { return success; }
    public void setSuccess(boolean success) { this.success = success; }

    public String getError() { return error; }
    public void setError(String error) { this.error = error; }
}