# Implementation Plan: FEAT-011 作品详情页

**Branch**: `master` | **Date**: 2026-08-03 | **Spec**: [spec.md](./spec.md)

**Input**: Feature specification from `/specs/011-work-detail-page/spec.md`

## Summary

开发作品详情页（`/works/:id`），展示完整作品信息（封面大图+作品信息卡+详情图组+同分类推荐），支持图组大图弹窗查看。纯前端 Vue 3 组件开发，数据来自已有 API（FEAT-006），无后端变更需求。

## Technical Context

**Language/Version**: TypeScript 5.x（Vue 3 `<script setup>`）

**Primary Dependencies**: Vue 3.5+, Vite 5.x, Vue Router 4.x, Pinia, Axios, Element Plus（Image 组件用于大图弹窗）

**Storage**: N/A（无本地存储需求）

**Testing**: Vitest（前端单元测试）

**Target Platform**: 浏览器（桌面端 + 移动端响应式）

**Project Type**: 前台单页应用（SPA）子页面

**Performance Goals**: LCP ≤ 2.0s

**Constraints**: 移动端（<768px）单列布局，图片懒加载

**Scale/Scope**: 4 个页面区块，约 1 个 Vue 页面组件 + 若干子组件

## Constitution Check

| 检查项 | 状态 | 说明 |
|--------|------|------|
| 前端代码使用 TypeScript | ✓ | Vue 3 + TypeScript |
| 使用 `const`/`let` 禁止 `var` | ✓ | 全部使用 `const`/`let` |
| HTTP 请求使用相对路径，不硬编码域名 | ✓ | 通过 `baseService` 封装相对路径 |
| 图片懒加载 | ✓ | `loading="lazy"` |
| ESLint + Prettier 格式化 | ✓ | 遵循项目规范 |
| 路由懒加载 | ✓ | Vue Router `lazy: true` |
| 禁止 `TODO`/`FIXME` | ✓ | 实现中不使用占位符 |
| 组件库使用 Element Plus | ✓ | Image 组件复用 |
| `web/` 子项目结构 | ✓ | 在已有 `web/` 项目中开发 |

**结论**: 无宪章违规，FEAT-011 完全符合前端开发规约。

## Project Structure

### Documentation (this feature)

```text
specs/011-work-detail-page/
├── plan.md              # This file
├── spec.md              # Feature specification
├── data-model.md        # TypeScript interfaces for API response
└── tasks.md             # Task breakdown
```

### Source Code (repository root)

```text
web/src/
├── views/
│   └── WorkDetailView.vue          # 作品详情主页面（FEAT-011 新增）
├── components/
│   └── work-detail/
│       ├── WorkCover.vue            # 封面大图区（FEAT-011 新增）
│       ├── WorkInfoCard.vue         # 作品信息卡（FEAT-011 新增）
│       ├── WorkImageGallery.vue     # 详情图组（FEAT-011 新增）
│       └── WorkRelated.vue          # 同分类推荐（FEAT-011 新增）
├── api/
│   └── work-detail.ts               # 作品详情 API 封装（FEAT-011 新增）
└── router/
    └── index.ts                     # 路由配置（修改：添加 /works/:id 路由）
```

### Source Code Changes Summary

| 操作 | 文件路径 |
|------|----------|
| 新增 | `web/src/views/WorkDetailView.vue` |
| 新增 | `web/src/components/work-detail/WorkCover.vue` |
| 新增 | `web/src/components/work-detail/WorkInfoCard.vue` |
| 新增 | `web/src/components/work-detail/WorkImageGallery.vue` |
| 新增 | `web/src/components/work-detail/WorkRelated.vue` |
| 新增 | `web/src/api/work-detail.ts` |
| 修改 | `web/src/router/index.ts`（添加 `/works/:id` 路由指向 WorkDetailView） |

**Structure Decision**: 在已有 `web/` 前台项目中新增页面组件和子组件，复用项目既有技术栈（Vue 3 + Vite + Element Plus + Axios）。

## Dependencies

| 前置 Feature | 依赖内容 |
|--------------|----------|
| FEAT-006 | `GET /api/v1/site/portfolio/{id}` 详情接口已实现，前端复用 |
| FEAT-006 | `GET /api/v1/site/portfolio/{id}/related` 推荐接口已实现，前端复用 |
| FEAT-010 | 路由 `/works/:id` 跳转目标，详情页可从首页/列表页跳转 |
| FEAT-009 | NavBar 组件已完成，WorkDetailView 引入使用 |

## Implementation Phases

### Phase 1: 基础结构

- 新增 `api/work-detail.ts`，封装两个接口请求
- 定义 TypeScript 接口：`WorkDetailVO`、`WorkImageVO`、`WorkRelatedVO`
- 配置 Vue Router `/works/:id` 路由指向 WorkDetailView

### Phase 2: WorkDetailView

- 新增 `WorkDetailView.vue` 页面组件，引入 NavBar + 4 个子模块
- 页面加载时调用 detail + related 接口
- 处理加载中、错误、404 状态

### Phase 3: 子组件实现

- `WorkCover.vue`：全宽封面大图，响应式
- `WorkInfoCard.vue`：标题/分类标签/发布时间/浏览次数/设计说明
- `WorkImageGallery.vue`：图组网格 + Element Plus Image 大图弹窗
- `WorkRelated.vue`：同分类推荐卡片，无数据隐藏
