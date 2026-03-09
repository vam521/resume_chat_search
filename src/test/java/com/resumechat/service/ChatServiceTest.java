package com.resumechat.service;

import com.resumechat.agent.ChatAgent;
import com.resumechat.model.dto.ChatResponse;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ChatServiceTest {

    @Mock
    private ChatAgent chatAgent;

    @InjectMocks
    private ChatService chatService;

    private ChatResponse testResponse;

    @BeforeEach
    void setUp() {
        testResponse = ChatResponse.builder()
                .sessionId("test-session-123")
                .message("找到3个匹配的候选人")
                .build();
    }

    @Test
    void testProcessMessage() {
        // 模拟行为
        when(chatAgent.processMessage(anyString(), anyString())).thenReturn(testResponse);

        // 执行测试
        var result = chatService.processMessage("test-session-123", "找Java开发工程师");

        // 验证结果
        assertNotNull(result);
        assertEquals("test-session-123", result.getSessionId());
        assertEquals("找到3个匹配的候选人", result.getMessage());

        // 验证方法调用
        verify(chatAgent, times(1)).processMessage("test-session-123", "找Java开发工程师");
    }

    @Test
    void testSearchResumes() {
        // 模拟行为
        when(chatAgent.processMessage(anyString(), anyString())).thenReturn(testResponse);

        // 执行测试
        var result = chatService.searchResumes("test-session-123", "有Spring Boot经验的开发者");

        // 验证结果
        assertNotNull(result);
        assertEquals("test-session-123", result.getSessionId());
        assertEquals("找到3个匹配的候选人", result.getMessage());

        // 验证方法调用
        verify(chatAgent, times(1)).processMessage("test-session-123", "有Spring Boot经验的开发者");
    }

    @Test
    void testSearchResumesWithFilters() {
        // 模拟行为
        when(chatAgent.processMessage(anyString(), anyString())).thenReturn(testResponse);

        // 执行测试
        var result = chatService.searchResumes("test-session-123", "找Java开发", null);

        // 验证结果
        assertNotNull(result);
        assertEquals("test-session-123", result.getSessionId());

        // 验证方法调用
        verify(chatAgent, times(1)).processMessage("test-session-123", "找Java开发");
    }

    @Test
    void testCleanupExpiredSessions() {
        // 执行测试（无返回值的方法）
        chatService.cleanupExpiredSessions();

        // 验证方法调用
        verify(chatAgent, times(1)).cleanupExpiredSessions(30 * 60 * 1000);
    }

    @Test
    void testProcessMessageWithEmptySessionId() {
        // 模拟行为
        when(chatAgent.processMessage(anyString(), anyString())).thenReturn(testResponse);

        // 执行测试
        var result = chatService.processMessage("", "测试消息");

        // 验证结果
        assertNotNull(result);
        assertEquals("test-session-123", result.getSessionId());

        // 验证方法调用
        verify(chatAgent, times(1)).processMessage("", "测试消息");
    }

    @Test
    void testProcessMessageWithNullSessionId() {
        // 模拟行为
        when(chatAgent.processMessage(anyString(), anyString())).thenReturn(testResponse);

        // 执行测试
        var result = chatService.processMessage(null, "测试消息");

        // 验证结果
        assertNotNull(result);
        assertEquals("test-session-123", result.getSessionId());

        // 验证方法调用
        verify(chatAgent, times(1)).processMessage(null, "测试消息");
    }

    @Test
    void testProcessMessageWithEmptyMessage() {
        // 准备测试响应
        ChatResponse emptyResponse = ChatResponse.builder()
                .sessionId("test-session-123")
                .message("")
                .build();

        // 模拟行为
        when(chatAgent.processMessage(anyString(), anyString())).thenReturn(emptyResponse);

        // 执行测试
        var result = chatService.processMessage("test-session-123", "");

        // 验证结果
        assertNotNull(result);
        assertEquals("test-session-123", result.getSessionId());
        assertTrue(result.getMessage().isEmpty());

        // 验证方法调用
        verify(chatAgent, times(1)).processMessage("test-session-123", "");
    }
}