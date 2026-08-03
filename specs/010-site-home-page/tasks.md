# Tasks: FEAT-010 首页开发

**Feature**: FEAT-010 首页开发
**Plan**: [plan.md](./plan.md)
**Spec**: [spec.md](./spec.md)

## Overview

FEAT-010 为品牌官网首页（`/`），包含 Hero 首屏、精选作品、服务领域、合作伙伴、Footer 五个区块。**关键发现**：纯前端开发，数据来自已有 API `GET /api/v1/site/home`（FEAT-007），无后端变更需求。

**用户故事**：
- US1: 访客浏览首页首屏（Hero 区） (P1)
- US2: 访客浏览精选作品区 (P1)
- US3: 访客浏览服务领域区 (P2)
- US4: 访客浏览合作伙伴区 (P2)
- US5: 访客浏览 Footer (P3)

**MVP Scope**: US1 + US2（Hero + 精选作品）

---

## Phase 1: Foundation

### 1.1 API & Types

- [X] T001 Create `web/src/api/home.ts` with `GET /api/v1/site/home` request wrapper and TypeScript interfaces (SiteHomeVO, HeroVO, FeaturedWorkVO, PartnerVO) per data-model.md

### 1.2 Router

- [X] T002 Modify `web/src/router/index.ts` to add route `/` pointing to HomeView.vue (lazy load)

---

## Phase 2: Component Skeleton

### 2.1 HomeView + Skeleton

- [X] T003 Create `web/src/views/HomeView.vue` page component importing NavBar + 5 sub-components, loading data from `/api/v1/site/home`
- [X] T004 [P] Create `web/src/components/home/HeroSection.vue` skeleton (no data binding yet, just structure and loading placeholder)
- [X] T005 [P] Create `web/src/components/home/FeaturedWorks.vue` skeleton (3-column grid, no data binding)
- [X] T006 [P] Create `web/src/components/home/ServiceAreas.vue` skeleton (3-column layout)
- [X] T007 [P] Create `web/src/components/home/PartnersArea.vue` skeleton (horizontal scroll container)
- [X] T008 [P] Create `web/src/components/home/SiteFooter.vue` skeleton (contact info layout)

---

## Phase 3: US1 - HeroSection

### 3.1 Hero Implementation

- [X] T009 [US1] Implement HeroSection.vue with full-screen 100vh background image, title, subtitle, CTA button
- [X] T010 [US1] Add loading skeleton state while API data is fetching
- [X] T011 [US1] Add error state: show "首页加载失败，请刷新重试" on API failure

---

## Phase 4: US2 - FeaturedWorks

### 4.1 FeaturedWorks Implementation

- [X] T012 [US2] Implement FeaturedWorks.vue with 3-column grid, display up to 6 featured works from API
- [X] T013 [US2] Add hover effect: scale(1.03) + semi-transparent overlay with title, category, brief (≤100 chars, truncate with CSS)
- [X] T014 [US2] Click card navigates to `/works/:id`
- [X] T015 [US2] Empty state: show "暂无精选作品" when featuredWorks array is empty

---

## Phase 5: US3 - ServiceAreas

### 5.1 ServiceAreas Implementation

- [X] T016 [US3] Implement ServiceAreas.vue with 3-column layout for: 画册设计, 品牌视觉, 易拉宝设计
- [X] T017 [US3] Add fade-in animation on scroll-into-view (interval 100ms between columns)
- [X] T018 [US3] Add responsive: 1 column on mobile (<768px)

---

## Phase 6: US4 - PartnersArea

### 6.1 PartnersArea Implementation

- [X] T019 [US4] Implement PartnersArea.vue with horizontal auto-scrolling logo strip
- [X] T020 [US4] Logo displayed in grayscale, color on hover
- [X] T021 [US4] Auto-loop animation (continuous scroll without gap)
- [X] T022 [US4] Hidden entirely when partners array is empty

---

## Phase 7: US5 - SiteFooter

### 7.1 SiteFooter Implementation

- [X] T023 [US5] Implement SiteFooter.vue with company contact info (phone, email, address) and copyright
- [X] T024 [US5] Graceful degradation: show placeholder text (e.g. "电话：暂无") for each empty contact field

---

## Phase 8: Style & Responsive

### 8.1 Global Styles

- [X] T025 Add responsive CSS for mobile (<768px): single column layout, reduced font sizes, smaller spacing
- [X] T026 Add lazy loading (`loading="lazy"`) to all `<img>` tags

---

## Phase 9: Build & Verification

### 9.1 Build

- [X] T027 Build project with `npm run build` and verify BUILD SUCCESS

### 9.2 Performance Verification

- [ ] T028 [P] Verify SC-001: LCP ≤ 2.0s via Lighthouse performance audit on homepage
- [ ] T029 [P] Verify SC-002: Hover animation ≥ 30fps via Chrome DevTools Performance panel (animation during scale test)
- [ ] T030 [P] Verify SC-004: PartnersArea logo scroll uses `animation: infinite linear` with no gap/pause in animation loop

---

## Dependencies

```
T001 (API + Types)
  └─ T003 (HomeView skeleton)
       ├─ T004 (HeroSection skeleton) → T009, T010, T011 (US1 Hero)
       ├─ T005 (FeaturedWorks skeleton) → T012, T013, T014, T015 (US2 Featured)
       ├─ T006 (ServiceAreas skeleton) → T016, T017, T018 (US3 Service)
       ├─ T007 (PartnersArea skeleton) → T019, T020, T021, T022 (US4 Partners)
       └─ T008 (SiteFooter skeleton) → T023, T024 (US5 Footer)
T002 (Router) → T003 (can run in parallel with T001)
T009~T024 (US components) → T025, T026 (Responsive)
T025, T026, T027 → T028, T029, T030 (Performance verification)
```

**Parallel execution**: T004, T005, T006, T007, T008 can run in parallel (same level, different files)

---

## Independent Test Criteria

| User Story | Test Criteria |
|------------|---------------|
| US1 (Hero) | 访问 `/` 显示全屏 Hero，标语正确，CTA 按钮跳转 `/works`，加载中有骨架屏 |
| US2 (精选作品) | 显示 3x2 九宫格，Hover 显示遮罩+简介，点击跳转 `/works/:id`，无数据显示空状态 |
| US3 (服务领域) | 三栏展示，滚动进入视口时淡入动画，移动端单列 |
| US4 (合作伙伴) | Logo 横滚动画，Hover 彩色，无数据时完全隐藏 |
| US5 (Footer) | 显示联系方式和版权，空数据时优雅降级 |

---

## Summary

- **Total tasks**: 30
- **Parallel opportunities**: 7 (T004~T008, T028~T030)
- **MVP scope**: T001 → T002 → T003 → T004 → T009, T010, T011 → T027（US1 Hero + Build）

**Post-implementation**: T028, T029, T030（性能验证）可在 T027 Build 成功后执行
