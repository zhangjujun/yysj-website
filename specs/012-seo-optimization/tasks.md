# Tasks: SEO 优化

**Feature**: FEAT-012 SEO 优化
**Plan**: [plan.md](./plan.md)
**Spec**: [spec.md](./spec.md)

## Overview

FEAT-012 为前台品牌官网 SEO 优化，包含 robots.txt、sitemap.xml、动态 meta 标签（Open Graph + Twitter Card）、JSON-LD 结构化数据和语义化 HTML。

**用户故事**：
- US1: 搜索引擎收录 (P1) — robots.txt + sitemap.xml
- US2: 页面 SEO 元数据 (P1) — title + description + keywords + canonical
- US3: 社交媒体分享 (P1) — Open Graph + Twitter Card
- US4: 结构化数据 (P2) — JSON-LD (Organization, WebSite, BreadcrumbList, ItemList)
- US5: 语义化 HTML (P3) — header/main/nav/article/footer

---

## Phase 1: Setup

### 1.1 Install Dependencies

- [X] T001 Install `@vueuse/head` package in `web/` (run `npm install @vueuse/head` in web/)

---

## Phase 2: Backend Sitemap (Foundation for US1)

### 2.1 Backend Service

- [X] T002 [P] Create `SiteSeoService.java` interface in `backend/src/main/java/com/yysj/modules/site/service/`
- [X] T003 [P] Create `SiteSeoServiceImpl.java` in `backend/src/main/java/com/yysj/modules/site/service/impl/` with `getSitemapXml()` method — query portfolio table for id/title/publish_time, generate XML string per sitemap.org schema
- [X] T004 Create `SiteSeoController.java` in `backend/src/main/java/com/yysj/modules/site/controller/` with `GET /api/v1/site/sitemap.xml` returning `Content-Type: application/xml`

---

## Phase 3: US1 - robots.txt (Independent)

### 3.1 Static File

- [X] T005 [P] Create `web/public/robots.txt` with User-agent: *, Allow: /, Disallow: /api/ /manage/, Sitemap: reference

---

## Phase 4: US2 - SEO Meta Tags

### 4.1 Shared Composable

- [X] T006 [P] Create `web/src/composables/useSeoMeta.ts` with TypeScript interfaces (SeoMeta) and reusable `useHead()` calls for title, description, keywords, canonical

### 4.2 HomeView

- [X] T007 [US2] Add `useSeoMeta()` call in `web/src/views/HomeView.vue` — title="首页 - 印象品牌", description from brand intro, keywords="品牌设计,视觉设计"

### 4.3 WorkDetailView

- [X] T008 [US2] Add `useSeoMeta()` call in `web/src/views/WorkDetailView.vue` — title="{work.title} - 印象品牌", description=work.brief or title, keywords=work.categoryLabel

### 4.4 ContactUs

- [X] T009 [US2] Add `useSeoMeta()` call in `web/src/views/contact-us/ContactUs.vue` — title="联系我们 - 印象品牌", description="欢迎联系印象品牌"

### 4.5 Canonical Links

- [X] T010 [US2] Add canonical link tag via useHead() in all three views (HomeView, WorkDetailView, ContactUs)

---

## Phase 5: US3 - Open Graph + Twitter Card

### 5.1 OG Tags

- [X] T011 [US3] Add og:title, og:description, og:image, og:url, twitter:card via useHead() in HomeView.vue (use brand heroImage as og:image, brand intro as og:description)
- [X] T012 [US3] Add og:title, og:description, og:image, og:url, twitter:card via useHead() in WorkDetailView.vue (use work.coverImage as og:image)
- [X] T013 [US3] Add og:title, og:description, og:image, og:url, twitter:card via useHead() in ContactUs.vue (use brand heroImage as fallback og:image)

---

## Phase 6: US4 - JSON-LD Structured Data

### 6.1 HomeView JSON-LD

- [X] T014 [US4] Add Organization + WebSite + BreadcrumbList JSON-LD `<script type="application/ld+json">` via useHead() in HomeView.vue

### 6.2 WorkDetailView JSON-LD

- [X] T015 [US4] Add ItemList + BreadcrumbList JSON-LD `<script type="application/ld+json">` via useHead() in WorkDetailView.vue

---

## Phase 7: US5 - Semantic HTML

### 7.1 NavBar Semantic Tags

- [X] T016 [US5] Wrap NavBar content in `<header>` and `<nav>` tags in `web/src/components/NavBar.vue`

### 7.2 WorkDetailView Article Tag

- [X] T017 [US5] Wrap main work content in `<article>` tag in `web/src/views/WorkDetailView.vue`

---

## Phase 8: Build & Verification

### 8.1 Build

- [X] T018 Build project with `npm run build` in `web/` and verify BUILD SUCCESS

### 8.2 Manual Verification

- [ ] T019 [P] Verify `/robots.txt` accessible, contains sitemap reference and Disallow rules
- [ ] T020 [P] Verify `/api/v1/site/sitemap.xml` returns valid XML with all portfolio URLs
- [ ] T021 Verify all three pages have correct `<title>` and `<meta name="description">` via browser DevTools
- [ ] T022 Verify Open Graph and Twitter Card meta tags present via browser DevTools
- [ ] T023 Verify JSON-LD structured data present and valid via Google Rich Results Test
- [ ] T024 Verify Lighthouse SEO score ≥ 95 on `/`, `/works/1`, `/contact-us`

---

## Dependencies

```
T001 (@vueuse/head install)
  └─ T006 (useSeoMeta composable)
       ├─ T007 (HomeView SEO meta)
       ├─ T008 (WorkDetailView SEO meta)
       ├─ T009 (ContactUs SEO meta)
       └─ T010 (canonical links) → done alongside T007-T009

T002 (SiteSeoService) → T003 (SiteSeoServiceImpl) → T004 (SiteSeoController)
  └─ T005 (robots.txt — independent, no backend needed)

T002-T004 (backend sitemap) + T001 (frontend package)
  └─ Phase 3/4 can start independently once T001 is done

T007 → T011 (OG builds on SEO meta)
T008 → T012 (OG builds on SEO meta)
T009 → T013 (OG builds on SEO meta)
T007 → T014 (JSON-LD builds on SEO meta)
T008 → T015 (JSON-LD builds on SEO meta)
T007-T009 → T016 (semantic HTML — NavBar needs view mount context)
T008 → T017 (article tag in WorkDetailView)
```

**Parallel execution**: T002 & T003 can run in parallel (SiteSeoService vs SiteSeoServiceImpl), T006-T010 can run in parallel with backend work once T001 is done. T019 & T020 are independent manual checks.

---

## Independent Test Criteria

| User Story | Test Criteria |
|------------|---------------|
| US1 (robots.txt + sitemap) | 访问 `/robots.txt` 显示正确规则；访问 `/api/v1/site/sitemap.xml` 返回符合 sitemap.org 规范的 XML |
| US2 (SEO meta) | 三页面 `<title>` 和 `<meta name="description">` 均存在且非空 |
| US3 (OG + Twitter) | 三页面的 og:title, og:description, og:image, twitter:card 均存在 |
| US4 (JSON-LD) | Google Rich Results Test 验证 Organization/WebSite/ItemList 结构化数据通过 |
| US5 (Semantic HTML) | NavBar 包含 `<header>` + `<nav>`，WorkDetailView 包含 `<article>` |

---

## Summary

- **Total tasks**: 24
- **Parallel opportunities**: 5 (T002&T003, T005, T019&T020, T007-T010, T011-T013)
- **MVP scope**: T001 → T002 → T003 → T004 → T005 → T006 → T007 → T008 → T009 → T010 → T018 (US1+US2 foundation + build)
- **Post-implementation**: T019-T024 are manual verification tasks
