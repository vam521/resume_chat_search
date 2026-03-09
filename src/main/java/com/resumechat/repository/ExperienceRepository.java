package com.resumechat.repository;

import com.resumechat.model.entity.Experience;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ExperienceRepository extends JpaRepository<Experience, Long> {

    List<Experience> findByCompanyContainingIgnoreCase(String company);

    List<Experience> findByPositionContainingIgnoreCase(String position);

    @Query("SELECT e FROM Experience e WHERE e.resume.id = :resumeId ORDER BY e.startDate DESC")
    List<Experience> findByResumeIdOrderByStartDateDesc(@Param("resumeId") Long resumeId);

    @Query("SELECT DISTINCT e.company FROM Experience e WHERE e.company IS NOT NULL ORDER BY e.company")
    List<String> findAllDistinctCompanies();

    @Query("SELECT DISTINCT e.position FROM Experience e WHERE e.position IS NOT NULL ORDER BY e.position")
    List<String> findAllDistinctPositions();

    @Query("SELECT e.company, COUNT(e) as count FROM Experience e GROUP BY e.company ORDER BY count DESC")
    List<Object[]> findCompanyFrequency();

    @Query("SELECT e FROM Experience e WHERE e.isCurrent = true AND e.resume.isActive = true")
    List<Experience> findCurrentExperiences();
}