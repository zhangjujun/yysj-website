# Implementation Plan: 前台页面导航菜单

**Branch**: `002-portfolio-cms-management` | **Date**: 2026-08-03 | **Spec**: [spec.md](./spec.md)

**Input**: Feature specification from `/specs/009-navigation-site/spec.md`

## Summary

FEAT-009 为品牌官网前台添加导航栏组件。**关键发现**：后台无变更需求，纯前端 Vue 3 组件开发。导航栏复用现有页面路由（FEAT-006/007/008）和公司信息接口（FEAT-005/007）。

**本次实现内容**：
1. 创建 NavBar 组件（固定顶部、品牌名称、菜单项）
2. 实现响应式汉堡菜单（移动端 <768px）
3. 实现滚动变色效果（桌面端）
4. 实现当前页面高亮（router-link active）

## Technical Context

**Language/Version**: TypeScript, Vue 3 (Composition API + `<script setup>`)

**Primary Dependencies**: Vue 3, Vue Router 4, Element Plus (可选), CSS transitions

**Backend Dependencies**: 无（纯前端）

**Storage**: 前端状态（localStorage 可选，用于记住移动端菜单状态）

**Testing**: Vitest (前端)

**Target Platform**: Linux server

**Performance Goals**: 导航栏首屏渲染 < 200ms；菜单切换响应 < 100ms

**Constraints**: 导航栏需兼容现有所有页面路由；不修改现有页面组件

## Constitution Check

| Gate | Status | Notes |
|------|--------|-------|
| 契约优于实现 | ✅ PASS | 前端组件消费现有 API，不涉及新契约 |
| 边界先于功能 | ✅ PASS | 前端组件边界清晰，不越界到后端 |
| 简单性原则 | ✅ PASS | 纯 CSS + Vue Router 实现滚动变色和路由高亮，无新依赖 |
| TDD | ⚠️ DEFER | 前端组件优先，实现后补充 Vitest 测试 |
| 禁止 SELECT * | N/A | 纯前端，无数据库操作 |
| SQL 参数化 | N/A | 纯前端，无数据库操作 |
| 微服务边界 | ✅ PASS | 前端独立项目，不跨服务边界 |

## Project Structure

### Source Code (前端)

```
web/src/
├── components/                    # [新建] 通用组件
│   └── NavBar.vue               # [新建] 导航栏组件
├── views/                        # [已有] 页面视图
│   ├── home/                     # [待建] 首页（FEAT-010）
│   ├── portfolio/                # [已有] 作品页（FEAT-006）
│   ├── partners/                 # [已有] 合作伙伴页（FEAT-007）
│   └── contact-us/               # [已有] 联系我们页（FEAT-008）
└── router/
    └── index.ts                  # [修改] 挂载 NavBar 布局
```

**Structure Decision**: NavBar 作为全局布局组件挂载在 App.vue，所有页面共享。不在每个页面单独引入。

## Complexity Tracking

> **低复杂度** — FEAT-009 是纯前端 UI 组件，复用已有路由和 API，无后端变更。

## Phase 1: Design & Contracts

### 1.1 Data Model

FEAT-009 无新增实体，仅前端类型定义：

**NavigationItem（前端类型）**：
| 字段 | 类型 | 说明 |
|------|------|------|
| label | string | 显示文本 |
| route | string | 路由路径 |
| icon | string (可选) | 图标名称 |

**NavigationMenuConfig（导航菜单配置）**：
| 字段 | 类型 | 说明 |
|------|------|------|
| items | NavigationItem[] | 菜单项列表 |
| brandName | string | 品牌名称 |

### 1.2 Interface Contracts

FEAT-009 纯前端组件，无后端 API 变更。

**前端组件接口**：

```
NavBar Props:
  - brandName: string        // 品牌名称
  - menuItems: NavigationItem[]  // 菜单项列表

NavBar Events:
  - 无（使用 router-link 跳转）

NavBar CSS Classes:
  - .nav-bar              // 导航栏容器
  - .nav-bar--scrolled    // 滚动后状态
  - .nav-bar__brand       // 品牌区域
  - .nav-bar__menu        // 菜单区域
  - .nav-bar__item        // 菜单项
  - .nav-bar__item--active // 当前激活项
  - .nav-bar__hamburger   // 汉堡菜单按钮
  - .nav-bar__drawer      // 移动端抽屉
```

## Phase 2: Task Breakdown

## Dependency Analysis

| 依赖项 | 状态 | 说明 |
|--------|------|------|
| web/ 前端项目 | ✅ 已存在 | FEAT-008 创建 |
| Vue Router | ✅ 已存在 | FEAT-008 安装 |
| /portfolio 路由 | ✅ 已存在 | FEAT-006 |
| /partners 路由 | ✅ 已存在 | FEAT-007 |
| /contact-us 路由 | ✅ 已存在 | FEAT-008 |
| / 路由 | ✅ 已存在 | FEAT-008 |
| 公司信息 API | ✅ 已存在 | FEAT-005/007 |

## Decision Log

| 日期 | 决策 | 理由 |
|------|------|------|
| 2026-08-03 | NavBar 作为全局布局组件 | 所有页面共享导航，避免重复代码 |
| 2026-08-03 | CSS 实现滚动变色 | 不引入额外依赖，简单可靠 |
| 2026-08-03 | Element Plus Drawer 实现移动端菜单 | 已有 Element Plus，复用组件减少代码 |
