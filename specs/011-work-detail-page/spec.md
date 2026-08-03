# Feature Specification: 作品详情页

**Feature Branch**: `[011-work-detail-page]`

**Created**: 2026-08-03

**Status**: Draft

**Input**: User description: "FEAT-011 作品详情页"

## User Scenarios & Testing

### User Story 1 - 访客查看作品详情 (Priority: P1)

访客从首页精选作品九宫格或作品列表页点击作品卡片，进入作品详情页，查看完整设计说明、详情图组和发布信息。

**Why this priority**: 作品详情是转化咨询的关键页面，访客需要完整了解作品细节后才能产生留资意愿。

**Independent Test**: 可通过访问 `/works/1` 验证详情页完整渲染，包含封面大图、作品信息卡、图组、同分类推荐。

**Acceptance Scenarios**:

1. **Given** 访客访问 `/works/{id}`，**When** 页面加载完成，**Then** 显示封面大图（coverImage，全宽展示）、作品信息卡（标题/分类标签/发布时间/浏览次数/设计说明）

2. **Given** 作品有详情图组（images[]），**When** 详情页加载，**Then** 图组按 sort ASC 排列展示，可左右翻页浏览

3. **Given** 作品无详情图组（images[]为空），**When** 详情页加载，**Then** 图组区域不显示，页面正常展示

4. **Given** 作品无设计说明（description为空），**When** 详情页加载，**Then** 设计说明区域不显示

5. **Given** 访客访问一个不存在的作品ID，**When** 页面加载，**Then** 显示"作品不存在或已下架"提示

---

### User Story 2 - 访客浏览同分类推荐 (Priority: P1)

访客在作品详情页底部查看同分类的其他作品推荐，点击可跳转。

**Why this priority**: 同分类推荐增加作品曝光和浏览深度，是提升留资转化的辅助功能。

**Independent Test**: 可通过访问 `/works/1` 验证底部显示同分类推荐 3 条（id ≠ 当前作品）。

**Acceptance Scenarios**:

1. **Given** 访客浏览作品详情页，**When** 页面底部加载，**Then** 显示同分类推荐作品 3 条（id ≠ 当前作品），sort DESC

2. **Given** 当前作品无同分类其他作品，**When** 详情页加载，**Then** 底部推荐区域不显示（完全隐藏）

3. **Given** 访客点击推荐作品卡片，**When** 点击完成，**Then** 跳转至该作品详情页 `/works/{id}`

---

### User Story 3 - 访客浏览图组大图 (Priority: P2)

访客点击详情页图组中的某张图片，弹出大图查看器，可左右翻页浏览全部图片。

**Why this priority**: 图组大图查看是设计作品展示的标准需求，访客需要看清细节。

**Independent Test**: 可通过点击图组图片触发大图弹窗，验证左右翻页和关闭功能。

**Acceptance Scenarios**:

1. **Given** 访客在作品详情页，**When** 点击图组中某张图片，**Then** 弹出大图弹窗（遮罩层 + 全屏大图）

2. **Given** 大图弹窗已打开，**When** 点击左右翻页按钮或键盘左右键，**Then** 切换显示上/下一张图片，循环浏览

3. **Given** 大图弹窗已打开，**When** 点击遮罩层或关闭按钮或按 ESC 键，**Then** 关闭弹窗

---

### User Story 4 - 访客返回作品列表 (Priority: P2)

访客在详情页可通过导航或浏览器返回回到作品列表页。

**Why this priority**: 访客看完一个作品后需要能方便地继续浏览其他作品。

**Independent Test**: 可通过点击导航栏"作品"或浏览器返回按钮返回列表页，位置应保持。

**Acceptance Scenarios**:

1. **Given** 访客在作品详情页，**When** 点击导航栏"作品"链接，**Then** 返回作品列表页 `/works`

2. **Given** 访客在作品详情页，**When** 点击浏览器返回按钮，**Then** 返回上一页（来源页）

---

### Edge Cases

- 当作品 status ≠ 1（草稿或已删除）时，访问详情页返回 404，显示"作品不存在或已下架"
- 当作品有 coverImage 但 coverImageMedium 为空时，详情页使用 coverImage 作为大图
- 当作品浏览量（viewCount）为 0 时，显示"0 次浏览"而非隐藏
- 图组只有 1 张图片时，不显示左右翻页按钮
- 推荐作品不足 3 条时，显示实际条数

## Requirements

### Functional Requirements

- **FR-001**: 作品详情页路由为 `/works/{id}`，id 为作品主键
- **FR-002**: 详情页必须从 `GET /api/v1/site/portfolio/{id}` 加载完整作品数据
- **FR-003**: 详情页必须公开访问，无需认证
- **FR-004**: 详情页必须展示封面大图（coverImage，全宽）、标题、分类标签、发布时间、浏览次数、设计说明
- **FR-005**: 详情页必须展示详情图组（images[]），按 sort ASC 排列
- **FR-006**: 详情图组支持点击大图弹窗查看，支持左右翻页和关闭
- **FR-007**: 详情页底部必须展示同分类推荐（`GET /api/v1/site/portfolio/{id}/related`），最多 3 条
- **FR-008**: 推荐作品点击后跳转到对应 `/works/{id}`
- **FR-009**: 无同分类推荐时，底部推荐区域完全隐藏
- **FR-010**: 作品不存在或已下架时，显示"作品不存在或已下架"提示，不报错
- **FR-011**: 详情页须在移动端（<768px）正确响应式展示

### Key Entities

- **Portfolio（作品）**: 品牌设计官网的核心展示对象
  - id: 主键
  - title: 作品名称，最大 100 字符
  - category: 分类，album（画册设计）或 rollup（易拉宝设计）
  - coverImage: 封面图 URL
  - coverImageMedium: 封面中图 URL（800×600）
  - brief: 作品简介，最大 200 字符
  - description: 设计说明，长文本
  - publishTime: 发布时间
  - viewCount: 浏览次数

- **PortfolioImage（作品图片）**: 作品详情页的图组
  - id: 主键
  - portfolioId: 关联作品 ID
  - imageUrl: 图片 URL（原图）
  - imageThumb: 缩略图 URL
  - sort: 排序

## Success Criteria

### Measurable Outcomes

- **SC-001**: 作品详情页完整展示时间不超过 2 秒（LCP ≤ 2.0s）
- **SC-002**: 图组大图弹窗打开时间不超过 200ms
- **SC-003**: 详情页在 375px 移动端宽度下无横向滚动
- **SC-004**: 推荐作品区域在无数据时完全隐藏，不占位

## Assumptions

- 作品详情接口 `GET /api/v1/site/portfolio/{id}` 已在 FEAT-006 实现
- 同分类推荐接口 `GET /api/v1/site/portfolio/{id}/related` 已在 FEAT-006 实现
- t_portfolio 表和 t_portfolio_image 表已在 FEAT-001 创建
- view_count 在作品详情访问时由后端自动 +1（FEAT-006 已实现），前台仅展示 viewCount 字段
- 图组大图弹窗使用 Element Plus Image 组件或自定义实现
- 作品列表页 `/works` 已在 FEAT-006 实现，FEAT-011 仅实现详情页 `/works/{id}`
