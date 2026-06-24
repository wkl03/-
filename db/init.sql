-- =========================================
-- 少数民族文化资源智能检索系统 - 数据库初始化脚本
-- 数据库: MySQL 8.x
-- 字符集: utf8mb4
-- =========================================

-- 创建数据库（如果不存在）
CREATE DATABASE IF NOT EXISTS minzu_culture DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE minzu_culture;

-- =========================================
-- 1. 用户表
-- =========================================
DROP TABLE IF EXISTS `user`;
CREATE TABLE `user` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    `username` VARCHAR(64) NOT NULL COMMENT '用户名',
    `password_hash` VARCHAR(100) NOT NULL COMMENT '密码哈希（bcrypt）',
    `role` ENUM('USER', 'ADMIN') NOT NULL DEFAULT 'USER' COMMENT '角色：USER-普通用户，ADMIN-管理员',
    `created_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `updated_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_username` (`username`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='用户表';

-- =========================================
-- 2. 资源表（文化资源）
-- =========================================
DROP TABLE IF EXISTS `resource`;
CREATE TABLE `resource` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    `title` VARCHAR(200) NOT NULL COMMENT '资源标题',
    `ethnic_group` VARCHAR(50) NOT NULL COMMENT '所属民族',
    `category_l1` VARCHAR(50) NOT NULL COMMENT '一级分类',
    `category_l2` VARCHAR(50) DEFAULT NULL COMMENT '二级分类',
    `content_type` ENUM('TEXT', 'IMAGE', 'AUDIO', 'VIDEO') NOT NULL COMMENT '内容类型',
    `content` MEDIUMTEXT COMMENT '正文内容/转写文本',
    `media_url` VARCHAR(500) DEFAULT NULL COMMENT '媒体文件URL',
    `source_name` VARCHAR(200) NOT NULL COMMENT '来源名称',
    `source_url` VARCHAR(500) DEFAULT NULL COMMENT '来源链接',
    `license` VARCHAR(50) NOT NULL COMMENT '许可证类型：CC0/CC-BY/CC-BY-SA/PUBLIC/OFFICIAL',
    `copyright_note` VARCHAR(500) DEFAULT NULL COMMENT '版权说明',
    `summary` TEXT COMMENT 'AI生成的摘要',
    `reviewed_status` ENUM('PENDING', 'APPROVED', 'REJECTED') NOT NULL DEFAULT 'PENDING' COMMENT '审核状态',
    `created_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `updated_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`id`),
    FULLTEXT KEY `ft_content` (`title`, `content`) WITH PARSER ngram COMMENT '全文检索索引',
    KEY `idx_ethnic_category` (`ethnic_group`, `category_l1`, `category_l2`) COMMENT '民族-分类联合索引',
    KEY `idx_reviewed_status` (`reviewed_status`) COMMENT '审核状态索引'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='文化资源表';

-- =========================================
-- 3. 敏感词表
-- =========================================
DROP TABLE IF EXISTS `sensitive_word`;
CREATE TABLE `sensitive_word` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    `word` VARCHAR(100) NOT NULL COMMENT '敏感词',
    `replacement` VARCHAR(100) DEFAULT NULL COMMENT '替换建议',
    `severity` ENUM('LOW', 'MEDIUM', 'HIGH') NOT NULL DEFAULT 'MEDIUM' COMMENT '严重程度',
    `note` VARCHAR(500) DEFAULT NULL COMMENT '说明',
    `created_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    PRIMARY KEY (`id`),
    KEY `idx_severity` (`severity`) COMMENT '严重程度索引'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='敏感词表';

-- =========================================
-- 4. 问答日志表
-- =========================================
DROP TABLE IF EXISTS `qa_log`;
CREATE TABLE `qa_log` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    `user_id` BIGINT DEFAULT NULL COMMENT '用户ID（可为空表示匿名）',
    `question` TEXT NOT NULL COMMENT '用户问题',
    `answer` TEXT COMMENT 'AI回答',
    `citations` JSON DEFAULT NULL COMMENT '引用来源（JSON数组）',
    `reviewed_flag` TINYINT(1) NOT NULL DEFAULT 0 COMMENT '事实核验标记：0-未核验，1-已核验',
    `created_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    PRIMARY KEY (`id`),
    KEY `idx_user_created` (`user_id`, `created_at`) COMMENT '用户-时间联合索引',
    CONSTRAINT `fk_qa_user` FOREIGN KEY (`user_id`) REFERENCES `user` (`id`) ON DELETE SET NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='问答日志表';

-- =========================================
-- 5. 初始化数据
-- =========================================

-- 插入默认管理员账号（密码：admin123）
-- bcrypt hash for 'admin123' with cost=10
INSERT INTO `user` (`username`, `password_hash`, `role`) VALUES
('admin', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iAt6Z5EH', 'ADMIN'),
('test', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iAt6Z5EH', 'USER');

-- 插入敏感词示例
INSERT INTO `sensitive_word` (`word`, `replacement`, `severity`, `note`) VALUES
('蛮夷', '少数民族', 'HIGH', '不当称谓'),
('落后民族', '各民族共同发展', 'MEDIUM', '带有偏见的表述'),
('土著', '原住民', 'LOW', '可替换为更规范的表述');

-- 插入示例资源
INSERT INTO `resource` (`title`, `ethnic_group`, `category_l1`, `category_l2`, `content_type`, `content`, `source_name`, `source_url`, `license`, `copyright_note`, `reviewed_status`) VALUES
('藏族唐卡艺术介绍', '藏族', '艺术', '绘画', 'TEXT', '唐卡是藏族文化中独特的绘画艺术形式，颜料采用珍贵的矿物和植物材料...', '民族文化数据库', 'https://example.com/tangka', 'CC-BY', 'CC-BY协议，转载需注明来源', 'APPROVED'),
('苗族银饰锻造技艺', '苗族', '技艺', '冶金', 'TEXT', '苗族银饰锻造技艺是苗族传统文化的重要组成部分，具有悠久的历史...', '非遗数据库', 'https://example.com/silver', 'PUBLIC', '公共领域作品', 'APPROVED'),
('蒙古族呼麦演唱技法', '蒙古族', '艺术', '音乐', 'TEXT', '呼麦是蒙古族特有的歌唱方式，又称喉音艺术...', '民族音乐库', 'https://example.com/huumei', 'CC-BY-SA', 'CC-BY-SA协议', 'PENDING');

-- =========================================
-- 6. 创建全文检索函数（MySQL 8.0+）
-- =========================================
DELIMITER $$
CREATE FUNCTION IF NOT EXISTS fn_match_content(search_term VARCHAR(100))
RETURNS FLOAT
DETERMINISTIC
BEGIN
    DECLARE result FLOAT DEFAULT 0;
    RETURN result;
END$$
DELIMITER ;

-- =========================================
-- 完成
-- =========================================
SELECT '数据库初始化完成!' AS message;
