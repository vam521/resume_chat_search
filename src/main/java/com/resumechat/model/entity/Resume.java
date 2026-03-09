package com.resumechat.model.entity;

import com.resumechat.model.enums.ExperienceLevel;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "resumes")
@Getter
@Setter
public class Resume extends BaseEntity {

    @Column(name = "candidate_name", nullable = false)
    private String candidateName;

    @Column(nullable = false, unique = true)
    private String email;

    private String phone;

    private String location;

    @Column(name = "date_of_birth")
    private LocalDate dateOfBirth;

    @Enumerated(EnumType.STRING)
    @Column(name = "experience_level")
    private ExperienceLevel experienceLevel;

    @Column(name = "total_years_experience")
    private Integer totalYearsExperience;

    @Column(name = "current_position")
    private String currentPosition;

    @Column(name = "current_company")
    private String currentCompany;

    @Column(name = "expected_salary")
    private String expectedSalary;

    @Column(name = "notice_period")
    private String noticePeriod;

    @Column(columnDefinition = "TEXT")
    private String summary;

    @Column(name = "full_text", columnDefinition = "TEXT")
    private String fullText; // 简历全文

    @Column(name = "embedding", columnDefinition = "VECTOR(1536)")
    private float[] embedding; // 向量嵌入

    @Column(name = "embedding_generated")
    private Boolean embeddingGenerated = false;

    @Column(name = "source_type")
    private String sourceType; // PDF, DOCX, Manual, Import

    @Column(name = "source_file_path")
    private String sourceFilePath;

    @Column(name = "is_active")
    private Boolean isActive = true;

    @Column(name = "last_updated")
    private LocalDate lastUpdated;

    @OneToMany(mappedBy = "resume", cascade = CascadeType.ALL, fetch = FetchType.LAZY, orphanRemoval = true)
    private List<Experience> experiences = new ArrayList<>();

    @OneToMany(mappedBy = "resume", cascade = CascadeType.ALL, fetch = FetchType.LAZY, orphanRemoval = true)
    private List<Education> educations = new ArrayList<>();

    @OneToMany(mappedBy = "resume", cascade = CascadeType.ALL, fetch = FetchType.LAZY, orphanRemoval = true)
    private List<Skill> skills = new ArrayList<>();

    @OneToMany(mappedBy = "resume", cascade = CascadeType.ALL, fetch = FetchType.LAZY, orphanRemoval = true)
    private List<Project> projects = new ArrayList<>();

    // 辅助方法
    public void addExperience(Experience experience) {
        experiences.add(experience);
        experience.setResume(this);
    }

    public void removeExperience(Experience experience) {
        experiences.remove(experience);
        experience.setResume(null);
    }

    public void addEducation(Education education) {
        educations.add(education);
        education.setResume(this);
    }

    public void removeEducation(Education education) {
        educations.remove(education);
        education.setResume(null);
    }

    public void addSkill(Skill skill) {
        skills.add(skill);
        skill.setResume(this);
    }

    public void removeSkill(Skill skill) {
        skills.remove(skill);
        skill.setResume(null);
    }

    public void addProject(Project project) {
        projects.add(project);
        project.setResume(this);
    }

    public void removeProject(Project project) {
        projects.remove(project);
        project.setResume(null);
    }

    // 获取所有技能名称
    public List<String> getAllSkillNames() {
        List<String> skillNames = new ArrayList<>();
        for (Skill skill : skills) {
            skillNames.add(skill.getName());
        }
        return skillNames;
    }

    // 获取所有公司名称
    public List<String> getAllCompanyNames() {
        List<String> companyNames = new ArrayList<>();
        for (Experience exp : experiences) {
            companyNames.add(exp.getCompany());
        }
        return companyNames;
    }

    // 获取所有职位名称
    public List<String> getAllPositionNames() {
        List<String> positionNames = new ArrayList<>();
        for (Experience exp : experiences) {
            positionNames.add(exp.getPosition());
        }
        return positionNames;
    }
}