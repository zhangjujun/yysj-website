# Tasks: 公司信息管理 CMS

**Input**: Design documents from `/specs/005-company-management/`

**Prerequisites**: plan.md (required), spec.md (required), data-model.md, contracts/cms-company-api.md

## Format: `[ID] [P?] [Story] Description`

- **[P]**: Can run in parallel (different files, no dependencies)
- **[Story]**: Which user story this task belongs to (US1, US2, US3)
- Include exact file paths in descriptions

---

## Phase 1: Setup

**Purpose**: 确认现有模块结构，无需新建项目

- [X] T001 [P] 确认 `com.yysj.modules.company` 模块存在且 CompanyInfo Entity/CompanyInfoDao 已完整（FEAT-001已建）

---

## Phase 2: Foundational (Blocking Prerequisites)

**Purpose**: 错误码常量 + DTO/VO 定义 — US1/US2/US3 均依赖

**⚠️ CRITICAL**: Phase 2 必须完成才可开始 User Story

- [X] T002 创建 `CompanyErrorCode` 错误码常量类，定义 50101=COMPANY_NOT_FOUND
- [X] T003 [P] 创建 `CompanyInfoUpdateDTO`（含 JSR303 校验注解：@NotBlank@Size@Pattern）
- [X] T004 [P] 创建 `CmsCompanyVO`（完整字段，含wechatQrcode）和 `SiteCompanyVO`（不含wechatQrcode）

**Checkpoint**: Entity已就绪，DTO/VO/ErrorCode可用，User Story 可开始

---

## Phase 3: User Story 1 - CMS管理员查询公司信息 (Priority: P1)

**Goal**: CMS管理员通过JWT认证查询完整公司信息（含wechatQrcode）

**Independent Test**: `curl -H "Authorization: Bearer <JWT>" GET /api/v1/cms/company` 返回完整记录

### Implementation

- [X] T005 [US1] 创建 `ICompanyService` 接口，声明 `getCompanyInfo()` 方法
- [X] T006 [US1] 创建 `CompanyServiceImpl`，实现 `getCompanyInfo()`：用 `LambdaQueryWrapper` 查询 id=1，返回 CmsCompanyVO
- [X] T007 [US1] 创建 `CmsCompanyController`，路由 `/api/v1/cms/company`，GET 方法，注入 JwtConfig，调用 Service

**Checkpoint**: US1 完整可用

---

## Phase 4: User Story 2 - CMS管理员更新公司信息 (Priority: P1)

**Goal**: CMS管理员通过JWT认证更新公司信息，记录CMS_OPER日志

**Independent Test**: `curl -X PUT -H "Authorization: Bearer <JWT>" -d '{"companyName":"新名称"}' /api/v1/cms/company` 返回更新后数据

### Implementation

- [X] T008 [P] [US2] 在 `ICompanyService` 添加 `updateCompanyInfo(dto)` 方法
- [X] T009 [P] [US2] 在 `CompanyServiceImpl` 实现 `updateCompanyInfo(dto)`：
  - 校验 companyName 非空
  - 忽略 dto 中的 id 字段（固定为1）
  - 使用 `baseDao.updateById()` 更新（MyBatis-Plus 自动更新 updateTime）
  - 记录 `log.info("CMS_OPER: 更新公司信息, operator={}", username)`
- [X] T010 [US2] 在 `CmsCompanyController` 添加 PUT 方法，调用 `updateCompanyInfo(dto)`

**Checkpoint**: US2 完整可用

---

## Phase 5: User Story 3 - 前台访客查询公司信息 (Priority: P1)

**Goal**: 前台访客无需认证即可查询公开的公司联系信息和Hero配置

**Independent Test**: `curl GET /api/v1/site/company` 返回联系信息+Hero配置，不含wechatQrcode

### Implementation

- [X] T011 [P] [US3] 在 `ICompanyService` 添加 `getSiteCompanyInfo()` 方法
- [X] T012 [P] [US3] 在 `CompanyServiceImpl` 实现 `getSiteCompanyInfo()`：查询 id=1，返回 SiteCompanyVO（不含wechatQrcode）
- [X] T013 [US3] 创建 `SiteCompanyController`，路由 `/api/v1/site/company`，GET 方法，公开访问无需认证

**Checkpoint**: US3 完整可用

---

## Phase 6: Polish & Cross-Cutting Concerns

**Purpose**: 收尾检查和 FEAT-005 完整性确认

- [X] T014 [P] 检查所有 Controller 方法使用 `Result.ok()` 返回，统一响应格式
- [X] T015 [P] 检查 CompanyInfoUpdateDTO 的 phone/email @Pattern 正则表达式（参考data-model.md）
- [X] T016 运行 `mvn clean compile -DskipTests` 验证 FEAT-005 代码编译通过

---

## Dependencies & Execution Order

### Phase Dependencies

- **Phase 1 (Setup)**: 无依赖，可立即开始
- **Phase 2 (Foundational)**: 依赖 Phase 1 完成 — 阻塞所有 User Story
- **Phase 3 (US1)**: 依赖 Phase 2 完成 — CMS查询核心
- **Phase 4 (US2)**: 依赖 Phase 2 完成，与 Phase 3 可并行
- **Phase 5 (US3)**: 依赖 Phase 2 完成，与 Phase 3/4 可并行
- **Phase 6 (Polish)**: 依赖 Phase 3/4/5 完成

### User Story Dependencies

- **US1 (CMS查询)** — MVP核心，提供数据基础
- **US2 (CMS更新)** — 与US1并行，无相互依赖
- **US3 (前台查询)** — 与US1/2并行，独立接口

### Parallel Opportunities

- T003 + T004 可并行（不同文件）
- T005 + T006 + T007 可并行开发（统一Service+Controller）
- T008 + T009 可并行（Service接口+实现）
- T011 + T012 + T013 可并行（Site侧）
- T014 + T015 可并行（不同检查）

---

## Implementation Strategy

### MVP First (US1 Only)

1. 完成 Phase 1: Setup
2. 完成 Phase 2: Foundational
3. 完成 Phase 3: US1（CMS查询）→ **可部署**
4. 完成 Phase 6: Polish
5. 编译验证 → 完成

### 完整交付

1. 完成 Phase 1 + 2
2. 完成 Phase 3 (US1) → 验证通过
3. 并行完成 Phase 4 (US2) + Phase 5 (US3)
4. 完成 Phase 6 (Polish)
5. 编译验证 → 完成

---

## Notes

- 公司信息表 `t_company_info` 已在 FEAT-001 创建，无需数据库迁移
- Entity `CompanyInfo` 已在 `com.yysj.modules.company.entity`，继承结构：无（standalone entity，不继承BaseEntity）
- DAO `CompanyInfoDao` 继承 `BaseMapper<CompanyInfo>`，基础CRUD由MyBatis-Plus提供
- JWT认证复用 FEAT-001 的 `JwtConfig`，通过 `SecurityContextHolder.getContext().getAuthentication()` 获取
- CMS_OPER 日志按 FR-015 要求记录
- MyBatis XML 无需手写SQL，使用 LambdaQueryWrapper
