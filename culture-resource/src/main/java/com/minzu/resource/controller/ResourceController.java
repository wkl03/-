package com.minzu.resource.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.minzu.auth.controller.SecurityContext;
import com.minzu.common.result.PageResult;
import com.minzu.common.result.Result;
import com.minzu.resource.entity.Resource;
import com.minzu.resource.service.ResourceService;
import jakarta.validation.Valid;
import lombok.Data;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

/**
 * 资源控制器
 */
@RestController
@RequestMapping("/api/resources")
@RequiredArgsConstructor
public class ResourceController {
    
    private final ResourceService resourceService;
    
    /**
     * 分页查询资源列表（公开）
     */
    @GetMapping
    public Result<PageResult<Resource>> list(
            @RequestParam(defaultValue = "1") Long page,
            @RequestParam(defaultValue = "10") Long size,
            @RequestParam(required = false) String ethnicGroup,
            @RequestParam(required = false) String categoryL1,
            @RequestParam(required = false) String contentType) {
        
        // 限制每页最大50条
        if (size > 50) size = 50L;
        
        Page<Resource> pageResult = resourceService.pageApproved(page, size, ethnicGroup, categoryL1, contentType);
        return Result.success(PageResult.of(
                pageResult.getRecords(),
                pageResult.getTotal(),
                page,
                size
        ));
    }
    
    /**
     * 获取资源详情（公开）
     */
    @GetMapping("/{id}")
    public Result<Resource> getById(@PathVariable Long id) {
        Resource resource = resourceService.getApprovedById(id);
        return Result.success(resource);
    }
    
    /**
     * 创建资源（管理员）
     */
    @PostMapping
    public Result<Resource> create(@Valid @RequestBody ResourceCreateRequest request) {
        Resource resource = new Resource();
        resource.setTitle(request.getTitle());
        resource.setEthnicGroup(request.getEthnicGroup());
        resource.setCategoryL1(request.getCategoryL1());
        resource.setCategoryL2(request.getCategoryL2());
        resource.setContentType(request.getContentType());
        resource.setContent(request.getContent());
        resource.setMediaUrl(request.getMediaUrl());
        resource.setSourceName(request.getSourceName());
        resource.setSourceUrl(request.getSourceUrl());
        resource.setLicense(request.getLicense());
        resource.setCopyrightNote(request.getCopyrightNote());
        
        Resource created = resourceService.create(resource);
        return Result.success(created);
    }
    
    /**
     * 更新资源（管理员）
     */
    @PutMapping("/{id}")
    public Result<Void> update(@PathVariable Long id, @Valid @RequestBody ResourceUpdateRequest request) {
        Resource resource = new Resource();
        resource.setTitle(request.getTitle());
        resource.setEthnicGroup(request.getEthnicGroup());
        resource.setCategoryL1(request.getCategoryL1());
        resource.setCategoryL2(request.getCategoryL2());
        resource.setContentType(request.getContentType());
        resource.setContent(request.getContent());
        resource.setMediaUrl(request.getMediaUrl());
        resource.setSourceName(request.getSourceName());
        resource.setSourceUrl(request.getSourceUrl());
        resource.setLicense(request.getLicense());
        resource.setCopyrightNote(request.getCopyrightNote());
        
        resourceService.update(id, resource);
        return Result.success();
    }
    
    /**
     * 审核资源（管理员）
     */
    @PostMapping("/{id}/review")
    public Result<Void> review(@PathVariable Long id, @RequestParam String status) {
        resourceService.review(id, status);
        return Result.success();
    }
    
    /**
     * 删除资源（管理员）
     */
    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        resourceService.delete(id);
        return Result.success();
    }
    
    /**
     * 生成摘要（登录用户）
     */
    @GetMapping("/{id}/summary")
    public Result<SummaryResponse> generateSummary(@PathVariable Long id) {
        String summary = resourceService.generateSummary(id);
        Resource resource = resourceService.getById(id);
        SummaryResponse response = new SummaryResponse();
        response.setSummary(summary);
        response.setSourceName(resource.getSourceName());
        response.setSourceUrl(resource.getSourceUrl());
        response.setLicense(resource.getLicense());
        response.setCopyrightNotice("本摘要基于公开资料生成，二次使用请遵循原始许可。");
        return Result.success(response);
    }
    
    @Data
    public static class ResourceCreateRequest {
        private String title;
        private String ethnicGroup;
        private String categoryL1;
        private String categoryL2;
        private String contentType;
        private String content;
        private String mediaUrl;
        private String sourceName;
        private String sourceUrl;
        private String license;
        private String copyrightNote;
    }
    
    @Data
    public static class ResourceUpdateRequest {
        private String title;
        private String ethnicGroup;
        private String categoryL1;
        private String categoryL2;
        private String contentType;
        private String content;
        private String mediaUrl;
        private String sourceName;
        private String sourceUrl;
        private String license;
        private String copyrightNote;
    }
    
    @Data
    public static class SummaryResponse {
        private String summary;
        private String sourceName;
        private String sourceUrl;
        private String license;
        private String copyrightNotice;
    }
}
