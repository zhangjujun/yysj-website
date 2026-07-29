-- FEAT-004 留言管理 CMS
-- 为 t_contact_message 表添加逻辑删除字段，支持软删除

SET FOREIGN_KEY_CHECKS = 0;

ALTER TABLE `t_contact_message`
  ADD COLUMN `is_deleted` tinyint(1) UNSIGNED NOT NULL DEFAULT 0 COMMENT '逻辑删除: 0-正常, 1-已删除' AFTER `create_time`;

SET FOREIGN_KEY_CHECKS = 1;
