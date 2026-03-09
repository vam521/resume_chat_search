package com.resumechat.model.vo;

import com.resumechat.model.enums.ExperienceLevel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ResumeVO {

    private Long id;
    private String candidateName;
    private String email;
    private String phone;
    private String location;
    private LocalDate dateOfBirth;
    private ExperienceLevel experienceLevel;
    private Integer totalYearsExperience;
    private String currentPosition;
    private String currentCompany;
    private String expectedSalary;
    private String noticePeriod;
    private String summary;
    private Boolean isActive;
    private LocalDate lastUpdated;

    private List<ExperienceVO> experiences;
    private List<EducationVO> educations;
    private List<SkillVO> skills;
    private List<ProjectVO> projects;

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class ExperienceVO {
        private String company;
        private String position;
        private String location;
        private LocalDate startDate;
        private LocalDate endDate;
        private Boolean isCurrent;
        private String description;
        private String achievements;
        private List<String> skillsUsed;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class EducationVO {
        private String institution;
        private String degree;
        private String major;
        private LocalDate startDate;
        private LocalDate endDate;
        private Boolean isCurrent;
        private Double gpa;
        private Double gpaScale;
        private String description;
        private String honors;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class SkillVO {
        private String name;
        private String level;
        private Integer yearsOfExperience;
        private String category;
        private Boolean isCertified;
        private String certificationName;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class ProjectVO {
        private String name;
        private String role;
        private LocalDate startDate;
        private LocalDate endDate;
        private Boolean isCurrent;
        private String description;
        private String responsibilities;
        private String technologiesUsed;
        private List<String> achievements;
    }
}