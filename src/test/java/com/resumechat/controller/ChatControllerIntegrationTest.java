package com.resumechat.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.resumechat.model.dto.ChatRequest;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class ChatControllerIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    void testSendMessage() throws Exception {
        ChatRequest request = ChatRequest.builder()
                .message("你好，请帮我找Java开发工程师")
                .build();

        mockMvc.perform(post("/api/v1/chat/message")
                        .header("X-Session-Id", "test-session-123")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.sessionId").value("test-session-123"))
                .andExpect(jsonPath("$.message").exists());
    }

    @Test
    void testSendMessageWithoutSessionId() throws Exception {
        ChatRequest request = ChatRequest.builder()
                .message("测试消息")
                .build();

        mockMvc.perform(post("/api/v1/chat/message")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.sessionId").exists())
                .andExpect(jsonPath("$.message").exists());
    }

    @Test
    void testSearchResumes() throws Exception {
        ChatRequest request = ChatRequest.builder()
                .message("找有Spring Boot经验的开发者")
                .build();

        mockMvc.perform(post("/api/v1/chat/search")
                        .header("X-Session-Id", "test-session-123")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.sessionId").value("test-session-123"))
                .andExpect(jsonPath("$.message").exists());
    }

    @Test
    void testCreateSession() throws Exception {
        mockMvc.perform(post("/api/v1/chat/session"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.sessionId").exists())
                .andExpect(jsonPath("$.message").exists());
    }

    @Test
    void testHealthCheck() throws Exception {
        mockMvc.perform(get("/api/v1/chat/health"))
                .andExpect(status().isOk())
                .andExpect(content().string("Resume Chat Agent is running"));
    }

    @Test
    void testSendMessageWithEmptyMessage() throws Exception {
        ChatRequest request = ChatRequest.builder()
                .message("")
                .build();

        mockMvc.perform(post("/api/v1/chat/message")
                        .header("X-Session-Id", "test-session-123")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest());
    }

    @Test
    void testSendMessageWithNullMessage() throws Exception {
        ChatRequest request = ChatRequest.builder().build();

        mockMvc.perform(post("/api/v1/chat/message")
                        .header("X-Session-Id", "test-session-123")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest());
    }
}