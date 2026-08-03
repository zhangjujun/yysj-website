# Tasks: FEAT-011 作品详情页

**Feature**: FEAT-011 作品详情页
**Plan**: [plan.md](./plan.md)
**Spec**: [spec.md](./spec.md)

## Overview

FEAT-011 为品牌官网作品详情页（`/works/:id`），包含封面大图、作品信息卡、详情图组、同分类推荐四个区块。**关键发现**：纯前端开发，数据来自已有 API（FEAT-006），无后端变更需求。

**用户故事**：
- US1: 访客查看作品详情 (P1)
- US2: 访客浏览同分类推荐 (P1)
- US3: 访客浏览图组大图 (P2)
- US4: 访客返回作品列表 (P2)

**MVP Scope**: US1 + US2（作品详情 + 同分类推荐）

---

## Phase 1: Foundation

### 1.1 API & Types

- [X] T001 Create `web/src/api/work-detail.ts` with `GET /api/v1/site/portfolio/{id}` and `GET /api/v1/site/portfolio/{id}/related` request wrappers and TypeScript interfaces (WorkDetailVO, WorkImageVO, WorkRelatedVO) per data-model.md

### 1.2 Router

- [X] T002 Modify `web/src/router/index.ts` to add route `/works/:id` pointing to WorkDetailView.vue (lazy load)

---

## Phase 2: WorkDetailView

### 2.1 Main Page Component

- [X] T003 Create `web/src/views/WorkDetailView.vue` page component importing NavBar + 4 sub-components, loading data from detail + related APIs
- [X] T004 Add loading skeleton state while API data is fetching
- [X] T005 Add error/404 state: show "作品不存在或已下架" when API returns 404

---

## Phase 3: US1 - WorkDetailView Sub-components

### 3.1 WorkCover

- [X] T006 [P] [US1] Create `web/src/components/work-detail/WorkCover.vue` with full-width cover image (coverImage), responsive layout

### 3.2 WorkInfoCard

- [X] T007 [P] [US1] Create `web/src/components/work-detail/WorkInfoCard.vue` with title, categoryLabel tag, publishTime, viewCount, description (show only when not empty)
- [X] T008 [P] [US1] Add responsive: single column on mobile (<768px)

### 3.3 WorkImageGallery

- [X] T009 [P] [US1] Create `web/src/components/work-detail/WorkImageGallery.vue` with image grid display (images[], sort ASC), hidden when images is empty

---

## Phase 4: US2 - WorkRelated

### 4.1 WorkRelated

- [X] T010 [US2] Create `web/src/components/work-detail/WorkRelated.vue` with 3-column grid of related works (WorkRelatedVO[]), click navigates to `/works/:id`
- [X] T011 [US2] Hidden entirely when relatedWorks array is empty
- [X] T012 [US2] Add responsive: 1 column on mobile (<768px)

---

## Phase 5: US3 - Image Lightbox (requires T009 WorkImageGallery complete)

### 5.1 Lightbox Implementation

- [X] T013 [US3] Implement WorkImageGallery.vue lightbox: click image → fullscreen overlay with large image (use Element Plus Image component with preview mode)
- [X] T014 [US3] Add prev/next navigation in lightbox (keyboard arrow keys + click buttons), circular navigation
- [X] T015 [US3] Add close on overlay click, close button, and ESC key

---

## Phase 6: US4 - Navigation Integration

### 6.1 Navigation

- [X] T016 [US4] Verify NavBar "作品" link navigates to `/works`
- [X] T017 [US4] Browser back button returns to previous page (standard Vue Router behavior)

---

## Phase 7: Style & Responsive

### 7.1 Global Styles

- [X] T018 Add responsive CSS for mobile (<768px): single column layout, reduced font sizes, smaller spacing
- [X] T019 Add lazy loading (`loading="lazy"`) to all `<img>` tags

---

## Phase 8: Build & Verification

### 8.1 Build

- [X] T020 Build project with `npm run build` and verify BUILD SUCCESS

### 8.2 Performance Verification

- [ ] T021 [P] Verify SC-001: LCP ≤ 2.0s via Lighthouse performance audit on `/works/1`

---

## Dependencies

```
T001 (API + Types)
  └─ T003 (WorkDetailView)
       ├─ T006 (WorkCover) → T009 (WorkImageGallery skeleton)
       ├─ T007, T008 (WorkInfoCard)
       └─ T010, T011, T012 (WorkRelated)
T009 (WorkImageGallery) → T013, T014, T015 (Lightbox US3)
T002 (Router) → T003 (can run in parallel with T001)
T010~T012 (WorkRelated) → T013~T015 (US3 lightbox, uses related data)
T003~T017 → T018, T019 (Responsive)
T018, T019, T020 → T021 (Performance)
```

**Parallel execution**: T006, T007, T008, T009 can run in parallel (same level, different files)

---

## Independent Test Criteria

| User Story | Test Criteria |
|------------|---------------|
| US1 (作品详情) | 访问 `/works/1` 显示封面大图+信息卡+图组，404时显示"作品不存在或已下架"，空图组/空description时优雅降级 |
| US2 (同分类推荐) | 底部显示3条推荐卡片，点击跳转 `/works/:id`，无数据时完全隐藏 |
| US3 (图组大图) | 点击图组图片弹出大图弹窗，左右翻页循环，ESC/遮罩/关闭按钮均可关闭 |
| US4 (返回列表) | NavBar"作品"链接跳转 `/works`，浏览器返回正常工作 |

---

## Summary

- **Total tasks**: 21
- **Parallel opportunities**: 5 (T006~T009, T021)
- **MVP scope**: T001 → T002 → T003 → T004 → T005 → T006 → T007 → T009 → T010 → T011 → T012 → T020（US1+US2 + Build）

**Post-implementation**: T021（性能验证）可在 T020 Build 成功后执行
