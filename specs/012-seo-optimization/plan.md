# Implementation Plan: SEO 优化

**Branch**: `012-seo-optimization` | **Date**: 2026-08-03 | **Spec**: [spec.md](./spec.md)

**Input**: Feature specification from `/specs/012-seo-optimization/spec.md`

## Summary

前台品牌官网 SEO 优化：在 Vue 3 SPA 架构下，通过客户端 @vueuse/head 注入动态 meta 标签（title、description、keywords、Open Graph、Twitter Card、JSON-LD），静态 `robots.txt` 禁止爬取管理路径，后端 `sitemap.xml` 接口提供全站 URL 列表。无需 SSR， pragmatic SEO 方案。

## Technical Context

**Language/Version**: TypeScript 5 / Java ES2022+

**Primary Dependencies**:
- Frontend: `@vueuse/head` (head management, 替代已停止维护的 vue-meta)
- Backend: Spring Boot 3 + MyBatis-Plus (已有)
- 构建: Vite 5

**Storage**: 无新增数据库表。使用现有 `t_portfolio` 作品的 `id`、`title`、`publish_time` 字段。

**Testing**: Lighthouse (SEO audit) + Google Rich Results Test（结构化数据验证）+ 各社交平台 debug 工具

**Target Platform**: 品牌官网前台（Vue 3 SPA），PC + Mobile

**Performance Goals**: SC-001 Lighthouse SEO ≥ 95，LCP ≤ 2s（与 FEAT-010 一致）

**Constraints**:
- Vite 构建时不预知所有作品 ID，sitemap 无法在构建时生成 → 需后端动态接口
- Vue SPA 客户端渲染，百度爬虫部分版本不支持 JS → 通过 vue-meta 注入降级体验
- robots.txt 中禁止 `/api/` 等管理路径已在 SecurityConfig 中配置，本次只需提供静态文件

**Scale/Scope**: 3 个前台页面（首页 `/`、作品详情 `/works/:id`、联系页 `/contact-us`）

## Constitution Check

| 条款 | 检查结果 | 说明 |
|------|---------|------|
| ADR-002 (Vue 3 + Composition API) | ✅ PASS | @vueuse/head 兼容 Vue 3 Composition API |
| ADR-007 (SPA 架构"无 SEO 能力") | ✅ PASS | 已知限制；pragmatic SPA SEO 方案（vue-meta + sitemap + robots）已记录在 spec Clarifications 中 |
| 第十三章前端开发规约 | ✅ PASS | 使用 TypeScript + ESLint；所有 meta 标签通过 useHead composable 注入，不破坏现有组件结构 |
| 前端新页面必须使用标准化模板 | ⚠️ N/A | 本次不新增页面，只修改现有视图组件的 head 注入 |
| 无新增数据库表 | ✅ PASS | sitemap 使用现有 portfolio 表数据 |
| 统一返回体 Result\<T> | ✅ PASS | sitemap.xml 为特殊响应(content-type: application/xml)，不适用 Result\<T> 包装，这是 HTTP API 规范例外 |

## Project Structure

### Documentation (this feature)

```text
specs/012-seo-optimization/
├── plan.md              # This file
├── spec.md              # Feature specification
├── data-model.md        # SEO meta data entities
└── tasks.md            # Phase 2 output (/tc-tasks command)
```

### Source Code

```text
backend/
└── src/main/java/com/yysj/modules/site/
    ├── controller/
    │   └── SiteSeoController.java    # [NEW] sitemap.xml endpoint
    └── service/
        ├── SiteSeoService.java        # [NEW] sitemap XML generation
        └── impl/
            └── SiteSeoServiceImpl.java

web/
├── public/
│   └── robots.txt                     # [NEW] static robots file
└── src/
    ├── main.ts                        # [MOD] register @vueuse/head plugin
    ├── views/
    │   ├── HomeView.vue               # [MOD] useHead for home meta
    │   ├── WorkDetailView.vue          # [MOD] useHead for work detail meta
    │   └── contact-us/
    │       └── ContactUs.vue          # [MOD] useHead for contact meta
    ├── composables/
    │   └── useSeoMeta.ts             # [NEW] reusable SEO head composable
    └── App.vue                        # [MOD] add <head> plugin provider
```

**Structure Decision**: 前端在 `web/src/composables/useSeoMeta.ts` 封装公共 SEO meta 注入逻辑，各视图通过 `useHead()` 调用。robots.txt 放置 `web/public/` 目录（Vite 静态资源目录）。sitemap 由后端 `SiteSeoController` 提供，遵循 RESTful 约定返回 `application/xml`。

## Complexity Tracking

> 无复杂度违规，无需追踪

---

# Phase 0: Research (Resolved — no unknowns)

spec.md Clarification 阶段已解决所有关键决策：

1. **SPA meta 注入方案** → @vueuse/head 客户端注入（Option A）
2. **sitemap 生成方式** → 后端动态接口（前端构建时无法预知所有作品 ID）
3. **robots.txt** → 静态文件放置 `web/public/`

无需额外 research，所有技术选型已有定论。

---

# Phase 1: Design & Contracts

## Data Model

无需新建数据库表。使用现有 `t_portfolio` 作品的以下字段：

| 字段 | 来源 | 用途 |
|------|------|------|
| id | portfolio.id | sitemap `<loc>` 路径 |
| title | portfolio.title | sitemap `<title>` / og:title |
| cover_image | portfolio.cover_image | og:image |
| publish_time | portfolio.publish_time | sitemap `<lastmod>` |
| category_label | portfolio.category_label | keywords / og:keywords |

### SitemapUrl 实体

```typescript
// 前端 sitemap.xml 解析用（若有需要）
interface SitemapUrl {
  loc: string           // URL: https://domain/works/{id}
  lastmod: string      // yyyy-MM-dd
  changefreq: 'weekly'
  priority: 0.8 | 1.0 | 0.6
}
```

## 接口契约

### GET /api/v1/site/sitemap.xml

**Content-Type**: `application/xml; charset=utf-8`

**Response Body** (XML):
```xml
<?xml version="1.0" encoding="UTF-8"?>
<urlset xmlns="http://www.sitemaps.org/schemas/sitemap/0.9">
  <url>
    <loc>https://www.yysj.com/</loc>
    <lastmod>2026-08-03</lastmod>
    <changefreq>weekly</changefreq>
    <priority>1.0</priority>
  </url>
  <url>
    <loc>https://www.yysj.com/works/1</loc>
    <lastmod>2026-07-28</lastmod>
    <changefreq>weekly</changefreq>
    <priority>0.8</priority>
  </url>
  <url>
    <loc>https://www.yysj.com/contact-us</loc>
    <lastmod>2026-08-03</lastmod>
    <changefreq>weekly</changefreq>
    <priority>0.6</priority>
  </url>
</urlset>
```

**Error**: 正常情况下不返回错误；作品数量为 0 时仍返回包含首页和联系页的 XML。

### robots.txt

```
User-agent: *
Allow: /
Disallow: /api/
Disallow: /manage/

Sitemap: https://www.yysj.com/api/v1/site/sitemap.xml
```

## Agent Context Update

CLAUDE.md 中增加：
```
- **FEAT-012 (进行中)**: specs/012-seo-optimization/plan.md
```
