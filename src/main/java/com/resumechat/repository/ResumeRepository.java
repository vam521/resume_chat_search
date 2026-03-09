package com.resumechat.repository;

import com.resumechat.model.entity.Resume;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ResumeRepository extends JpaRepository<Resume, Long> {

    Optional<Resume> findByEmail(String email);

    List<Resume> findByCandidateNameContainingIgnoreCase(String name);

    List<Resume> findByLocationContainingIgnoreCase(String location);

    List<Resume> findByCurrentPositionContainingIgnoreCase(String position);

    List<Resume> findByCurrentCompanyContainingIgnoreCase(String company);

    Page<Resume> findByIsActiveTrue(Pageable pageable);

    // 根据技能搜索
    @Query("SELECT DISTINCT r FROM Resume r JOIN r.skills s WHERE LOWER(s.name) LIKE LOWER(CONCAT('%', :skill, '%'))")
    List<Resume> findBySkillNameContaining(@Param("skill") String skill);

    @Query("SELECT DISTINCT r FROM Resume r JOIN r.skills s WHERE s.name IN :skills")
    List<Resume> findBySkillsIn(@Param("skills") List<String> skills);

    // 根据经验年限搜索
    @Query("SELECT r FROM Resume r WHERE r.totalYearsExperience >= :minYears")
    List<Resume> findByMinYearsExperience(@Param("minYears") Integer minYears);

    @Query("SELECT r FROM Resume r WHERE r.totalYearsExperience BETWEEN :minYears AND :maxYears")
    List<Resume> findByYearsExperienceBetween(@Param("minYears") Integer minYears,
                                              @Param("maxYears") Integer maxYears);

    // 组合搜索
    @Query("SELECT DISTINCT r FROM Resume r " +
           "LEFT JOIN r.skills s " +
           "WHERE (:skill IS NULL OR LOWER(s.name) LIKE LOWER(CONCAT('%', :skill, '%'))) " +
           "AND (:location IS NULL OR LOWER(r.location) LIKE LOWER(CONCAT('%', :location, '%'))) " +
           "AND (:position IS NULL OR LOWER(r.currentPosition) LIKE LOWER(CONCAT('%', :position, '%'))) " +
           "AND (:company IS NULL OR LOWER(r.currentCompany) LIKE LOWER(CONCAT('%', :company, '%'))) " +
           "AND r.isActive = true")
    List<Resume> searchByCriteria(@Param("skill") String skill,
                                  @Param("location") String location,
                                  @Param("position") String position,
                                  @Param("company") String company);

    // 统计方法
    @Query("SELECT COUNT(r) FROM Resume r WHERE r.isActive = true")
    Long countActiveResumes();

    @Query("SELECT COUNT(DISTINCT r.location) FROM Resume r WHERE r.isActive = true")
    Long countDistinctLocations();

    // 获取所有技能（去重）
    @Query("SELECT DISTINCT s.name FROM Resume r JOIN r.skills s WHERE r.isActive = true ORDER BY s.name")
    List<String> findAllDistinctSkillNames();

    // 获取所有公司（去重）
    @Query("SELECT DISTINCT r.currentCompany FROM Resume r WHERE r.isActive = true AND r.currentCompany IS NOT NULL ORDER BY r.currentCompany")
    List<String> findAllDistinctCompanies();

    // 获取所有职位（去重）
    @Query("SELECT DISTINCT r.currentPosition FROM Resume r WHERE r.isActive = true AND r.currentPosition IS NOT NULL ORDER BY r.currentPosition")
    List<String> findAllDistinctPositions();

    // 根据嵌入向量搜索（语义搜索）
    @Query(value = "SELECT r.*, (r.embedding <=> CAST(:embedding AS vector)) as distance " +
                   "FROM resumes r " +
                   "WHERE r.embedding IS NOT NULL AND r.is_active = true " +
                   "ORDER BY distance " +
                   "LIMIT :limit", nativeQuery = true)
    List<Object[]> findSimilarByEmbedding(@Param("embedding") String embedding,
                                          @Param("limit") Integer limit);

    // 根据嵌入向量搜索并过滤距离
    @Query(value = "SELECT r.*, (r.embedding <=> CAST(:embedding AS vector)) as distance " +
                   "FROM resumes r " +
                   "WHERE r.embedding IS NOT NULL AND r.is_active = true " +
                   "AND (r.embedding <=> CAST(:embedding AS vector)) <= :maxDistance " +
                   "ORDER BY distance " +
                   "LIMIT :limit", nativeQuery = true)
    List<Object[]> findSimilarByEmbeddingWithThreshold(@Param("embedding") String embedding,
                                                       @Param("maxDistance") Double maxDistance,
                                                       @Param("limit") Integer limit);
}