# Implementation Plan: 公司介绍页

**Branch**: `[015-about-page]` | **Date**: 2026-08-03 | **Spec**: [spec.md](./spec.md)

**Input**: Feature specification from `/specs/015-about-page/spec.md`

## Summary

公司介绍页（`/about`）前台展示页面，调用已有后端接口 `GET /api/v1/site/company`，展示公司基本信息、核心数据（数字滚动动画）、团队风采、联系方式。无新后端接口开发。

## Technical Context

**Language/Version**: TypeScript 5.x (Vue 3.5 + `<script setup>`)

**Primary Dependencies**: Vue 3, Vue Router 4, Vite 5, Axios

**Storage**: N/A（纯展示页面，无本地存储）

**Testing**: 手动浏览器验证（骨架屏、滚动动画、响应式）

**Target Platform**: Web 浏览器（桌面 + 移动端）

**Project Type**: 前台 SPA 页面（Vue 3 单页应用）

**Performance Goals**: 首屏 2s 内加载，骨架屏即时响应，数字滚动动画 60fps

**Constraints**: 复用现有 NavBar/Footer 组件；响应式支持 375px 移动端

**Scale/Scope**: 单页面 7 个区域（Sections）

## Constitution Check

| 检查项 | 状态 | 说明 |
|--------|------|------|
| 前端使用 Vue 3 Composition API | PASS | 全部 `<script setup>` 语法 |
| 禁用 `var`，仅 `const`/`let` | PASS | TypeScript 配置保证 |
| API 请求使用封装工具 | PASS | 复用 `http.ts` 封装 |
| 路由懒加载 | PASS | `component: () => import(...)` |
| SEO meta 设置 | PASS | `useSeoMeta` composable |
| TDD | N/A | 纯前端展示页面，手动验证 |
| 禁止 `SELECT *`（后端） | N/A | 无后端改动 |

**GATE 评估**：无违宪。全部通过。

## Project Structure

### Documentation (this feature)

```text
specs/015-about-page/
├── spec.md              # 功能规格（What & Why）
├── plan.md              # 本文件（How）
├── research.md          # N/A（无需研究）
├── data-model.md        # N/A（复用已有 SiteCompanyVO）
├── quickstart.md        # N/A（无外部依赖）
└── tasks.md             # 待 /tc-tasks 生成
```

### Source Code (repository root)

```text
web/src/
├── api/
│   └── about.ts              # [NEW] 公司信息 API（调用 /api/v1/site/company）
├── components/
│   └── about/
│       ├── AboutHero.vue      # [NEW] 公司介绍 Hero 区（两栏：图片 + 简介）
│       ├── AboutStats.vue     # [NEW] 核心数据区（4 格数字 + count-up 动画）
│       ├── AboutTeam.vue      # [NEW] 团队风采区（头像 + 姓名 + 职位）
│       ├── AboutContact.vue   # [NEW] 联系方式区（电话/邮箱/地址/微信二维码）
│       ├── AboutSkeleton.vue  # [NEW] 骨架屏
│       └── AboutError.vue     # [NEW] 错误重试
├── views/
│   └── AboutView.vue         # [NEW] 主视图（组合所有 Section 组件）
└── router/
    └── index.ts              # [MOD] 添加 /about 路由
```

**Structure Decision**: 前端组件按页面区域拆分（Hero/Stats/Team/Contact），与 PartnersList 组件集模式保持一致。API 文件独立 `about.ts`，复用已有 `SiteCompanyVO` 类型定义（通过后端返回字段匹配）。

## Complexity Tracking

> 无复杂度违规，无需追踪。

## Backend Changes

**变更范围**：无后端改动。

`GET /api/v1/site/company` 已由 `SiteCompanyController` 实现，返回字段完整匹配 About 页需求：

| 字段 | About 页用途 |
|------|-------------|
| `companyName` | 公司名称 |
| `intro` | 公司简介 |
| `phone` | 联系电话 |
| `email` | 联系邮箱 |
| `address` | 公司地址 |
| `heroImage` | Hero 区背景图 |
| `heroTitle` | Hero 区标题（About 页可能复用） |
| `heroSubtitle` | Hero 区副标题 |
| `wechatQrcode` | 不在 SiteCompanyVO 中（CMS 管理不公开） |

## Frontend Components

### AboutView（主视图）

- 状态：`companyInfo ref<SiteCompanyVO | null>(null)`, `loading ref(true)`, `error ref<string|null>(null)`
- `onMounted` → 调用 `getAbout()` → 成功 `companyInfo.value = data`，失败 `error.value`
- 条件渲染：`loading → skeleton → error → content`
- SEO meta：`title="公司介绍"`, `description` = 公司简介前 100 字, `canonicalUrl`
- 组合子组件：AboutHero / AboutStats / AboutTeam / AboutContact

### AboutHero

- Props: `companyName: string`, `intro: string`, `heroImage?: string`
- 布局：两栏（桌面 5:7），左侧公司实景图（`heroImage` 或默认占位），右侧公司名称 + 简介 + CTA「了解作品 →」跳转 `/works`
- 响应式：移动端上下堆叠

### AboutStats

- 固定 4 格数据：`{ value: '10+', label: '年份' }`, `{ value: '200+', label: '作品' }`, `{ value: '50+', label: '客户' }`, `{ value: '98%', label: '好评' }`
- Count-up 动画：IntersectionObserver 触发，仅首次进入视口时执行，动画时长 2000ms，数字格式透传（支持 "10+" "200+" "50+" "98%"）
- 桌面 4 列，平板 2 列

### AboutTeam

- Props: `members?: { name: string; title: string; avatar: string }[]`
- 当前版本使用静态占位数据（2 名成员头像），FR-007 团队数据由后续 FEAT-016 实现
- 布局：4 列卡片网格（桌面），2 列（平板），1 列（移动）

### AboutContact

- Props: `phone?: string`, `email?: string`, `address?: string`, `wechatQrcode?: string`
- 字段为空时该项不渲染
- 布局：三栏并排（桌面），上下堆叠（移动）

### AboutSkeleton

- 默认 6 个骨架卡片，Shimmer 动画，布局与 AboutStats 区域匹配

### AboutError

- Props: `message: string`，Emits: `retry`
- 红色错误文案 + 「重试」按钮

## API Design

### `GET /api/v1/site/company`

**已实现**：`SiteCompanyController.getCompanyInfo()` → `Result<SiteCompanyVO>`

**前端封装** (`web/src/api/about.ts`)：

```typescript
import http from '@/utils/http'
import type { AxiosPromise } from 'axios'
import type { ApiResponse } from './home'
import type { SiteCompanyVO } from './home'

export function getAbout(): AxiosPromise<ApiResponse<SiteCompanyVO>> {
  return http.get('/api/v1/site/company') as AxiosPromise<ApiResponse<SiteCompanyVO>>
}
```

> `SiteCompanyVO` 类型需在 `web/src/api/home.ts` 中补充定义，或直接在使用处定义。

## SEO Meta

```typescript
useSeoMeta({
  title: '公司介绍',
  description: '了解印象品牌的公司历史、团队实力与服务理念',
  keywords: '公司介绍,品牌设计,关于我们',
  canonicalUrl: 'https://www.yysj.com/about',
})
```

## Responsive Breakpoints

| 断点 | 宽度 | AboutHero | AboutStats | AboutTeam | AboutContact |
|------|------|-----------|------------|-----------|--------------|
| 桌面 | ≥1200px | 两栏 5:7 | 4 列 | 4 列 | 3 栏 |
| 平板 | 768-1199px | 两栏 5:7 | 2 列 | 2 列 | 上下堆叠 |
| 移动 | <768px | 上下堆叠 | 2 列 | 1 列 | 上下堆叠 |

## Implementation Notes

1. **Count-up 动画**：使用 IntersectionObserver 监听 AboutStats 区域，`once: true` 保证仅触发一次
2. **骨架屏复用**：AboutSkeleton 独立于 AboutView，直接引用
3. **CTA 跳转**：「了解作品 →」链接到 `/works`
4. **团队数据**：当前为静态占位，FEAT-016 扩展时改为 API 读取
5. **微信二维码**：SiteCompanyVO 不含此字段（不对外公开），AboutContact 暂不显示
