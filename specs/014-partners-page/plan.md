# Implementation Plan: 合作伙伴页

**Feature**: FEAT-014 合作伙伴页
**Spec**: [spec.md](./spec.md)
**Created**: 2026-08-03

---

## Technical Context

### Overview

前台 `/partners` 页面，以 4 列等高栅格展示所有合作伙伴 Logo，无分页，无分类过滤，是最简单的静态内容展示页面。

### Tech Stack

- **前端框架**: Vue 3 + Composition API (`<script setup>`) + TypeScript
- **构建工具**: Vite 5
- **路由**: Vue Router 4
- **HTTP**: 复用现有 `@/utils/http`
- **样式**: Scoped CSS（与 FEAT-013 一致的设计语言）

### Project Structure

```
web/src/
├── api/
│   └── partners.ts          [NEW] GET /api/v1/partners 类型 + 请求函数
├── components/partners-list/
│   ├── PartnersGrid.vue    [NEW] 4列等高栅格
│   ├── PartnersCard.vue    [NEW] 单个Logo卡片
│   ├── PartnersSkeleton.vue [NEW] 骨架屏
│   ├── PartnersEmpty.vue   [NEW] 空状态
│   └── PartnersError.vue   [NEW] 错误+重试
├── views/
│   └── PartnersView.vue    [NEW] 主视图
└── router/index.ts        [MOD] 添加 /partners 路由
```

### Dependencies

- **后端**: 无需修改 — `SitePartnerController.list()` 已实现 `GET /api/v1/partners`
- **前台类型**: `PartnerVO` 已定义于 `web/src/api/home.ts`，直接复用
- **SEO**: 复用 `useSeoMeta` composable（FEAT-012 已引入）

---

## Constitution Check

| 原则 | 状态 | 说明 |
|------|------|------|
| ADR-002 Vue 3 + Composition API | PASS | 使用 `<script setup>` 语法 |
| ADR-007 前后端分离 SPA | PASS | 纯前端 SPA，无 SSR |
| 前端组件标准 | PASS | Scoped CSS，无第三方 UI 库 |
| TypeScript 类型安全 | PASS | 所有组件 Props 定义 Interface |
| API 统一返回 Result\<T> | PASS | 复用现有 http 工具 |

---

## Phase 1: API Layer

### 1.1 Partners API — `web/src/api/partners.ts` [NEW]

```typescript
// 复用 home.ts 中已有的 PartnerVO 类型
import type { PartnerVO } from './home'

export function getPartners(): AxiosPromise<ApiResponse<PartnerVO[]>> {
  return http.get<PartnerVO[]>('/api/v1/partners') as unknown as AxiosPromise<ApiResponse<PartnerVO[]>>
}
```

---

## Phase 2: Components

### 2.1 PartnersGrid — `web/src/components/partners-list/PartnersGrid.vue` [NEW]

- Props: `partners: PartnerVO[]`
- CSS Grid: `grid-template-columns: repeat(4, 1fr)` desktop / `repeat(3, 1fr)` tablet / `repeat(2, 1fr)` mobile
- Gap: 24px desktop, 16px tablet
- 遍历渲染 `<PartnersCard>`
- Logo 高度固定 60px（桌面）/ 48px（移动），宽度自适应

### 2.2 PartnersCard — `web/src/components/partners-list/PartnersCard.vue` [NEW]

- Props: `partner: PartnerVO`
- `<a>` 标签包裹 `<img>`：有 `website` 时 `href=website target="_blank"`，无时 `href="javascript:void(0)"`
- `<img>`: 高度 60px，宽度 auto，`filter: grayscale(100%) opacity(0.7)` 默认灰度
- Hover: `filter: grayscale(0%) opacity(1)`，transition 300ms ease
- Error handling: `@error` 事件显示占位灰图

### 2.3 PartnersSkeleton — `web/src/components/partners-list/PartnersSkeleton.vue` [NEW]

- Props: `count?: number`（默认 8）
- 与 WorksSkeleton 类似的 shimmer 动画
- Grid 布局匹配 PartnersGrid 断点

### 2.4 PartnersEmpty — `web/src/components/partners-list/PartnersEmpty.vue` [NEW]

- 无 Props
- Emoji 📂 + 文字「暂无合作伙伴信息」
- Flex 居中

### 2.5 PartnersError — `web/src/components/partners-list/PartnersError.vue` [NEW]

- Props: `message: string`, Emits: `retry`
- 与 `WorksError.vue` 相同模式

---

## Phase 3: PartnersView + Router

### 3.1 PartnersView — `web/src/views/PartnersView.vue` [NEW]

状态:
```typescript
const partners = ref<PartnerVO[]>([])
const loading = ref(true)
const error = ref<string | null>(null)
```

逻辑:
- `onMounted` → 调用 `getPartners()`
- `loading.value = true`，`error.value = null`
- 成功: `partners.value = data`，`loading.value = false`
- 失败: `error.value = '合作伙伴加载失败'`，`loading.value = false`

条件渲染:
- `loading` → `<PartnersSkeleton>`
- `error && !loading` → `<PartnersError>`
- `partners.length === 0 && !loading` → `<PartnersEmpty>`
- `partners.length > 0` → `<PartnersGrid :partners="partners">`

SEO meta via `useSeoMeta`:
```typescript
useSeoMeta({
  title: '合作伙伴',
  description: '展示印象品牌过往服务合作伙伴',
  keywords: '合作伙伴,品牌设计,客户',
  canonicalUrl: 'https://www.yysj.com/partners',
})
```

### 3.2 Router — `web/src/router/index.ts` [MOD]

添加路由:
```typescript
{
  path: '/partners',
  name: 'Partners',
  component: () => import('@/views/PartnersView.vue'),
  meta: { title: '合作伙伴' }
}
```

---

## Build & Verification

### Build

```bash
cd web && node ./node_modules/vite/bin/vite.js build
```

验证:
- `dist/assets/PartnersView-*.js` 生成
- `dist/assets/PartnersView-*.css` 生成
- 无 TypeScript 错误

### Manual Verification

| Task | Checkpoint |
|------|-----------|
| T016 | 访问 `/partners`，4列Logo网格正确显示 |
| T017 | Logo默认灰度，hover变彩色（300ms过渡） |
| T018 | 点击有链接Logo → 新标签页打开 |
| T019 | 点击无链接Logo → 无反应 |
| T020 | 无数据时显示空状态 |
| T021 | API失败时显示错误+重试按钮 |
| T022 | 骨架屏首次加载显示 |
| T023 | 响应式（3列平板/2列移动） |
| T024 | 页面title和meta标签正确 |

---

## Data Model

### Frontend Types

```typescript
// PartnerVO (from web/src/api/home.ts — already exists)
interface PartnerVO {
  id: number
  name: string
  logoUrl: string
  website?: string
}
```

---

## Risks & Mitigations

| Risk | Likelihood | Impact | Mitigation |
|------|------------|--------|------------|
| Logo图片URL失效 | Low | Low | @error 显示占位灰图 |
| 合作伙伴数量过多 | Low | Low | 假设 ≤20个，单页全量展示 |
| 移动端Logo挤占 | Low | Low | 响应式断点 3列→2列 |

---

## Files Summary

| File | Action | Note |
|------|--------|------|
| `web/src/api/partners.ts` | NEW | GET /api/v1/partners 类型+函数 |
| `web/src/components/partners-list/PartnersGrid.vue` | NEW | 4列栅格 |
| `web/src/components/partners-list/PartnersCard.vue` | NEW | Logo卡片 |
| `web/src/components/partners-list/PartnersSkeleton.vue` | NEW | 骨架屏 |
| `web/src/components/partners-list/PartnersEmpty.vue` | NEW | 空状态 |
| `web/src/components/partners-list/PartnersError.vue` | NEW | 错误重试 |
| `web/src/views/PartnersView.vue` | NEW | 主视图 |
| `web/src/router/index.ts` | MOD | 添加 /partners 路由 |
