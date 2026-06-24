package com.minzu.search.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.minzu.common.result.PageResult;
import com.minzu.common.result.Result;
import com.minzu.resource.entity.Resource;
import com.minzu.search.service.SearchService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

/**
 * 检索控制器
 */
@RestController
@RequestMapping("/api/search")
@RequiredArgsConstructor
public class SearchController {
    
    private final SearchService searchService;
    
    /**
     * 关键词检索
     */
    @GetMapping
    public Result<PageResult<Resource>> search(
            @RequestParam(required = false) String keyword,
            @RequestParam(defaultValue = "1") Long page,
            @RequestParam(defaultValue = "10") Long size,
            @RequestParam(required = false) String ethnicGroup,
            @RequestParam(required = false) String categoryL1) {
        
        // 限制每页最大50条
        if (size > 50) size = 50L;
        
        Page<Resource> pageResult = searchService.search(keyword, page, size, ethnicGroup, categoryL1);
        
        return Result.success(PageResult.of(
                pageResult.getRecords(),
                pageResult.getTotal(),
                page,
                size
        ));
    }
}
