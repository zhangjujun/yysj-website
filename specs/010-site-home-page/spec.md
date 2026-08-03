# Feature Specification: FEAT-010 首页开发

**Feature Branch**: `[010-site-home-page]`

**Created**: 2026-08-03

**Status**: Draft

**Input**: User description: "FEAT-010 首页开发"

## Clarifications

### Session 2026-08-03

- Q: 精选作品简介（Brief）超过100字时如何处理？ → A: 前端截断（CSS 或 JS）。后端可存储更长文本，前端 Hover 时截断至100字显示。

## User Scenarios & Testing

### User Story 1 - 访客浏览首页首屏 (Priority: P1)

访客打开网站，看到首页 Hero 区域，包括全屏背景图、品牌标语和 CTA 按钮。

**Why this priority**: Hero 是用户到达网站的第一印象，承载品牌传达的核心价值，是首页存在的根本原因。

**Independent Test**: 可通过访问首页 URL `/` 完整测试，验证 Hero 区域是否正确渲染，CTA 按钮是否可点击跳转。

**Acceptance Scenarios**:

1. **Given** 用户首次访问网站，**When** 首页加载完成，**Then** Hero 区域全屏展示，包含背景图、品牌主标语和副标语
2. **Given** 用户在 Hero 区域，**When** 点击「查看作品」CTA 按钮，**Then** 页面跳转到作品列表页 `/works`
3. **Given** 首页数据加载中，**When** 尚未返回，**Then** 显示骨架屏或加载动画，不闪白

---

### User Story 2 - 访客浏览精选作品区 (Priority: P1)

访客在首页浏览精选作品展示区，看到 6 个精选作品以九宫格形式呈现。

**Why this priority**: 作品展示是品牌官网的核心目的，精选作品是首页流量的主要承接区块。

**Independent Test**: 可通过访问首页并滚动到精选作品区测试，验证作品卡片渲染和交互。

**Acceptance Scenarios**:

1. **Given** 首页精选作品有数据，**When** 页面加载完成，**Then** 展示 6 个作品卡片，3 列 x 2 行排列
2. **Given** 用户鼠标悬停在作品卡片上，**When** Hover 超过 300ms，**Then** 卡片 scale 放大到 1.03，显示半透明遮罩和作品标题
3. **Given** 用户点击作品卡片，**When** 点击完成，**Then** 跳转到该作品详情页 `/works/:id`
4. **Given** 首页精选作品无数据（is_featured=1 的作品为 0），**When** 页面加载，**Then** 精选作品区显示空状态「暂无精选作品」

---

### User Story 3 - 访客浏览服务领域区 (Priority: P2)

访客在首页浏览服务领域展示区，看到三个服务类别的介绍。

**Why this priority**: 传递品牌专业能力，帮助访客快速了解服务范围，是品牌传达的辅助模块。

**Independent Test**: 可通过滚动到服务领域区测试，验证三栏布局和文案内容。

**Acceptance Scenarios**:

1. **Given** 首页加载完成，**When** 用户滚动到服务领域区，**Then** 展示三栏：画册设计、品牌视觉、易拉宝设计
2. **Given** 服务领域区展示，**When** 页面进入视口，**Then** 每栏依次淡入动画（间隔 100ms）

---

### User Story 4 - 访客浏览合作伙伴区 (Priority: P2)

访客在首页底部区域浏览合作伙伴 Logo 横向滚动展示。

**Why this priority**: 增强品牌可信度，展示已有客户/合作伙伴案例。

**Independent Test**: 可通过滚动到合作伙伴区测试，验证 Logo 列表和横滚动画。

**Acceptance Scenarios**:

1. **Given** 首页合作伙伴有数据，**When** 页面加载，**Then** Logo 以灰度横滚动画展示
2. **Given** 用户鼠标悬停在 Logo 上，**When** Hover，**Then** Logo 取消灰度滤镜，恢复彩色
3. **Given** 首页合作伙伴无数据，**When** 页面加载，**Then** 合作伙伴区不显示（完全隐藏，不占位）

---

### User Story 5 - 访客浏览 Footer (Priority: P3)

访客在首页底部浏览 Footer 区域，包括联系方式和版权信息。

**Why this priority**: 提供联系方式是转化漏斗的最后一环，版权信息是法律合规要求。

**Independent Test**: 可通过滚动到页面底部测试，验证 Footer 内容。

**Acceptance Scenarios**:

1. **Given** 首页加载完成，**When** 用户滚动到页面底部，**Then** Footer 显示公司联系方式（电话、邮箱、地址）和版权信息
2. **Given** 公司信息未配置，**When** Footer 渲染，**Then** Footer 优雅降级，显示「联系我们」文字代替空数据

---

### Edge Cases

- 首页 API 请求超时（>10s）：显示错误提示「首页加载失败，请刷新重试」，不阻塞页面其他内容
- 图片 CDN 不可用：使用占位图（灰色背景 + 品牌图标），不显示破图
- 移动端（<768px）：Hero 区标语字号缩小，精选作品 1 列展示，服务领域 1 列展示，合作伙伴 Logo 缩小
- 浏览器 JavaScript 被禁用：Hero 区域静态展示，CTA 按钮不可用，骨架屏降级为静态占位

---

## Requirements

### Functional Requirements

- **FR-001**: 首页必须从 `GET /api/v1/site/home` 加载聚合数据，包括 Hero 配置、精选作品、合作伙伴
- **FR-002**: Hero 区域必须全屏展示（100vh），包含背景图、主标语、副标语、CTA 按钮
- **FR-003**: CTA 按钮点击后必须跳转到作品列表页 `/works`
- **FR-004**: 精选作品区必须以九宫格形式展示，最多 6 个作品，3 列 x 2 行
- **FR-005**: 作品卡片 Hover 时必须显示遮罩层，包含作品标题、分类、简介。简介文本前端截断至100字（后端可存储更长文本）
- **FR-006**: 点击作品卡片必须跳转到作品详情页 `/works/:id`
- **FR-007**: 服务领域区必须展示三个服务类别：画册设计、品牌视觉、易拉宝设计
- **FR-008**: 合作伙伴区必须以横向无限滚动动画展示 Logo（灰度变彩色 on Hover）
- **FR-009**: Footer 必须展示公司联系方式（电话、邮箱、地址）和版权信息
- **FR-010**: 首页必须在移动端（<768px）正确响应式展示：单列布局、字体缩小

### Key Entities

- **SiteHomeVO（首页聚合数据）**: 从 `/api/v1/site/home` 返回，包含 Hero 配置、精选作品列表、合作伙伴列表
- **Hero 配置**: 包含 title（主标语）、subtitle（副标语）、image（背景图 URL）
- **FeaturedWork（精选作品）**: 包含 id、title、category、coverThumb、coverMedium、brief
- **Partner（合作伙伴）**: 包含 id、name、logoUrl

---

## Success Criteria

### Measurable Outcomes

- **SC-001**: 首页首屏加载时间（LCP）≤ 2.0 秒（在 4G 网络下测试）
- **SC-002**: 精选作品卡片 Hover 动画流畅度 ≥ 30fps，无卡顿
- **SC-003**: 页面在 375px 移动端宽度下无横向滚动
- **SC-004**: 合作伙伴 Logo 横滚动画自动循环，不中断、不跳跃
- **SC-005**: 页面所有图片进入视口后才加载（懒加载）

---

## Assumptions

- 首页数据全部来自已有 API `GET /api/v1/site/home`（FEAT-007 已实现），FEAT-010 为纯前端页面开发
- Hero 背景图、服务领域文案为静态配置（前端写死或 CMS 配置），不来自 API
- 作品详情页跳转依赖 FEAT-012（作品详情页），当前跳转链接可先写死为 `/works/:id`，FEAT-012 实现后联调
- 图片 CDN 使用已有腾讯云 COS/OSS 配置，无需额外开发
