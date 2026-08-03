# Implementation Plan: 作品列表页

**Branch**: `master` | **Date**: 2026-08-03 | **Spec**: [spec.md](./spec.md)

**Input**: Feature specification from `/specs/013-works-list-page/spec.md`

## Summary

为品牌官网前台新增作品列表页 `/works`，包含分类 Tab 过滤（全部/画册设计/易拉宝设计）、九宫格瀑布流展示、无限滚动分页加载、骨架屏、空状态。前端使用 Vue 3 + Composition API + TypeScript，后端 API 已存在（FEAT-006 已实现）。

## Technical Context

**Language/Version**: TypeScript 5, Java 17, Vue 3.5+

**Primary Dependencies**: Vue Router 4, Element Plus (样式参照), @vueuse/core (useIntersectionObserver)

**Storage**: MySQL — 已有 `t_portfolio` 表，后端 `PortfolioService.sitePage()` 已实现分页查询

**Testing**: Vitest (前端单元测试)

**Target Platform**: Web browser (Chrome 90+, responsive: 375px mobile / 768px tablet / 1200px desktop)

**Project Type**: Vue 3 SPA (前后端分离)

**Performance Goals**: 无限滚动骨架屏在请求发出后 200ms 内显示；页面切换分类时 3 秒内显示结果

**Scale/Scope**: 单页作品数量 ≤ 1000（分页上限 pageSize=24）

## Constitution Check

| 规则 | 检查项 | 结果 |
|------|--------|------|
| ADR-002 Vue 3 + Composition API | 使用 Vue 3 `<script setup>`，不用 Options API | ✅ PASS |
| ADR-007 SPA 架构 | 前端独立部署，不引入 SSR | ✅ PASS |
| 前端组件库 | 前台不使用 Element Plus，纯 CSS 自定义组件 | ✅ PASS — 参照 FeaturedWorks 模式 |
| 分页规范 | 前端传 `pageNum`/`pageSize`，后端使用 MyBatis-Plus Page | ✅ PASS — API 已就绪 |
| 命名规范 | Vue 组件大驼峰，API 方法小驼峰 | ✅ PASS |

**GATE: ALL PASS** — proceed to Phase 1.

## Project Structure

### Documentation (this feature)

```
specs/013-works-list-page/
├── plan.md              # This file
├── spec.md              # Feature specification
├── data-model.md        # Phase 1: 作品列表数据模型
├── quickstart.md        # Phase 1: 快速验证指南
└── tasks.md             # Phase 2: from /tc-tasks
```

### Source Code (repository root)

```
web/src/
├── views/
│   └── WorksView.vue              # [NEW] 作品列表页视图
├── components/works-list/         # [NEW] 作品列表页专用组件
│   ├── WorksGrid.vue              # [NEW] 九宫格瀑布流组件
│   ├── WorksCard.vue              # [NEW] 作品卡片（可复用 FeaturedWorks 样式）
│   ├── WorksTabs.vue              # [NEW] 分类 Tab 组件
│   └── WorksSkeleton.vue          # [NEW] 骨架屏组件
├── api/
│   └── works.ts                   # [NEW] 作品列表 API（复用 portfolio 路由）
└── router/
    └── index.ts                   # [MODIFY] 添加 /works 路由

backend/src/main/java/com/yysj/modules/portfolio/
├── controller/SitePortfolioController.java  # [EXISTING — 无需修改]
├── service/PortfolioService.java           # [EXISTING — 无需修改]
└── vo/PortfolioCardVO.java                 # [EXISTING — 无需修改]
```

**Structure Decision**: 前台作品列表作为独立视图 `WorksView.vue`，组件按职责拆分（Tabs/Grid/Card/Skeleton），复用 `FeaturedWorks.vue` 的卡片样式和 Hover 交互逻辑。

## Phase 1: Design & Contracts

### 1.1 前后端接口契约

**已有 API，无需新建后端接口。**

```
GET /api/v1/portfolio
```

| 参数 | 类型 | 必填 | 说明 |
|------|------|------|------|
| category | string | 否 | `album`（画册设计）/ `rollup`（易拉宝设计），不传=全部 |
| pageNum | int | 否 | 默认 1 |
| pageSize | int | 否 | 默认 12，上限 24 |

**响应体**（已定义）：

```json
{
  "code": 0,
  "msg": "success",
  "data": {
    "list": [
      {
        "id": 1,
        "title": "XX品牌年度画册",
        "category": "album",
        "categoryLabel": "画册设计",
        "coverThumb": "https://cdn.example.com/portfolio/1/thumb.webp",
        "brief": "极简排版风格的企业年度画册设计"
      }
    ],
    "total": 36,
    "pageNum": 1,
    "pageSize": 12,
    "hasMore": true
  }
}
```

### 1.2 前端数据流

```
WorksView (容器)
  ├── WorksTabs (分类 Tab: 全部/画册设计/易拉宝设计)
  ├── WorksGrid (九宫格网格)
  │   └── WorksCard × N (作品卡片，循环)
  ├── WorksSkeleton (骨架屏，加载中显示)
  └── 空状态插画 (无数据时显示)
```

**分页加载逻辑**：
1. 首次加载（pageNum=1）：显示骨架屏，调用 API
2. 数据返回后：替换骨架屏，渲染 WorksGrid
3. 滚动到底部（Intersection Observer）：pageNum++，追加请求
4. `hasMore=false` 或最后一页：显示「没有更多作品了」

**分类切换逻辑**：
1. 点击 Tab → 重置 pageNum=1，works=[]，触发新请求
2. URL 参数同步：`?category=album`

### 1.3 组件接口定义

**WorksTabs.vue**
- Props: `modelValue: string` (选中分类 `'' | 'album' | 'rollup'`)
- Emits: `update:modelValue`
- 固定三个 Tab：「全部」「画册设计」「易拉宝设计」

**WorksGrid.vue**
- Props: `works: PortfolioCardVO[]`
- Slots: 无
- 布局: CSS Grid `repeat(3, 1fr)` desktop / `repeat(2, 1fr)` tablet / `1fr` mobile

**WorksCard.vue**
- Props: `work: PortfolioCardVO` (id, title, categoryLabel, coverThumb, brief?)
- 行为: 点击跳转 `/works/{id}`
- Hover: scale(1.03) + 遮罩 + 标题/分类/简介/查看详情

**WorksSkeleton.vue**
- Props: `count: number` (默认 12)
- 显示 count 个骨架卡片占位块

## Complexity Tracking

无新增复杂度，无需 Constitution 豁免。

## Dependencies

- FEAT-006 后端 API（已就绪）：`PortfolioService.sitePage()`
- FEAT-012 `@vueuse/head` SPA SEO 注入（已安装）
- 路由：Vue Router 4（已有）

## Quickstart

1. 启动后端：`mvn spring-boot:run`
2. 启动前端：`cd web && npm run dev`
3. 访问 `http://localhost:5173/works`
4. 验证：Tab 切换、无限滚动到底部、空分类页面刷新后 URL 参数恢复
