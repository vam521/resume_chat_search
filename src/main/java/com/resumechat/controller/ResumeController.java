package com.resumechat.controller;

import com.resumechat.model.dto.SearchRequest;
import com.resumechat.model.dto.SearchResponse;
import com.resumechat.model.vo.ResumeVO;
import com.resumechat.service.ResumeService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/resumes")
@RequiredArgsConstructor
@Slf4j
@Tag(name = "Resume API", description = "简历管理API")
public class ResumeController {

    private final ResumeService resumeService;

    @GetMapping
    @Operation(summary = "获取简历列表", description = "分页获取简历列表")
    public ResponseEntity<SearchResponse> getResumes(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "createdAt") String sortBy,
            @RequestParam(defaultValue = "DESC") String direction) {

        try {
            Sort.Direction sortDirection = Sort.Direction.fromString(direction);
            Pageable pageable = PageRequest.of(page, size, Sort.by(sortDirection, sortBy));

            SearchResponse response = resumeService.getAllResumes(pageable);

            return ResponseEntity.ok(response);

        } catch (Exception e) {
            log.error("Error getting resumes", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    @GetMapping("/{id}")
    @Operation(summary = "获取简历详情", description = "根据ID获取简历详细信息")
    public ResponseEntity<ResumeVO> getResumeById(
            @PathVariable
            @Parameter(description = "简历ID", required = true) Long id) {

        try {
            ResumeVO resume = resumeService.getResumeById(id);
            if (resume == null) {
                return ResponseEntity.notFound().build();
            }
            return ResponseEntity.ok(resume);

        } catch (Exception e) {
            log.error("Error getting resume by id: {}", id, e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    @PostMapping("/search")
    @Operation(summary = "搜索简历", description = "根据多种条件搜索简历")
    public ResponseEntity<SearchResponse> searchResumes(
            @Valid @RequestBody SearchRequest request) {

        try {
            SearchResponse response = resumeService.searchResumes(request);
            return ResponseEntity.ok(response);

        } catch (Exception e) {
            log.error("Error searching resumes", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    @GetMapping("/search/keyword")
    @Operation(summary = "关键词搜索", description = "根据关键词搜索简历")
    public ResponseEntity<SearchResponse> searchByKeyword(
            @RequestParam String keyword,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {

        try {
            Pageable pageable = PageRequest.of(page, size);
            SearchResponse response = resumeService.searchByKeyword(keyword, pageable);

            return ResponseEntity.ok(response);

        } catch (Exception e) {
            log.error("Error searching by keyword: {}", keyword, e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    @GetMapping("/skills")
    @Operation(summary = "获取所有技能", description = "获取系统中所有去重的技能列表")
    public ResponseEntity<List<String>> getAllSkills() {
        try {
            List<String> skills = resumeService.getAllDistinctSkills();
            return ResponseEntity.ok(skills);

        } catch (Exception e) {
            log.error("Error getting all skills", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    @GetMapping("/companies")
    @Operation(summary = "获取所有公司", description = "获取系统中所有去重的公司列表")
    public ResponseEntity<List<String>> getAllCompanies() {
        try {
            List<String> companies = resumeService.getAllDistinctCompanies();
            return ResponseEntity.ok(companies);

        } catch (Exception e) {
            log.error("Error getting all companies", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    @GetMapping("/positions")
    @Operation(summary = "获取所有职位", description = "获取系统中所有去重的职位列表")
    public ResponseEntity<List<String>> getAllPositions() {
        try {
            List<String> positions = resumeService.getAllDistinctPositions();
            return ResponseEntity.ok(positions);

        } catch (Exception e) {
            log.error("Error getting all positions", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    @GetMapping("/stats")
    @Operation(summary = "获取统计信息", description = "获取简历系统的统计信息")
    public ResponseEntity<ResumeService.ResumeStats> getStats() {
        try {
            ResumeService.ResumeStats stats = resumeService.getResumeStats();
            return ResponseEntity.ok(stats);

        } catch (Exception e) {
            log.error("Error getting stats", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    @PostMapping("/{id}/embedding")
    @Operation(summary = "生成嵌入向量", description = "为指定简历生成嵌入向量（用于语义搜索）")
    public ResponseEntity<Void> generateEmbedding(
            @PathVariable
            @Parameter(description = "简历ID", required = true) Long id) {

        try {
            boolean success = resumeService.generateEmbedding(id);
            if (success) {
                return ResponseEntity.ok().build();
            } else {
                return ResponseEntity.status(HttpStatus.NOT_FOUND).build();
            }

        } catch (Exception e) {
            log.error("Error generating embedding for resume: {}", id, e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    @PostMapping("/batch/embedding")
    @Operation(summary = "批量生成嵌入向量", description = "为所有简历生成嵌入向量")
    public ResponseEntity<Void> generateAllEmbeddings() {
        try {
            resumeService.generateAllEmbeddings();
            return ResponseEntity.ok().build();

        } catch (Exception e) {
            log.error("Error generating all embeddings", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }
}