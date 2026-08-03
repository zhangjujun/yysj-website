# Feature Specification: 合作伙伴页

**Feature Branch**: `014-partners-page`

**Created**: 2026-08-03

**Status**: Draft

**Input**: User description: "FEAT-014 合作伙伴页"

## User Scenarios & Testing *(mandatory)*

### User Story 1 - 合作伙伴浏览 (Priority: P1)

访客访问 `/partners` 页面，查看所有合作伙伴的 Logo 展示，建立品牌信任感。

**Why this priority**: 合作伙伴展示是品牌官网的核心内容模块之一，用于向访客展示公司过往服务过的品牌客户，是建立专业信任感的重要社会证明。

**Independent Test**: 访问 `/partners`，页面正常加载，展示合作伙伴 Logo 网格，即可验证核心价值交付。

**Acceptance Scenarios**:

1. **Given** 访客打开 `/partners` 页面，**When** 页面加载完成，**Then** 显示「合作伙伴」标题和所有未删除的合作伙伴 Logo 网格
2. **Given** 合作伙伴有官网链接，**When** 访客点击 Logo，**Then** 在新标签页打开合作伙伴官网
3. **Given** 合作伙伴无官网链接，**When** 访客点击 Logo，**Then** 无跳转行为（`javascript:void(0)`）

---

### User Story 2 - 加载体验 (Priority: P2)

访客在网络较慢或首次访问时，看到骨架屏或友好的加载过程。

**Why this priority**: 合作伙伴 Logo 数量较少但图片较大，加载体验影响首屏感受。

**Independent Test**: 通过 Chrome DevTools Network 节流 3G 网络访问 `/partners`，验证骨架屏显示。

**Acceptance Scenarios**:

1. **Given** 页面数据加载中，**When** API 响应未返回，**Then** 显示骨架屏占位
2. **Given** API 请求失败，**When** 返回错误，**Then** 显示错误提示和重试按钮

---

### User Story 3 - 空状态 (Priority: P3)

当没有任何合作伙伴数据时，显示友好提示而非空白页面。

**Why this priority**: 避免空页面给访客造成困惑，维护品牌专业形象。

**Independent Test**: 后台删除所有合作伙伴后访问 `/partners`，验证空状态显示。

**Acceptance Scenarios**:

1. **Given** 没有任何合作伙伴，**When** 页面加载完成，**Then** 显示空状态插画和文案「暂无合作伙伴信息」

---

## Requirements *(mandatory)*

### Functional Requirements

- **FR-001**: 系统 MUST 在 `/partners` 页面展示所有 `is_deleted=0` 的合作伙伴 Logo，按 `sort DESC` 排序
- **FR-002**: 系统 MUST 以 4 列等高栅格布局展示合作伙伴 Logo（桌面端）
- **FR-003**: 合作伙伴 Logo 默认灰度显示，鼠标悬停时还原为彩色
- **FR-004**: 有官网链接的合作伙伴 Logo，点击时在新标签页打开链接；无链接的 Logo 不响应点击
- **FR-005**: 系统 MUST 在数据加载过程中显示骨架屏占位
- **FR-006**: 系统 MUST 在 API 请求失败时显示错误提示和重试按钮
- **FR-007**: 系统 MUST 在无数据时显示空状态插画和友好文案
- **FR-008**: 系统 MUST 支持响应式布局：平板端 3 列、移动端 2 列

### Key Entities

- **Partner**: 合作伙伴。属性：id（编号）、name（名称）、logoUrl（Logo 图片地址）、website（官网链接，可选）

## Success Criteria *(mandatory)*

### Measurable Outcomes

- **SC-001**: `/partners` 页面加载到首屏内容展示在 2 秒内完成（网络正常情况下）
- **SC-002**: 页面在桌面端（≥1200px）以 4 列布局展示合作伙伴 Logo，平板端（768-1199px）以 3 列展示，移动端（<768px）以 2 列展示
- **SC-003**: Logo hover 时 300ms 内从灰度过渡到彩色，动画流畅无卡顿
- **SC-004**: 骨架屏在数据加载期间正确显示，加载完成后自动消失

## Assumptions

- 合作伙伴数据由 CMS 后台管理（FEAT-003 已实现），前台仅读取展示
- 所有合作伙伴 Logo 图片均为正方形或接近正方形比例（高度统一由 CSS 控制）
- 后端 `GET /api/v1/partners` 接口已存在并返回 `List<SitePartnerVO>`，无需新增后端接口
- 合作伙伴数量预计在 20 个以内，单页全量展示无分页需求

## Edge Cases

- 当 Logo 图片 URL 失效或返回 404 时：显示占位灰图，保持页面布局完整
- 当合作伙伴数量极少（如 1-2 个）时：仍然按照栅格布局展示，Logo 居左对齐
- 当合作伙伴数量超过一屏时：页面可正常滚动浏览
