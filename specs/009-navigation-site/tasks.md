# Tasks: FEAT-009 前台页面导航菜单

**Feature**: 前台页面导航菜单（FEAT-009）
**Plan**: [plan.md](./plan.md)
**Spec**: [spec.md](./spec.md)

## Overview

FEAT-009 为品牌官网前台添加导航栏组件。**关键发现**：后台无变更需求，纯前端 Vue 3 组件开发。

**用户故事**：
- US1: 访客浏览导航菜单 (P1)
- US2: 访客通过导航切换页面 (P1)
- US3: 导航栏滚动行为 (P2)
- US4: 当前位置高亮 (P3)

**MVP Scope**: US1 + US2（基础导航功能）

---

## Phase 1: Component Creation

### 1.1 NavBar Component

- [X] T001 [P] Create NavBar.vue component skeleton in `web/src/components/NavBar.vue`
  - Props: brandName, menuItems
  - Template: brand area (left) + menu area (right) with router-link
  - No styles yet (Phase 3)

- [X] T002 [P] Add scroll event listener for background color change in `web/src/components/NavBar.vue`
  - Add isScrolled ref and window scroll listener
  - Toggle .nav-bar--scrolled class when scrollY > 100px

- [X] T003 [P] Add mobile responsive hamburger menu using Element Plus Drawer in `web/src/components/NavBar.vue`
  - Hamburger icon visible < 768px
  - Click opens Element Plus Drawer with menu items

---

## Phase 2: App Integration

### 2.1 Layout Setup

- [X] T004 [US1] Include NavBar in `web/src/App.vue` with brandName and menuItems props
- [X] T005 [US1] Load brandName from `GET /api/v1/site/company` API in `web/src/App.vue`
- [X] T006 [US1] Configure menuItems with routes: `/`, `/portfolio`, `/partners`, `/contact-us`

---

## Phase 3: Style Implementation

### 3.1 NavBar Styles

- [X] T007 [P] Add NavBar CSS styles in `web/src/components/NavBar.vue` (scoped):
  - Fixed positioning, height 60px
  - Background: transparent → solid on scroll (.nav-bar--scrolled)
  - Box shadow on scrolled state
  - Menu item hover: color change to brand primary color
  - Active item: bold + primary color (via router-link-active)
  - Mobile: hamburger icon visible < 768px, drawer menu

---

## Phase 4: Build Verification

### 4.1 Build verification

- [X] T008 Build project with `npm run build` and verify BUILD SUCCESS

---

## Dependencies

```
T001 (NavBar Component Skeleton)
  ├─ T002 (Scroll listener)
  ├─ T003 (Mobile menu)
  └─ T007 (CSS Styles)
       ├─ T004 (App.vue integration)
       ├─ T005 (Brand name loading)
       └─ T006 (Menu items config)
            └─ T008 (Build verification)
```

**Parallel execution**: T001, T002, T003, T007 can run in parallel (same file, different aspects)

---

## Independent Test Criteria

| User Story | Test Criteria |
|------------|---------------|
| US1 (浏览导航) | 导航栏固定顶部、品牌名称显示、4个菜单项渲染、移动端汉堡菜单 |
| US2 (切换页面) | 点击菜单项跳转正确路由、品牌名称点击返回首页 |
| US3 (滚动行为) | 滚动 >100px 背景变色+阴影 |
| US4 (位置高亮) | 当前页菜单项高亮（颜色+加粗） |

---

## Summary

- **Total tasks**: 8
- **Parallel opportunities**: 4 (T001, T002, T003, T007)
- **MVP scope**: T001 → T008（基础导航栏组件）
