# Implementation Plan: 留言管理 CMS

**Branch**: `004-message-management` | **Date**: 2026-07-29 | **Spec**: [spec.md](./spec.md)

**Input**: Feature specification from `/specs/004-message-management/spec.md`

## Summary

为品牌官网"联系我们"功能提供完整后台管理能力。CMS 管理员可查看所有访客留言、标记已读、删除留言，防止重复跟进；同时前台"联系我们"表单（FEAT-001 已实现）正常接收访客咨询，留言数据与前台完全隔离。技术方案复用 FEAT-001 基础设施（JWT 鉴权、t_contact_message 表已建），遵循 Spring Boot 3 + MyBatis-Plus 架构，新增 `message` 模块置于 `new-server` 下。

## Technical Context

**Language/Version**: Java 17 (Spring Boot 3.3.9)

**Primary Dependencies**: Spring Boot Starter Web, MyBatis-Plus 3.5.7, commons-mybatis (BaseDao/BaseService), commons-tools (Result), commons-security (JWT)

**Storage**: MySQL 8.0+ (`t_contact_message` 表，InnoDB，utf8mb4，已由 FEAT-001 创建)

**Testing**: JUnit 5 + Mockito

**Target Platform**: Linux server, new-server 微服务（端口 18000，context-path `/bus`）

**Project Type**: Backend REST API (CMS 后台管理 + 前台留言已有 FEAT-001 实现)

**Performance Goals**: CMS 留言列表查询 ≤200ms（≥1000 条记录），标记已读/删除操作状态同步 ≤1 秒

**Constraints**: JWT 认证（CMS 接口）；前台无留言数据暴露；逻辑删除（`is_deleted=1`）；CMS_ADMIN 全权删除，CMS_EDITOR 仅可查看和标记已读

**Scale/Scope**: 单表 ≤10,000 条留言记录，分页每页默认 10 条

## Technical Decisions

| 决策 | 选择 | 理由 |
|------|------|------|
| Message 模块位置 | `new-server` (`com.yysj.modules.message`) | 业务服务模块，非基础系统管理 |
| 认证方式 | JWT Bearer Token（复用 FEAT-001 SecurityConfig） | 已实现且稳定 |
| 逻辑删除 | `@TableLogic` on `is_deleted` field | 审计保留，宪章要求软删除 |
| 列表分页 | MyBatis-Plus `Page<T>` + `LambdaQueryWrapper` | 符合 Constitution，分页插件自动处理 |
| 搜索 | 姓名/邮箱关键词 `LIKE` 查询，XML 自定义 SQL | 简单需求，LambdaQueryWrapper 足够 |
| 排序 | `create_time DESC`（最新在前） | FR-010 明确指定 |
| 标记已读 | 单条操作 `PUT /api/v1/cms/messages/{id}/read` | Clarify 决议，不支持批量 |
| 删除确认 | 前端二次确认弹窗，无需详情页接口 | Clarify 决议 |

## Constitution Check

| 检查项 | 状态 | 说明 |
|--------|------|------|
| Controller → Service → Dao 分层 | ✅ | 遵循 |
| Service 继承 BaseServiceImpl | ✅ | 遵循 |
| DAO 继承 BaseDao | ✅ | 遵循 |
| 统一返回 Result<T> | ✅ | 遵循 |
| 逻辑删除（@TableLogic） | ✅ | is_deleted 字段已存在 |
| 分页使用 MyBatis-Plus Page | ✅ | 遵循 |
| 无 SELECT *（明确列名字段） | ✅ | XML 中明确列出 |
| @PreAuthorize 权限注解 | ✅ | CMS_ADMIN / CMS_EDITOR 分离 |
| 无硬编码密钥 | ✅ | 遵循 |
| 前台接口不暴露留言数据 | ✅ | 无前台留言查询接口 |
| 错误码分段（4xxxx） | ✅ | MessageErrorCode 使用 4xxxx |
| DTO 不可变设计 | ✅ | 使用 JSR303 注解 + final 字段 |
| 操作日志记录 | ✅ | CMS_OPER 级别日志 |

**GATE 结果**: 全部通过，无违规项。

## Project Structure

### Documentation (this feature)

```text
specs/004-message-management/
├── plan.md              # This file
├── research.md          # Phase 0 output
├── data-model.md        # Phase 1 output
├── quickstart.md        # Phase 1 output
└── contracts/           # Phase 1 output
    └── cms-message-api.md
```

### Source Code (repository root)

```text
backend/
├── src/main/java/com/yysj/modules/message/
│   ├── controller/
│   │   └── CmsMessageController.java    # CMS 留言管理（JWT 保护）
│   ├── service/
│   │   ├── IMessageService.java
│   │   └── impl/MessageServiceImpl.java
│   ├── dao/
│   │   └── MessageDao.java
│   ├── entity/
│   │   └── ContactMessage.java          # 继承 BaseEntity
│   ├── dto/
│   │   └── MessageQueryDTO.java         # 列表查询参数（pageNum/pageSize/name/email/isRead）
│   ├── vo/
│   │   └── CmsMessageVO.java            # CMS 列表展示 VO
│   └── constant/
│       └── MessageErrorCode.java        # 4xxxx 错误码
├── src/main/resources/mapper/message/
│   └── MessageDao.xml
└── src/test/java/com/yysj/modules/message/
    └── service/impl/MessageServiceImplTest.java
```

### Structure Decision

采用 `new-server` 下独立业务模块 `com.yysj.modules.message`，结构与 `partner` 模块（FEAT-003）完全对齐。t_contact_message 表已由 FEAT-001 创建，本 feature 不重复建表。

## Complexity Tracking

> 本 feature 无 Constitution 违规，无需复杂度追踪。

## Historical SFMEA Risks

> SFMEA 历史案例查询失败（HTTP 401），无可用历史数据。
> 以下基于一般 CMS 留言场景推理。

| 风险 | S/A/B | 机制 | 规避策略 |
|------|-------|------|----------|
| 留言数据通过前台接口泄露 | A | 前台无任何留言查询接口 | 架构隔离 |
| CMS_EDITOR 越权删除 | B | @PreAuthorize 注解拦截 | 仅 CMS_ADMIN 可删除 |
| 大量未读留言导致列表性能下降 | B | create_time + is_read 索引 | 数据模型已设计索引 |
| 逻辑删除后查询列表仍偶尔出现记录 | B | @TableLogic 确保过滤 | Service 层双重检查 |

## Phase 0 — Research Notes

**无需 Phase 0 研究**。FEAT-004 技术方案完全沿用 FEAT-003 已验证模式：
- JWT 认证 → 复用 SecurityConfig
- 逻辑删除 → `@TableLogic`
- 分页查询 → MyBatis-Plus `Page` + `LambdaQueryWrapper`
- CMS 权限 → `@PreAuthorize`
- 错误码 → 分段 4xxxx，与 PartnerErrorCode(3xxxx) 不冲突

所有技术决策均有 Constitution 依据和 FEAT-003 参照，无未知项。
