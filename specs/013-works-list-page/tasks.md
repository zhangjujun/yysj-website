# Tasks: 作品列表页

**Feature**: FEAT-013 作品列表页
**Plan**: [plan.md](./plan.md)
**Spec**: [spec.md](./spec.md)

## Overview

前台作品列表页 `/works`，包含分类 Tab 过滤、无限滚动分页、九宫格卡片展示、骨架屏、空状态。

**用户故事**：
- US1: 作品列表浏览 (P1) — Tab 分类过滤 + 无限滚动 + 九宫格卡片
- US2: 空状态展示 (P2) — 无作品时显示空状态插画和友好文案
- US3: 加载体验 (P2) — 骨架屏占位 + 失败重试按钮

---

## Phase 1: Setup

### 1.1 API 类型定义

- [X] T001 [P] Create `web/src/api/works.ts` — 定义 `WorksListParams`、`WorksListResponse` TypeScript 类型，复用 `PortfolioCardVO`（从 `work-detail.ts` import）；导出 `getWorksList(params)` 函数调用 `GET /api/v1/portfolio?category=&pageNum=&pageSize=`

---

## Phase 2: US1 - 作品列表浏览

### 2.1 WorksTabs 组件

- [X] T002 [P] Create `web/src/components/works-list/WorksTabs.vue` — Props: `modelValue: string` (分类 `''|'album'|'rollup'`), Emits: `update:modelValue`；渲染三个 Tab button：「全部」「画册设计」「易拉宝设计」；当前选中 Tab 添加 `.active` 类高亮；点击触发 Emits

### 2.2 WorksCard 组件

- [X] T003 [P] Create `web/src/components/works-list/WorksCard.vue` — Props: `work: PortfolioCardVO`；模板结构：`<router-link>` 包裹 `img` + `.overlay`（定位遮罩）；遮罩内显示标题、分类标签、简介（2行截断）、「查看详情 →」；CSS Hover 效果：`.work-card:hover img` → `transform: scale(1.03)`，`.work-card:hover .overlay` → `opacity: 1`；点击跳转 `/works/{work.id}`

### 2.3 WorksGrid 组件

- [X] T004 [P] Create `web/src/components/works-list/WorksGrid.vue` — Props: `works: PortfolioCardVO[]`；使用 CSS Grid `grid-template-columns: repeat(3, 1fr)` desktop / `repeat(2, 1fr)` tablet / `1fr` mobile；`gap: 24px`；内部遍历渲染 `<WorksCard>` 组件

### 2.4 WorksSkeleton 组件

- [X] T005 [P] Create `web/src/components/works-list/WorksSkeleton.vue` — Props: `count: number`（默认 12）；渲染 count 个灰色骨架卡片占位块，`.skeleton-card` 使用 `background: linear-gradient(90deg, #e0e0e0 25%, #f0f0f0 50%, #e0e0e0 75%)` + `animation: shimmer`；布局使用 `grid-template-columns: repeat(3, 1fr)` 与 WorksGrid 一致

### 2.5 WorksView 主视图

- [X] T006 Create `web/src/views/WorksView.vue` — 组合 WorksTabs + WorksGrid + WorksSkeleton + 空状态；定义响应式状态：`const works = ref<PortfolioCardVO[]>([])`, `const loading = ref(true)`, `const pageNum = ref(1)`, `const hasMore = ref(true)`, `const category = ref('')`, `const error = ref<string|null>(null)`；实现 `loadWorks()` 函数调用 `getWorksList`，分页逻辑：pageNum=1 时替换列表，pageNum>1 时追加；实现 `loadMore()` 无限滚动（Intersection Observer）；`watch(category, () => { pageNum=1; works=[]; loadWorks() })` 监听分类切换重置；URL 参数同步 `route.query.category`；SEO meta via `useSeoMeta`

### 2.6 路由注册

- [X] T007 Modify `web/src/router/index.ts` — 添加路由 `{ path: '/works', name: 'Works', component: () => import('@/views/WorksView.vue'), meta: { title: '优秀作品' } }`，插入到 `/` 和 `/works/:id` 之间

---

## Phase 3: US2 - 空状态展示

### 3.1 空状态组件

- [X] T008 [P] Create `web/src/components/works-list/WorksEmpty.vue` — 无 Props；显示空状态插画（使用 SVG 或 emoji 占位 `📂`）+ 文字「暂无作品，敬请期待」；CSS 居中显示；引入到 WorksView

### 3.2 空状态集成

- [X] T009 Integrate WorksEmpty in `web/src/views/WorksView.vue` — 当 `works.length === 0 && !loading` 时显示 `<WorksEmpty>`；注意：不区分是初始加载的空还是过滤后的空，统一显示

---

## Phase 4: US3 - 加载体验

### 4.1 加载更多状态

- [X] T010 [P] Create `web/src/components/works-list/WorksLoadingMore.vue` — 无 Props；显示「加载中...」文字或 spinner；在 WorksGrid 底部显示，当 `loadingMore.value === true` 时渲染

### 4.2 加载更多集成

- [X] T011 Integrate WorksLoadingMore in `web/src/views/WorksView.vue` — 在 WorksGrid 下方（`v-if="works.length > 0"`）添加 `<WorksLoadingMore v-if="loadingMore" />`；当 `loadingMore` 时显示加载中指示器

### 4.3 错误重试

- [X] T012 [P] Create `web/src/components/works-list/WorksError.vue` — Props: `message: string`, Emits: `retry`；显示错误文案 + 「重试」按钮；引入到 WorksView

### 4.4 错误处理集成

- [X] T013 Integrate WorksError in `web/src/views/WorksView.vue` — 当 `error.value` 不为 null 且 `!loading` 时显示 `<WorksError :message="error" @retry="loadWorks" />`；初始加载错误和分页加载错误共用此组件

---

## Phase 5: SEO 元数据

### 5.1 页面 SEO meta

- [X] T014 [US1] Add SEO meta via `useSeoMeta` in `web/src/views/WorksView.vue` — title="优秀作品 - 印象品牌"，description="展示印象品牌画册设计、易拉宝设计作品"，keywords="画册设计,易拉宝设计,品牌设计,作品展示"，canonicalUrl="https://www.yysj.com/works"

---

## Phase 6: Build & Verification

### 6.1 Build

- [X] T015 Build project with `npm run build` in `web/` and verify BUILD SUCCESS

### 6.2 Manual Verification

- [ ] T016 [P] Verify `/works` page loads with works grid (3-column desktop)
- [ ] T017 [P] Verify category Tab switching filters works correctly and updates URL `?category=`
- [ ] T018 [P] Verify infinite scroll loads more works on scroll-to-bottom
- [ ] T019 [P] Verify skeleton screen appears during initial load
- [ ] T020 [P] Verify empty state shows when category has no works
- [ ] T021 [P] Verify error + retry button shows when API fails
- [ ] T022 [P] Verify WorksCard hover animation (scale + overlay)
- [ ] T023 Verify responsive layout (2-column tablet, 1-column mobile) via DevTools
- [ ] T024 Verify page title and meta tags via DevTools

---

## Dependencies

```
T001 (works.ts API)
  └─ T006 (WorksView 调用 getWorksList)

T002 (WorksTabs)
T003 (WorksCard)
T004 (WorksGrid)
T005 (WorksSkeleton)
  └─ T006 (WorksView 组合所有子组件)

T006 (WorksView)
  ├─ T007 (路由注册)
  ├─ T009 (空状态集成)
  ├─ T011 (加载更多集成)
  └─ T013 (错误处理集成)

T007 (路由)
  └─ T015 (build)

T014 (SEO) → T015 (build)
```

**并行执行**: T002 & T003 & T004 & T005 可并行开发；T010 & T012 可并行

---

## Independent Test Criteria

| User Story | Test Criteria |
|------------|---------------|
| US1 (作品列表) | 访问 `/works`，Tab 切换即时过滤，无限滚动追加作品，卡片 Hover 有放大+遮罩动画 |
| US2 (空状态) | 访问空分类显示空状态插画，切换分类 1 秒内显示内容 |
| US3 (加载体验) | 首次加载显示骨架屏，滚动到底部显示加载指示器，API 失败显示重试按钮 |

---

## Summary

- **Total tasks**: 24
- **Parallel opportunities**: 7 (T002-T005, T008, T010, T012)
- **MVP scope**: T001 → T002 → T003 → T004 → T005 → T006 → T007 → T015 (US1 核心 + build)
- **Post-implementation**: T016-T024 手动验证
