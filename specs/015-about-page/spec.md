# Feature Specification: 公司介绍页

**Feature Branch**: `[015-about-page]`

**Created**: 2026-08-03

**Status**: Draft

**Input**: User description: "FEAT-015 公司介绍页"

## User Scenarios & Testing *(mandatory)*

### User Story 1 - 了解公司概况 (Priority: P1)

访客访问公司介绍页，快速了解公司基本信息，包括公司名称、简介、联系方式。

**Why this priority**: 公司介绍页是品牌传达的核心页面，访客了解品牌背景的主要入口。

**Independent Test**: 访问 `/about`，验证页面加载公司名称、简介、联系方式信息，无需登录或其他前置条件。

**Acceptance Scenarios**:

1. **Given** 访客访问 `/about`，**When** 页面加载完成，**Then** 显示「关于我们」标题、公司名称、公司简介文本、联系方式（电话、邮箱、地址）
2. **Given** 访客访问 `/about`，**When** 公司介绍文字较长，**Then** 文本正确换行，无截断或溢出

---

### User Story 2 - 数字滚动动画 (Priority: P2)

访客滚动到核心数据区域时，数字从 0 动态滚动到目标值，增强页面视觉冲击力。

**Why this priority**: 数字滚动动画是品牌实力的可视化呈现，传递专业感和信任感，属于高价值展示效果。

**Independent Test**: 滚动到核心数据区域，验证数字从 0 滚动到目标值，动画流畅无卡顿。

**Acceptance Scenarios**:

1. **Given** 页面首次加载，**When** 核心数据区域进入视口，**Then** 数字开始从 0 滚动到目标值，动画时长约 2 秒
2. **Given** 数字正在滚动，**When** 用户快速滚动离开区域再返回，**Then** 数字不再重新滚动（仅触发一次）

---

### User Story 3 - 团队成员展示 (Priority: P3)

访客在页面底部查看团队成员信息，包括头像、姓名、职位。

**Why this priority**: 展示团队风采，增强品牌亲和力和信任感，属于次要内容。

**Independent Test**: 滚动到团队风采区域，验证显示团队成员卡片（头像、姓名、职位）。

**Acceptance Scenarios**:

1. **Given** 访客滚动到团队风采区域，**When** 有团队成员数据，**Then** 显示团队成员卡片（头像、姓名、职位）
2. **Given** 暂无团队成员数据，**When** 页面加载，**Then** 团队风采区域不显示或显示空状态

---

### User Story 4 - 加载体验 (Priority: P2)

访客访问公司介绍页时，感受到流畅的加载体验，包括骨架屏和错误重试。

**Why this priority**: 骨架屏提供即时的视觉反馈，降低感知等待时间；错误重试保证网络异常时的可用性。

**Independent Test**: 首次加载验证骨架屏，网络异常时验证错误提示和重试按钮。

**Acceptance Scenarios**:

1. **Given** 首次访问 `/about`，**When** API 数据尚未返回，**Then** 显示骨架屏占位
2. **Given** 网络异常，**When** API 请求失败，**Then** 显示错误提示和「重试」按钮

---

### Edge Cases

- API 返回数据格式异常时，显示友好错误提示，不直接崩溃
- 公司简介文本过长（>2000 字）时，页面布局保持正常
- 联系方式字段（电话/邮箱/地址）为空时，对应项不显示
- 微信二维码字段为空时，不显示二维码图片

## Requirements *(mandatory)*

### Functional Requirements

- **FR-001**: 系统 MUST 在 `/about` 路径展示公司介绍页面，包含页面标题「关于我们」
- **FR-002**: 系统 MUST 显示公司名称（来自 `t_company_info.company_name`）
- **FR-003**: 系统 MUST 显示公司简介文本（来自 `t_company_info.intro`）
- **FR-004**: 系统 MUST 显示联系方式：电话、邮箱、地址（来自 `t_company_info` 对应字段）
- **FR-005**: 系统 MUST 在「核心数据」区域显示 4 个数字指标（固定值：10+年份、200+作品、50+客户、98%好评）
- **FR-006**: 系统 MUST 实现数字滚动动画：首次进入视口时数字从 0 滚动到目标值，仅触发一次
- **FR-007**: 系统 MUST 在「团队风采」区域展示团队成员列表（头像、姓名、职位）
- **FR-008**: 系统 MUST 在 API 加载时显示骨架屏占位
- **FR-009**: 系统 MUST 在 API 失败时显示错误提示和重试按钮
- **FR-010**: 系统 MUST 在联系方式字段为空时隐藏对应项
- **FR-011**: 系统 MUST 在页面加载时设置正确的 SEO meta（title、description、canonicalUrl）
- **FR-012**: 系统 MUST 调用 `GET /api/v1/site/company` 获取公司数据

### Key Entities *(include if feature involves data)*

- **CompanyInfo**: 公司信息实体，来源于 `t_company_info` 表单行（id=1）
  - `company_name`: 公司名称
  - `intro`: 公司简介（TEXT）
  - `phone`: 联系电话
  - `email`: 联系邮箱
  - `address`: 公司地址
  - `wechat_qrcode`: 微信二维码图片 URL（可选）

## Success Criteria *(mandatory)*

### Measurable Outcomes

- **SC-001**: 访客可在 3 秒内理解公司核心信息（名称、简介、联系方式）
- **SC-002**: 数字滚动动画流畅无卡顿，动画时长 2 秒左右
- **SC-003**: 骨架屏在 API 响应前持续显示，响应后立即消失
- **SC-004**: 页面在移动端（375px）下布局正常，无横向滚动

## Assumptions

- 核心数据指标（年份、作品数、客户数、好评率）为固定值，不从数据库读取
- 团队成员数据暂使用静态占位数据，后续 FEAT-016 扩展
- 微信二维码图片点击不可放大（仅展示）
- 公司介绍页面与首页共享同一 NavBar 和 Footer 组件
