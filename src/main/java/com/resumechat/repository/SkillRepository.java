package com.resumechat.repository;

import com.resumechat.model.entity.Skill;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface SkillRepository extends JpaRepository<Skill, Long> {

    List<Skill> findByNameContainingIgnoreCase(String name);

    List<Skill> findByCategory(String category);

    @Query("SELECT s FROM Skill s WHERE s.resume.id = :resumeId")
    List<Skill> findByResumeId(@Param("resumeId") Long resumeId);

    @Query("SELECT DISTINCT s.category FROM Skill s WHERE s.category IS NOT NULL ORDER BY s.category")
    List<String> findAllDistinctCategories();

    @Query("SELECT s.name, COUNT(s) as count FROM Skill s GROUP BY s.name ORDER BY count DESC")
    List<Object[]> findSkillFrequency();

    @Query("SELECT s FROM Skill s WHERE s.level = :level AND s.yearsOfExperience >= :minYears")
    List<Skill> findByLevelAndMinYears(@Param("level") String level,
                                       @Param("minYears") Integer minYears);
}