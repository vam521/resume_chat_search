package com.resumechat.model.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDate;

@Entity
@Table(name = "educations")
@Getter
@Setter
public class Education extends BaseEntity {

    @Column(nullable = false)
    private String institution;

    @Column(nullable = false)
    private String degree;

    private String major;

    @Column(name = "start_date")
    private LocalDate startDate;

    @Column(name = "end_date")
    private LocalDate endDate;

    @Column(name = "is_current")
    private Boolean isCurrent = false;

    private Double gpa;

    @Column(name = "gpa_scale")
    private Double gpaScale;

    @Column(columnDefinition = "TEXT")
    private String description;

    @Column(name = "honors", columnDefinition = "TEXT")
    private String honors;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "resume_id")
    private Resume resume;
}