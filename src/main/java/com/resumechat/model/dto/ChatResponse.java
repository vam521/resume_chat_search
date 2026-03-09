package com.resumechat.model.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
public class ChatResponse {

    private String sessionId;

    @Builder.Default
    private LocalDateTime timestamp = LocalDateTime.now();

    private String message;

    private List<ResumeMatch> matches;

    private String queryType; // search, general, clarification, etc.

    private Boolean requiresClarification = false;

    private String clarificationQuestion;

    private Metadata metadata;

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class ResumeMatch {
        private Long resumeId;
        private String candidateName;
        private String email;
        private String currentPosition;
        private String currentCompany;
        private Double matchScore;
        private List<String> matchedSkills;
        private List<String> matchedExperiences;
        private String summary;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class Metadata {
        private Integer totalMatches;
        private Integer resultsShown;
        private Long processingTimeMs;
        private String searchMethod; // keyword, semantic, hybrid
    }
}