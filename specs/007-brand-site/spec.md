# Feature Specification: 前台品牌页面

**Feature Branch**: `[007-brand-site]`

**Created**: 2026-08-03

**Status**: Draft

**Input**: User description: "FEAT-007 前台品牌页面..."

## Context References

| Category | Source | Key Points |
|----------|--------|------------|
| Requirements | `docs/project/requirements.md` | REQ-001 (Hero区), REQ-007 (合作伙伴), REQ-015 (公司信息), REQ-016 (移动端), REQ-018 (LCP性能) |
| Architecture | `docs/project/architecture.md` | MOD-SITE, MOD-COMPANY, MOD-PARTNER |
| Interface Design | `docs/project/interface-design.md` | IF-EXT-003 (首页聚合), IF-EXT-006 (合作伙伴列表), IF-EXT-007 (公司信息) |
| Data Design | `docs/project/data-design.md` | ENT-003 (Partner), ENT-004 (CompanyInfo) |
| Test Plan | `docs/project/test-plan.md` | AC-01, AC-08, AC-10, AC-11, AC-12, TC-001, TC-008 |

## Module Dependencies

- **Upstream**: FEAT-001 (数据库骨架), FEAT-003 (Partner CMS), FEAT-005 (CompanyInfo CMS)
- **Downstream**: 无（叶子feature）
- **接口消费**: FEAT-006 siteFeaturedWorks 接口（首页聚合代理）

## User Scenarios & Testing

### User Story 1 - 访客浏览首页Hero区 (Priority: P1)

访客打开官网首页，看到全屏Hero区（背景图+品牌标语+副标题），点击CTA按钮"查看全部作品→"进入作品列表页。

**Why this priority**: Hero区是官网的第一印象，是品牌调性的核心载体，必须优先实现。

**Independent Test**: 可通过公开访问 `GET /api/v1/site/home` 返回首页聚合数据，包含Hero配置（heroImage/heroTitle/heroSubtitle）。

**Acceptance Scenarios**:

1. **Given** 访客访问官网首页，**When** 首页加载完成，**Then** Hero区显示后台配置的背景图（heroImage），若未配置则显示品牌主色调纯色背景

2. **Given** 访客访问官网首页，**When** Hero区加载，**Then** 显示品牌标语（heroTitle）和副标题（heroSubtitle），若未配置则显示默认文案

3. **Given** 访客访问官网首页，**When** 点击CTA按钮，**Then** 跳转至作品列表页

4. **Given** 访客滚动页面，**When** 导航栏离开Hero区顶部，**Then** 导航栏从透明渐变为纯白带阴影

---

### User Story 2 - 访客浏览合作伙伴 (Priority: P1)

访客点击导航"合作伙伴"进入合作伙伴页，看到4列等高Logo栅格展示，点击Logo可跳转至合作伙伴官网。

**Why this priority**: 合作伙伴展示是建立品牌信任的重要元素，帮助访客了解公司实力。

**Independent Test**: 可通过公开访问 `GET /api/v1/partners` 返回合作伙伴列表，4列栅格布局渲染。

**Acceptance Scenarios**:

1. **Given** 访客访问合作伙伴页，**When** 页面加载完成，**Then** 显示合作伙伴Logo等高栅格4列展示，sort DESC

2. **Given** 访客Hover合作伙伴Logo，**When** 鼠标悬停，**Then** 显示品牌名称Tooltip

3. **Given** 访客点击合作伙伴Logo，**When** 点击完成，**Then** 新窗口打开合作伙伴官网链接（partnerWebsite）

4. **Given** 合作伙伴数量为0，**When** 页面加载，**Then** 显示空状态提示"暂无合作伙伴"

---

### User Story 3 - 访客查看公司联系信息 (Priority: P1)

访客点击导航"联系我们"或滚动至Footer，看到公司名称、简介、电话、邮箱、地址等联系信息。

**Why this priority**: 联系信息是访客转化为客户的关键入口，必须准确展示。

**Independent Test**: 可通过公开访问 `GET /api/v1/site/company` 返回公司联系信息（不含微信二维码）。

**Acceptance Scenarios**:

1. **Given** 访客访问联系我们页，**When** 页面加载，**Then** 显示公司名称、简介、电话、邮箱、地址

2. **Given** 访客浏览任意前台页面，**When** 滚动至Footer，**Then** Footer显示公司名称+联系电话+邮箱+地址

3. **Given** 公司信息未完整配置，**When** 页面加载，**Then** 已配置的字段正常展示，未配置字段不显示占位符

---

### User Story 4 - 访客浏览首页聚合数据 (Priority: P1)

访客打开官网首页，前端通过 `GET /api/v1/site/home` 一次性获取首页所需全部数据（Hero配置+精选作品+合作伙伴），无需多次请求。

**Why this priority**: 减少前端请求次数，提升首屏加载速度，是性能优化的关键。

**Independent Test**: 可通过公开访问 `GET /api/v1/site/home` 返回完整首页聚合数据。

**Acceptance Scenarios**:

1. **Given** 访客访问官网首页，**When** 首页加载，**Then** 前端通过单个接口获取Hero配置+精选作品+合作伙伴数据，无需多次请求

2. **Given** 访客访问官网首页，**When** 首页数据加载，**Then** 精选作品来自FEAT-006接口（siteFeaturedWorks），合作伙伴最多20条，sort DESC

---

### Edge Cases

- 当Hero区未配置（heroImage/heroTitle/heroSubtitle均为空）时，显示默认占位图和默认文案"专业品牌设计服务"
- 当合作伙伴website字段为空时，Logo不可点击
- 当公司信息phone/email/address任一字段为空时，该字段不展示，不显示"暂无"占位符
- Footer不展示微信二维码（wechatQrcode字段仅CMS可见）
- 首页聚合接口返回的精选作品由FEAT-006接口代理，若FEAT-006未完成或无精选作品时返回空数组

## Requirements

### Functional Requirements

- **FR-001**: 系统必须提供首页聚合数据接口 `GET /api/v1/site/home`，返回公司信息（Hero配置+联系信息）+ 精选作品 + 合作伙伴列表
- **FR-002**: 首页聚合接口必须公开访问，无需认证
- **FR-003**: 首页聚合接口必须返回heroImage、heroTitle、heroSubtitle字段（来自公司信息表）
- **FR-004**: 首页聚合接口必须返回精选作品列表（代理FEAT-006的siteFeaturedWorks接口结果，最多9条）
- **FR-005**: 首页聚合接口必须返回合作伙伴列表（name/logo/website，sort DESC，最多20条）
- **FR-006**: 系统必须提供公司信息接口 `GET /api/v1/site/company`，返回companyName/intro/phone/email/address，不包含wechatQrcode
- **FR-007**: 公司信息接口必须公开访问，无需认证
- **FR-008**: 系统必须提供合作伙伴列表接口 `GET /api/v1/partners`，返回未删除合作伙伴（id/name/logo/website/sort），sort DESC，最多20条
- **FR-009**: 合作伙伴列表接口必须公开访问，无需认证
- **FR-010**: Hero区背景图为空时，显示品牌主色调纯色背景（非空白）
- **FR-011**: Hero区标题/副标题为空时，显示默认文案"专业品牌设计服务"
- **FR-012**: Footer展示公司名称+联系电话+邮箱+地址，不展示微信二维码

### Key Entities

- **CompanyInfo（公司信息）**: 首页Hero配置和联系信息的数据源
  - heroImage: Hero背景图URL
  - heroTitle: Hero标题
  - heroSubtitle: Hero副标题
  - companyName: 公司名称
  - intro: 公司简介
  - phone: 联系电话
  - email: 联系邮箱
  - address: 公司地址
  - wechatQrcode: 微信二维码（仅CMS可见，前台不展示）

- **Partner（合作伙伴）**: 官网展示的合作企业
  - name: 合作伙伴名称
  - logo: Logo URL
  - website: 官网链接（可空）
  - sort: 排序权重

## Success Criteria

### Measurable Outcomes

- **SC-001**: 首页完整展示时间不超过2秒（含Hero区+精选作品九宫格）
- **SC-002**: 合作伙伴Logo栅格在375px宽度下自动适配为2列，无横向滚动
- **SC-003**: 首页首屏LCP≤2.0s（通过聚合接口减少请求次数）
- **SC-004**: 合作伙伴页4列栅格加载时间不超过500ms

## Assumptions

- t_partner表和t_company_info表已在FEAT-003/FEAT-005创建，无数据库迁移需求
- FEAT-006的siteFeaturedWorks接口在FEAT-007实现时已就绪（或可降级为空数组）
- Hero区动画（导航栏透明→纯白渐变）由前端实现，后端仅提供数据
- 合作伙伴Logo栅格等高布局由前端CSS实现（object-fit: contain）
- 前台为纯展示功能，无认证需求
- Q-FEAT7-01（视频背景）：暂不支持视频背景，使用静态图
- Q-FEAT7-02（微信二维码）：Footer不展示微信二维码，仅CMS后台可见
