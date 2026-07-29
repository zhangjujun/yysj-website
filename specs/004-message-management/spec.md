# Feature Specification: 留言管理 CMS

<!-- speckit-custom-extensions: auto-injected context refs -->

## Context References

> 由 speckit-custom-extensions 在 /specify 后自动注入。如需更新引用，请改 docs/project/ 对应文件。

- Project Requirements: `docs/project/requirements.md`
- Project Architecture: `docs/project/architecture.md`
- Data Design: `docs/project/data-design.md`
- Interface Design: `docs/project/interface-design.md`
- Test Plan: `docs/project/test-plan.md`
- Feature Breakdown: `docs/project/feature-breakdown.md`

## Module Dependencies

- Upstream（本 feature 依赖谁）：FEAT-001（已完成）—— t_contact_message 表已建，JWT 鉴权已实现
- Downstream（谁依赖本 feature）：FEAT-008（联系留资与后台）

<!-- /speckit-custom-extensions: auto-injected context refs -->

**Feature Branch**: `004-message-management`

**Created**: 2026-07-29

**Status**: Draft

**Input**: User description:

## Clarifications

### Session 2026-07-29

- Q: 删除前是否需要查看留言详情？ → A: 不需要详情页，列表页已展示所有关键信息，删除按钮旁可直接附确认弹窗
- Q: 标记已读是否支持批量操作？ → A: 仅支持单条，每次调用标记一条已读
- Q: CMS 留言列表每页默认条数是否确认为 10 条？ → A: 每页 10 条（默认），最大不超过 100

<!-- /speckit-custom-extensions: auto-injected context refs -->

**Input**: User description: "留言管理 CMS（FEAT-004）—— 为品牌官网的"联系我们"功能提供完整后台管理能力。CMS 管理员可查看所有访客留言、标记已读、删除留言，防止重复跟进；同时前台"联系我们"表单正常接收访客咨询。"

## User Scenarios & Testing

### User Story 1 - 访客提交留言 (Priority: P1)

访客在官网"联系我们"页面填写姓名、邮箱、需求描述后提交表单，收到提交成功的提示。
**Why this priority**: 留言是官网获客转化的核心入口，表单无法提交意味着失去潜在客户。
**Independent Test**: 直接调用 `POST /api/v1/contact` 接口，验证响应提示和数据库记录。
**Acceptance Scenarios**:

1. **Given** 访客填写正确的姓名（2-50字符）、邮箱（有效格式）、需求描述（≤500字符），**When** 提交留言，**Then** 返回成功提示"留言已提交，我们会尽快联系您"
2. **Given** 访客填写姓名超过50字符，**When** 提交留言，**Then** 提示"请输入 2-50 字符的姓名"，不提交
3. **Given** 访客填写无效邮箱格式，**When** 提交留言，**Then** 提示"请输入有效的邮箱地址"，不提交
4. **Given** 访客填写需求描述超过500字符，**When** 提交留言，**Then** 提示"需求描述不超过 500 字符"，不提交
5. **Given** 访客填写姓名2字符、邮箱格式正确，**When** 提交留言（需求描述留空），**Then** 提交成功

---

### User Story 2 - CMS管理员查看和处理留言 (Priority: P1)

CMS 管理员登录后，可查看留言列表，对未读留言标记已读，对过期或无用留言执行删除。
**Why this priority**: 防止重复跟进，避免错失客户咨询，是CMS日常运营的核心功能。
**Independent Test**: 可通过 CMS 前端对留言的查看、标记已读、删除流程独立测试。
**Acceptance Scenarios**:

1. **Given** 管理员已登录 CMS，**When** 进入留言列表页，**Then** 显示所有留言（按提交时间倒序），每页10条
2. **Given** 存在未读留言，**When** 管理员点击"标记已读"，**Then** 该留言状态变为已读，列表中不再显示未读标记
3. **Given** 存在已读留言，**When** 管理员点击"删除"，**Then** 执行逻辑删除，前端列表不受影响，列表中该留言消失
4. **Given** CMS_EDITOR 角色尝试删除留言，**When** 点击删除按钮，**Then** 后端返回 403 Forbidden，前端提示无权限
5. **Given** 管理员使用姓名或邮箱关键词搜索，**When** 输入关键词并搜索，**Then** 返回匹配的留言列表

---

### User Story 3 - 前台留言数据隔离 (Priority: P1)

访客提交留言后，只能通过 CMS 管理后台查看，前台不展示任何留言内容，防止信息泄露。
**Why this priority**: 留言包含客户联系信息，属于见不得数据，不能公开暴露在前台页面。
**Independent Test**: 直接调用前台相关接口（GET /api/v1/partners 等），验证留言数据不在任何前台接口返回。
**Acceptance Scenarios**:

1. **Given** 访客已提交留言，**When** 访问前台任意页面，**Then** 留言内容不会出现在任何前台接口中
2. **Given** 访客已提交留言，**When** 再次访问"联系我们"页面，**Then** 表单为空，需重新填写，无法查看之前提交的内容

---

### Edge Cases

- 留言字段校验失败 → 后端返回明确错误提示（姓名长度/邮箱格式/描述长度），前端不刷新页面
- 重复提交 → 每次提交都生成新记录（频率限制 FEAT-001 已实现前端校验）
- 删除后立即查询CMS列表 → 逻辑删除完成后列表中立即不显示该记录
- 未登录访问CMS留言接口 → 返回 401，前端跳转登录页
- CMS_EDITOR 尝试删除留言 → 后端返回 403，前端提示无权限
- 留言列表分页边界 → 第1页10条、最新第10条应在第1页正确显示

## Requirements

### Functional Requirements

- **FR-001**: 系统 MUST 支持访客提交留言（name 必填2-50字符、email 必填有效格式、message 可选≤500字符）
- **FR-002**: 系统 MUST 校验留言字段格式（姓名长度、邮箱格式、描述长度），校验失败返回明确提示
- **FR-003**: 系统 MUST 支持前台留言提交成功提示，"留言已提交，我们会尽快联系您"
- **FR-004**: 系统 MUST 支持 CMS 留言列表（GET /api/v1/cms/messages），需 JWT 认证，未登录返回 401
- **FR-005**: 系统 MUST 支持 CMS 留言列表分页（pageNum/pageSize，每页默认10条，最大不超过100条）和 isRead 状态筛选
- **FR-006**: 系统 MUST 支持 CMS 标记已读（PUT /api/v1/cms/messages/{id}/read），需 JWT 认证，将 isRead 设为 1，每次调用只标记一条（不支持批量）
- **FR-007**: 系统 MUST 支持 CMS 删除留言（DELETE /api/v1/cms/messages/{id}），需 JWT 认证，仅 CMS_ADMIN 可执行，逻辑删除（is_deleted=1）。删除操作无需详情页，列表页直接附确认弹窗
- **FR-008**: 删除留言 MUST 要求前端二次确认，防止误操作
- **FR-009**: CMS 留言列表 MUST 支持姓名/邮箱关键词搜索
- **FR-010**: CMS 留言列表 MUST 按 createTime DESC 排序（最新在前）

### Key Entities

- **ContactMessage（联系留言）**: 访客提交的咨询信息实体，包含联系人姓名（name）、邮箱（email）、需求描述（message）、已读状态（isRead）、创建时间（createTime）、逻辑删除标记（isDeleted）
- **关系**: ContactMessage 无子资源，无外部外键依赖，与 CMS 用户表无直接关联（无 creator/updater 字段）

## Success Criteria

### Measurable Outcomes

- **SC-001**: 访客提交留言后，前台在 1 秒内显示提交成功提示
- **SC-002**: CMS 留言列表在 200ms 内返回查询结果（≥1000 条记录）
- **SC-003**: 标记已读或删除操作后，CMS 列表状态同步更新时间不超过 1 秒
- **SC-004**: 未登录访问 CMS 留言接口在 100ms 内返回 401

## Assumptions

- 假设 FEAT-001 已实现前台"联系我们"表单页面和 POST /api/v1/contact 接口，FEAT-004 之后仅实现 CMS 后台管理能力
- 假设 t_contact_message 表已在 FEAT-001 创建（字段：id/name/email/message/is_read/is_deleted/create_time），FEAT-004 不重复建表
- 假设留言频率限制（同 IP 60 秒内 ≤3 次）已在 FEAT-001 前端或网关实现，FEAT-004 不重复实现
- 假设 CMS 权限策略与 FEAT-003 一致：CMS_EDITOR 可查看列表和标记已读，但不可删除，CMS_ADMIN 可执行所有操作
- 假设 FEAT-008（联系留资与后台）依赖本 feature 的前台留言提交接口，前台留言提交接口已由 FEAT-001 初步实现
