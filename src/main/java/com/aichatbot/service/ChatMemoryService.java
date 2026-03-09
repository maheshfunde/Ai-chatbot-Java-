package com.aichatbot.service;

import com.aichatbot.model.ChatMessage;
import com.aichatbot.model.ChatSessionInfo;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.time.LocalDateTime;

@Service
public class ChatMemoryService {

    // Store chat history per session
    private final Map<String, List<ChatMessage>> sessionHistory = new ConcurrentHashMap<>();
    private final Map<String, LocalDateTime> sessionLastUpdated = new ConcurrentHashMap<>();

    public String createSession() {
        String sessionId = UUID.randomUUID().toString();
        sessionHistory.put(sessionId, new ArrayList<>());
        sessionLastUpdated.put(sessionId, LocalDateTime.now());
        return sessionId;
    }

    public void addMessage(String sessionId, ChatMessage message) {
        sessionHistory.computeIfAbsent(sessionId, k -> new ArrayList<>()).add(message);
        sessionLastUpdated.put(sessionId, LocalDateTime.now());
    }

    public List<ChatMessage> getHistory(String sessionId) {
        return sessionHistory.getOrDefault(sessionId, new ArrayList<>());
    }

    public void clearSession(String sessionId) {
        sessionHistory.remove(sessionId);
        sessionLastUpdated.remove(sessionId);
    }

    public boolean sessionExists(String sessionId) {
        return sessionHistory.containsKey(sessionId);
    }

    /**
     * Build conversation context from history for the LLM
     */
    public String buildContext(String sessionId) {
        List<ChatMessage> history = getHistory(sessionId);
        if (history.isEmpty()) return "";

        StringBuilder context = new StringBuilder();
        // Only use last 10 messages for context window
        int start = Math.max(0, history.size() - 10);
        for (int i = start; i < history.size(); i++) {
            ChatMessage msg = history.get(i);
            String role = msg.getRole() == ChatMessage.Role.USER ? "User" : "Assistant";
            context.append(role).append(": ").append(msg.getContent()).append("\n");
        }
        return context.toString();
    }

    public List<ChatSessionInfo> getSessions() {
        List<ChatSessionInfo> sessions = new ArrayList<>();
        for (Map.Entry<String, List<ChatMessage>> entry : sessionHistory.entrySet()) {
            String sessionId = entry.getKey();
            List<ChatMessage> history = entry.getValue();
            sessions.add(new ChatSessionInfo(
                    sessionId,
                    buildTitle(history),
                    history.size(),
                    sessionLastUpdated.getOrDefault(sessionId, LocalDateTime.now())
            ));
        }

        sessions.sort(Comparator.comparing(ChatSessionInfo::getLastUpdated).reversed());
        return sessions;
    }

    private String buildTitle(List<ChatMessage> history) {
        for (ChatMessage message : history) {
            if (message.getRole() == ChatMessage.Role.USER && message.getContent() != null && !message.getContent().isBlank()) {
                String content = message.getContent().trim();
                return content.length() > 40 ? content.substring(0, 40) + "..." : content;
            }
        }
        return "New Chat";
    }
}
