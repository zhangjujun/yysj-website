# Implementation Plan: FEAT-010 首页开发

**Branch**: `master` | **Date**: 2026-08-03 | **Spec**: [spec.md](./spec.md)

**Input**: Feature specification from `/specs/010-site-home-page/spec.md`

## Summary

开发品牌官网首页（`/`），包含 Hero 首屏区、精选作品九宫格展示区、服务领域三栏区、合作伙伴横滚区、Footer 五个模块。纯前端 Vue 3 组件开发，数据来自已有 API `GET /api/v1/site/home`（FEAT-007 已实现），无后端变更需求。

## Technical Context

**Language/Version**: TypeScript 5.x（Vue 3 `<script setup>`）

**Primary Dependencies**: Vue 3.5+, Vite 5.x, Vue Router 4.x, Pinia, Axios, Element Plus（仅 Drawer 组件）

**Storage**: N/A（无本地存储需求）

**Testing**: Vitest（前端单元测试）

**Target Platform**: 浏览器（桌面端 + 移动端响应式）

**Project Type**: 前台单页应用（SPA）子页面

**Performance Goals**: LCP ≤ 2.0s，Hover 动画 ≥ 30fps

**Constraints**: 移动端（<768px）单列布局，图片懒加载

**Scale/Scope**: 5 个页面区块，约 1 个 Vue 页面组件 + 若干子组件

## Constitution Check

| 检查项 | 状态 | 说明 |
|--------|------|------|
| 前端代码使用 TypeScript | ✓ | Vue 3 + TypeScript |
| 使用 `const`/`let` 禁止 `var` | ✓ | 全部使用 `const`/`let` |
| HTTP 请求使用相对路径，不硬编码域名 | ✓ | 通过 `baseService` 封装相对路径 |
| 图片懒加载 | ✓ | `loading="lazy"` + Intersection Observer |
| ESLint + Prettier 格式化 | ✓ | 遵循项目规范 |
| 路由懒加载 | ✓ | Vue Router `lazy: true` |
| 禁止 `TODO`/`FIXME` | ✓ | 实现中不使用占位符 |
| 组件库使用 Element Plus | ✓ | 仅 Drawer 组件复用 |
| `web/` 子项目结构 | ✓ | 在已有 `web/` 项目中开发 |

**结论**: 无宪章违规，FEAT-010 完全符合前端开发规约。

## Project Structure

### Documentation (this feature)

```text
specs/010-site-home-page/
├── plan.md              # This file
├── spec.md              # Feature specification
├── data-model.md        # TypeScript interfaces for API response
├── contracts/           # UI contracts (optional)
└── tasks.md             # Task breakdown (/tc-tasks output)
```

### Source Code (repository root)

```text
web/src/
├── views/
│   └── HomeView.vue          # 首页主页面（FEAT-010 新增）
├── components/
│   └── home/
│       ├── HeroSection.vue       # Hero 首屏区（FEAT-010 新增）
│       ├── FeaturedWorks.vue     # 精选作品区（FEAT-010 新增）
│       ├── ServiceAreas.vue      # 服务领域区（FEAT-010 新增）
│       ├── PartnersArea.vue      # 合作伙伴区（FEAT-010 新增）
│       └── SiteFooter.vue        # Footer（FEAT-010 新增）
├── api/
│   └── home.ts                 # 首页 API 封装（FEAT-010 新增）
└── router/
    └── index.ts                # 路由配置（修改：添加 / 路由）
```

### Source Code Changes Summary

| 操作 | 文件路径 |
|------|----------|
| 新增 | `web/src/views/HomeView.vue` |
| 新增 | `web/src/components/home/HeroSection.vue` |
| 新增 | `web/src/components/home/FeaturedWorks.vue` |
| 新增 | `web/src/components/home/ServiceAreas.vue` |
| 新增 | `web/src/components/home/PartnersArea.vue` |
| 新增 | `web/src/components/home/SiteFooter.vue` |
| 新增 | `web/src/api/home.ts` |
| 修改 | `web/src/router/index.ts`（添加 `/` 路由指向 HomeView） |

**Structure Decision**: 在已有 `web/` 前台项目中新增页面组件和子组件，复用项目既有技术栈（Vue 3 + Vite + Element Plus + Axios）。

## Complexity Tracking

无需追踪复杂度——FEAT-010 为纯前端单页面，结构清晰，无架构违规。

## Dependencies

| 前置 Feature | 依赖内容 |
|--------------|----------|
| FEAT-007 | API `GET /api/v1/site/home` 已实现，前端复用 |
| FEAT-009 | `NavBar` 组件已完成，HomeView 引入使用 |
| FEAT-012 | 作品详情页跳转链接 `/works/:id`，FEAT-012 实现后联调 |

## Implementation Phases

### Phase 1: 基础结构

- 新增 `HomeView.vue` 路由页面，引入 NavBar + 5 个子模块
- 配置 Vue Router `/` 路由指向 HomeView

### Phase 2: API 封装

- 新增 `api/home.ts`，封装 `GET /api/v1/site/home` 请求
- 定义 TypeScript 接口：`SiteHomeVO`、`HeroVO`、`FeaturedWorkVO`、`PartnerVO`

### Phase 3: HeroSection

- 全屏 100vh，背景图 + 标语 + CTA 按钮
- 骨架屏加载态

### Phase 4: FeaturedWorks

- 九宫格 3 列布局，卡片 Hover 动画（scale 1.03 + 遮罩）
- 简介文本前端截断（≤100字）

### Phase 5: ServiceAreas + PartnersArea + SiteFooter

- 服务领域三栏，服务领域淡入动画（间隔 100ms）
- 合作伙伴 Logo 灰度横滚，Hover 彩色
- Footer 联系方式 + 版权信息
