package com.minzu.search.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.minzu.resource.entity.Resource;

/**
 * 检索服务接口
 */
public interface SearchService {
    
    /**
     * 关键词全文检索
     *
     * @param keyword      关键词
     * @param page         页码
     * @param size         每页大小
     * @param ethnicGroup  民族筛选（可选）
     * @param categoryL1   一级分类筛选（可选）
     * @return 分页结果
     */
    Page<Resource> search(String keyword, Long page, Long size, String ethnicGroup, String categoryL1);
}
