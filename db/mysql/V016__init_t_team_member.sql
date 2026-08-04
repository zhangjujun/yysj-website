-- =============================================
-- FEAT-016: 团队成员表初始化脚本
-- 创建时间: 2026-08-04
-- 描述: 建立 t_team_member 团队成员表
-- =============================================

-- 禁止外键约束（遵循项目规范）
SET FOREIGN_KEY_CHECKS = 0;

CREATE TABLE IF NOT EXISTS `t_team_member` (
    `id`          BIGINT(20)    UNSIGNED    NOT NULL    AUTO_INCREMENT                  COMMENT '主键ID',
    `name`        VARCHAR(20)   NOT NULL                                                   COMMENT '成员姓名',
    `title`       VARCHAR(50)   NOT NULL                                                   COMMENT '成员职位',
    `avatar`      VARCHAR(255)              NULL                                                   COMMENT '头像URL',
    `create_time` DATETIME       NOT NULL    DEFAULT CURRENT_TIMESTAMP                COMMENT '创建时间',
    `update_time` DATETIME       NOT NULL    DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `is_deleted`  TINYINT(1)    NOT NULL    DEFAULT 0                                COMMENT '删除状态: 0-正常, 1-已删除',
    PRIMARY KEY (`id`),
    -- 唯一索引：同租户下姓名唯一（逻辑删除兼容）
    UNIQUE INDEX `uk_name_del` (`name`, `is_deleted`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='团队成员表';

SET FOREIGN_KEY_CHECKS = 1;
