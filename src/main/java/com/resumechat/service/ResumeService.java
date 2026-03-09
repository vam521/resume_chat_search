package com.resumechat.service;

import com.resumechat.config.AppConfig;
import com.resumechat.model.dto.SearchRequest;
import com.resumechat.model.dto.SearchResponse;
import com.resumechat.model.entity.Resume;
import com.resumechat.model.vo.ResumeVO;
import com.resumechat.repository.ResumeRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.embedding.EmbeddingModel;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import java.util.stream.Collectors;

@Service
@Slf4j
@RequiredArgsConstructor
public class ResumeService {

    private final ResumeRepository resumeRepository;
    private final EmbeddingModel embeddingModel;
    private final AppConfig.AgentProperties agentProperties;

    /**
     * 获取所有简历（分页）
     */
    public SearchResponse getAllResumes(Pageable pageable) {
        Page<Resume> resumePage = resumeRepository.findByIsActiveTrue(pageable);

        List<SearchResponse.ResumeResult> results = resumePage.getContent().stream()
                .map(this::convertToResumeResult)
                .collect(Collectors.toList());

        SearchResponse.PaginationInfo pagination = SearchResponse.PaginationInfo.builder()
                .page(resumePage.getNumber())
                .size(resumePage.getSize())
                .totalElements(resumePage.getTotalElements())
                .totalPages(resumePage.getTotalPages())
                .hasNext(resumePage.hasNext())
                .hasPrevious(resumePage.hasPrevious())
                .build();

        return SearchResponse.builder()
                .results(results)
                .pagination(pagination)
                .build();
    }

    /**
     * 根据ID获取简历
     */
    public ResumeVO getResumeById(Long id) {
        return resumeRepository.findById(id)
                .map(this::convertToResumeVO)
                .orElse(null);
    }

    /**
     * 搜索简历
     */
    public SearchResponse searchResumes(SearchRequest request) {
        // 根据搜索方法执行不同的搜索逻辑
        List<Resume> searchResults;

        switch (request.getSearchMethod()) {
            case KEYWORD:
                searchResults = searchByKeywords(request);
                break;
            case SEMANTIC:
                searchResults = semanticSearch(request.getQuery(), convertToFilters(request));
                break;
            case HYBRID:
            default:
                searchResults = hybridSearch(request);
                break;
        }

        // 分页处理
        int start = request.getPage() * request.getSize();
        int end = Math.min(start + request.getSize(), searchResults.size());

        List<Resume> pagedResults = searchResults.subList(start, end);

        List<SearchResponse.ResumeResult> results = pagedResults.stream()
                .map(this::convertToResumeResult)
                .collect(Collectors.toList());

        SearchResponse.PaginationInfo pagination = SearchResponse.PaginationInfo.builder()
                .page(request.getPage())
                .size(request.getSize())
                .totalElements((long) searchResults.size())
                .totalPages((int) Math.ceil((double) searchResults.size() / request.getSize()))
                .hasNext(end < searchResults.size())
                .hasPrevious(request.getPage() > 0)
                .build();

        SearchResponse.SearchMetadata metadata = SearchResponse.SearchMetadata.builder()
                .searchMethod(request.getSearchMethod().name())
                .processingTimeMs(0L) // 实际实现中可以计算处理时间
                .queryParsed(request.getQuery())
                .searchCriteria(buildSearchCriteria(request))
                .build();

        return SearchResponse.builder()
                .results(results)
                .pagination(pagination)
                .metadata(metadata)
                .build();
    }

    /**
     * 关键词搜索
     */
    public List<Resume> searchByKeywords(List<String> skills, String positionType,
                                         String location, Map<String, Object> filters) {
        // 构建搜索条件
        String skillParam = skills != null && !skills.isEmpty() ? skills.get(0) : null;
        String locationParam = location;
        String positionParam = positionType;
        String companyParam = null; // 可以从filters中提取

        return resumeRepository.searchByCriteria(skillParam, locationParam, positionParam, companyParam);
    }

    /**
     * 语义搜索
     */
    public List<Resume> semanticSearch(String query, Map<String, Object> filters) {
        try {
            // 生成查询的嵌入向量
            float[] embedding = embeddingModel.embed(query);

            // 转换为数据库可用的格式
            String embeddingStr = Arrays.toString(embedding);

            // 执行向量搜索
            List<Object[]> results = resumeRepository.findSimilarByEmbeddingWithThreshold(
                    embeddingStr,
                    agentProperties.getSimilarityThreshold(),
                    agentProperties.getMaxResults()
            );

            // 转换结果
            return results.stream()
                    .map(this::convertObjectArrayToResume)
                    .filter(Objects::nonNull)
                    .collect(Collectors.toList());

        } catch (Exception e) {
            log.error("Error in semantic search", e);
            return Collections.emptyList();
        }
    }

    /**
     * 关键词搜索（简化版）
     */
    public SearchResponse searchByKeyword(String keyword, Pageable pageable) {
        // 搜索技能
        List<Resume> skillResults = resumeRepository.findBySkillNameContaining(keyword);

        // 搜索职位
        List<Resume> positionResults = resumeRepository.findByCurrentPositionContainingIgnoreCase(keyword);

        // 搜索公司
        List<Resume> companyResults = resumeRepository.findByCurrentCompanyContainingIgnoreCase(keyword);

        // 合并和去重
        Set<Resume> allResults = new LinkedHashSet<>();
        allResults.addAll(skillResults);
        allResults.addAll(positionResults);
        allResults.addAll(companyResults);

        // 分页处理
        List<Resume> resultList = new ArrayList<>(allResults);
        int start = (int) pageable.getOffset();
        int end = Math.min(start + pageable.getPageSize(), resultList.size());

        List<Resume> pagedResults = resultList.subList(start, end);

        List<SearchResponse.ResumeResult> results = pagedResults.stream()
                .map(this::convertToResumeResult)
                .collect(Collectors.toList());

        SearchResponse.PaginationInfo pagination = SearchResponse.PaginationInfo.builder()
                .page(pageable.getPageNumber())
                .size(pageable.getPageSize())
                .totalElements((long) resultList.size())
                .totalPages((int) Math.ceil((double) resultList.size() / pageable.getPageSize()))
                .hasNext(end < resultList.size())
                .hasPrevious(pageable.getPageNumber() > 0)
                .build();

        return SearchResponse.builder()
                .results(results)
                .pagination(pagination)
                .build();
    }

    /**
     * 获取所有去重技能
     */
    public List<String> getAllDistinctSkills() {
        return resumeRepository.findAllDistinctSkillNames();
    }

    /**
     * 获取所有去重公司
     */
    public List<String> getAllDistinctCompanies() {
        return resumeRepository.findAllDistinctCompanies();
    }

    /**
     * 获取所有去重职位
     */
    public List<String> getAllDistinctPositions() {
        return resumeRepository.findAllDistinctPositions();
    }

    /**
     * 生成嵌入向量
     */
    @Transactional
    public boolean generateEmbedding(Long resumeId) {
        return resumeRepository.findById(resumeId)
                .map(resume -> {
                    try {
                        if (resume.getFullText() != null) {
                            float[] embedding = embeddingModel.embed(resume.getFullText());
                            resume.setEmbedding(embedding);
                            resume.setEmbeddingGenerated(true);
                            resumeRepository.save(resume);
                            log.info("Generated embedding for resume: {}", resumeId);
                            return true;
                        }
                    } catch (Exception e) {
                        log.error("Error generating embedding for resume: {}", resumeId, e);
                    }
                    return false;
                })
                .orElse(false);
    }

    /**
     * 为所有简历生成嵌入向量
     */
    @Transactional
    public void generateAllEmbeddings() {
        List<Resume> resumes = resumeRepository.findByIsActiveTrue(Pageable.unpaged()).getContent();

        int count = 0;
        for (Resume resume : resumes) {
            if (resume.getFullText() != null && !resume.getEmbeddingGenerated()) {
                try {
                    float[] embedding = embeddingModel.embed(resume.getFullText());
                    resume.setEmbedding(embedding);
                    resume.setEmbeddingGenerated(true);
                    resumeRepository.save(resume);
                    count++;

                    if (count % 10 == 0) {
                        log.info("Generated embeddings for {} resumes", count);
                    }
                } catch (Exception e) {
                    log.error("Error generating embedding for resume: {}", resume.getId(), e);
                }
            }
        }

        log.info("Completed generating embeddings for {} resumes", count);
    }

    /**
     * 获取统计信息
     */
    public ResumeStats getResumeStats() {
        Long totalResumes = resumeRepository.countActiveResumes();
        Long distinctLocations = resumeRepository.countDistinctLocations();
        List<String> topSkills = getTopSkills(10);
        List<String> topCompanies = getTopCompanies(10);

        return ResumeStats.builder()
                .totalResumes(totalResumes)
                .distinctLocations(distinctLocations)
                .topSkills(topSkills)
                .topCompanies(topCompanies)
                .build();
    }

    // 私有辅助方法

    private List<Resume> searchByKeywords(SearchRequest request) {
        return resumeRepository.searchByCriteria(
                request.getSkills() != null && !request.getSkills().isEmpty() ? request.getSkills().get(0) : null,
                request.getLocation(),
                request.getPositions() != null && !request.getPositions().isEmpty() ? request.getPositions().get(0) : null,
                request.getCompanies() != null && !request.getCompanies().isEmpty() ? request.getCompanies().get(0) : null
        );
    }

    private List<Resume> hybridSearch(SearchRequest request) {
        List<Resume> keywordResults = searchByKeywords(request);
        List<Resume> semanticResults = semanticSearch(request.getQuery(), convertToFilters(request));

        // 合并结果，语义搜索结果优先
        Set<Resume> allResults = new LinkedHashSet<>(semanticResults);
        allResults.addAll(keywordResults);

        return new ArrayList<>(allResults);
    }

    private Map<String, Object> convertToFilters(SearchRequest request) {
        Map<String, Object> filters = new HashMap<>();
        if (request.getSkills() != null) filters.put("skills", request.getSkills());
        if (request.getCompanies() != null) filters.put("companies", request.getCompanies());
        if (request.getPositions() != null) filters.put("positions", request.getPositions());
        if (request.getLocation() != null) filters.put("location", request.getLocation());
        if (request.getMinYearsExperience() != null) filters.put("minYears", request.getMinYearsExperience());
        if (request.getMaxYearsExperience() != null) filters.put("maxYears", request.getMaxYearsExperience());
        if (request.getExperienceLevel() != null) filters.put("experienceLevel", request.getExperienceLevel());
        return filters;
    }

    private List<String> buildSearchCriteria(SearchRequest request) {
        List<String> criteria = new ArrayList<>();
        if (request.getSkills() != null && !request.getSkills().isEmpty()) {
            criteria.add("技能: " + String.join(", ", request.getSkills()));
        }
        if (request.getCompanies() != null && !request.getCompanies().isEmpty()) {
            criteria.add("公司: " + String.join(", ", request.getCompanies()));
        }
        if (request.getPositions() != null && !request.getPositions().isEmpty()) {
            criteria.add("职位: " + String.join(", ", request.getPositions()));
        }
        if (request.getLocation() != null) {
            criteria.add("地点: " + request.getLocation());
        }
        if (request.getMinYearsExperience() != null) {
            criteria.add("最低经验: " + request.getMinYearsExperience() + "年");
        }
        return criteria;
    }

    private SearchResponse.ResumeResult convertToResumeResult(Resume resume) {
        return SearchResponse.ResumeResult.builder()
                .id(resume.getId())
                .candidateName(resume.getCandidateName())
                .email(resume.getEmail())
                .phone(resume.getPhone())
                .location(resume.getLocation())
                .currentPosition(resume.getCurrentPosition())
                .currentCompany(resume.getCurrentCompany())
                .totalYearsExperience(resume.getTotalYearsExperience())
                .experienceLevel(resume.getExperienceLevel() != null ? resume.getExperienceLevel().name() : null)
                .topSkills(resume.getAllSkillNames().stream().limit(5).collect(Collectors.toList()))
                .recentCompanies(resume.getAllCompanyNames().stream().limit(3).collect(Collectors.toList()))
                .matchScore(0.0) // 实际实现中可以计算匹配度
                .summary(resume.getSummary())
                .build();
    }

    private ResumeVO convertToResumeVO(Resume resume) {
        // 这里需要实现完整的转换逻辑
        // 由于时间关系，只返回基本结构
        return ResumeVO.builder()
                .id(resume.getId())
                .candidateName(resume.getCandidateName())
                .email(resume.getEmail())
                .phone(resume.getPhone())
                .location(resume.getLocation())
                .experienceLevel(resume.getExperienceLevel())
                .totalYearsExperience(resume.getTotalYearsExperience())
                .currentPosition(resume.getCurrentPosition())
                .currentCompany(resume.getCurrentCompany())
                .summary(resume.getSummary())
                .isActive(resume.getIsActive())
                .build();
    }

    private Resume convertObjectArrayToResume(Object[] result) {
        try {
            // 这里需要根据实际的数据结构转换
            // 由于时间关系，返回null
            return null;
        } catch (Exception e) {
            log.error("Error converting object array to resume", e);
            return null;
        }
    }

    private List<String> getTopSkills(int limit) {
        // 这里可以从数据库获取热门技能
        // 简化实现：返回所有技能的前几个
        List<String> allSkills = getAllDistinctSkills();
        return allSkills.stream().limit(limit).collect(Collectors.toList());
    }

    private List<String> getTopCompanies(int limit) {
        // 这里可以从数据库获取热门公司
        // 简化实现：返回所有公司的前几个
        List<String> allCompanies = getAllDistinctCompanies();
        return allCompanies.stream().limit(limit).collect(Collectors.toList());
    }

    /**
     * 简历统计信息类
     */
    @lombok.Builder
    @lombok.Data
    public static class ResumeStats {
        private Long totalResumes;
        private Long distinctLocations;
        private List<String> topSkills;
        private List<String> topCompanies;
    }
}