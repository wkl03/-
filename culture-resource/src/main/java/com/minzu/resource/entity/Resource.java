package com.minzu.resource.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 文化资源实体
 */
@Data
@TableName("resource")
public class Resource implements Serializable {
    
    private static final long serialVersionUID = 1L;
    
    /**
     * 主键ID
     */
    @TableId(type = IdType.AUTO)
    private Long id;
    
    /**
     * 资源标题
     */
    private String title;
    
    /**
     * 所属民族
     */
    private String ethnicGroup;
    
    /**
     * 一级分类
     */
    private String categoryL1;
    
    /**
     * 二级分类
     */
    private String categoryL2;
    
    /**
     * 内容类型：TEXT/IMAGE/AUDIO/VIDEO
     */
    private String contentType;
    
    /**
     * 正文内容/转写文本
     */
    private String content;
    
    /**
     * 媒体文件URL
     */
    private String mediaUrl;
    
    /**
     * 来源名称
     */
    private String sourceName;
    
    /**
     * 来源链接
     */
    private String sourceUrl;
    
    /**
     * 许可证类型
     */
    private String license;
    
    /**
     * 版权说明
     */
    private String copyrightNote;
    
    /**
     * AI生成的摘要
     */
    private String summary;
    
    /**
     * 审核状态：PENDING/APPROVED/REJECTED
     */
    private String reviewedStatus;
    
    /**
     * 创建时间
     */
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createdAt;
    
    /**
     * 更新时间
     */
    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updatedAt;
}
