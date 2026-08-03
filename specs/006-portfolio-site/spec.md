# Feature Specification: 前台作品展示

**Feature Branch**: `[006-portfolio-site]`

**Created**: 2026-08-03

**Status**: Draft

**Input**: User description: "前台作品展示（FEAT-006）"

## User Scenarios & Testing

### User Story 1 - 访客浏览首页精选作品 (Priority: P1)

访客打开官网首页，看到精选作品九宫格展示区，点击作品卡片可进入作品详情页。

**Why this priority**: 首页精选九宫格是官网的核心视觉锚点，是品牌设计能力的第一印象，必须优先实现。

**Independent Test**: 可通过公开访问 `GET /api/v1/site/featured-works` 返回精选作品列表，3列网格布局渲染，Hover动画正常响应。

**Acceptance Scenarios**:

1. **Given** 访客访问官网首页，**When** 首页加载完成，**Then** 精选作品九宫格区域显示最多9条精选作品，3列网格布局，sort DESC + create_time DESC

2. **Given** 访客访问官网首页，**When** 精选作品卡片Hover，**Then** 显示scale(1.03)放大效果+遮罩+标题/分类/简介/查看详情

3. **Given** 精选作品数量少于9条，**When** 首页加载，**Then** 显示全部可用精选作品，不留空白占位

---

### User Story 2 - 访客浏览作品列表 (Priority: P1)

访客点击"查看全部作品"进入作品列表页，可按分类（画册设计/易拉宝设计）即时过滤，通过无限滚动加载更多作品。

**Why this priority**: 作品列表是访客探索全部作品的核心入口，分类过滤和无限滚动是行业标准体验，必须流畅无刷新。

**Independent Test**: 可通过公开访问 `GET /api/v1/site/portfolio?pageNum=1&pageSize=12&category=album` 返回分页作品列表，切换分类Tab后列表即时更新。

**Acceptance Scenarios**:

1. **Given** 访客访问作品列表页，**When** 默认加载（无category参数），**Then** 返回全部已发布作品，按sort DESC + publish_time DESC，每页12条

2. **Given** 访客点击"画册设计"分类Tab，**When** 列表过滤，**Then** 只显示category=album的已发布作品，页面不刷新，即时更新

3. **Given** 访客点击"易拉宝设计"分类Tab，**When** 列表过滤，**Then** 只显示category=rollup的已发布作品，页面不刷新，即时更新

4. **Given** 访客滚动到列表底部，**When** 触发无限滚动，**Then** 追加加载下一页12条作品，"没有更多作品了"提示在数据加载完毕后显示

5. **Given** 访客滚动到底部且无更多作品，**When** 触发无限滚动，**Then** 显示"没有更多作品了"，不再发起请求

---

### User Story 3 - 访客查看作品详情 (Priority: P1)

访客点击作品卡片进入作品详情页，查看完整设计说明、详情图组和发布信息，并通过上下篇导航浏览同类其他作品。

**Why this priority**: 作品详情是转化咨询的关键页面，访客需要完整了解作品细节后才能产生留资意愿。

**Independent Test**: 可通过公开访问 `GET /api/v1/site/portfolio/{id}` 返回完整作品详情，包含详情图组。

**Acceptance Scenarios**:

1. **Given** 访客点击作品卡片进入详情页，**When** 详情加载，**Then** 显示封面大图（coverImage全宽）、作品信息卡（标题/分类/发布时间/设计说明）

2. **Given** 作品有详情图组，**When** 详情页加载，**Then** 图组按sort ASC排列展示，可点击查看大图

3. **Given** 访客浏览作品详情页，**When** 页面加载完成，**Then** 后端异步将view_count+1，不阻塞页面返回

4. **Given** 访客访问一个已删除或未发布的作品详情，**When** 调用 `GET /api/v1/site/portfolio/{id}`，**Then** 返回404错误

---

### User Story 4 - 访客浏览同分类推荐 (Priority: P2)

访客在作品详情页底部查看同分类的其他作品推荐，点击可跳转。

**Why this priority**: 同分类推荐增加作品曝光和浏览深度，是提升留资转化的辅助功能。

**Independent Test**: 可通过公开访问 `GET /api/v1/site/portfolio/{id}/related` 返回同分类推荐作品列表。

**Acceptance Scenarios**:

1. **Given** 访客浏览作品详情页，**When** 页面底部加载，**Then** 显示同分类推荐作品3条（id≠当前作品），sort DESC

2. **Given** 当前作品无同分类其他作品，**When** 调用related接口，**Then** 返回空列表，详情页底部不显示推荐区域

---

### User Story 5 - 访客浏览作品浏览量（后台累计） (Priority: P2)

作品详情页每次访问时，后端自动累计浏览次数，不在前台展示。

**Why this priority**: 浏览量数据供CMS运营人员参考，前台不直接展示以避免负面社会证明（低浏览量影响转化）。

**Independent Test**: N/A（纯后台逻辑，无前台可见变化）

**Acceptance Scenarios**:

1. **Given** 访客访问作品详情页，**When** 页面加载完成，**Then** 后端自动将view_count+1，不影响页面响应时间

---

### Edge Cases

- 当没有任何已发布作品时，精选九宫格和作品列表均显示空状态提示，不报错
- 当作品详情图组为空时，详情页不显示图组区域，优雅降级
- 当作品description为空时，详情页不显示设计说明区域
- 无限滚动翻页到最后一页时，显示"没有更多作品了"而非继续loading
- category参数非法值（不是album/rollup）时，视为全部不过滤

## Requirements

### Functional Requirements

- **FR-001**: 系统必须提供首页精选作品接口 `GET /api/v1/site/featured-works`，返回is_featured=1且status=1的作品，最多9条，sort DESC + create_time DESC
- **FR-002**: 精选作品接口必须公开访问，无需认证
- **FR-003**: 精选作品接口必须返回id、title、category、coverImageThumb、brief字段
- **FR-004**: 系统必须提供作品列表接口 `GET /api/v1/site/portfolio`，支持pageNum、pageSize、category参数
- **FR-005**: 作品列表接口必须只返回status=1的已发布作品，sort DESC + publish_time DESC
- **FR-006**: 作品列表接口必须支持category过滤（album/rollup），不传表示全部
- **FR-007**: 作品列表接口必须分页，pageSize默认12、上限24
- **FR-008**: 系统必须提供作品详情接口 `GET /api/v1/site/portfolio/{id}`
- **FR-009**: 作品详情接口必须只返回status=1的已发布作品，已删除或未发布返回404
- **FR-010**: 作品详情接口必须返回完整字段：id、title、category、coverImage、coverImageMedium、brief、description、publishTime、viewCount、images[]
- **FR-011**: 作品详情接口必须返回详情图组images[]，按sort ASC排序
- **FR-012**: 系统必须在作品详情访问时自动将view_count+1（异步，不阻塞响应）
- **FR-013**: 系统必须提供同分类推荐接口 `GET /api/v1/site/portfolio/{id}/related`
- **FR-014**: 同分类推荐接口必须返回同category的其他已发布作品（id≠当前），limit 3，sort DESC
- **FR-015**: 同分类推荐接口必须返回id、title、category、coverImageThumb、brief字段
- **FR-016**: 所有前台作品接口必须公开访问，无需认证
- **FR-017**: 作品列表页必须支持无限滚动（前端传pageNum翻页追加模式）

### Key Entities

- **Portfolio（作品）**: 品牌设计官网的核心展示对象
  - id: 主键
  - title: 作品名称，最大100字符
  - category: 分类，album（画册设计）或rollup（易拉宝设计）
  - coverImage: 封面图URL
  - coverImageThumb: 缩略图URL（400×300）
  - coverImageMedium: 中图URL（800×600）
  - brief: 作品简介，最大200字符
  - description: 设计说明，长文本
  - status: 发布状态，0草稿/1已发布
  - isFeatured: 是否精选，0否/1是
  - sort: 排序权重
  - publishTime: 发布时间
  - viewCount: 浏览次数

- **PortfolioImage（作品图片）**: 作品详情页的图组
  - id: 主键
  - portfolioId: 关联作品ID
  - imageUrl: 图片URL（原图）
  - imageThumb: 缩略图URL
  - sort: 排序

## Success Criteria

### Measurable Outcomes

- **SC-001**: 访客可在3秒内加载完成首页精选作品九宫格（LCP≤2.0s）
- **SC-002**: 分类Tab切换时，作品列表无需页面刷新，结果即时呈现
- **SC-003**: 无限滚动加载12条作品的响应时间小于500ms
- **SC-004**: 作品详情页完整展示时间不超过2秒（含图组加载）
- **SC-005**: 90%的无限滚动操作可在1秒内完成追加加载
- **SC-006**: 所有前台作品接口支持100并发访问无错误

## Assumptions

- t_portfolio表和t_portfolio_image表已在FEAT-001创建
- 作品封面图多尺寸（thumb/medium）由FEAT-001的图片处理基础设施生成，FEAT-006仅查询现有字段
- view_count字段已在t_portfolio表存在，FEAT-006直接累加不新建字段
- 作品详情图组通过t_portfolio_image表关联查询，FEAT-006不涉及图片上传处理
- 前端无限滚动采用追加模式（pageNum递增），非下拉刷新模式
- "上下篇导航"通过同分类推荐实现（related接口），无严格意义的prev/next
- view_count不在前台详情页展示，仅在后端累计供CMS运营参考
