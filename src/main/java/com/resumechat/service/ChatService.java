package com.resumechat.service;

import com.resumechat.agent.ChatAgent;
import com.resumechat.model.dto.ChatResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.util.Map;

@Service
@Slf4j
@RequiredArgsConstructor
public class ChatService {

    private final ChatAgent chatAgent;

    /**
     * 处理聊天消息
     */
    public ChatResponse processMessage(String sessionId, String message) {
        log.debug("Processing message for session {}: {}", sessionId, message);
        return chatAgent.processMessage(sessionId, message);
    }

    /**
     * 搜索简历
     */
    public ChatResponse searchResumes(String sessionId, String query) {
        log.debug("Searching resumes for session {}: {}", sessionId, query);
        return chatAgent.processMessage(sessionId, query);
    }

    /**
     * 搜索简历（带参数）
     */
    public ChatResponse searchResumes(String sessionId, String query, Map<String, Object> filters) {
        log.debug("Searching resumes with filters for session {}: {}", sessionId, query);
        // 这里可以添加带过滤器的搜索逻辑
        return chatAgent.processMessage(sessionId, query);
    }

    /**
     * 清理过期会话（定时任务）
     */
    @Scheduled(fixedDelay = 3600000) // 每小时清理一次
    public void cleanupExpiredSessions() {
        log.info("Cleaning up expired sessions");
        chatAgent.cleanupExpiredSessions(30 * 60 * 1000); // 30分钟超时
    }
}