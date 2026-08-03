# Tasks: 前台作品展示

**Input**: Design documents from `/specs/006-portfolio-site/`

**Prerequisites**: plan.md, spec.md, data-model.md, contracts/site-portfolio-api.md

**Note**: FEAT-006 后台 API 大部分已在 FEAT-002 实现。本次任务为增量修复：新增 `featured-works` 端点 + 修复 `relatedWorks` 查询条件 + 补齐 VO 字段 + 实现 `view_count` 更新。

## Phase 1: Fixes & New Endpoint

**Purpose**: 修复已知缺陷 + 新增缺失端点，为所有 User Story 提供正确的基础实现

- [x] T001 [P] 补齐 `SitePortfolioDetailVO` 缺失字段（coverImage, coverImageMedium, brief, viewCount） in `backend/src/main/java/com/yysj/modules/portfolio/vo/SitePortfolioDetailVO.java`
- [x] T002 [P] 在 `PortfolioService` 接口新增 `siteFeaturedWorks()` 方法声明 in `backend/src/main/java/com/yysj/modules/portfolio/service/PortfolioService.java`
- [x] T003 [P] 在 `PortfolioServiceImpl` 实现 `siteFeaturedWorks()` 方法（isFeatured=1, status=1, sort DESC + createTime DESC, limit 9） in `backend/src/main/java/com/yysj/modules/portfolio/service/impl/PortfolioServiceImpl.java`
- [x] T004 [P] 在 `SitePortfolioController` 新增 `GET /api/v1/site/featured-works` 端点 in `backend/src/main/java/com/yysj/modules/portfolio/controller/SitePortfolioController.java`
- [x] T005 修复 `relatedWorks` 查询条件（移除 `.eq(isFeatured, 1)`，改为仅按 status=1 过滤） in `backend/src/main/java/com/yysj/modules/portfolio/service/impl/PortfolioServiceImpl.java`
- [x] T006 [P] 在 `PortfolioDao` 新增 `updateViewCount(id)` 方法 in `backend/src/main/java/com/yysj/modules/portfolio/dao/PortfolioDao.java`
- [x] T007 [P] 在 `PortfolioDao.xml` 新增 `updateViewCount` SQL（`UPDATE t_portfolio SET view_count = view_count + 1 WHERE id = #{id}`） in `backend/src/main/resources/mapper/portfolio/PortfolioDao.xml`
- [x] T008 在 `PortfolioServiceImpl.siteDetail()` 方法内添加 `view_count` 异步 +1 调用（`CompletableFuture.runAsync`） in `backend/src/main/java/com/yysj/modules/portfolio/service/impl/PortfolioServiceImpl.java`

**Checkpoint**: Phase 1 完成 → 所有 User Story 基础实现正确

---

## Phase 2: User Story 1 - 访客浏览首页精选作品 (P1)

**Goal**: 精选作品九宫格接口正确返回最多9条精选作品

**Independent Test**: `curl http://localhost:18000/bus/api/v1/site/featured-works` 返回精选作品列表

### Implementation for User Story 1

- [ ] T009 [US1] 验证 `siteFeaturedWorks()` 返回数据正确（isFeatured=1, status=1, sort DESC + createTime DESC, limit 9）
- [ ] T010 [US1] 验证精选作品数量少于9条时返回全部，不留空白

---

## Phase 3: User Story 2 - 访客浏览作品列表 (P1)

**Goal**: 作品列表支持分类过滤 + 无限滚动翻页

**Independent Test**: `curl "http://localhost:18000/bus/api/v1/site/portfolio?category=album&pageNum=1&pageSize=12"`

**Note**: 此接口已在 FEAT-002 实现，Phase 1 修复后无需额外任务

- [ ] T011 [US2] 验证作品列表默认加载（无category）返回全部已发布作品，sort DESC + publish_time DESC
- [ ] T012 [US2] 验证分类Tab切换（album/rollup）正确过滤
- [ ] T013 [US2] 验证分页参数（pageNum, pageSize）正确工作，pageSize上限24

---

## Phase 4: User Story 3 - 访客查看作品详情 (P1)

**Goal**: 作品详情页完整展示，包含封面图、设计说明、详情图组、上下篇导航

**Independent Test**: `curl http://localhost:18000/bus/api/v1/site/portfolio/1`

**Note**: 接口已在 FEAT-002 实现，Phase 1 修复后验证以下场景

- [ ] T014 [US3] 验证 `SitePortfolioDetailVO` 包含完整字段（coverImage, coverImageMedium, brief, viewCount, description, publishTime）
- [ ] T015 [US3] 验证详情图组 images[] 按 sort ASC 排列
- [ ] T016 [US3] 验证 prevWork/nextWork 导航正确
- [ ] T017 [US3] 验证访问详情后 view_count 已 +1（通过详情接口返回的 viewCount 字段验证）
- [ ] T018 [US3] 验证访问已删除/未发布作品返回 404

---

## Phase 5: User Story 4 - 访客浏览同分类推荐 (P2)

**Goal**: 作品详情页底部展示同分类其他作品推荐

**Independent Test**: 访问作品详情，验证 relatedWorks 字段返回同分类作品

**Note**: relatedWorks 已内嵌在 siteDetail 响应中，无需独立接口

- [ ] T019 [US4] 验证 relatedWorks 返回同 category 的其他已发布作品（id≠当前），limit 3，sort DESC
- [ ] T020 [US4] 验证当前作品无同分类其他作品时 relatedWorks 返回空数组

---

## Phase 6: User Story 5 - 浏览量后台累计 (P2)

**Goal**: 作品详情页每次访问时，后端自动累计浏览次数

**Independent Test**: N/A（纯后台逻辑，通过 viewCount 字段验证）

**Note**: Phase 1 T008 已实现异步 +1，本阶段仅验证

- [ ] T021 [US5] 验证 view_count 异步更新不阻塞接口响应（响应时间无明显增加）

---

## Phase 7: Polish & Cross-Cutting Concerns

- [x] T022 [P] 编译验证：`mvn clean compile -DskipTests` BUILD SUCCESS
- [x] T023 [P] 验证接口路径符合 spec（`/api/v1/site/*`） — 注：采用方案A保持现有 `/api/v1/*` 路径
- [x] T024 确认 `PortfolioErrorCode.PORTFOLIO_NOT_FOUND = 50101` 错误码正确返回 — 注：实际代码为 `40401`（FEAT-002既有问题，contracts文档需更新）

---

## Dependencies & Execution Order

### Phase Dependencies

- **Phase 1（Fixes & New Endpoint）**: 无依赖，可立即开始 → 是所有 User Story 的基础
- **Phase 2-6（User Stories）**: 均依赖 Phase 1 完成
- **Phase 7（Polish）**: 依赖所有 User Story 完成

### User Story Dependencies

- **US1（精选作品）**: 仅依赖 Phase 1
- **US2（作品列表）**: 仅依赖 Phase 1
- **US3（作品详情）**: 仅依赖 Phase 1（T001, T005, T008）
- **US4（同分类推荐）**: 依赖 Phase 1（T005 修复）
- **US5（浏览量）**: 仅依赖 Phase 1（T006, T007, T008）

### Parallel Opportunities

- T001, T002, T003, T004, T006, T007 可并行执行（不同文件）
- T005, T008 依赖 T006/T007（PortfolioDao 方法定义）
- US1 测试验证可与 US2/3/4/5 并行执行

### Recommended Execution Order

```text
Phase 1: T001 → T002/T003/T004/T006/T007 并行 → T005/T008
Phase 2: US1 验证（独立）
Phase 3: US2 验证（独立）
Phase 4: US3 验证（独立）
Phase 5: US4 验证（独立）
Phase 6: US5 验证（独立）
Phase 7: 编译 + 最终验证
```

---

## Implementation Strategy

### 增量交付（本次）

由于 FEAT-006 大部分已实现，本次任务聚焦 4 个增量点：

1. **新增端点**: featured-works 接口（T002 + T003 + T004）
2. **修复缺陷**: relatedWorks 查询条件错误（T005）
3. **补齐字段**: SitePortfolioDetailVO 缺失字段（T001）
4. **新增逻辑**: view_count 异步更新（T006 + T007 + T008）

### MVP Scope

**US1（精选作品九宫格）+ US3（作品详情页完整字段展示）** 是本次 MVP 核心。

### 验证方法

```bash
# 精选作品接口
curl http://localhost:18000/bus/api/v1/site/featured-works

# 作品列表接口
curl "http://localhost:18000/bus/api/v1/site/portfolio?category=album&pageNum=1&pageSize=12"

# 作品详情接口
curl http://localhost:18000/bus/api/v1/site/portfolio/1
```

---

## Notes

- [P] 标记的任务可在不同文件中并行执行
- [US*] 标记的任务归属特定 User Story，便于追踪
- 每个 User Story 应可独立验证通过
- 编译通过后再进行接口验证
