package com.resumechat.agent;

import com.resumechat.model.dto.ChatResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.client.advisor.MessageChatMemoryAdvisor;
import org.springframework.ai.chat.memory.ChatMemory;
import org.springframework.ai.chat.memory.InMemoryChatMemory;
import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

@Component
@Slf4j
@RequiredArgsConstructor
public class ChatAgent {

    private final ChatClient chatClient;
    private final ResumeSearchAgent resumeSearchAgent;

    // 会话存储：sessionId -> ChatMemory
    private final Map<String, ChatMemory> sessionMemories = new ConcurrentHashMap<>();

    // 会话上下文：sessionId -> 上下文信息
    private final Map<String, SessionContext> sessionContexts = new ConcurrentHashMap<>();

    /**
     * 处理聊天消息
     */
    public ChatResponse processMessage(String sessionId, String message) {
        // 确保会话存在
        ensureSessionExists(sessionId);

        // 获取会话记忆和上下文
        ChatMemory chatMemory = sessionMemories.get(sessionId);
        SessionContext sessionContext = sessionContexts.get(sessionId);

        // 创建带记忆的ChatClient
        ChatClient memoryClient = chatClient.mutate()
                .defaultAdvisors(new MessageChatMemoryAdvisor(chatMemory))
                .build();

        try {
            // 检查消息类型
            MessageType messageType = analyzeMessageType(message, sessionContext);

            switch (messageType) {
                case RESUME_SEARCH:
                    return handleResumeSearch(sessionId, message, memoryClient, sessionContext);

                case CLARIFICATION:
                    return handleClarification(sessionId, message, memoryClient, sessionContext);

                case GENERAL_CHAT:
                    return handleGeneralChat(sessionId, message, memoryClient);

                case FOLLOW_UP:
                    return handleFollowUp(sessionId, message, memoryClient, sessionContext);

                default:
                    return handleGeneralChat(sessionId, message, memoryClient);
            }

        } catch (Exception e) {
            log.error("Error processing message for session {}", sessionId, e);
            return createErrorResponse("处理消息时出现错误: " + e.getMessage());
        }
    }

    /**
     * 分析消息类型
     */
    private MessageType analyzeMessageType(String message, SessionContext context) {
        // 使用AI判断消息类型
        String prompt = """
            分析以下用户消息的类型：

            消息：{message}

            之前的上下文：{context}

            请判断消息类型，返回以下之一：
            1. RESUME_SEARCH - 用户正在搜索简历或候选人
            2. CLARIFICATION - 用户正在回答澄清问题或提供更多细节
            3. FOLLOW_UP - 用户正在跟进之前的搜索结果（如"告诉我更多关于候选人A的信息"）
            4. GENERAL_CHAT - 一般聊天或问候

            只返回类型名称，不要其他内容。
            """;

        String previousContext = context != null ? context.getLastSearchQuery() : "无";

        String response = chatClient.prompt()
                .user(prompt
                        .replace("{message}", message)
                        .replace("{context}", previousContext))
                .call()
                .content()
                .trim();

        log.debug("Message type analysis: {} -> {}", message, response);

        try {
            return MessageType.valueOf(response.toUpperCase());
        } catch (IllegalArgumentException e) {
            // 如果AI返回了无效类型，根据关键词判断
            return inferMessageTypeFromKeywords(message);
        }
    }

    /**
     * 根据关键词推断消息类型
     */
    private MessageType inferMessageTypeFromKeywords(String message) {
        String lowerMessage = message.toLowerCase();

        // 搜索相关关键词
        String[] searchKeywords = {"找", "搜索", "招聘", "候选人", "简历", "开发", "工程师", "经验", "技能"};
        for (String keyword : searchKeywords) {
            if (lowerMessage.contains(keyword)) {
                return MessageType.RESUME_SEARCH;
            }
        }

        // 澄清相关关键词
        String[] clarificationKeywords = {"是", "不是", "有", "没有", "需要", "不需要", "要", "不要"};
        for (String keyword : clarificationKeywords) {
            if (lowerMessage.contains(keyword) && lowerMessage.length() < 20) {
                return MessageType.CLARIFICATION;
            }
        }

        // 跟进相关关键词
        String[] followUpKeywords = {"更多", "详细", "具体", "告诉", "介绍", "关于"};
        for (String keyword : followUpKeywords) {
            if (lowerMessage.contains(keyword)) {
                return MessageType.FOLLOW_UP;
            }
        }

        return MessageType.GENERAL_CHAT;
    }

    /**
     * 处理简历搜索
     */
    private ChatResponse handleResumeSearch(String sessionId, String message,
                                           ChatClient memoryClient,
                                           SessionContext context) {
        // 更新上下文
        context.setLastSearchQuery(message);
        context.setLastSearchTime(System.currentTimeMillis());

        // 提取搜索参数
        Map<String, Object> searchParams = extractSearchParams(message, context);

        // 执行搜索
        ChatResponse searchResponse = resumeSearchAgent.searchResumes(message, searchParams);

        // 如果需要澄清，直接返回
        if (searchResponse.isRequiresClarification()) {
            context.setAwaitingClarification(true);
            context.setClarificationQuestion(searchResponse.getClarificationQuestion());
            return searchResponse;
        }

        // 更新上下文中的搜索结果
        context.setLastSearchResults(searchResponse.getMatches());
        context.setAwaitingClarification(false);

        // 如果搜索结果为空，添加建议
        if (searchResponse.getMatches() == null || searchResponse.getMatches().isEmpty()) {
            String enhancedResponse = enhanceEmptyResultsResponse(searchResponse.getMessage(), message);
            searchResponse.setMessage(enhancedResponse);
        }

        return searchResponse;
    }

    /**
     * 处理澄清
     */
    private ChatResponse handleClarification(String sessionId, String message,
                                            ChatClient memoryClient,
                                            SessionContext context) {
        if (!context.isAwaitingClarification()) {
            // 如果不是在等待澄清，当作一般聊天处理
            return handleGeneralChat(sessionId, message, memoryClient);
        }

        // 合并澄清信息到之前的查询
        String originalQuery = context.getLastSearchQuery();
        String clarifiedQuery = originalQuery + "。具体要求：" + message;

        // 清除澄清状态
        context.setAwaitingClarification(false);
        context.setClarificationQuestion(null);

        // 使用澄清后的查询重新搜索
        return handleResumeSearch(sessionId, clarifiedQuery, memoryClient, context);
    }

    /**
     * 处理跟进问题
     */
    private ChatResponse handleFollowUp(String sessionId, String message,
                                       ChatClient memoryClient,
                                       SessionContext context) {
        // 检查是否有之前的搜索结果
        if (context.getLastSearchResults() == null || context.getLastSearchResults().isEmpty()) {
            return ChatResponse.builder()
                    .message("我还没有进行过搜索。请先告诉我您要找什么样的候选人。")
                    .build();
        }

        // 使用AI处理跟进问题
        String prompt = """
            用户正在询问关于之前搜索结果的跟进问题。

            之前的搜索结果：
            {searchResults}

            用户的问题：{question}

            请基于搜索结果回答用户的问题，提供详细、有用的信息。
            如果用户询问特定候选人，请提供该候选人的详细信息。
            """;

        String searchResults = formatSearchResultsForPrompt(context.getLastSearchResults());

        String response = memoryClient.prompt()
                .system(prompt
                        .replace("{searchResults}", searchResults)
                        .replace("{question}", message))
                .call()
                .content();

        return ChatResponse.builder()
                .message(response)
                .queryType("follow_up")
                .build();
    }

    /**
     * 处理一般聊天
     */
    private ChatResponse handleGeneralChat(String sessionId, String message,
                                          ChatClient memoryClient) {
        String response = memoryClient.prompt()
                .user(message)
                .call()
                .content();

        return ChatResponse.builder()
                .message(response)
                .queryType("general")
                .build();
    }

    /**
     * 提取搜索参数
     */
    private Map<String, Object> extractSearchParams(String message, SessionContext context) {
        Map<String, Object> params = new HashMap<>();

        // 这里可以添加更复杂的参数提取逻辑
        // 例如从消息中提取技能、经验等

        return params;
    }

    /**
     * 增强空结果响应
     */
    private String enhanceEmptyResultsResponse(String originalResponse, String query) {
        String prompt = """
            用户搜索简历但没有找到结果。

            原始查询：{query}
            原始响应：{response}

            请生成一个更友好、更有帮助的响应，包括：
            1. 承认没有找到结果
            2. 提供改进搜索的建议
            3. 询问是否需要帮助调整搜索条件
            4. 保持积极、有帮助的语气
            """;

        return chatClient.prompt()
                .user(prompt
                        .replace("{query}", query)
                        .replace("{response}", originalResponse))
                .call()
                .content();
    }

    /**
     * 格式化搜索结果用于提示
     */
    private String formatSearchResultsForPrompt(java.util.List<ChatResponse.ResumeMatch> results) {
        if (results == null || results.isEmpty()) {
            return "无搜索结果";
        }

        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < results.size(); i++) {
            ChatResponse.ResumeMatch match = results.get(i);
            sb.append(i + 1).append(". ").append(match.getCandidateName())
                    .append(" - ").append(match.getCurrentPosition())
                    .append(" at ").append(match.getCurrentCompany())
                    .append(" (匹配度: ").append(String.format("%.1f", match.getMatchScore() * 100)).append("%")
                    .append(")\n");

            if (match.getMatchedSkills() != null && !match.getMatchedSkills().isEmpty()) {
                sb.append("   技能: ").append(String.join(", ", match.getMatchedSkills())).append("\n");
            }

            sb.append("\n");
        }

        return sb.toString();
    }

    /**
     * 确保会话存在
     */
    private void ensureSessionExists(String sessionId) {
        sessionMemories.computeIfAbsent(sessionId, id -> new InMemoryChatMemory());
        sessionContexts.computeIfAbsent(sessionId, id -> new SessionContext());
    }

    /**
     * 创建错误响应
     */
    private ChatResponse createErrorResponse(String errorMessage) {
        return ChatResponse.builder()
                .message("抱歉，处理您的消息时出现了错误: " + errorMessage)
                .queryType("error")
                .build();
    }

    /**
     * 生成新的会话ID
     */
    public String generateSessionId() {
        return UUID.randomUUID().toString();
    }

    /**
     * 清理过期会话
     */
    public void cleanupExpiredSessions(long timeoutMs) {
        long currentTime = System.currentTimeMillis();
        sessionContexts.entrySet().removeIf(entry -> {
            SessionContext context = entry.getValue();
            return (currentTime - context.getLastActivityTime()) > timeoutMs;
        });

        // 同时清理对应的记忆
        sessionMemories.keySet().retainAll(sessionContexts.keySet());
    }

    /**
     * 消息类型枚举
     */
    private enum MessageType {
        RESUME_SEARCH,
        CLARIFICATION,
        GENERAL_CHAT,
        FOLLOW_UP
    }

    /**
     * 会话上下文类
     */
    private static class SessionContext {
        private String lastSearchQuery;
        private java.util.List<ChatResponse.ResumeMatch> lastSearchResults;
        private boolean awaitingClarification = false;
        private String clarificationQuestion;
        private long lastActivityTime = System.currentTimeMillis();
        private long lastSearchTime = 0;

        // Getters and Setters
        public String getLastSearchQuery() {
            return lastSearchQuery;
        }

        public void setLastSearchQuery(String lastSearchQuery) {
            this.lastSearchQuery = lastSearchQuery;
            this.lastActivityTime = System.currentTimeMillis();
        }

        public java.util.List<ChatResponse.ResumeMatch> getLastSearchResults() {
            return lastSearchResults;
        }

        public void setLastSearchResults(java.util.List<ChatResponse.ResumeMatch> lastSearchResults) {
            this.lastSearchResults = lastSearchResults;
            this.lastActivityTime = System.currentTimeMillis();
        }

        public boolean isAwaitingClarification() {
            return awaitingClarification;
        }

        public void setAwaitingClarification(boolean awaitingClarification) {
            this.awaitingClarification = awaitingClarification;
            this.lastActivityTime = System.currentTimeMillis();
        }

        public String getClarificationQuestion() {
            return clarificationQuestion;
        }

        public void setClarificationQuestion(String clarificationQuestion) {
            this.clarificationQuestion = clarificationQuestion;
            this.lastActivityTime = System.currentTimeMillis();
        }

        public long getLastActivityTime() {
            return lastActivityTime;
        }

        public long getLastSearchTime() {
            return lastSearchTime;
        }

        public void setLastSearchTime(long lastSearchTime) {
            this.lastSearchTime = lastSearchTime;
            this.lastActivityTime = System.currentTimeMillis();
        }
    }
}