# Feature Specification: 公司信息管理 CMS

<!-- speckit-custom-extensions: auto-injected context refs -->

## Context References

> 由 speckit-custom-extensions 在 /specify 后自动注入。如需更新引用，请修改 docs/project/ 中对应文件。

- Project Requirements: `docs/project/requirements.md`
- Project Architecture: `docs/project/architecture.md`
- Data Design: `docs/project/data-design.md`
- Interface Design: `docs/project/interface-design.md`
- Test Plan: `docs/project/test-plan.md`
- Feature Breakdown: `docs/project/feature-breakdown.md`

## Module Dependencies

- Upstream（本 feature 依赖）：FEAT-001（数据库骨架，t_company_info 表已建，JWT 鉴权已实现）
- Downstream（谁依赖本 feature）：FEAT-007（前台品牌页面）

<!-- /speckit-custom-extensions: auto-injected context refs -->

**Feature Branch**: `[005-company-management]`

**Created**: 2026-07-29

**Status**: Draft

**Input**: User description: "公司信息管理 CMS（FEAT-005）"

## User Scenarios & Testing

### User Story 1 - CMS管理员查询公司信息 (Priority: P1)

CMS管理员需要查看当前公司信息配置，以便了解官网显示的联系信息和首页Hero配置内容。

**Why this priority**: CMS管理员必须能够查看公司信息的完整内容，才能判断是否需要更新。这是CMS管理功能的基础查看能力。

**Independent Test**: 可通过JWT认证调用 `GET /api/v1/cms/company` 返回完整的CompanyInfo记录（含wechatQrcode完整URL），验证返回数据与数据库一致。

**Acceptance Scenarios**:

1. **Given** CMS管理员已登录系统，**When** 访问CMS公司信息查询接口，**Then** 返回id=1的完整公司信息记录，包含所有字段（含wechatQrcode完整URL）

2. **Given** 未登录用户访问CMS公司信息查询接口，**When** 调用 `GET /api/v1/cms/company`，**Then** 返回401未授权错误

---

### User Story 2 - CMS管理员更新公司信息 (Priority: P1)

CMS管理员需要更新公司信息，包括联系方式和首页Hero配置，更新后前台实时同步展示。

**Why this priority**: 这是CMS的核心编辑能力，管理员通过此功能维护官网对外展示的公司信息，是FEAT-005的主要价值所在。

**Independent Test**: 可通过JWT认证调用 `PUT /api/v1/cms/company` 更新字段，验证返回更新后的完整数据，且数据库updateTime自动更新。

**Acceptance Scenarios**:

1. **Given** CMS管理员已登录系统，**When** 提交完整的公司信息更新请求，**Then** 返回更新后的完整数据，数据库中updateTime自动更新为当前时间

2. **Given** CMS管理员尝试修改id字段，**When** 在请求中包含id值，**Then** id字段不被修改，仍保持为1

3. **Given** 未登录用户访问CMS公司信息更新接口，**When** 调用 `PUT /api/v1/cms/company`，**Then** 返回401未授权错误

4. **Given** CMS管理员提交无效的电话号码格式，**When** phone字段格式不符合规范，**Then** 返回400参数校验错误

5. **Given** CMS管理员提交无效的邮箱格式，**When** email字段格式不符合规范，**Then** 返回400参数校验错误

---

### User Story 3 - 前台访客查询公司信息 (Priority: P1)

前台访客可以查看公开的公司联系信息和首页Hero配置，无需登录认证。

**Why this priority**: 前台品牌页面（FEAT-007）依赖此接口获取公司信息进行展示，访客通过此接口获取联系信息和Hero内容。

**Independent Test**: 可通过公开调用 `GET /api/v1/site/company` 返回联系信息（companyName/phone/email/address）和Hero配置（heroImage/heroTitle/heroSubtitle），不返回wechatQrcode字段。

**Acceptance Scenarios**:

1. **Given** 访客访问前台公司信息查询接口，**When** 调用 `GET /api/v1/site/company`，**Then** 返回companyName、phone、email、address、heroImage、heroTitle、heroSubtitle字段，不包含wechatQrcode

2. **Given** 访客无需登录即可访问前台公司信息查询接口，**When** 调用 `GET /api/v1/site/company`，**Then** 返回200成功状态码，正常返回数据

---

### Edge Cases

- 当公司信息记录（id=1）不存在时，系统应确保数据库始终存在该记录（初始化时创建）
- 当heroImage或wechatQrcode字段为空时，前台Hero区域应优雅降级不显示图片
- 当phone或email格式校验失败时，明确返回格式错误提示，便于CMS管理员修正

## Requirements

### Functional Requirements

- **FR-001**: 系统必须提供CMS公司信息查询接口 `GET /api/v1/cms/company`，返回id=1的完整公司信息记录
- **FR-002**: CMS查询接口必须要求JWT认证，未登录返回401
- **FR-003**: CMS查询接口必须返回所有字段，含wechatQrcode完整URL
- **FR-004**: 系统必须提供CMS公司信息更新接口 `PUT /api/v1/cms/company`，接受所有可编辑字段
- **FR-005**: CMS更新接口必须要求JWT认证，未登录返回401
- **FR-006**: CMS更新接口必须忽略请求中的id字段，固定为id=1
- **FR-007**: CMS更新接口必须在更新时自动写入updateTime字段
- **FR-008**: CMS更新接口必须对phone字段进行电话格式校验（国内手机号或固话）
- **FR-009**: CMS更新接口必须对email字段进行邮箱格式校验
- **FR-010**: 系统必须提供前台公司信息查询接口 `GET /api/v1/site/company`，公开访问无需认证
- **FR-011**: 前台查询接口必须仅返回companyName、phone、email、address、heroImage、heroTitle、heroSubtitle字段
- **FR-012**: 前台查询接口必须不返回wechatQrcode字段（该字段仅CMS可见）
- **FR-013**: 公司信息表为单行配置表（id=1），不支持新增和删除操作
- **FR-014**: CMS公司信息编辑页面包含：公司名称、公司简介、联系电话、联系邮箱、公司地址、微信二维码、首页Hero配置（背景图、标题、副标题）
- **FR-015**: CMS更新公司信息时必须记录CMS_OPER级别操作日志，包含操作人、时间、变更字段

### Key Entities

- **CompanyInfo**: 公司信息实体，代表官网的公司联系信息和首页Hero配置
  - id: 主键，固定值为1
  - companyName: 公司名称，必填字段，最大100字符
  - intro: 公司简介，可选字段，长文本
  - phone: 联系电话，可选字段，有效电话格式
  - email: 联系邮箱，可选字段，有效邮箱格式
  - address: 公司地址，可选字段，最大200字符
  - wechatQrcode: 微信二维码图片URL，可选字段，有效URL格式
  - heroImage: 首页Hero背景图URL，可选字段，有效URL格式
  - heroTitle: 首页Hero标题文字，可选字段，最大100字符
  - heroSubtitle: 首页Hero副标题文字，可选字段，最大100字符
  - updateTime: 最后更新时间，自动管理

## Success Criteria

### Measurable Outcomes

- **SC-001**: CMS管理员可以在登录后5秒内查看完整的公司信息配置
- **SC-002**: CMS管理员更新公司信息后，前台页面可在下次访问时立即显示最新信息（无缓存情况）
- **SC-003**: 前台公司信息查询接口响应时间小于200ms，支持100并发访问
- **SC-004**: 所有字段格式校验错误必须明确提示具体字段和错误原因，便于CMS管理员修正

## Assumptions

- 公司信息表t_company_info已在FEAT-001初始化时创建，id=1的初始记录已存在
- JWT认证机制已在FEAT-001实现，FEAT-005直接复用
- 图片上传使用FEAT-001的预签名URL机制，FEAT-005仅存储返回的URL
- phone字段接受国内手机号（11位数字）和固话（区号-号码格式）两种形式
- 前台访客查询接口（FEAT-007消费）的数据展示样式由FEAT-007负责，FEAT-005仅提供数据接口

## Clarifications

### Session 2026-07-29

- Q-FEAT5-01: CMS更新公司信息时，各字段是否有单独的校验规则（如phone格式、email格式）？还是只要非空字符串即可？
  → A: phone为有效电话格式（国内手机号或固话），email为有效邮箱格式，其他字段为非空字符串

- Q-FEAT5-02: heroImage、wechatQrcode是否走预签名URL上传流程（FEAT-001的图片处理基础设施）？
  → A: 复用FEAT-001的 `POST /api/v1/upload/presign` 预签名上传，FEAT-005仅存储返回的URL

- Q-FEAT5-03: 前台查询接口（GET /api/v1/site/company）是否由FEAT-005还是FEAT-007实现？
  → A: FEAT-005提供该接口，FEAT-007前台品牌页面消费

- Q-FEAT5-04: CMS管理员更新公司信息时，是否需要记录操作日志到审计日志？
  → A: 需要记录CMS_OPER日志（与FEAT-004一致），Service层记录操作人、时间、变更字段
