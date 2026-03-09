package com.resumechat.agent;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class QueryParsingResult {

    private String originalQuery;
    private List<String> skills;
    private String experienceLevel; // junior, mid, senior, etc.
    private String positionType; // backend, frontend, fullstack, etc.
    private Integer yearsOfExperience;
    private String location;
    private List<String> otherRequirements;
    private String queryType; // search, clarification, general, etc.

    // 解析置信度
    @Builder.Default
    private Double confidence = 1.0;

    // 是否需要澄清
    @Builder.Default
    private Boolean requiresClarification = false;

    private String clarificationQuestion;

    // 验证方法
    public boolean isValid() {
        return confidence >= 0.5 &&
               (skills != null && !skills.isEmpty()) ||
               positionType != null ||
               experienceLevel != null;
    }

    public boolean hasSkills() {
        return skills != null && !skills.isEmpty();
    }

    public boolean hasLocation() {
        return location != null && !location.trim().isEmpty();
    }

    public boolean hasExperienceRequirement() {
        return experienceLevel != null || yearsOfExperience != null;
    }
}