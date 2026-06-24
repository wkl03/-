package com.minzu.search.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.minzu.resource.entity.Resource;
import com.minzu.resource.mapper.ResourceMapper;
import com.minzu.search.service.SearchService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

/**
 * 检索服务实现
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class SearchServiceImpl implements SearchService {
    
    private final ResourceMapper resourceMapper;
    
    @Override
    public Page<Resource> search(String keyword, Long page, Long size, String ethnicGroup, String categoryL1) {
        Page<Resource> pageParam = new Page<>(page, size);
        LambdaQueryWrapper<Resource> wrapper = new LambdaQueryWrapper<>();
        
        // 只查询已审核资源
        wrapper.eq(Resource::getReviewedStatus, "APPROVED");
        
        // 关键词匹配（标题或内容）
        if (keyword != null && !keyword.isBlank()) {
            wrapper.and(w -> w
                    .like(Resource::getTitle, keyword)
                    .or()
                    .like(Resource::getContent, keyword)
            );
        }
        
        // 民族筛选
        if (ethnicGroup != null && !ethnicGroup.isBlank()) {
            wrapper.eq(Resource::getEthnicGroup, ethnicGroup);
        }
        
        // 分类筛选
        if (categoryL1 != null && !categoryL1.isBlank()) {
            wrapper.eq(Resource::getCategoryL1, categoryL1);
        }
        
        wrapper.orderByDesc(Resource::getCreatedAt);
        
        return resourceMapper.selectPage(pageParam, wrapper);
    }
}
