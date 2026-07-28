# Tasks: 数据库建模与基础架构骨架

**Input**: Design documents from `/specs/001-database-skeleton/`

**Prerequisites**: plan.md (required), spec.md (required), research.md, data-model.md, contracts/

## Format: `[ID] [P?] [Story] Description`

- **[P]**: Can run in parallel (different files, no dependencies)
- **[Story]**: Which user story this task belongs to (e.g., US1, US2, US3)
- Include exact file paths in descriptions

---

## Phase 1: Setup (Project Initialization)

**Purpose**: Initialize Spring Boot backend project structure

- [X] T001 Create backend project directory structure `backend/src/main/java/com/yysj/` and `backend/src/main/resources/`
- [X] T002 Create `backend/pom.xml` with dependencies: Spring Boot 3.3.9, MyBatis-Plus 3.5+, JJWT 0.12.x, BCrypt, Thumbnailator, Tencent Cloud COS SDK, Lombok, Knife4j
- [X] T003 [P] Create `backend/src/main/resources/application.yml` with database, server port (8080), JWT, COS configuration placeholders
- [X] T004 [P] Create `backend/src/main/java/com/yysj/YysjApplication.java` Spring Boot main class
- [X] T005 Create `backend/src/main/resources/db/migration/V1__init_schema.sql` from data-model.md DDL

---

## Phase 2: Foundational (Core Infrastructure)

**Purpose**: Core infrastructure that ALL user stories depend on

**⚠️ CRITICAL**: No user story implementation begins until this phase is complete

- [X] T006 [P] Create `backend/src/main/java/com/yysj/common/Result.java` —统一响应体 `Result<T>` (code=0成功, code≠0失败, msg说明)
- [X] T007 [P] Create `backend/src/main/java/com/yysj/common/PageData.java` —分页数据封装
- [X] T008 [P] Create `backend/src/main/java/com/yysj/common/BaseEntity.java` —实体基类（含id, createTime, updateTime, delFlag公共字段）
- [X] T009 [P] Create `backend/src/main/java/com/yysj/common/BusinessException.java` —业务异常类（code+msg）
- [X] T010 [P] Create `backend/src/main/java/com/yysj/common/GlobalExceptionHandler.java` —全局异常处理器（@RestControllerAdvice），统一捕获并返回Result包装
- [X] T011 [P] Create `backend/src/main/java/com/yysj/common/ErrorCode.java` —统一错误码常量类（10001-参数校验, 10002-用户名密码错误, 10003-账户锁定, 40001-不支持格式, 40002-文件过大, 40003-不支持媒体类型, 401-未认证）
- [X] T012 [P] Create `backend/src/main/java/com/yysj/config/CorsConfig.java` —CORS跨域配置（白名单: www.yysj.com, admin.yysj.com）
- [X] T013 Create `backend/src/main/java/com/yysj/util/HtmlUtils.java` —XSS转义工具（转义 < > & " ' / 字符）
- [X] T014 Create `backend/src/main/java/com/yysj/util/RateLimitUtils.java` —IP频率限制工具（基于ConcurrentHashMap，60秒窗口3次上限）
- [X] T015 Create `backend/src/main/java/com/yysj/modules/cmsuser/entity/CmsUser.java` —CMS用户实体类，继承BaseEntity（含is_deleted字段，符合FR-012逻辑删除要求）
- [X] T016 [P] Create `backend/src/main/java/com/yysj/modules/cmsuser/dao/CmsUserDao.java` —继承BaseDao<CmsUser>
- [X] T017 [P] Create `backend/src/main/java/com/yysj/modules/cmsuser/service/CmsUserService.java` —CMS用户服务（含初始化管理员账户逻辑，检查login_fail_count和lock_until）

**Checkpoint**: Foundation ready — all user stories can now proceed in parallel

---

## Phase 3: User Story 1 - CMS管理员登录认证 (Priority: P1)

**Goal**: CMS管理员使用用户名密码登录，获得7天有效期的JWT令牌

**Independent Test**: POST /api/v1/cms/auth/login 可独立验证，无需其他接口

### Implementation for User Story 1

- [X] T018 Create `backend/src/main/java/com/yysj/config/JwtConfig.java` —JWT配置类（含JwtTools工具：签发Token、校验Token、提取username/role）
- [X] T019 Create `backend/src/main/java/com/yysj/config/SecurityConfig.java` —Spring Security配置（放行/api/v1/cms/auth/login，拦截其他/api/v1/cms/**接口，JWT Filter校验Bearer Token）
- [X] T020 [P] Create `backend/src/main/java/com/yysj/modules/auth/dto/LoginRequest.java` —登录请求DTO（@NotBlank username, @NotBlank password + 校验组）
- [X] T021 [P] Create `backend/src/main/java/com/yysj/modules/auth/dto/LoginResponse.java` —登录响应DTO（token, expiresIn）
- [X] T022 Create `backend/src/main/java/com/yysj/modules/auth/service/IAuthService.java` —认证服务接口
- [X] T023 Create `backend/src/main/java/com/yysj/modules/auth/service/AuthServiceImpl.java` —认证服务实现（BCrypt校验密码，登录失败累计lock_until，登录成功重置fail_count，签发JWT）
- [X] T024 Create `backend/src/main/java/com/yysj/modules/auth/controller/AuthController.java` —认证控制器（POST /api/v1/cms/auth/login，调用AuthService）
- [X] T025 [P] Create `backend/src/main/resources/mapper/auth/AuthMapper.xml` —MyBatis XML（如需复杂查询）

**Checkpoint**: US1 完整功能可独立测试

---

## Phase 4: User Story 2 - 图片上传预签名URL (Priority: P1)

**Goal**: 前端上传图片前获取云存储预签名URL，实现CDN直传

**Independent Test**: POST /api/v1/upload/presign 可独立验证，需携带JWT

### Implementation for User Story 2

- [X] T026 [P] Create `backend/src/main/java/com/yysj/modules/upload/dto/PresignRequest.java` —预签名请求DTO（@NotBlank filename, @NotBlank contentType）
- [X] T027 [P] Create `backend/src/main/java/com/yysj/modules/upload/dto/PresignResponse.java` —预签名响应DTO（uploadUrl, accessUrl, expiresIn）
- [X] T028 Create `backend/src/main/java/com/yysj/modules/upload/service/IUploadService.java` —上传服务接口
- [X] T029 Create `backend/src/main/java/com/yysj/modules/upload/service/UploadServiceImpl.java` —上传服务实现（校验contentType允许列表JPG/PNG/WebP，调用COS SDK生成预签名URL，生成accessUrl）
- [X] T030 Create `backend/src/main/java/com/yysj/modules/upload/controller/UploadController.java` —上传控制器（POST /api/v1/upload/presign，需JWT认证）

**Checkpoint**: US2 完整功能可独立测试

---

## Phase 5: User Story 3 - 异步图片处理 (Priority: P1)

**Goal**: 图片上传成功后异步生成缩略图(400×300)、中图(800×600)、WebP格式

**Independent Test**: 需配合US2上传后检查Portfolio记录字段更新，或独立验证线程池任务执行

### Implementation for User Story 3

- [X] T031 Create `backend/src/main/java/com/yysj/config/ImageProcessingConfig.java` —图片处理线程池配置（核心2线程，队列100）
- [X] T032 [P] Create `backend/src/main/java/com/yysj/modules/portfolio/entity/Portfolio.java` —作品实体（继承BaseEntity）
- [X] T033 [P] Create `backend/src/main/java/com/yysj/modules/portfolioimage/entity/PortfolioImage.java` —作品图片实体
- [X] T034 [P] Create `backend/src/main/java/com/yysj/modules/portfolio/dao/PortfolioDao.java` —作品Dao
- [X] T035 [P] Create `backend/src/main/java/com/yysj/modules/portfolioimage/dao/PortfolioImageDao.java` —作品图片Dao
- [X] T036 Create `backend/src/main/java/com/yysj/modules/upload/task/ImageProcessingTask.java` —图片处理异步任务（下载原图→Thumbnailator生成thumb/medium→WebP转换→上传COS→更新Portfolio cover_image_thumb/medium字段）
  > **Trigger机制**: 由FEAT-002业务接口（如创建作品）调用ImageProcessingTask.submit(taskId, imageUrl)入队，不在本阶段实现触发调用链

**Checkpoint**: US3 完整功能可独立测试（图片处理任务入队后检查日志确认执行）

---

## Phase 6: User Story 4 - 安全防护(XSS+频率限制) (Priority: P1)

**Goal**: 留言接口XSS转义 + 同IP频率限制(60秒3次)

**Independent Test**: POST /api/v1/contact 可独立验证，触发XSS payload和频率限制

### Implementation for User Story 4

- [X] T037 [P] Create `backend/src/main/java/com/yysj/modules/contact/entity/ContactMessage.java` —联系留言实体
- [X] T038 [P] Create `backend/src/main/java/com/yysj/modules/contact/dao/ContactMessageDao.java` —联系留言Dao
- [X] T039 [P] Create `backend/src/main/java/com/yysj/modules/contact/dto/ContactRequest.java` —留言请求DTO（@NotBlank name/email/message）
- [X] T040 Create `backend/src/main/java/com/yysj/modules/contact/service/ContactService.java` —联系留言服务（XSS转义HtmlUtils.escape()后存储，校验频率限制）
- [X] T041 Create `backend/src/main/java/com/yysj/modules/contact/controller/ContactController.java` —联系留言控制器（POST /api/v1/contact，前台公开接口无需JWT认证，FR-003仅约束/api/v1/cms/**路径）
- [X] T042 [P] Create `backend/src/main/java/com/yysj/modules/partner/entity/Partner.java` —合作伙伴实体（FEAT-003依赖）
- [X] T043 [P] Create `backend/src/main/java/com/yysj/modules/company/entity/CompanyInfo.java` —公司信息实体（FEAT-005依赖）

**Checkpoint**: US4 完整功能可独立测试

---

## Phase 7: User Story 5 - 统一响应格式+日志规范 (Priority: P2)

**Goal**: 所有接口统一Result<T>返回，安全事件记录INFO日志到stdout供ELK采集

**Independent Test**: 任意接口触发异常或安全事件，验证响应格式和日志输出

### Implementation for User Story 5

- [X] T044 Create `backend/src/main/java/com/yysj/common/SecurityLogUtils.java` —安全日志工具（静态方法，记录登录成功/失败、频率限制触发、JWT校验失败到INFO级别，格式包含traceId）
- [X] T045 Update `backend/src/main/java/com/yysj/modules/auth/service/AuthServiceImpl.java` —集成SecurityLogUtils记录登录安全事件
- [X] T046 Update `backend/src/main/java/com/yysj/config/SecurityConfig.java` —JWT Filter集成SecurityLogUtils记录校验失败事件
- [X] T047 Update `backend/src/main/java/com/yysj/modules/contact/service/ContactService.java` —集成SecurityLogUtils记录频率限制触发事件

**Checkpoint**: US5 完整功能可独立验证（日志输出到stdout可见）

---

## Phase 8: Polish & Cross-Cutting Concerns

**Purpose**: 收尾工作，确保骨架完整性

- [X] T048 Create `backend/src/main/java/com/yysj/config/ResultConfig.java` —统一响应封装配置（如需要Jackson统一配置）
- [X] T049 [P] Create `backend/src/main/java/com/yysj/modules/partner/dao/PartnerDao.java` —合作伙伴Dao（FEAT-003预置）
- [X] T050 [P] Create `backend/src/main/java/com/yysj/modules/company/dao/CompanyInfoDao.java` —公司信息Dao（FEAT-005预置）
- [X] T051 [P] Create `backend/src/main/resources/mapper/partner/PartnerDao.xml` —Partner MyBatis XML映射（含基础CRUD）
- [X] T052 [P] Create `backend/src/main/resources/mapper/company/CompanyInfoDao.xml` —CompanyInfo MyBatis XML映射（含单行UPDATE）
- [X] T053 Verify all 6 entities (CmsUser, Portfolio, PortfolioImage, Partner, CompanyInfo, ContactMessage) have corresponding DAO and XML mapper files
- [X] T054 Verify Flyway migration script runs on startup and initializes admin account

---

## Dependencies & Execution Order

### Phase Dependencies

- **Setup (Phase 1)**: No dependencies — start immediately
- **Foundational (Phase 2)**: Depends on Phase 1 — BLOCKS all user stories
- **User Stories (Phase 3-7)**: All depend on Phase 2 complete
  - US1, US2, US3, US4, US5 can proceed in parallel after Phase 2
- **Polish (Phase 8)**: Depends on all user stories complete

### User Story Dependencies

- **US1 (P1)**: Login auth — no dependency on other stories, delivers JWT infrastructure
- **US2 (P1)**: Presigned URL — no dependency on other stories
- **US3 (P1)**: Image processing — no dependency on other stories (standalone async task)
- **US4 (P1)**: XSS + rate limit — no dependency on other stories (uses existing RateLimitUtils)
- **US5 (P2)**: Unified response + security logging — no dependency on other stories (enhances existing components)

### Within Each User Story

- Services before endpoints
- Core implementation before integration
- Story complete before moving to polish

### Parallel Opportunities

- All tasks marked [P] within a phase can run in parallel
- All user stories (Phase 3-7) can proceed in parallel after Phase 2
- Entities and DAOs marked [P] in US3/US4 can be created together

---

## Parallel Example

```bash
# Phase 2 parallel tasks:
Task T006: Create Result.java
Task T007: Create PageData.java
Task T008: Create BaseEntity.java
Task T009: Create BusinessException.java
Task T010: Create GlobalExceptionHandler.java
Task T011: Create ErrorCode.java
Task T012: Create CorsConfig.java

# Phase 3 parallel tasks:
Task T018: Create JwtConfig.java
Task T019: Create SecurityConfig.java
Task T020: Create LoginRequest.java
Task T021: Create LoginResponse.java
```

---

## Implementation Strategy

### MVP First (US1 only — Login Auth)

1. Complete Phase 1: Setup
2. Complete Phase 2: Foundational
3. Complete Phase 3: US1 Login Auth
4. **STOP and VALIDATE**: Test POST /api/v1/cms/auth/login independently
5. Deploy/demo if ready

### Full Feature Delivery

1. Complete Phase 1: Setup
2. Complete Phase 2: Foundational
3. Complete Phase 3: US1 Login Auth → Test independently
4. Complete Phase 4: US2 Presigned URL → Test independently
5. Complete Phase 5: US3 Image Processing → Test independently
6. Complete Phase 6: US4 XSS + Rate Limit → Test independently
7. Complete Phase 7: US5 Unified Response + Logging → Test independently
8. Complete Phase 8: Polish
9. Full integration test

---

## Task Summary

| Phase | Tasks | Description |
|-------|-------|-------------|
| Phase 1 | T001-T005 | Project setup (5 tasks) |
| Phase 2 | T006-T017 | Foundational infrastructure (12 tasks) |
| Phase 3 | T018-T025 | US1 Login Auth (8 tasks) |
| Phase 4 | T026-T030 | US2 Presigned URL (5 tasks) |
| Phase 5 | T031-T036 | US3 Image Processing (6 tasks) |
| Phase 6 | T037-T043 | US4 XSS + Rate Limit (7 tasks) |
| Phase 7 | T044-T047 | US5 Unified Response + Logging (4 tasks) |
| Phase 8 | T048-T054 | Polish & Cross-Cutting (7 tasks) |

**Total: 54 tasks**

---

*Tasks generated by /tc-tasks · Organized by user story for independent implementation*
