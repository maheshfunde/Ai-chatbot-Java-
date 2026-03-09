package com.aichatbot.service;

import com.aichatbot.model.ChatMessage;
import com.aichatbot.model.ChatRequest;
import com.aichatbot.model.ChatResponse;
import com.aichatbot.model.ChatSessionInfo;
import dev.langchain4j.model.chat.ChatLanguageModel;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class ChatService {

    private static final Logger logger = LoggerFactory.getLogger(ChatService.class);

    private final ChatLanguageModel chatModel;
    private final ChatMemoryService memoryService;

    @Value("${ai.system-prompt}")
    private String systemPrompt;

    public ChatService(ChatLanguageModel chatModel, ChatMemoryService memoryService) {
        this.chatModel = chatModel;
        this.memoryService = memoryService;
    }

    public ChatResponse chat(ChatRequest request) {
        try {
            // Get or create session
            String sessionId = request.getSessionId();
            if (sessionId == null || !memoryService.sessionExists(sessionId)) {
                sessionId = memoryService.createSession();
            }

            // Save user message to history
            memoryService.addMessage(sessionId,
                    new ChatMessage(ChatMessage.Role.USER, request.getMessage()));

            // Build the full prompt with system prompt + history + new message
            String fullPrompt = buildFullPrompt(sessionId, request.getMessage());

            logger.info("Processing chat request for session: {}", sessionId);

            // Call the AI model
            String aiResponse = chatModel.generate(fullPrompt);

            // Save assistant response to history
            memoryService.addMessage(sessionId,
                    new ChatMessage(ChatMessage.Role.ASSISTANT, aiResponse));

            logger.info("Successfully generated response for session: {}", sessionId);

            return ChatResponse.success(aiResponse, sessionId);

        } catch (Exception e) {
            logger.error("Error processing chat request: {}", e.getMessage(), e);
            return ChatResponse.error("Sorry, I encountered an error. Please try again. "
                    + "Make sure Ollama is running on localhost:11434");
        }
    }

    private String buildFullPrompt(String sessionId, String userMessage) {
        String context = memoryService.buildContext(sessionId);

        StringBuilder prompt = new StringBuilder();
        prompt.append("System: ").append(systemPrompt).append("\n\n");

        if (!context.isEmpty()) {
            prompt.append("Previous conversation:\n").append(context).append("\n");
        }

        prompt.append("User: ").append(userMessage).append("\nAssistant:");

        return prompt.toString();
    }

    public String createNewSession() {
        return memoryService.createSession();
    }

    public void clearSession(String sessionId) {
        memoryService.clearSession(sessionId);
    }

    public List<ChatMessage> getSessionHistory(String sessionId) {
        return memoryService.getHistory(sessionId);
    }

    public List<ChatSessionInfo> getSessions() {
        return memoryService.getSessions();
    }
}
