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
public class SearchRequest {

    private String query; // 自然语言查询

    private List<String> skills;

    private List<String> companies;

    private List<String> positions;

    private Integer minYearsExperience;

    private Integer maxYearsExperience;

    private String location;

    private String educationLevel;

    private String experienceLevel; // ENTRY, JUNIOR, MID, SENIOR, etc.

    private Boolean activeOnly = true;

    @Builder.Default
    private Integer page = 0;

    @Builder.Default
    private Integer size = 10;

    @Builder.Default
    private SearchMethod searchMethod = SearchMethod.HYBRID;

    public enum SearchMethod {
        KEYWORD,
        SEMANTIC,
        HYBRID
    }
}