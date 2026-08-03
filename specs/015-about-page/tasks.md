# Tasks: 公司介绍页

**Feature**: FEAT-015 公司介绍页
**Plan**: [plan.md](./plan.md)
**Spec**: [spec.md](./spec.md)

## Overview

前台 `/about` 页面，展示公司信息、核心数据（count-up 动画）、团队风采、联系方式。无后端开发，复用 `GET /api/v1/site/company`。

**用户故事**：
- US1: 了解公司概况 (P1) — 公司名称 + 简介 + 联系方式
- US2: 数字滚动动画 (P2) — 核心数据 count-up
- US3: 团队成员展示 (P3) — 头像 + 姓名 + 职位
- US4: 加载体验 (P2) — 骨架屏 + 错误重试

---

## Phase 1: Setup

### 1.1 API Layer

- [X] T001 [P] Create `web/src/api/about.ts` — 定义 `getAbout()` 调用 `GET /api/v1/site/company`，定义 `AboutVO` 类型（companyName/intro/phone/email/address/heroImage/heroTitle/heroSubtitle）

---

## Phase 2: US1 - 了解公司概况

### 2.1 AboutHero 组件

- [X] T002 [P] Create `web/src/components/about/AboutHero.vue` — Props: `companyName`, `intro`, `heroImage?`；两栏布局（桌面 5:7），左侧公司实景图（heroImage 或默认占位图），右侧公司名称 + 简介 + CTA「了解作品 →」跳 `/works`；移动端上下堆叠

### 2.2 AboutContact 组件

- [X] T003 [P] Create `web/src/components/about/AboutContact.vue` — Props: `phone?`, `email?`, `address?`；三栏并排（桌面），上下堆叠（移动）；字段为空时该项不渲染；引入 `AboutView` 组合

### 2.3 AboutView 主视图

- [X] T004 Create `web/src/views/AboutView.vue` — 组合 AboutHero + AboutStats + AboutTeam + AboutContact；状态：`about ref<AboutVO | null>(null)`, `loading ref(true)`, `error ref<string|null>(null)`；`onMounted` 调用 `getAbout()`；条件渲染：`loading → skeleton → error → content`；`useSeoMeta`：title="公司介绍"，description 取简介前 100 字，canonicalUrl="https://www.yysj.com/about"

### 2.4 路由注册

- [X] T005 Modify `web/src/router/index.ts` — 添加路由 `{ path: '/about', name: 'About', component: () => import('@/views/AboutView.vue'), meta: { title: '公司介绍' } }`

---

## Phase 3: US2 - 数字滚动动画

### 3.1 AboutStats 组件

- [X] T006 [P] Create `web/src/components/about/AboutStats.vue` — 固定 4 格数据：`{ value: '10+', label: '年份' }`, `{ value: '200+', label: '作品' }`, `{ value: '50+', label: '客户' }`, `{ value: '98%', label: '好评' }`；IntersectionObserver 触发 count-up（`once: true`），动画时长 2000ms，数字格式透传（支持 "10+" "200+" 等后缀）；桌面 4 列，平板 2 列，移动 2 列；引入 `AboutView`

---

## Phase 4: US3 - 团队成员展示

### 4.1 AboutTeam 组件

- [X] T007 [P] Create `web/src/components/about/AboutTeam.vue` — Props: `members?: { name: string; title: string; avatar: string }[]`；当前版本使用静态占位数据（2 名成员）；布局：4 列卡片（桌面）/ 2 列（平板）/ 1 列（移动）；引入 `AboutView`

---

## Phase 5: US4 - 加载体验

### 5.1 AboutSkeleton 组件

- [X] T008 [P] Create `web/src/components/about/AboutSkeleton.vue` — Shimmer 动画骨架屏，6 个卡片匹配 AboutStats 区域布局

### 5.2 AboutError 组件

- [X] T009 [P] Create `web/src/components/about/AboutError.vue` — Props: `message: string`，Emits: `retry`；红色错误文案 + 「重试」按钮；引入 `AboutView`

---

## Phase 6: Build & Verification

### 6.1 Build

- [X] T010 Build project with `node ./node_modules/vite/bin/vite.js build` in `web/` and verify BUILD SUCCESS

### 6.2 Manual Verification

- [ ] T011 [P] Verify `/about` page loads with company name, intro text, and contact info
- [ ] T012 [P] Verify AboutHero two-column layout (image left, text right on desktop)
- [ ] T013 [P] Verify AboutStats count-up animation triggers when section enters viewport
- [ ] T014 [P] Verify count-up only triggers once on repeated viewport entry
- [ ] T015 [P] Verify AboutTeam shows team member cards with placeholder data
- [ ] T016 [P] Verify skeleton screen appears during initial API load
- [ ] T017 [P] Verify error + retry button appears when API fails (simulate network error)
- [ ] T018 [P] Verify responsive layout (tablet 2-col, mobile stacked)
- [ ] T019 [P] Verify page title and meta tags via DevTools

---

## Dependencies

```
T001 (about.ts API)
  └─ T004 (AboutView 调用 getAbout)

T002 (AboutHero)
T003 (AboutContact)
T006 (AboutStats)
T007 (AboutTeam)
T008 (AboutSkeleton)
T009 (AboutError)
  └─ T004 (AboutView 组合子组件)

T004 (AboutView)
  ├─ T005 (路由注册)
  └─ T010 (build)

T010 (build)
  └─ T011-T019 (手动验证)
```

**并行执行**: T002 & T003 可并行；T006 & T007 可并行；T008 & T009 可并行；T011-T019 可并行

---

## Independent Test Criteria

| User Story | Test Criteria |
|------------|---------------|
| US1 (了解公司概况) | 访问 `/about`，显示公司名称、简介、联系方式，两栏 Hero 布局正常 |
| US2 (数字滚动动画) | 滚动到核心数据区，数字从 0 滚动到目标值（10+/200+/50+/98%），动画 2 秒，仅触发一次 |
| US3 (团队成员展示) | 滚动到团队风采区，显示团队成员卡片（头像、姓名、职位） |
| US4 (加载体验) | 首次加载显示骨架屏，API 失败显示错误和重试按钮 |

---

## Summary

- **Total tasks**: 19
- **Parallel opportunities**: 5 (T002-T003, T006-T007, T008-T009, T011-T015, T016-T019)
- **MVP scope**: T001 → T002 → T003 → T004 → T005 → T006 → T007 → T008 → T009 → T010 (US1 核心 + US4 加载体验 + build)
- **Post-implementation**: T011-T019 手动验证
