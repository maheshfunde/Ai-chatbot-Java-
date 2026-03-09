package com.aichatbot.controller;

import com.aichatbot.model.ChatRequest;
import com.aichatbot.model.ChatResponse;
import com.aichatbot.model.ChatMessage;
import com.aichatbot.model.ChatSessionInfo;
import com.aichatbot.service.ChatService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/chat")
@CrossOrigin(origins = "*")  // Allow frontend access
public class ChatController {

    private final ChatService chatService;

    public ChatController(ChatService chatService) {
        this.chatService = chatService;
    }

    /**
     * POST /api/chat/send
     * Main endpoint to send a message and get AI response
     */
    @PostMapping("/send")
    public ResponseEntity<ChatResponse> sendMessage(@Valid @RequestBody ChatRequest request) {
        ChatResponse response = chatService.chat(request);

        if (response.isSuccess()) {
            return ResponseEntity.ok(response);
        } else {
            return ResponseEntity.internalServerError().body(response);
        }
    }

    /**
     * POST /api/chat/new-session
     * Create a new chat session
     */
    @PostMapping("/new-session")
    public ResponseEntity<Map<String, String>> newSession() {
        String sessionId = chatService.createNewSession();
        return ResponseEntity.ok(Map.of("sessionId", sessionId));
    }

    /**
     * GET /api/chat/sessions
     * List all chat sessions for sidebar selection
     */
    @GetMapping("/sessions")
    public ResponseEntity<List<ChatSessionInfo>> getSessions() {
        return ResponseEntity.ok(chatService.getSessions());
    }

    /**
     * GET /api/chat/session/{sessionId}/history
     * Load full chat history for a selected session
     */
    @GetMapping("/session/{sessionId}/history")
    public ResponseEntity<List<ChatMessage>> getSessionHistory(@PathVariable String sessionId) {
        return ResponseEntity.ok(chatService.getSessionHistory(sessionId));
    }

    /**
     * DELETE /api/chat/session/{sessionId}
     * Clear a chat session
     */
    @DeleteMapping("/session/{sessionId}")
    public ResponseEntity<Map<String, String>> clearSession(@PathVariable String sessionId) {
        chatService.clearSession(sessionId);
        return ResponseEntity.ok(Map.of("message", "Session cleared"));
    }

    /**
     * GET /api/chat/health
     * Health check endpoint
     */
    @GetMapping("/health")
    public ResponseEntity<Map<String, String>> health() {
        return ResponseEntity.ok(Map.of(
                "status", "running",
                "model", "ollama/llama3"
        ));
    }
}
