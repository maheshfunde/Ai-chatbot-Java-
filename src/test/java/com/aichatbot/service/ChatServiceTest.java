package com.aichatbot.service;

import com.aichatbot.model.ChatRequest;
import com.aichatbot.model.ChatResponse;
import dev.langchain4j.model.chat.ChatLanguageModel;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ChatServiceTest {

    @Mock
    private ChatLanguageModel chatLanguageModel;

    private ChatMemoryService memoryService;
    private ChatService chatService;

    @BeforeEach
    void setUp() {
        memoryService = new ChatMemoryService();
        chatService = new ChatService(chatLanguageModel, memoryService);
        ReflectionTestUtils.setField(chatService, "systemPrompt", "You are a helpful assistant.");
    }

    @Test
    void shouldReturnSuccessfulResponse() {
        when(chatLanguageModel.generate(anyString()))
                .thenReturn("Java is a programming language.");

        ChatRequest request = new ChatRequest("What is Java?", null);
        ChatResponse response = chatService.chat(request);

        assertTrue(response.isSuccess());
        assertEquals("Java is a programming language.", response.getMessage());
        assertNotNull(response.getSessionId());
    }

    @Test
    void shouldMaintainSessionAcrossMessages() {
        when(chatLanguageModel.generate(anyString()))
                .thenReturn("Response 1")
                .thenReturn("Response 2");

        ChatRequest request1 = new ChatRequest("First message", null);
        ChatResponse response1 = chatService.chat(request1);

        ChatRequest request2 = new ChatRequest("Second message", response1.getSessionId());
        ChatResponse response2 = chatService.chat(request2);

        assertEquals(response1.getSessionId(), response2.getSessionId());
    }

    @Test
    void shouldHandleErrorGracefully() {
        when(chatLanguageModel.generate(anyString()))
                .thenThrow(new RuntimeException("Model unavailable"));

        ChatRequest request = new ChatRequest("Hello", null);
        ChatResponse response = chatService.chat(request);

        assertFalse(response.isSuccess());
        assertNotNull(response.getError());
    }

    @Test
    void shouldCreateNewSession() {
        String sessionId = chatService.createNewSession();
        assertNotNull(sessionId);
    }
}