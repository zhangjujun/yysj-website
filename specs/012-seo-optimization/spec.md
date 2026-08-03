# Feature Specification: SEO 优化

**Feature Branch**: `012-seo-optimization`

**Created**: 2026-08-03

**Status**: Draft

**Input**: User description: "FEAT-012 SEO 优化"

## User Scenarios & Testing *(mandatory)*

### User Story 1 - 搜索引擎收录 (Priority: P1)

访客（搜索引擎爬虫）访问网站时，网站提供 sitemap.xml 和 robots.txt，帮助爬虫发现和抓取所有页面。

**Why this priority**: 没有 sitemap，搜索引擎无法高效索引网站内容；没有 robots.txt，爬虫可能抓取到管理后台等不需要收录的页面。收录是 SEO 的基础。

**Independent Test**: 可通过浏览器直接访问 `/sitemap.xml` 和 `/robots.txt` 验证文件存在且内容正确。

**Acceptance Scenarios**:

1. **Given** 网站已部署，**When** 搜索引擎爬虫访问 `/robots.txt`，**Then** 返回 robots 规则文件，包含 sitemap 引用
2. **Given** 网站有作品数据，**When** 爬虫访问 `/sitemap.xml`，**Then** 返回 XML 格式的 URL 列表，包含首页、所有作品详情页、联系页面

---

### User Story 2 - 社交媒体分享 (Priority: P1)

访客在微信、微博、QQ 等社交平台分享网站页面时，分享卡片显示标题、描述和封面图，提升点击率。

**Why this priority**: 品牌官网访客主要通过社交平台分享扩散，分享卡片的视觉质量直接影响二次传播效果。

**Independent Test**: 可通过社交平台的卡片预览工具（如微信 debug 工具、Twitter Card Validator）验证卡片内容。

**Acceptance Scenarios**:

1. **Given** 用户分享首页链接到微信，**When** 微信生成预览卡片，**Then** 显示"印象品牌"标题 + 品牌描述 + 品牌封面图
2. **Given** 用户分享作品详情页到微博，**When** 微博生成预览卡片，**Then** 显示作品标题 + 作品描述 + 作品封面图
3. **Given** 用户分享联系页面到 Twitter，**When** Twitter 生成卡片，**Then** 显示"联系我们 - 印象品牌" + 描述 + 默认封面

---

### User Story 3 - 页面 SEO 元数据 (Priority: P1)

每个页面（首页、作品详情、联系页）包含正确的 title、meta description、keywords 等 SEO 元数据，提升搜索排名。

**Why this priority**: Title 和 Description 是搜索引擎结果页（SERP）显示的核心内容，直接影响排名和点击率。

**Independent Test**: 可通过浏览器开发者工具或 SEO 检测工具（如 Lighthouse、Ahrefs）验证每个页面的 meta 标签。

**Acceptance Scenarios**:

1. **Given** 用户访问首页，**When** 查看页面源码，**Then** `<title>` 为"首页 - 印象品牌"，`<meta name="description">` 包含品牌简介，`<meta name="keywords">` 包含相关关键词
2. **Given** 用户访问作品详情页（如 `/works/1`），**When** 查看页面源码，**Then** `<title>` 为"作品名称 - 印象品牌"，`<meta name="description">` 为作品简介，`<meta name="keywords">` 为作品分类关键词
3. **Given** 用户访问联系页面，**When** 查看页面源码，**Then** `<title>` 为"联系我们 - 印象品牌"，`<meta name="description">` 为联系说明

---

### User Story 4 - 结构化数据 (Priority: P2)

页面包含 JSON-LD 结构化数据，帮助搜索引擎理解页面内容的语义结构（组织信息、网站导航、作品列表）。

**Why this priority**: 结构化数据可提升搜索结果呈现效果（如富摘要卡片），增加曝光率和点击率。

**Independent Test**: 可通过 Google Rich Results Test 或 Schema.org Validator 验证 JSON-LD 语法和内容。

**Acceptance Scenarios**:

1. **Given** 用户访问首页，**When** Google 爬虫抓取页面，**Then** HTML 中包含 `<script type="application/ld+json">` 的 Organization + WebSite 结构化数据
2. **Given** 用户访问作品详情页，**When** Google 爬虫抓取页面，**Then** 包含 ItemList + BreadcrumbList 结构化数据

---

### User Story 5 - 语义化 HTML 结构 (Priority: P3)

页面使用语义化 HTML 标签（header, main, nav, article, footer），提升搜索引擎对页面结构的理解。

**Why this priority**: 语义化标签帮助搜索引擎识别页面各部分的作用（导航、内容、版权），是 SEO 的良好实践。

**Independent Test**: 可通过 HTML 验证工具或 Lighthouse 的 Accessibility 检查验证标签使用。

**Acceptance Scenarios**:

1. **Given** 用户访问任意页面，**When** 查看源码，**Then** 使用 `<header>` 包裹导航区，`<main>` 包裹主体内容，`<footer>` 包裹页脚区
2. **Given** 用户访问作品详情页，**When** 查看源码，**Then** 作品主体内容包裹在 `<article>` 标签中

---

### Edge Cases

- 作品详情页的 description 为空时：使用作品标题作为 fallback，不留空白 meta 标签
- 作品封面图为空时：使用品牌默认图作为 Open Graph og:image 的 fallback
- sitemap.xml 生成时作品数量为 0：只包含首页和静态页面，不报错
- 搜索引擎爬虫访问 `/api/*` 路径：robots.txt 中明确禁止爬取 `/api/` 路径

## Requirements *(mandatory)*

### Functional Requirements

- **FR-001**: 系统必须在 `/robots.txt` 提供爬虫规则文件，禁止爬取 `/api/`、`/manage/` 等管理路径，并引用 sitemap
- **FR-002**: 系统必须在 `/sitemap.xml` 提供 XML 格式的 URL 列表，包含首页、所有作品详情页（按 `/works/:id` 格式）、联系页面；URL 必须包含 lastmod、changefreq、priority 属性
- **FR-003**: 首页必须包含 `<title>`、"印象品牌" 品牌名、`<meta name="description">` 品牌简介、`<meta name="keywords">` 关键词，以及 Open Graph（og:title, og:description, og:image, og:url）和 Twitter Card 标签
- **FR-004**: 作品详情页必须包含动态 `<title>`（作品名称 + 品牌名）、`<meta name="description">`（作品简介或 fallback 到标题）、`<meta name="keywords">`（作品分类标签）、Open Graph 标签（使用作品封面图）
- **FR-005**: 联系页面必须包含 `<title>`、"联系我们 - 印象品牌"、`<meta name="description">` 联系说明，以及 Open Graph 标签
- **FR-006**: 首页、作品详情页必须包含 JSON-LD 结构化数据：Organization（组织信息）、WebSite（网站信息）、BreadcrumbList（面包屑导航）
- **FR-007**: 作品详情页必须包含 ItemList 结构化数据，列出作品在列表中的位置
- **FR-008**: 所有页面必须设置 `<link rel="canonical">` 标签，防止重复内容 SEO 惩罚
- **FR-009**: 作品详情页的 `<title>` 格式为"作品名称 - 印象品牌"；首页为"首页 - 印象品牌"；联系页为"联系我们 - 印象品牌"

### Key Entities *(include if feature involves data)*

- **SeoMeta**: 页面 SEO 元数据（title、description、keywords、canonicalUrl、ogImage）
- **SitemapUrl**: sitemap 中的单个 URL 条目（loc、lastmod、changefreq、priority）
- **JsonLdData**: JSON-LD 结构化数据块（@type、@id、name、url、image）

## Success Criteria *(mandatory)*

### Measurable Outcomes

- **SC-001**: Lighthouse SEO 评分在 PC 和 Mobile 两个维度均达到 95 分以上（通过 Lighthouse audit）
- **SC-002**: 所有页面（`/`, `/works/:id`, `/contact-us`）的 `<title>` 和 `<meta name="description">` 符合规范，且不遗漏、不为空
- **SC-003**: 社交平台分享首页/作品详情链接时，分享卡片完整显示标题 + 描述 + 封面图（通过各平台 debug 工具验证）
- **SC-004**: Google Rich Results Test 能正确识别并验证 Organization、WebSite、BreadcrumbList、ItemList 结构化数据
- **SC-005**: `/robots.txt` 可被正常访问，包含 sitemap 引用和 `/api/` 禁止规则
- **SC-006**: `/sitemap.xml` 包含所有需要被索引的页面 URL，且 XML 格式符合 sitemap.org 规范

## Clarifications

### Session 2026-08-03

- Q: SPA 动态 SEO Meta 标签注入方案 → A: **Option A** vue-meta 客户端注入（vue-meta/vueuse-head 库），架构与现有 Vue 3 SPA 一致，实现成本最低。robots.txt 和 sitemap.xml 作为静态文件或后端 Controller 提供。

## Assumptions

- SEO 优化以百度、Google 为目标搜索引擎
- 品牌名称"印象品牌"和 tagline 作为全站统一品牌元素
- 作品封面图、作品简介作为 og:image 和 meta description 的首选内容
- 暂无多语言需求，lang 属性固定为 zh-CN
- sitemap.xml 中的 lastmod 使用作品 publishTime 字段，changefreq 统一为 weekly，priority：首页 1.0，作品详情页 0.8，联系页 0.6
- 使用 vue-meta 或 @vueuse/head 在客户端注入动态 meta 标签（vue-meta 已被官方标记为维护状态，实际实现推荐使用 @vueuse/head 或 unhead）
