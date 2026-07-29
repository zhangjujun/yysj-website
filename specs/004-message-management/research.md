# Research: 留言管理 CMS

**Feature**: FEAT-004 | **Date**: 2026-07-29

## Phase 0 结论

本 feature 技术方案完全沿用 FEAT-003 已验证模式，无未知技术项，无需独立研究。

具体技术决策依据：

| 技术点 | 决策 | 依据 |
|--------|------|------|
| JWT 认证 | 复用 FEAT-001 SecurityConfig | FEAT-001 已实现稳定运行 |
| 逻辑删除 | @TableLogic on is_deleted | Constitution 强制要求 + FEAT-001 已配置 |
| 分页查询 | MyBatis-Plus Page + LambdaQueryWrapper | Constitution + FEAT-003 验证 |
| CMS 权限 | @PreAuthorize hasAuthority | FEAT-003 已验证 |
| 错误码分段 | 4xxxx | 与 PartnerErrorCode(3xxxx) 不冲突 |

---

**无遗留未决项，全部技术决策已在上述表格中明确。**
