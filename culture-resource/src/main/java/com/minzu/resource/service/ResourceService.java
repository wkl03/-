package com.minzu.resource.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.minzu.resource.entity.Resource;

/**
 * 资源服务接口
 */
public interface ResourceService extends IService<Resource> {
    
    /**
     * 分页查询已审核资源
     *
     * @param page       页码
     * @param size       每页大小
     * @param ethnicGroup 民族（可选）
     * @param categoryL1 一级分类（可选）
     * @param contentType 内容类型（可选）
     * @return 分页结果
     */
    Page<Resource> pageApproved(Long page, Long size, String ethnicGroup, String categoryL1, String contentType);
    
    /**
     * 根据ID查询已审核资源
     *
     * @param id 资源ID
     * @return 资源信息
     */
    Resource getApprovedById(Long id);
    
    /**
     * 创建资源（管理员）
     *
     * @param resource 资源信息
     * @return 创建的资源
     */
    Resource create(Resource resource);
    
    /**
     * 更新资源（管理员）
     *
     * @param id       资源ID
     * @param resource 资源信息
     * @return 更新结果
     */
    boolean update(Long id, Resource resource);
    
    /**
     * 审核资源（管理员）
     *
     * @param id      资源ID
     * @param status  审核状态：APPROVED/REJECTED
     * @return 更新结果
     */
    boolean review(Long id, String status);
    
    /**
     * 删除资源（管理员）
     *
     * @param id 资源ID
     * @return 删除结果
     */
    boolean delete(Long id);
    
    /**
     * 生成摘要（AI）
     *
     * @param id 资源ID
     * @return 摘要内容
     */
    String generateSummary(Long id);
}
