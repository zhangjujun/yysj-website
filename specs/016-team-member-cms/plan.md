# Implementation Plan: 团队成员管理（CMS）

**Branch**: `016-team-member-cms` | **Date**: 2026-08-04 | **Spec**: [spec.md](./spec.md)

**Input**: Feature specification from `/specs/016-team-member-cms/spec.md`

## Summary

本功能为后台管理系统（CMS）提供团队成员的增删改查能力，同时为前台公司介绍页（About）提供公开的团队成员数据接口。核心变更：新建 `t_team_member` 数据表、Java 后端 CRUD API、前台公开 API、前端 About 页集成真实数据、CMS 管理页面。

## Technical Context

**Language/Version**: Java 17, TypeScript 5 (Vue 3 `<script setup>`)

**Primary Dependencies**: Spring Boot 3, MyBatis-Plus 3.5, Vue 3.4, Element Plus 2.9, axios 1.7

**Storage**: MySQL (`t_team_member` table, InnoDB, utf8mb4)

**Testing**: JUnit 5 (backend Service unit tests), Vitest (frontend, if applicable)

**Target Platform**: Linux server (backend API + frontend SPA)

**Project Type**: SPA (前后端分离) — public site (`web/`) + REST API backend (`backend/`)

**Performance Goals**: 前台 API 响应 < 2s（SC-002），CMS 列表分页 20 条/页流畅（SC-003）

**Constraints**: 头像文件 ≤ 2MB，姓名全局唯一（同租户），逻辑删除（软删除）

**Scale/Scope**: 单租户场景，团队成员数量 ≤ 50 人

## Constitution Check

| Gate | Status | Notes |
|------|--------|-------|
| 分层架构（Controller → Service → Mapper） | ✅ PASS | 遵循既有 `partner` 模块模式 |
| 实体继承 `BaseEntity` | ✅ PASS | `TeamMember extends BaseEntity` |
| DTO/VO 隔离 Entity | ✅ PASS | 新建 DTO/VO，不暴露 Entity |
| 统一返回体 `Result<T>` | ✅ PASS | 所有 API 返回 `Result<T>` |
| 逻辑删除（`@TableLogic`） | ✅ PASS | BaseEntity 已含 `isDeleted` |
| `Result<PageData<DTO>>` 分页 | ✅ PASS | CMS 列表分页返回 PageData |
| `SELECT *` 禁止 | ✅ PASS | XML 明确列字段 |
| `#{}` 参数化 | ✅ PASS | 所有 SQL 参数使用 `#{}` |
| `useView` Hook（前端列表页） | ✅ PASS | CMS 列表页遵循标准化模板 |
| 新增表 `t_` 前缀 | ✅ PASS | `t_team_member` |
| DDL + rollback 脚本 | ✅ PASS | 提供 `V016__init_t_team_member.sql` |
| 头像文件上传复用现有基础设施 | ✅ PASS | 复用 FEAT-005 上传模块 |

> **No violations requiring justification.** All gates pass without deviation.

## Project Structure

### Documentation (this feature)

```text
specs/016-team-member-cms/
├── plan.md              # This file
├── research.md          # N/A — no unknowns
├── data-model.md        # N/A — embedded in this plan
├── quickstart.md        # N/A
├── contracts/           # N/A — internal APIs only
└── tasks.md            # Phase 2 output (/tc-tasks command)
```

### Source Code (repository root)

```
backend/src/main/java/com/yysj/modules/team/
├── entity/
│   └── TeamMember.java                    # 实体（继承 BaseEntity）
├── dao/
│   └── TeamMemberDao.java                 # Mapper 接口（继承 BaseDao）
├── service/
│   ├── ITeamMemberService.java            # Service 接口
│   └── impl/
│       └── TeamMemberServiceImpl.java     # Service 实现
├── controller/
│   ├── CmsTeamMemberController.java       # CMS 管理接口（/api/v1/cms/team-members）
│   └── SiteTeamMemberController.java      # 前台公开接口（/api/v1/site/team-members）
├── dto/
│   ├── TeamMemberCreateDTO.java           # 新增 DTO
│   └── TeamMemberUpdateDTO.java            # 编辑 DTO
└── vo/
    ├── CmsTeamMemberVO.java               # CMS 列表/详情 VO
    └── SiteTeamMemberVO.java              # 前台公开 VO

backend/src/main/resources/mapper/team/
└── TeamMemberDao.xml                      # Mapper XML

web/src/api/
├── team-member.ts                         # 团队成员 API 封装（NEW）
└── about.ts                              # MOD — AboutVO 已有，无需变更

web/src/views/
└── AboutView.vue                         # MOD — 调用真实 API，传递 members prop

web/src/components/about/
└── AboutTeam.vue                         # MOD — 接收 members prop（已有 props 接口，无需代码变更）

web/src/views/cms/team-member/            # CMS 管理页面（NEW）
├── TeamMemberList.vue                     # 列表页
└── TeamMemberForm.vue                     # 新增/编辑弹窗页

web/src/router/index.ts                   # MOD — 添加 /cms/team-member 路由

db/mysql/
├── V016__init_t_team_member.sql          # DDL 脚本
└── V016__init_t_team_member.rollback.sql # Rollback 脚本
```

**Structure Decision**: 遵循既有 `partner` 模块（`backend/src/main/java/com/yysj/modules/partner/`）的文件组织与命名规范，保持模块一致性。CMS 前端参照 `sys/user.vue` 模板使用 `useView` Hook。

---

## Data Model

### Entity: `TeamMember`

| 字段 | 类型 | 约束 | 说明 |
|------|------|------|------|
| `id` | `Long` | PK, AUTO_INCREMENT | 主键 |
| `name` | `VARCHAR(20)` | NOT NULL, UNIQUE INDEX (name + isDeleted) | 姓名，唯一约束 |
| `title` | `VARCHAR(50)` | NOT NULL | 职位 |
| `avatar` | `VARCHAR(255)` | NULLABLE | 头像 URL |
| `createTime` | `DATETIME` | AUTO | 创建时间（BaseEntity） |
| `updateTime` | `DATETIME` | AUTO | 更新时间（BaseEntity） |
| `isDeleted` | `TINYINT` | DEFAULT 0 | 逻辑删除（BaseEntity） |

> 列表顺序：按 `createTime DESC`（最新在前），无需 `sortWeight` 字段（已澄清）。

### Database Constraints

- **唯一索引**：`UNIQUE INDEX uk_name_del (name, is_deleted)` — 保证同租户下姓名唯一
- **字符集**：`utf8mb4`，排序规则 `utf8mb4_general_ci`
- **存储引擎**：InnoDB

### DTOs

**`TeamMemberCreateDTO`**:
- `name`: `@NotBlank`, `@Size(max = 20)`
- `title`: `@NotBlank`, `@Size(max = 50)`
- `avatar`: `MultipartFile` (optional, ≤ 2MB, JPG/PNG/GIF)

**`TeamMemberUpdateDTO`**:
- `name`: `@NotBlank`, `@Size(max = 20)`
- `title`: `@NotBlank`, `@Size(max = 50)`
- `avatar`: `MultipartFile` (optional)

### VOs

**`CmsTeamMemberVO`** (CMS 列表/详情):
- `id`, `name`, `title`, `avatar`, `createTime`, `updateTime`

**`SiteTeamMemberVO`** (前台公开):
- `name`, `title`, `avatar`

---

## API Contracts

### CMS 管理接口

| Method | Path | Description | Auth |
|--------|------|-------------|------|
| `GET` | `/api/v1/cms/team-members` | 分页列表（pageNum, pageSize, name 搜索） | CMS 登录 |
| `GET` | `/api/v1/cms/team-members/{id}` | 成员详情 | CMS 登录 |
| `POST` | `/api/v1/cms/team-members` | 新增成员 | `ROLE_CMS_EDITOR` |
| `PUT` | `/api/v1/cms/team-members/{id}` | 编辑成员 | `ROLE_CMS_EDITOR` |
| `DELETE` | `/api/v1/cms/team-members/{id}` | 删除成员 | `ROLE_CMS_ADMIN` |

**分页响应**：`Result<PageData<CmsTeamMemberVO>>`（PageData 含 `total`, `pageNum`, `pageSize`, `list`）

### 前台公开接口

| Method | Path | Description | Auth |
|--------|------|-------------|------|
| `GET` | `/api/v1/site/team-members` | 获取全部团队成员（不分页） | 公开 |

**响应**：`Result<List<SiteTeamMemberVO>>`

### 错误码

| 场景 | HTTP Status | 业务码 | 消息 |
|------|------------|--------|------|
| 姓名为空 | 400 | `16001` | 姓名不能为空 |
| 姓名超长 | 400 | `16002` | 姓名不能超过 20 字符 |
| 姓名重复 | 409 | `16003` | 该姓名已存在 |
| 成员不存在 | 404 | `16004` | 团队成员不存在 |
| 头像格式错误 | 400 | `16005` | 仅支持 JPG/PNG/GIF 格式 |
| 头像超限 | 400 | `16006` | 头像文件不能超过 2MB |

---

## Implementation Phases

### Phase A: 数据库变更

1. 编写 `V016__init_t_team_member.sql` 建表脚本
2. 编写 `V016__init_t_team_member.rollback.sql` 回滚脚本

### Phase B: 后端工程

1. 创建 `team` 模块包结构（entity / dao / service / controller / dto / vo）
2. 实现 `TeamMember` 实体类
3. 实现 `TeamMemberDao` + `TeamMemberDao.xml`
4. 实现 `ITeamMemberService` + `TeamMemberServiceImpl`
5. 实现 `CmsTeamMemberController`（CMS CRUD）
6. 实现 `SiteTeamMemberController`（前台公开 API）
7. 头像上传复用现有 `upload` 模块 FileUploadUtil

### Phase C: 前台集成（About 页）

1. 新建 `web/src/api/team-member.ts`
2. `AboutView.vue` 调用 `getTeamMembers()`，将成员数据传入 `AboutTeam`
3. `AboutTeam.vue` props 接口扩展（已有支持，验证通过）

### Phase D: CMS 前端

1. 创建 `web/src/views/cms/team-member/TeamMemberList.vue`（列表页）
2. 创建 `web/src/views/cms/team-member/TeamMemberForm.vue`（新增/编辑弹窗）
3. Router 添加 `/cms/team-member` 路由

### Phase E: 验证

1. 后端单元测试（`TeamMemberServiceImpl` 关键方法）
2. 接口联调验证（CMS 增删改查 + 前台 About 页展示）
3. 菜单权限 SQL（如需）

---

## Complexity Tracking

> 无复杂度违规，所有决策均遵循宪章既定模式。
