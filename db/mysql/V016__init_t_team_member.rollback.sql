-- =============================================
-- FEAT-016: 团队成员表回滚脚本
-- 对应: V016__init_t_team_member.sql
-- 回滚: 删除 t_team_member 表
-- =============================================

SET FOREIGN_KEY_CHECKS = 0;

DROP TABLE IF EXISTS `t_team_member`;

SET FOREIGN_KEY_CHECKS = 1;
