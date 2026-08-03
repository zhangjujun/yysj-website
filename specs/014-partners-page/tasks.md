# Tasks: 合作伙伴页

**Feature**: FEAT-014 合作伙伴页
**Plan**: [plan.md](./plan.md)
**Spec**: [spec.md](./spec.md)

## Overview

前台 `/partners` 页面，以 4 列等高栅格展示合作伙伴 Logo，无分页无分类过滤，支持骨架屏、空状态、错误重试。

**用户故事**：
- US1: 合作伙伴浏览 (P1) — 4列Logo网格 + 灰度→彩色hover + 外链跳转
- US2: 加载体验 (P2) — 骨架屏占位 + 错误重试按钮
- US3: 空状态 (P3) — 无数据时显示空状态插画

---

## Phase 1: Setup

### 1.1 API Layer

- [X] T001 [P] Create `web/src/api/partners.ts` — 定义 `getPartners()` 调用 `GET /api/v1/partners`，复用 `PartnerVO` 类型（从 `./home` import）

---

## Phase 2: US1 - 合作伙伴浏览

### 2.1 PartnersCard 组件

- [X] T002 [P] Create `web/src/components/partners-list/PartnersCard.vue` — Props: `partner: PartnerVO`；`<a>` 包裹 `<img>`：有 website 时 `href=website target="_blank"`，无时 `href="javascript:void(0)"`；`<img>` 高度 60px，`filter: grayscale(100%) opacity(0.7)`；Hover: `filter: grayscale(0%) opacity(1)` + transition 300ms ease；`@error` 显示占位灰图

### 2.2 PartnersGrid 组件

- [X] T003 [P] Create `web/src/components/partners-list/PartnersGrid.vue` — Props: `partners: PartnerVO[]`；CSS Grid `repeat(4, 1fr)` desktop / `repeat(3, 1fr)` tablet / `repeat(2, 1fr)` mobile；gap 24px desktop / 16px tablet；遍历渲染 `<PartnersCard>`

### 2.3 PartnersView 主视图

- [X] T004 Create `web/src/views/PartnersView.vue` — 组合 PartnersGrid + PartnersSkeleton + PartnersEmpty + PartnersError；状态：`partners ref<PartnerVO[]>([])`, `loading ref(true)`, `error ref<string|null>(null)`；`onMounted` 调用 `getPartners()`；成功 `partners.value = data`，失败 `error.value = '合作伙伴加载失败'`；条件渲染按 `loading → skeleton → error → empty → grid` 顺序；SEO meta via `useSeoMeta`：title="合作伙伴"，canonicalUrl="https://www.yysj.com/partners"

### 2.4 路由注册

- [X] T005 Modify `web/src/router/index.ts` — 添加路由 `{ path: '/partners', name: 'Partners', component: () => import('@/views/PartnersView.vue'), meta: { title: '合作伙伴' } }`

---

## Phase 3: US2 - 加载体验

### 3.1 PartnersSkeleton 组件

- [X] T006 [P] Create `web/src/components/partners-list/PartnersSkeleton.vue` — Props: `count?: number`（默认 8）；shimmer 动画骨架卡片；Grid 布局匹配 PartnersGrid 断点（4/3/2列）

### 3.2 PartnersError 组件

- [X] T007 [P] Create `web/src/components/partners-list/PartnersError.vue` — Props: `message: string`，Emits: `retry`；红色错误文案 + 「重试」按钮；引入到 PartnersView

---

## Phase 4: US3 - 空状态

### 4.1 PartnersEmpty 组件

- [X] T008 [P] Create `web/src/components/partners-list/PartnersEmpty.vue` — 无 Props；Emoji 📂 + 文字「暂无合作伙伴信息」；Flex 居中；引入到 PartnersView

---

## Phase 5: SEO 元数据

### 5.1 页面 SEO meta

- [X] T009 [US1] Verify `useSeoMeta` in `web/src/views/PartnersView.vue` — title="合作伙伴"，description="展示印象品牌过往服务合作伙伴"，keywords="合作伙伴,品牌设计,客户"，canonicalUrl="https://www.yysj.com/partners"

---

## Phase 6: Build & Verification

### 6.1 Build

- [X] T010 Build project with `node ./node_modules/vite/bin/vite.js build` in `web/` and verify BUILD SUCCESS

### 6.2 Manual Verification

- [ ] T011 [P] Verify `/partners` page loads with 4-column logo grid (desktop)
- [ ] T012 [P] Verify logos are grayscale by default and transition to color on hover (300ms)
- [ ] T013 [P] Verify logos with website links open in new tab when clicked
- [ ] T014 [P] Verify logos without website links do not respond to clicks
- [ ] T015 [P] Verify empty state shows "暂无合作伙伴信息" when no partners exist
- [ ] T016 [P] Verify skeleton screen appears during initial load
- [ ] T017 [P] Verify error + retry button appears when API fails
- [ ] T018 [P] Verify responsive layout (3-column tablet, 2-column mobile) via DevTools
- [ ] T019 [P] Verify page title and meta tags via DevTools

---

## Dependencies

```
T001 (partners.ts API)
  └─ T004 (PartnersView 调用 getPartners)

T002 (PartnersCard)
T003 (PartnersGrid)
  └─ T004 (PartnersView 组合子组件)

T004 (PartnersView)
  ├─ T005 (路由注册)
  ├─ T006 (PartnersSkeleton)
  ├─ T007 (PartnersError)
  └─ T008 (PartnersEmpty)

T005 (路由)
  └─ T010 (build)

T009 (SEO) → T010 (build)
```

**并行执行**: T002 & T003 可并行；T006 & T007 & T008 可并行；T011-T019 可并行

---

## Independent Test Criteria

| User Story | Test Criteria |
|------------|---------------|
| US1 (合作伙伴浏览) | 访问 `/partners`，Logo 以 4 列网格展示，默认灰度，hover 变彩色，点击有链接 Logo 在新标签页打开 |
| US2 (加载体验) | 首次加载显示 8 个骨架卡片，API 失败显示错误和重试按钮 |
| US3 (空状态) | 无合作伙伴数据时显示空状态插画「暂无合作伙伴信息」 |

---

## Summary

- **Total tasks**: 19
- **Parallel opportunities**: 6 (T002-T003, T006-T008, T011-T019)
- **MVP scope**: T001 → T002 → T003 → T004 → T005 → T010 (US1 核心 + build)
- **Post-implementation**: T011-T019 手动验证
