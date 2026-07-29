-- Rollback: 删除 is_deleted 字段
ALTER TABLE `t_contact_message` DROP COLUMN `is_deleted`;
