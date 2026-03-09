package com.resumechat.service;

import com.resumechat.model.entity.Resume;
import com.resumechat.repository.ResumeRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;

import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ResumeServiceTest {

    @Mock
    private ResumeRepository resumeRepository;

    @InjectMocks
    private ResumeService resumeService;

    private Resume testResume;

    @BeforeEach
    void setUp() {
        testResume = new Resume();
        testResume.setId(1L);
        testResume.setCandidateName("张三");
        testResume.setEmail("zhangsan@example.com");
        testResume.setPhone("13800138000");
        testResume.setLocation("北京");
        testResume.setCurrentPosition("Java开发工程师");
        testResume.setCurrentCompany("某科技公司");
        testResume.setTotalYearsExperience(5);
        testResume.setSummary("有5年Java开发经验，熟悉Spring Boot、微服务架构");
        testResume.setIsActive(true);
    }

    @Test
    void testGetAllResumes() {
        // 准备测试数据
        List<Resume> resumes = Arrays.asList(testResume);
        Page<Resume> resumePage = new PageImpl<>(resumes, PageRequest.of(0, 10), 1);

        // 模拟行为
        when(resumeRepository.findByIsActiveTrue(any(Pageable.class))).thenReturn(resumePage);

        // 执行测试
        var result = resumeService.getAllResumes(PageRequest.of(0, 10));

        // 验证结果
        assertNotNull(result);
        assertNotNull(result.getResults());
        assertEquals(1, result.getResults().size());
        assertEquals("张三", result.getResults().get(0).getCandidateName());
        assertEquals("Java开发工程师", result.getResults().get(0).getCurrentPosition());

        // 验证分页信息
        assertNotNull(result.getPagination());
        assertEquals(0, result.getPagination().getPage());
        assertEquals(10, result.getPagination().getSize());
        assertEquals(1, result.getPagination().getTotalElements());

        // 验证方法调用
        verify(resumeRepository, times(1)).findByIsActiveTrue(any(Pageable.class));
    }

    @Test
    void testGetResumeById_Found() {
        // 模拟行为
        when(resumeRepository.findById(1L)).thenReturn(Optional.of(testResume));

        // 执行测试
        var result = resumeService.getResumeById(1L);

        // 验证结果
        assertNotNull(result);
        assertEquals("张三", result.getCandidateName());
        assertEquals("Java开发工程师", result.getCurrentPosition());

        // 验证方法调用
        verify(resumeRepository, times(1)).findById(1L);
    }

    @Test
    void testGetResumeById_NotFound() {
        // 模拟行为
        when(resumeRepository.findById(999L)).thenReturn(Optional.empty());

        // 执行测试
        var result = resumeService.getResumeById(999L);

        // 验证结果
        assertNull(result);

        // 验证方法调用
        verify(resumeRepository, times(1)).findById(999L);
    }

    @Test
    void testGetAllDistinctSkills() {
        // 准备测试数据
        List<String> skills = Arrays.asList("Java", "Spring Boot", "MySQL");

        // 模拟行为
        when(resumeRepository.findAllDistinctSkillNames()).thenReturn(skills);

        // 执行测试
        var result = resumeService.getAllDistinctSkills();

        // 验证结果
        assertNotNull(result);
        assertEquals(3, result.size());
        assertTrue(result.contains("Java"));
        assertTrue(result.contains("Spring Boot"));
        assertTrue(result.contains("MySQL"));

        // 验证方法调用
        verify(resumeRepository, times(1)).findAllDistinctSkillNames();
    }

    @Test
    void testGetAllDistinctCompanies() {
        // 准备测试数据
        List<String> companies = Arrays.asList("公司A", "公司B", "公司C");

        // 模拟行为
        when(resumeRepository.findAllDistinctCompanies()).thenReturn(companies);

        // 执行测试
        var result = resumeService.getAllDistinctCompanies();

        // 验证结果
        assertNotNull(result);
        assertEquals(3, result.size());
        assertTrue(result.contains("公司A"));
        assertTrue(result.contains("公司B"));
        assertTrue(result.contains("公司C"));

        // 验证方法调用
        verify(resumeRepository, times(1)).findAllDistinctCompanies();
    }

    @Test
    void testGetAllDistinctPositions() {
        // 准备测试数据
        List<String> positions = Arrays.asList("Java开发", "前端开发", "测试工程师");

        // 模拟行为
        when(resumeRepository.findAllDistinctPositions()).thenReturn(positions);

        // 执行测试
        var result = resumeService.getAllDistinctPositions();

        // 验证结果
        assertNotNull(result);
        assertEquals(3, result.size());
        assertTrue(result.contains("Java开发"));
        assertTrue(result.contains("前端开发"));
        assertTrue(result.contains("测试工程师"));

        // 验证方法调用
        verify(resumeRepository, times(1)).findAllDistinctPositions();
    }

    @Test
    void testGetResumeStats() {
        // 模拟行为
        when(resumeRepository.countActiveResumes()).thenReturn(100L);
        when(resumeRepository.countDistinctLocations()).thenReturn(10L);
        when(resumeRepository.findAllDistinctSkillNames()).thenReturn(Arrays.asList("Java", "Python", "JavaScript"));
        when(resumeRepository.findAllDistinctCompanies()).thenReturn(Arrays.asList("公司A", "公司B", "公司C"));

        // 执行测试
        var result = resumeService.getResumeStats();

        // 验证结果
        assertNotNull(result);
        assertEquals(100L, result.getTotalResumes());
        assertEquals(10L, result.getDistinctLocations());
        assertNotNull(result.getTopSkills());
        assertNotNull(result.getTopCompanies());

        // 验证方法调用
        verify(resumeRepository, times(1)).countActiveResumes();
        verify(resumeRepository, times(1)).countDistinctLocations();
        verify(resumeRepository, times(1)).findAllDistinctSkillNames();
        verify(resumeRepository, times(1)).findAllDistinctCompanies();
    }
}