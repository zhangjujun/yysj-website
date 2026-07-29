-- V3__add_partner_uk_and_audit_fields.sql
-- 为 t_partner 表添加唯一索引和审计字段
-- 前置条件: V1__init_schema.sql 已创建 t_partner 表

-- 添加审计字段（V1 建表时遗漏）
ALTER TABLE `t_partner`
  ADD COLUMN `create_by` varchar(32) NULL COMMENT '创建人' AFTER `is_deleted`,
  ADD COLUMN `update_by` varchar(32) NULL COMMENT '更新人' AFTER `update_time`;

-- 添加唯一索引（name 唯一性约束）
ALTER TABLE `t_partner`
  ADD UNIQUE INDEX `uk_partner_name` (`name`);
