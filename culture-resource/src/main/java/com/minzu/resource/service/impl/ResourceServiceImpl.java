package com.minzu.resource.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.minzu.common.exception.BizException;
import com.minzu.common.result.ErrorCode;
import com.minzu.resource.entity.Resource;
import com.minzu.resource.mapper.ResourceMapper;
import com.minzu.resource.service.ResourceService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * 资源服务实现
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class ResourceServiceImpl extends ServiceImpl<ResourceMapper, Resource> implements ResourceService {
    
    @Override
    public Page<Resource> pageApproved(Long page, Long size, String ethnicGroup, String categoryL1, String contentType) {
        Page<Resource> pageParam = new Page<>(page, size);
        LambdaQueryWrapper<Resource> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Resource::getReviewedStatus, "APPROVED");
        
        if (ethnicGroup != null && !ethnicGroup.isBlank()) {
            wrapper.eq(Resource::getEthnicGroup, ethnicGroup);
        }
        if (categoryL1 != null && !categoryL1.isBlank()) {
            wrapper.eq(Resource::getCategoryL1, categoryL1);
        }
        if (contentType != null && !contentType.isBlank()) {
            wrapper.eq(Resource::getContentType, contentType);
        }
        
        wrapper.orderByDesc(Resource::getCreatedAt);
        return this.page(pageParam, wrapper);
    }
    
    @Override
    public Resource getApprovedById(Long id) {
        LambdaQueryWrapper<Resource> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Resource::getId, id).eq(Resource::getReviewedStatus, "APPROVED");
        Resource resource = this.getOne(wrapper);
        if (resource == null) {
            throw new BizException(ErrorCode.RESOURCE_NOT_FOUND);
        }
        return resource;
    }
    
    @Override
    @Transactional
    public Resource create(Resource resource) {
        // 设置默认审核状态
        if (resource.getReviewedStatus() == null) {
            resource.setReviewedStatus("PENDING");
        }
        // 校验必填字段
        validateResource(resource);
        this.save(resource);
        log.info("创建资源: id={}, title={}", resource.getId(), resource.getTitle());
        return resource;
    }
    
    @Override
    @Transactional
    public boolean update(Long id, Resource resource) {
        Resource existing = this.getById(id);
        if (existing == null) {
            throw new BizException(ErrorCode.RESOURCE_NOT_FOUND);
        }
        // 更新字段
        if (resource.getTitle() != null) existing.setTitle(resource.getTitle());
        if (resource.getEthnicGroup() != null) existing.setEthnicGroup(resource.getEthnicGroup());
        if (resource.getCategoryL1() != null) existing.setCategoryL1(resource.getCategoryL1());
        if (resource.getCategoryL2() != null) existing.setCategoryL2(resource.getCategoryL2());
        if (resource.getContentType() != null) existing.setContentType(resource.getContentType());
        if (resource.getContent() != null) existing.setContent(resource.getContent());
        if (resource.getMediaUrl() != null) existing.setMediaUrl(resource.getMediaUrl());
        if (resource.getSourceName() != null) existing.setSourceName(resource.getSourceName());
        if (resource.getSourceUrl() != null) existing.setSourceUrl(resource.getSourceUrl());
        if (resource.getLicense() != null) existing.setLicense(resource.getLicense());
        if (resource.getCopyrightNote() != null) existing.setCopyrightNote(resource.getCopyrightNote());
        
        // 重置审核状态
        existing.setReviewedStatus("PENDING");
        existing.setSummary(null);
        
        log.info("更新资源: id={}", id);
        return this.updateById(existing);
    }
    
    @Override
    @Transactional
    public boolean review(Long id, String status) {
        Resource resource = this.getById(id);
        if (resource == null) {
            throw new BizException(ErrorCode.RESOURCE_NOT_FOUND);
        }
        if (!"APPROVED".equals(status) && !"REJECTED".equals(status)) {
            throw new BizException(ErrorCode.PARAM_ERROR.getCode(), "审核状态只能是 APPROVED 或 REJECTED");
        }
        resource.setReviewedStatus(status);
        log.info("审核资源: id={}, status={}", id, status);
        return this.updateById(resource);
    }
    
    @Override
    @Transactional
    public boolean delete(Long id) {
        log.info("删除资源: id={}", id);
        return this.removeById(id);
    }
    
    @Override
    public String generateSummary(Long id) {
        Resource resource = this.getById(id);
        if (resource == null) {
            throw new BizException(ErrorCode.RESOURCE_NOT_FOUND);
        }
        String content = resource.getContent();
        if (content == null || content.length() < 500) {
            return "内容过短，无需生成摘要";
        }
        // TODO: 调用 MiniMax M3 API 生成摘要
        // 这里是占位实现
        String summary = "[AI摘要占位] 正在调用 AI 服务生成摘要...";
        resource.setSummary(summary);
        this.updateById(resource);
        return summary;
    }
    
    /**
     * 校验资源必填字段
     */
    private void validateResource(Resource resource) {
        if (resource.getTitle() == null || resource.getTitle().isBlank()) {
            throw new BizException(ErrorCode.PARAM_MISSING.getCode(), "资源标题不能为空");
        }
        if (resource.getEthnicGroup() == null || resource.getEthnicGroup().isBlank()) {
            throw new BizException(ErrorCode.PARAM_MISSING.getCode(), "所属民族不能为空");
        }
        if (resource.getCategoryL1() == null || resource.getCategoryL1().isBlank()) {
            throw new BizException(ErrorCode.PARAM_MISSING.getCode(), "一级分类不能为空");
        }
        if (resource.getContentType() == null || resource.getContentType().isBlank()) {
            throw new BizException(ErrorCode.PARAM_MISSING.getCode(), "内容类型不能为空");
        }
        if (resource.getSourceName() == null || resource.getSourceName().isBlank()) {
            throw new BizException(ErrorCode.PARAM_MISSING.getCode(), "来源名称不能为空");
        }
        if (resource.getLicense() == null || resource.getLicense().isBlank()) {
            throw new BizException(ErrorCode.PARAM_MISSING.getCode(), "许可证不能为空");
        }
    }
}
