# Tasks: 团队成员管理（CMS）

**Input**: Design documents from `/specs/016-team-member-cms/`

**Tests**: Not requested — implementation only

## Format: `[ID] [P?] [Story] Description`

- **[P]**: Can run in parallel (different files, no dependencies)
- **[Story]**: Which user story this task belongs to (US1–US5)
- Include exact file paths in descriptions

---

## Phase 1: Database Foundation

**Purpose**: Create `t_team_member` table and rollback scripts

- [X] T001 Create DDL script `db/mysql/V016__init_t_team_member.sql` — 建表语句：id(BIGINT AUTO_INCREMENT PK)、name(VARCHAR(20) NOT NULL)、title(VARCHAR(50) NOT NULL)、avatar(VARCHAR(255))、create_time(DATETIME)、update_time(DATETIME)、is_deleted(TINYINT DEFAULT 0)；唯一索引 `uk_name_del (name, is_deleted)`；InnoDB + utf8mb4；参照 `partner` 模块建表语句风格
- [X] T002 Create rollback script `db/mysql/V016__init_t_team_member.rollback.sql` — DROP TABLE IF EXISTS `t_team_member`

---

## Phase 2: Backend Foundational

**Purpose**: Core backend infrastructure — blocks all user stories

- [X] T003 [P] Create `backend/src/main/java/com/yysj/modules/team/entity/TeamMember.java` — 实体类继承 `BaseEntity`，字段：name(VARCHAR 20)、title(VARCHAR 50)、avatar(VARCHAR 255)；`@TableName("t_team_member")`
- [X] T004 [P] Create `backend/src/main/java/com/yysj/modules/team/vo/CmsTeamMemberVO.java` — CMS列表/详情VO，字段：id、name、title、avatar、createTime、updateTime
- [X] T005 [P] Create `backend/src/main/java/com/yysj/modules/team/vo/SiteTeamMemberVO.java` — 前台公开VO，字段：name、title、avatar
- [X] T006 [P] Create `backend/src/main/java/com/yysj/modules/team/dto/TeamMemberCreateDTO.java` — 新增DTO，字段：name(@NotBlank, @Size max=20)、title(@NotBlank, @Size max=50)；参照 `PartnerCreateDTO` 风格
- [X] T007 [P] Create `backend/src/main/java/com/yysj/modules/team/dto/TeamMemberUpdateDTO.java` — 编辑DTO，字段：name(@NotBlank, @Size max=20)、title(@NotBlank, @Size max=50)；参照 `PartnerUpdateDTO` 风格
- [X] T008 [P] Create `backend/src/main/java/com/yysj/modules/team/dao/TeamMemberDao.java` — Mapper接口继承 `BaseDao<TeamMember>`
- [X] T009 [P] Create `backend/src/main/resources/mapper/team/TeamMemberDao.xml` — XML Mapper，`SELECT` 必须明确列名字段（禁止 `SELECT *`），按 `create_time DESC` 排序；`namespace` 指向 `TeamMemberDao`；参照 `partner/PartnerDao.xml` 风格
- [X] T010 [P] Create `backend/src/main/java/com/yysj/modules/team/service/ITeamMemberService.java` — Service接口，定义：pageMembers(pageNum, pageSize, name)、getMemberDetail(id)、createMember(dto, username)、updateMember(id, dto, username)、deleteMember(id)、listSiteMembers()、existsByName(name, excludeId)
- [X] T011 [P] Create `backend/src/main/java/com/yysj/modules/team/service/impl/TeamMemberServiceImpl.java` — Service实现，逻辑删除用 `isDeleted=0`；姓名唯一校验（含排除自身）；列表按 `createTime DESC`；前台 `listSiteMembers` 返回 `List<SiteTeamMemberVO>`；参照 `PartnerServiceImpl` 风格

**Checkpoint**: Phase 2 完成后，所有用户故事可并行开发

---

## Phase 3: Backend API Controllers

**Purpose**: Expose REST endpoints — unblocks US1, US2, US3, US4 (CMS) and US5 (public site)

- [X] T012 Create `backend/src/main/java/com/yysj/modules/team/controller/SiteTeamMemberController.java` — 前台公开接口 `GET /api/v1/site/team-members`，返回 `Result<List<SiteTeamMemberVO>>`，公开无需认证；参照 `SitePartnerController`
- [X] T013 Create `backend/src/main/java/com/yysj/modules/team/controller/CmsTeamMemberController.java` — CMS管理接口，5个端点（分页列表、详情、新增、编辑、删除），权限注解：`ROLE_CMS_EDITOR`（新增/编辑）、`ROLE_CMS_ADMIN`（删除）；参照 `CmsPartnerController`；分页响应 `Result<PageData<CmsTeamMemberVO>>`

---

## Phase 4: Frontend Public Site Integration (US5)

**Purpose**: Replace AboutTeam static placeholders with live API data

- [X] T014 Create `web/src/api/team-member.ts` — API封装，`getTeamMembers(): AxiosPromise<ApiResponse<SiteTeamMemberVO[]>>`，调用 `GET /api/v1/site/team-members`；`SiteTeamMemberVO` 接口包含 name/title/avatar
- [X] T015 Modify `web/src/views/AboutView.vue` — 在 `loadAbout()` 中同时调用 `getTeamMembers()`，将成员数据通过 `:members="teamMembers"` prop 传递给 `AboutTeam`；添加 `teamMembers ref<SiteTeamMemberVO[]>([])` 状态；AboutTeam 在 `members` 为空时自动降级显示静态占位（FEAT-015已有逻辑）

---

## Phase 5: CMS Frontend — List Page (US1)

**Purpose**: Team member management list view

- [X] T016 [P] [US1] Create `web/src/views/cms/team-member/TeamMemberList.vue` — CMS列表页，参照 `sys/user.vue` 使用 `useView` Hook；配置 `getDataListURL: '/api/v1/cms/team-members'`、`deleteURL: '/api/v1/cms/team-members'`、`dataForm: { id: '', name: '', title: '', avatar: '' }`；表格列：姓名、职位、头像（图片列）、操作（编辑/删除按钮）；分页 + name 搜索；空状态提示"暂无团队成员，请先添加"；权限控制 `v-if="state.hasPermission('...')"`

---

## Phase 6: CMS Frontend — Form Dialog (US2, US3)

**Purpose**: Add/Edit team member via dialog

- [X] T017 [US2] [US3] Create `web/src/views/cms/team-member/TeamMemberForm.vue` — 新增/编辑弹窗，`el-dialog` + `el-form`；`defineExpose({ init })` 接收 `id` 参数；有 `id` 时调用 `GET /api/v1/cms/team-members/{id}` 回填，无 `id` 时重置表单；表单字段：姓名（必填，max=20）、职位（必填，max=50）、头像（上传组件，参照 FEAT-005 LOGO 上传）；提交：`POST /api/v1/cms/team-members`（新增）或 `PUT /api/v1/cms/team-members/{id}`（编辑）；成功后 `emit("refreshDataList")`；校验失败显示对应错误提示

---

## Phase 7: CMS Router + Navigation

**Purpose**: Make CMS pages accessible

- [X] T018 [P] Modify `web/src/router/index.ts` — 添加路由 `{ path: '/cms/team-member', name: 'TeamMember', component: () => import('@/views/cms/team-member/TeamMemberList.vue'), meta: { title: '团队成员管理', requiresAuth: true } }`；参照现有CMS路由风格
- [X] T019 [P] Create `db/mysql/V016__cms_menu.sql` — CMS菜单权限SQL：在 `t_menu` 表中插入团队成员管理菜单项（菜单名称：团队成员管理，路由：/cms/team-member，权限标识：team-member:list）；参照 FEAT-005 或 FEAT-003 中的菜单SQL风格

---

## Phase 8: Polish & Cross-Cutting

**Purpose**: Final checks and cleanup

- [X] T020 [P] Verify backend compiles: `mvn clean compile -DskipTests` in `backend/` directory — 确认无编译错误
- [X] T021 [P] Verify frontend compiles: `npm run build` in `web/` directory — 确认无构建错误（pre-existing vue-tsc NavBar props 错误待修复）
- [X] T022 [P] Update `PROGRESS.md` — 将 FEAT-016 标记为已完成，记录 next steps

---

## Dependencies & Execution Order

### Phase Dependencies

- **Phase 1** (DB): No dependencies — 可立即开始
- **Phase 2** (Backend Foundational): 依赖 Phase 1 完成 — 阻塞所有用户故事
- **Phase 3** (Controllers): 依赖 Phase 2 完成
- **Phase 4** (Public Frontend US5): 依赖 Phase 3 完成
- **Phase 5** (CMS List US1): 依赖 Phase 3 完成
- **Phase 6** (CMS Form US2/US3): 依赖 Phase 5 完成（列表页必须先完成，弹窗被列表引用）
- **Phase 7** (Router + Menu): 依赖 Phase 5 完成
- **Phase 8** (Polish): 依赖 Phase 4 + Phase 7 完成

### User Story Dependencies

| User Story | 依赖 Phase | 说明 |
|---|---|---|
| US1 (List) | Phase 5 | CMS 列表页 |
| US2 (Create) | Phase 6 | 依赖 US1 的列表页（弹窗触发） |
| US3 (Edit) | Phase 6 | 依赖 US1 的列表页（弹窗触发） |
| US4 (Delete) | Phase 5 | 依赖 US1 的列表页（删除按钮） |
| US5 (Public Site) | Phase 4 | About页 API集成 |

### Within-Phase Parallelism

- Phase 2: T003–T011 可全部并行（不同文件）
- Phase 4: T014 和 T015 可并行（不同文件）
- Phase 7: T018 和 T019 可并行（router 修改和 menu SQL 无依赖关系）
- Phase 8: T020、T021、T022 可并行

---

## Parallel Execution Example

```text
# Phase 2 并行（6人团队）
Agent 1: T003 Entity
Agent 2: T004–T007 VOs/DTOs
Agent 3: T008 DAO
Agent 4: T009 XML
Agent 5: T010 Service Interface
Agent 6: T011 Service Implementation

# Phase 7 并行（2人团队）
Agent A: T018 CMS Router
Agent B: T019 CMS Menu SQL
```

---

## Implementation Strategy

### Recommended Order

1. **Phase 1 → Phase 2 → Phase 3**: 完成后端完整 API 能力
2. **Phase 4** (US5): 前台 About 页集成（独立于 CMS 前端）
3. **Phase 5 → Phase 6 → Phase 7**: CMS 前端（列表 + 弹窗 + 路由）
4. **Phase 8**: 验证

### Why US5 (public site) before CMS frontend?

前台 About 页是本功能的展示窗口，CMS 是管理工具。先完成 US5 可以独立验证后端 API 正确性，且对用户体验有直接价值。

### MVP Scope

**Phase 1 + 2 + 3 + 4** 即构成最小可运行版本：
- 数据库就绪
- 后端 CRUD API 完整
- 前台 About 页展示真实数据

CMS 管理界面（Phase 5–7）可作为下一增量交付。
