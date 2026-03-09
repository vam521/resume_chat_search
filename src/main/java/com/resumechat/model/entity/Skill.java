package com.resumechat.model.entity;

import com.resumechat.model.enums.SkillLevel;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

@Entity
@Table(name = "skills")
@Getter
@Setter
public class Skill extends BaseEntity {

    @Column(nullable = false)
    private String name;

    @Enumerated(EnumType.STRING)
    private SkillLevel level;

    @Column(name = "years_of_experience")
    private Integer yearsOfExperience;

    private String category; // Programming, Framework, Database, DevOps, etc.

    @Column(name = "is_certified")
    private Boolean isCertified = false;

    @Column(name = "certification_name")
    private String certificationName;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "resume_id")
    private Resume resume;
}