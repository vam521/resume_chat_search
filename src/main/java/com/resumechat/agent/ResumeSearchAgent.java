package com.resumechat.agent;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.resumechat.config.AppConfig;
import com.resumechat.model.dto.ChatResponse;
import com.resumechat.model.entity.Resume;
import com.resumechat.service.ResumeService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.model.ChatResponse;
import org.springframework.ai.chat.prompt.Prompt;
import org.springframework.ai.chat.prompt.PromptTemplate;
import org.springframework.stereotype.Component;

import java.util.*;
import java.util.stream.Collectors;

@Component
@Slf4j
@RequiredArgsConstructor
public class ResumeSearchAgent {

    private final ChatClient chatClient;
    private final ResumeService resumeService;
    private final AppConfig.AgentProperties agentProperties;
    private final ObjectMapper objectMapper = new ObjectMapper();

    /**
     * 搜索简历并生成自然语言响应
     */
    public ChatResponse searchResumes(String query, Map<String, Object> filters) {
        long startTime = System.currentTimeMillis();

        try {
            // 1. 解析用户查询
            QueryParsingResult parsedQuery = parseUserQuery(query);
            log.debug("Parsed query: {}", parsedQuery);

            // 2. 如果需要澄清，返回澄清问题
            if (parsedQuery.isRequiresClarification()) {
                return createClarificationResponse(parsedQuery);
            }

            // 3. 执行搜索
            List<Resume> searchResults = executeSearch(parsedQuery, filters);
            log.debug("Found {} resumes", searchResults.size());

            // 4. 生成自然语言响应
            String responseText = generateResponse(parsedQuery, searchResults);

            // 5. 构建响应对象
            long processingTime = System.currentTimeMillis() - startTime;
            return buildChatResponse(query, responseText, searchResults, parsedQuery, processingTime);

        } catch (Exception e) {
            log.error("Error searching resumes", e);
            return createErrorResponse(query, e.getMessage());
        }
    }

    /**
     * 解析用户查询
     */
    private QueryParsingResult parseUserQuery(String query) {
        String promptTemplate = """
            请分析以下简历搜索查询，提取关键信息：

            用户查询：{query}

            请提取以下信息：
            1. 所需技能（技术栈）
            2. 经验级别（junior, mid, senior等）
            3. 职位类型（backend, frontend, fullstack等）
            4. 经验年限要求
            5. 地点要求
            6. 其他关键要求

            如果查询不明确或需要更多信息，请设置requiresClarification为true并提供clarificationQuestion。

            以JSON格式返回：
            {
              "originalQuery": "原始查询",
              "skills": ["skill1", "skill2"],
              "experienceLevel": "junior|mid|senior",
              "positionType": "backend|frontend|fullstack|etc",
              "yearsOfExperience": 数字,
              "location": "地点",
              "otherRequirements": ["req1", "req2"],
              "queryType": "search|clarification|general",
              "confidence": 0.0-1.0,
              "requiresClarification": true|false,
              "clarificationQuestion": "澄清问题（如果需要）"
            }
            """;

        Prompt prompt = new PromptTemplate(promptTemplate)
                .create(Map.of("query", query));

        ChatResponse aiResponse = chatClient.prompt(prompt)
                .call()
                .chatResponse();

        String jsonResponse = aiResponse.getResult().getOutput().getContent();
        log.debug("AI parsing response: {}", jsonResponse);

        try {
            return objectMapper.readValue(jsonResponse, QueryParsingResult.class);
        } catch (JsonProcessingException e) {
            log.error("Failed to parse AI response: {}", jsonResponse, e);
            // 返回默认结果
            return QueryParsingResult.builder()
                    .originalQuery(query)
                    .skills(Collections.emptyList())
                    .otherRequirements(Collections.emptyList())
                    .confidence(0.5)
                    .requiresClarification(true)
                    .clarificationQuestion("请更具体地描述您要找的候选人，例如：'有Java和Spring Boot经验的后端开发'")
                    .build();
        }
    }

    /**
     * 执行搜索
     */
    private List<Resume> executeSearch(QueryParsingResult parsedQuery, Map<String, Object> filters) {
        List<Resume> allResults = new ArrayList<>();

        // 1. 关键词搜索
        if (parsedQuery.hasSkills() || parsedQuery.getPositionType() != null) {
            List<Resume> keywordResults = resumeService.searchByKeywords(
                    parsedQuery.getSkills(),
                    parsedQuery.getPositionType(),
                    parsedQuery.getLocation(),
                    filters
            );
            allResults.addAll(keywordResults);
        }

        // 2. 语义搜索（如果启用）
        if (agentProperties.getEnableSemanticSearch() && parsedQuery.getOriginalQuery() != null) {
            List<Resume> semanticResults = resumeService.semanticSearch(
                    parsedQuery.getOriginalQuery(),
                    filters
            );
            allResults.addAll(semanticResults);
        }

        // 3. 去重和排序
        return mergeAndRankResults(allResults, parsedQuery);
    }

    /**
     * 合并和排序结果
     */
    private List<Resume> mergeAndRankResults(List<Resume> results, QueryParsingResult parsedQuery) {
        // 使用LinkedHashMap保持插入顺序并去重
        Map<Long, Resume> uniqueResults = new LinkedHashMap<>();

        for (Resume resume : results) {
            uniqueResults.putIfAbsent(resume.getId(), resume);
        }

        // 转换为列表并排序
        return uniqueResults.values().stream()
                .sorted((r1, r2) -> {
                    // 根据匹配度排序（这里可以实现更复杂的排序逻辑）
                    double score1 = calculateMatchScore(r1, parsedQuery);
                    double score2 = calculateMatchScore(r2, parsedQuery);
                    return Double.compare(score2, score1); // 降序
                })
                .limit(agentProperties.getMaxResults())
                .collect(Collectors.toList());
    }

    /**
     * 计算匹配度分数
     */
    private double calculateMatchScore(Resume resume, QueryParsingResult parsedQuery) {
        double score = 0.0;

        // 技能匹配
        if (parsedQuery.hasSkills()) {
            List<String> resumeSkills = resume.getAllSkillNames();
            for (String requiredSkill : parsedQuery.getSkills()) {
                if (resumeSkills.stream().anyMatch(skill ->
                    skill.toLowerCase().contains(requiredSkill.toLowerCase()))) {
                    score += 0.3;
                }
            }
        }

        // 职位类型匹配
        if (parsedQuery.getPositionType() != null && resume.getCurrentPosition() != null) {
            if (resume.getCurrentPosition().toLowerCase().contains(
                    parsedQuery.getPositionType().toLowerCase())) {
                score += 0.2;
            }
        }

        // 经验级别匹配
        if (parsedQuery.getExperienceLevel() != null && resume.getExperienceLevel() != null) {
            // 这里可以添加更复杂的经验级别匹配逻辑
            score += 0.2;
        }

        // 地点匹配
        if (parsedQuery.hasLocation() && resume.getLocation() != null) {
            if (resume.getLocation().toLowerCase().contains(
                    parsedQuery.getLocation().toLowerCase())) {
                score += 0.1;
            }
        }

        return Math.min(score, 1.0);
    }

    /**
     * 生成自然语言响应
     */
    private String generateResponse(QueryParsingResult parsedQuery, List<Resume> results) {
        if (results.isEmpty()) {
            return "抱歉，没有找到匹配的候选人。请尝试调整搜索条件。";
        }

        String promptTemplate = """
            基于以下搜索结果，生成一个友好的、信息丰富的回答：

            用户查询：{query}
            找到的候选人数量：{count}

            候选人信息：
            {candidates}

            请生成一个回答，包括：
            1. 简要总结找到的候选人
            2. 每个候选人的关键匹配点
            3. 推荐理由
            4. 建议的后续问题或操作

            使用自然、对话式的语气，保持专业但友好。
            """;

        String candidatesInfo = formatCandidatesInfo(results);

        Prompt prompt = new PromptTemplate(promptTemplate)
                .create(Map.of(
                        "query", parsedQuery.getOriginalQuery(),
                        "count", results.size(),
                        "candidates", candidatesInfo
                ));

        return chatClient.prompt(prompt)
                .call()
                .content();
    }

    /**
     * 格式化候选人信息
     */
    private String formatCandidatesInfo(List<Resume> results) {
        StringBuilder sb = new StringBuilder();

        for (int i = 0; i < results.size(); i++) {
            Resume resume = results.get(i);
            sb.append(i + 1).append(". ").append(resume.getCandidateName())
                    .append(" - ").append(resume.getCurrentPosition())
                    .append(" at ").append(resume.getCurrentCompany())
                    .append("\n");

            if (resume.getSummary() != null) {
                sb.append("   简介: ").append(resume.getSummary()).append("\n");
            }

            if (!resume.getSkills().isEmpty()) {
                sb.append("   技能: ");
                List<String> skillNames = resume.getSkills().stream()
                        .map(skill -> skill.getName())
                        .limit(5)
                        .collect(Collectors.toList());
                sb.append(String.join(", ", skillNames)).append("\n");
            }

            sb.append("\n");
        }

        return sb.toString();
    }

    /**
     * 构建聊天响应
     */
    private ChatResponse buildChatResponse(String query, String responseText,
                                          List<Resume> results,
                                          QueryParsingResult parsedQuery,
                                          long processingTime) {

        List<ChatResponse.ResumeMatch> matches = results.stream()
                .map(resume -> ChatResponse.ResumeMatch.builder()
                        .resumeId(resume.getId())
                        .candidateName(resume.getCandidateName())
                        .email(resume.getEmail())
                        .currentPosition(resume.getCurrentPosition())
                        .currentCompany(resume.getCurrentCompany())
                        .matchScore(calculateMatchScore(resume, parsedQuery))
                        .matchedSkills(resume.getAllSkillNames())
                        .matchedExperiences(resume.getAllCompanyNames())
                        .summary(resume.getSummary())
                        .build())
                .collect(Collectors.toList());

        ChatResponse.Metadata metadata = ChatResponse.Metadata.builder()
                .totalMatches(results.size())
                .resultsShown(Math.min(results.size(), agentProperties.getMaxResults()))
                .processingTimeMs(processingTime)
                .searchMethod(agentProperties.getEnableSemanticSearch() ? "hybrid" : "keyword")
                .build();

        return ChatResponse.builder()
                .message(responseText)
                .matches(matches)
                .queryType(parsedQuery.getQueryType())
                .requiresClarification(parsedQuery.isRequiresClarification())
                .clarificationQuestion(parsedQuery.getClarificationQuestion())
                .metadata(metadata)
                .build();
    }

    /**
     * 创建澄清响应
     */
    private ChatResponse createClarificationResponse(QueryParsingResult parsedQuery) {
        return ChatResponse.builder()
                .message("为了更好地帮您找到合适的候选人，我需要一些澄清：")
                .requiresClarification(true)
                .clarificationQuestion(parsedQuery.getClarificationQuestion())
                .queryType("clarification")
                .build();
    }

    /**
     * 创建错误响应
     */
    private ChatResponse createErrorResponse(String query, String errorMessage) {
        return ChatResponse.builder()
                .message("抱歉，处理您的查询时出现了错误: " + errorMessage +
                        "\n请尝试重新表述您的查询或稍后再试。")
                .queryType("error")
                .build();
    }
}