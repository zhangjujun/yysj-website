-- FEAT-001 数据库初始化脚本
-- 字符集: utf8mb4 排序规则: utf8mb4_general_ci
-- 存储引擎: InnoDB

SET FOREIGN_KEY_CHECKS = 0;

-- ----------------------------
-- 1. CMS用户表
-- ----------------------------
CREATE TABLE IF NOT EXISTS `t_cms_user` (
  `id` bigint(20) UNSIGNED NOT NULL AUTO_INCREMENT COMMENT '主键',
  `username` varchar(32) NOT NULL COMMENT '用户名（登录账号）',
  `password` varchar(128) NOT NULL COMMENT 'BCrypt加密密码',
  `nickname` varchar(64) NULL COMMENT '昵称',
  `role` varchar(16) NOT NULL DEFAULT 'cms_admin' COMMENT '角色: cms_admin-超级管理员, cms_editor-内容编辑',
  `login_fail_count` tinyint(3) UNSIGNED NOT NULL DEFAULT 0 COMMENT '连续登录失败次数',
  `lock_until` datetime NULL COMMENT '账户锁定截止时间',
  `is_deleted` tinyint(1) UNSIGNED NOT NULL DEFAULT 0 COMMENT '逻辑删除: 0-正常, 1-已删除',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_username` (`username`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='CMS管理员用户表';

-- ----------------------------
-- 2. 作品表（新增cover_image_thumb/medium字段）
-- ----------------------------
CREATE TABLE IF NOT EXISTS `t_portfolio` (
  `id` bigint(20) UNSIGNED NOT NULL AUTO_INCREMENT COMMENT '主键',
  `title` varchar(100) NOT NULL COMMENT '作品名称',
  `category` varchar(20) NOT NULL COMMENT '分类: album-画册设计, rollup-易拉宝设计',
  `cover_image` varchar(500) NOT NULL DEFAULT '' COMMENT '封面图URL',
  `cover_image_thumb` varchar(500) NULL COMMENT '封面图缩略图URL (FEAT-001异步生成)',
  `cover_image_medium` varchar(500) NULL COMMENT '封面图中图URL (FEAT-001异步生成)',
  `brief` varchar(200) NULL COMMENT '作品简介',
  `description` text NULL COMMENT '设计说明',
  `status` tinyint(1) UNSIGNED NOT NULL DEFAULT 0 COMMENT '状态: 0-草稿, 1-已发布',
  `is_featured` tinyint(1) UNSIGNED NOT NULL DEFAULT 0 COMMENT '是否精选: 0-否, 1-是',
  `sort` int(11) NOT NULL DEFAULT 0 COMMENT '排序权重（越大越靠前）',
  `publish_time` datetime NULL COMMENT '发布时间',
  `view_count` int(11) NOT NULL DEFAULT 0 COMMENT '浏览次数',
  `creator` bigint(20) NOT NULL COMMENT '创建人（引用t_cms_user.id）',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updater` bigint(20) NULL COMMENT '更新人',
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `is_deleted` tinyint(1) UNSIGNED NOT NULL DEFAULT 0 COMMENT '逻辑删除: 0-正常, 1-已删除',
  PRIMARY KEY (`id`),
  INDEX `idx_portfolio_cat_status` (`category`, `status`, `is_deleted`),
  INDEX `idx_portfolio_featured` (`is_featured`, `status`, `sort`),
  INDEX `idx_portfolio_publish_time` (`publish_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='作品表';

-- ----------------------------
-- 3. 作品图片表
-- ----------------------------
CREATE TABLE IF NOT EXISTS `t_portfolio_image` (
  `id` bigint(20) UNSIGNED NOT NULL AUTO_INCREMENT COMMENT '主键',
  `portfolio_id` bigint(20) NOT NULL COMMENT '关联作品ID',
  `image_url` varchar(500) NOT NULL COMMENT '图片URL（原图）',
  `image_thumb` varchar(500) NULL COMMENT '缩略图URL',
  `sort` int(11) NOT NULL DEFAULT 0 COMMENT '排序权重',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  PRIMARY KEY (`id`),
  INDEX `idx_image_portfolio_id` (`portfolio_id`, `sort`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='作品图片表';

-- ----------------------------
-- 4. 合作伙伴表
-- ----------------------------
CREATE TABLE IF NOT EXISTS `t_partner` (
  `id` bigint(20) UNSIGNED NOT NULL AUTO_INCREMENT COMMENT '主键',
  `name` varchar(100) NOT NULL COMMENT '合作伙伴名称',
  `logo_url` varchar(500) NOT NULL COMMENT 'Logo URL',
  `website` varchar(200) NULL COMMENT '官网链接',
  `sort` int(11) NOT NULL DEFAULT 0 COMMENT '排序权重',
  `is_deleted` tinyint(1) UNSIGNED NOT NULL DEFAULT 0 COMMENT '逻辑删除: 0-正常, 1-已删除',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`),
  INDEX `idx_partner_sort` (`sort`, `is_deleted`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='合作伙伴表';

-- ----------------------------
-- 5. 公司信息表（单行配置表，id=1固定）
-- ----------------------------
CREATE TABLE IF NOT EXISTS `t_company_info` (
  `id` bigint(20) UNSIGNED NOT NULL COMMENT '主键（固定为1）',
  `company_name` varchar(100) NOT NULL COMMENT '公司名称',
  `intro` text NULL COMMENT '公司简介',
  `phone` varchar(20) NULL COMMENT '联系电话',
  `email` varchar(50) NULL COMMENT '联系邮箱',
  `address` varchar(200) NULL COMMENT '公司地址',
  `wechat_qrcode` varchar(500) NULL COMMENT '微信二维码URL',
  `hero_image` varchar(500) NULL COMMENT 'Hero背景图URL',
  `hero_title` varchar(100) NULL COMMENT 'Hero标题',
  `hero_subtitle` varchar(100) NULL COMMENT 'Hero副标题',
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='公司信息表';

-- ----------------------------
-- 6. 联系留言表
-- ----------------------------
CREATE TABLE IF NOT EXISTS `t_contact_message` (
  `id` bigint(20) UNSIGNED NOT NULL AUTO_INCREMENT COMMENT '主键',
  `name` varchar(50) NOT NULL COMMENT '联系人姓名',
  `email` varchar(50) NOT NULL COMMENT '联系邮箱',
  `message` text NULL COMMENT '需求描述',
  `is_read` tinyint(1) UNSIGNED NOT NULL DEFAULT 0 COMMENT '是否已读: 0-未读, 1-已读',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  PRIMARY KEY (`id`),
  INDEX `idx_message_is_read` (`is_read`, `create_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='联系留言表';

-- ----------------------------
-- 初始化数据
-- ----------------------------
-- 超级管理员账户（用户名: admin, 密码: admin123）
INSERT INTO `t_cms_user` (`username`, `password`, `nickname`, `role`) VALUES
('admin', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iKTVKIUi', '超级管理员', 'cms_admin');

-- 公司信息初始行（id=1）
INSERT INTO `t_company_info` (`id`, `company_name`, `update_time`) VALUES
(1, '默认公司名称', NOW())
ON DUPLICATE KEY UPDATE `update_time` = NOW();

SET FOREIGN_KEY_CHECKS = 1;
