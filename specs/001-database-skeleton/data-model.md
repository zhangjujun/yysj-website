# Data Model: 数据库建模与基础架构骨架

**Feature**: `001-database-skeleton` | **Created**: 2026-07-28

**Basis**: 项目级数据设计 (`docs/project/data-design.md`) + Feature规格 (`spec.md`)

---

## 实体定义

本 feature 涉及 6 个数据实体，其中 CMS 用户表（`t_cms_user`）为 FEAT-001 新增，其余 5 个实体在 `docs/project/data-design.md` 中已定义，本文档补充 FEAT-001 阶段所需的字段细节和约束。

---

### Entity 1: CMS用户 (CmsUser)

**表名**: `t_cms_user`

**说明**: CMS 管理员账户，用于后台管理系统的身份认证。

| 字段 | 类型 | 约束 | 说明 |
|------|------|------|------|
| `id` | `bigint(20) UNSIGNED` | PK, AUTO_INCREMENT | 主键 |
| `username` | `varchar(32)` | NOT NULL, UNIQUE | 用户名（登录账号） |
| `password` | `varchar(128)` | NOT NULL | BCrypt 哈希后的密码 |
| `nickname` | `varchar(64)` | NULL | 昵称 |
| `role` | `varchar(16)` | NOT NULL, DEFAULT 'cms_admin' | 角色: cms_admin/cms_editor |
| `login_fail_count` | `tinyint(3)` | NOT NULL, DEFAULT 0 | 连续登录失败次数 |
| `lock_until` | `datetime` | NULL | 账户锁定截止时间 |
| `create_time` | `datetime` | NOT NULL, DEFAULT CURRENT_TIMESTAMP | 创建时间 |
| `update_time` | `datetime` | NOT NULL, ON UPDATE CURRENT_TIMESTAMP | 更新时间 |

**索引**:
- `uk_username` ON `username` (唯一索引，防止用户名重复)

**状态约束**:
- `login_fail_count >= 5` 时，`lock_until = now() + 30分钟`
- 登录成功后重置 `login_fail_count = 0`

**初始化数据**:
```sql
-- FEAT-001 初始化至少一条超级管理员
INSERT INTO t_cms_user (username, password, nickname, role) VALUES
('admin', '{BCRYPT_HASH_OF_admin123}', '超级管理员', 'cms_admin');
```
> 密码默认: `admin123`（仅供初始化，生产环境首次登录后必须修改）

---

### Entity 2: 作品 (Portfolio)

**表名**: `t_portfolio`

**来源**: `docs/project/data-design.md` ENT-001

FEAT-001 阶段仅定义表结构，不实现 CRUD 接口（FEAT-002 实现）。

**FEAT-001 新增字段**（图片处理完成后由异步任务更新）:

| 字段 | 类型 | 约束 | 说明 |
|------|------|------|------|
| `cover_image_thumb` | `varchar(500)` | NULL | 封面图缩略图URL (400×300, WebP) |
| `cover_image_medium` | `varchar(500)` | NULL | 封面图中图URL (800×600, WebP) |

---

### Entity 3: 作品图片 (PortfolioImage)

**表名**: `t_portfolio_image`

**来源**: `docs/project/data-design.md` ENT-002

FEAT-001 阶段仅定义表结构，不实现 CRUD 接口（FEAT-002 实现）。

---

### Entity 4: 合作伙伴 (Partner)

**表名**: `t_partner`

**来源**: `docs/project/data-design.md` ENT-003

FEAT-001 阶段仅定义表结构，不实现 CRUD 接口（FEAT-003 实现）。

---

### Entity 5: 公司信息 (CompanyInfo)

**表名**: `t_company_info`

**来源**: `docs/project/data-design.md` ENT-004

**FEAT-001 约束**: 应用层强制 `id=1` 单行，通过 UPDATE 维护，不允许 INSERT。

---

### Entity 6: 联系留言 (ContactMessage)

**表名**: `t_contact_message`

**来源**: `docs/project/data-design.md` ENT-005

FEAT-001 阶段实现 XSS 转义存储（FR-006）和 IP 频率限制（FR-007），CRUD 接口由 FEAT-004 实现。

---

## DDL 脚本

```sql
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
```

---

## 关系图

```mermaid
erDiagram
    CMS_USER {
        bigint id PK
        varchar username UK
        varchar password
        varchar role
        int login_fail_count
        datetime lock_until
    }
    PORTFOLIO {
        bigint id PK
        varchar title
        varchar category
        varchar cover_image
        varchar cover_image_thumb
        varchar cover_image_medium
        varchar status
        bigint creator FK
    }
    PORTFOLIO_IMAGE {
        bigint id PK
        bigint portfolio_id FK
        varchar image_url
    }
    CONTACT_MESSAGE {
        bigint id PK
        varchar name
        varchar email
        varchar message
        tinyint is_read
    }

    CMS_USER ||--o{ PORTFOLIO : "creator"
    PORTFOLIO ||--o{ PORTFOLIO_IMAGE : "has"
```

---

*Data Model generated by /tc-plan Phase 1 · Based on docs/project/data-design.md*
