-- V3__add_partner_uk_and_audit_fields.rollback.sql
-- 回滚 V3 迁移：删除 uk_partner_name 唯一索引和 create_by/update_by 审计字段

-- 删除唯一索引
ALTER TABLE `t_partner` DROP INDEX `uk_partner_name`;

-- 删除审计字段
ALTER TABLE `t_partner`
  DROP COLUMN `create_by`,
  DROP COLUMN `update_by`;
