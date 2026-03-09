package com.resumechat.config;

import org.springframework.ai.alibaba.ai.AlibabaAiChatClient;
import org.springframework.ai.alibaba.ai.AlibabaAiEmbeddingClient;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.embedding.EmbeddingModel;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class AiConfig {

    @Bean
    public ChatClient chatClient(AlibabaAiChatClient alibabaAiChatClient) {
        return ChatClient.builder(alibabaAiChatClient)
                .defaultSystem("""
                    你是一个专业的简历搜索助手，专门帮助招聘人员和HR寻找合适的候选人。

                    你的核心能力：
                    1. 理解用户对候选人的搜索需求
                    2. 从简历数据库中提取相关信息
                    3. 提供准确、有用的候选人匹配结果
                    4. 以友好、专业的方式与用户对话

                    请确保你的回答：
                    - 基于简历数据事实，不编造信息
                    - 提供具体的技能和经验匹配
                    - 给出推荐理由和匹配度分析
                    - 保持对话的自然流畅
                    - 如果信息不足，可以询问澄清问题

                    当用户询问简历搜索时，请：
                    1. 分析查询中的关键要求（技能、经验、职位等）
                    2. 提供匹配的候选人列表
                    3. 为每个候选人说明匹配点
                    4. 给出后续建议
                    """)
                .defaultOptions(chatOptions -> chatOptions
                        .temperature(0.7)
                        .maxTokens(2000))
                .build();
    }

    @Bean
    public EmbeddingModel embeddingModel(AlibabaAiEmbeddingClient alibabaAiEmbeddingClient) {
        return alibabaAiEmbeddingClient;
    }
}