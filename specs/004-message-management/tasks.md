# Tasks: 留言管理 CMS

**Input**: Design documents from `/specs/004-message-management/`

**Prerequisites**: plan.md (required), spec.md (required), data-model.md, contracts/cms-message-api.md

## Format: `[ID] [P?] [Story] Description`

- **[P]**: Can run in parallel (different files, no dependencies)
- **[Story]**: Which user story this task belongs to (US1, US2, US3)
- Include exact file paths in descriptions

## Phase 1: Setup (Shared Infrastructure)

**Purpose**: 创建 contact 模块 CMS 子目录结构

- [X] T001 [P] 创建模块目录 `backend/src/main/java/com/yysj/modules/contact/` 及 CMS 子目录（controller/cms、service/cms、vo、dto、constant）
- [X] T002 创建数据库迁移脚本 `V4__add_is_deleted_to_contact_message.sql`（添加 is_deleted 字段）和 rollback 脚本

---

## Phase 2: Foundational (Blocking Prerequisites)

**Purpose**: Entity + ErrorCode + Service 接口 — 所有 User Story 依赖的基础组件

**⚠️ CRITICAL**: 所有 User Story 实现前必须先完成 Phase 2

- [X] T003 更新 `ContactMessage` Entity 继承 `BaseEntity`（含 isDeleted + @TableLogic），移除冗余字段定义
- [X] T004 创建 `MessageErrorCode` 错误码常量类，使用 4xxxx 段（40001=MESSAGE_NOT_FOUND）
- [X] T005 确认 `ContactMessageDao` 继承 `BaseMapper<ContactMessage>`（FEAT-001 已创建，无需修改）
- [X] T006 无需 XML（分页查询使用 LambdaQueryWrapper 在 Service 层实现，逻辑删除由 @TableLogic 自动处理）

**Checkpoint**: Entity、错误码、DAO 就绪，User Story 可开始

---

## Phase 3: User Story 2 - CMS管理员查看和处理留言 (Priority: P1) 🎯 MVP

**Goal**: CMS 管理员可查看留言列表、标记已读、删除留言，权限分离

**Independent Test**: 使用 JWT 调用 `GET /api/v1/cms/messages?pageNum=1&pageSize=10` 返回分页数据；调用 `PUT /api/v1/cms/messages/{id}/read` 标记已读；调用 `DELETE /api/v1/cms/messages/{id}` 删除（仅 CMS_ADMIN 成功）

### Implementation

- [X] T007 [P] [US2] 创建 `MessageQueryDTO`（pageNum/pageSize/name/email/isRead），含 JSR303 校验注解
- [X] T008 [P] [US2] 创建 `CmsMessageVO`（id/name/email/message/isRead/createTime），用于列表返回
- [X] T009 [US2] 创建 `IMessageService` 接口，声明 `pageMessages(queryDTO)`、`markAsRead(id)`、`deleteMessage(id)` 三个方法
- [X] T010 [US2] 创建 `MessageServiceImpl`，实现：
  - `pageMessages`: 使用 LambdaQueryWrapper 组合 name/email LIKE + isRead 筛选，分页返回 CmsMessageVO
  - `markAsRead`: 根据 ID 查询留言，校验存在性，将 isRead 设为 1，记录 CMS_OPER 日志
  - `deleteMessage`: 仅 CMS_ADMIN 可执行（@PreAuthorize），执行逻辑删除（baseDao.deleteById），记录 CMS_OPER 日志
- [X] T011 [US2] 创建 `CmsMessageController`，路由 `/api/v1/cms/messages`：
  - `GET /` → 分页列表（pageNum/pageSize/name/email/isRead），需 JWT 认证
  - `PUT /{id}/read` → 标记已读，需 JWT 认证，CMS_EDITOR 和 CMS_ADMIN 均可
  - `DELETE /{id}` → 删除，需 JWT 认证，仅 CMS_ADMIN（@PreAuthorize hasAuthority('ROLE_CMS_ADMIN')）
- [X] T012 无需自定义 XML（已使用 LambdaQueryWrapper）

**Checkpoint**: US2 完整可用，CMS 留言管理三大功能就绪

---

## Phase 4: User Story 3 - 前台留言数据隔离 (Priority: P1)

**Goal**: 确保前台无任何留言查询接口，留言数据与前台完全隔离

**Independent Test**: 调用所有前台接口（`GET /api/v1/partners` 等），验证返回中无任何 ContactMessage 相关数据

### Implementation

- [X] T013 [US3] 确认 new-server 中无任何 ContactMessage 的前台查询 Controller/Service（仅 `ContactController` 提供前台 POST /api/v1/contact，无留言列表/详情前台接口）

**Checkpoint**: 前台数据隔离确认

---

## Phase 5: User Story 1 - 访客提交留言 (Priority: P1)

**Goal**: 确认前台 POST /api/v1/contact 接口（FEAT-001 已实现）存在且正常工作，FEAT-004 不重复实现

**Independent Test**: 调用 `POST /api/v1/contact` 提交留言，验证返回成功提示

### Verification

- [X] T014 [US1] 验证 `POST /api/v1/contact` 接口（FEAT-001）已在 new-server 中存在，校验规则（name/email/message 长度校验）和成功提示语正确

**Checkpoint**: 前台提交留言接口确认可用

---

## Phase 6: Polish & Cross-Cutting Concerns

**Purpose**: 收尾检查和确保 FEAT-004 完整性

- [X] T015 [P] 检查所有 Controller 方法使用 `Result.ok()` 返回，统一响应格式
- [X] T016 [P] 检查所有 Service 方法记录 CMS_OPER 级别操作日志
- [X] T017 无 SELECT * 问题（使用 MyBatis-Plus LambdaQueryWrapper，无 XML）
- [X] T018 [P] 检查 ContactMessage 无 creator/updater 审计字段（按 spec 无此需求，Entity 仅含业务字段）
- [X] T019 运行 `mvn clean compile -DskipTests` 验证 FEAT-004 代码编译通过

---

## Dependencies & Execution Order

### Phase Dependencies

- **Phase 1 (Setup)**: 无依赖，可立即开始
- **Phase 2 (Foundational)**: 依赖 Phase 1 完成 — 阻塞所有 User Story
- **Phase 3 (US2)**: 依赖 Phase 2 完成 — CMS 留言管理核心
- **Phase 4 (US3)**: 依赖 Phase 2 完成 — 前台数据隔离（验证性，无需大量代码）
- **Phase 5 (US1)**: 依赖 Phase 2 完成 — 前台接口验证（FEAT-001 已实现，验证即可）
- **Phase 6 (Polish)**: 依赖 Phase 3 完成

### User Story Dependencies

- **US2 (CMS 留言管理)** — 核心交付物，MVP 主体
- **US3 (数据隔离)** — 与 US2 并行，验证性任务
- **US1 (前台提交)** — FEAT-001 已实现，FEAT-004 仅验证

### Parallel Opportunities

- T001 + T002 可并行（不同目录）
- T007 + T008 可并行（不同文件）
- T015 + T016 + T018 可并行（不同文件）
- US3 和 US1 均为验证性任务，可在 US2 开发期间并行进行

---

## Parallel Example

```bash
# Phase 1 可并行：
T001: 创建模块目录
T002: 创建 mapper 目录

# Phase 2 中 T007 + T008 可并行：
T007: 创建 MessageQueryDTO
T008: 创建 CmsMessageVO

# Phase 6 可并行：
T015: 检查 Result.ok() 返回格式
T016: 检查操作日志
T018: 检查无 creator/updater 字段
```

---

## Implementation Strategy

### MVP First (US2 Only)

1. 完成 Phase 1: Setup
2. 完成 Phase 2: Foundational
3. 完成 Phase 3: US2（CMS 留言管理核心）→ **可部署**
4. 完成 Phase 6: Polish

### 完整交付

1. 完成 Phase 1 + 2
2. 完成 Phase 3 (US2) → 验证通过
3. 并行完成 Phase 4 (US3 验证) + Phase 5 (US1 验证)
4. 完成 Phase 6 (Polish)
5. 编译验证 → 完成

---

## Notes

- [P] 任务 = 不同文件，无依赖
- [Story] 标签追溯到具体 User Story
- US2 是 MVP 核心，优先完成
- US1 和 US3 验证性任务，可在 US2 之后快速完成
- 确认无遗留：所有接口使用 Result<T>、日志记录、权限注解、XML 无 SELECT *
- 实现说明：FEAT-004 的 CMS 留言管理功能实现于现有 `contact` 模块下（`com.yysj.modules.contact`），而非新建独立 `message` 模块，以复用 FEAT-001 已创建的 ContactMessage Entity 和 ContactMessageDao
