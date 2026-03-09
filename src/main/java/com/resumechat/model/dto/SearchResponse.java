package com.resumechat.model.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SearchResponse {

    private List<ResumeResult> results;

    private PaginationInfo pagination;

    private SearchMetadata metadata;

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class ResumeResult {
        private Long id;
        private String candidateName;
        private String email;
        private String phone;
        private String location;
        private String currentPosition;
        private String currentCompany;
        private Integer totalYearsExperience;
        private String experienceLevel;
        private List<String> topSkills;
        private List<String> recentCompanies;
        private Double matchScore;
        private String summary;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class PaginationInfo {
        private Integer page;
        private Integer size;
        private Long totalElements;
        private Integer totalPages;
        private Boolean hasNext;
        private Boolean hasPrevious;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class SearchMetadata {
        private String searchMethod;
        private Long processingTimeMs;
        private String queryParsed;
        private List<String> searchCriteria;
    }
}