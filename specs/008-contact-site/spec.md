# Feature Specification: 联系留资与前台

**Feature Branch**: `[002-portfolio-cms-management]`

**Created**: 2026-08-03

**Status**: Draft

**Input**: User description: "FEAT-008 联系留资与前台..."

## Context References

| Category | Source | Key Points |
|----------|--------|------------|
| Requirements | `docs/project/requirements.md` | REQ-008 (联系表单), REQ-009 (频率限制), REQ-014 (CMS留言), REQ-020 (XSS防护) |
| Architecture | `docs/project/architecture.md` | MOD-MESSAGE, MOD-SITE |
| Interface Design | `docs/project/interface-design.md` | IF-EXT-008 (提交留言) |
| Data Design | `docs/project/data-design.md` | ENT-005 (ContactMessage) |
| Test Plan | `docs/project/test-plan.md` | AC-09 (联系表单提交) |

## Module Dependencies

- **Upstream**: FEAT-001 (数据库骨架), FEAT-004 (留言CMS), FEAT-007 (公司信息API)
- **Downstream**: 无（叶子feature）
- **接口消费**: FEAT-004 ContactController（POST /api/v1/contact）

## User Scenarios & Testing

### User Story 1 - 访客提交联系留言 (Priority: P1)

访客在官网"联系我们"页面填写姓名、邮箱、需求描述，点击提交按钮，留言成功入库。

**Why this priority**: 联系表单是官网获客转化的核心入口，是项目建设的业务目标之一。

**Independent Test**: 可通过公开访问 `POST /api/v1/contact` 提交留言，频率限制可通过连续提交验证。

**Acceptance Scenarios**:

1. **Given** 访客访问联系我们页，**When** 页面加载，**Then** 显示联系表单（姓名+邮箱+需求描述+提交按钮）

2. **Given** 访客填写表单并提交，**When** 输入有效（姓名2-50字符、邮箱格式、留言≤500字符），**Then** 留言成功，页面显示"留言已提交，我们会尽快联系您"

3. **Given** 访客填写表单并提交，**When** 姓名超过50字符，**Then** 前端校验提示"姓名不超过50字符"

4. **Given** 访客填写表单并提交，**When** 邮箱格式无效，**Then** 前端校验提示"请输入有效邮箱"

5. **Given** 访客填写表单并提交，**When** 留言超过500字符，**Then** 前端校验提示"留言不超过500字符"

6. **Given** 同一IP在60秒内第4次提交，**When** 点击提交，**Then** 后端返回429，前端提示"操作过于频繁，请稍后再试"

---

### User Story 2 - 访客查看公司联系信息 (Priority: P2)

访客在联系我们页面看到公司联系信息（可选，FEAT-007 API）。

**Why this priority**: 提供多渠道联系方式，提升用户体验。

**Acceptance Scenarios**:

1. **Given** 访客访问联系我们页，**When** 页面加载，**Then** 可选展示公司名称+电话+邮箱+地址

2. **Given** 公司信息未配置，**When** 页面加载，**Then** 联系信息区域不显示或显示友好提示

---

### Edge Cases

- 表单提交时 XSS 注入尝试：后端 HtmlUtils.escape 处理，不入库恶意脚本
- 网络错误导致提交失败：前端显示"提交失败，请稍后重试"
- 留言频率超限后等待60秒：计数器重置，可再次提交

## Requirements

### Functional Requirements

- **FR-001**: 系统必须提供前台联系表单，包含姓名（2-50字符）、邮箱（有效格式）、需求描述（≤500字符）三个字段
- **FR-002**: 联系表单必须调用 `POST /api/v1/contact` 提交留言
- **FR-003**: 联系表单提交必须经过前端格式校验，校验失败不允许提交
- **FR-004**: 留言频率限制为同一IP 60秒内最多3次，超限后端返回 HTTP 429
- **FR-005**: 留言提交成功后在页面显示"留言已提交，我们会尽快联系您"提示
- **FR-006**: 留言提交成功后表单必须重置
- **FR-007**: 邮件通知功能（Q-03 待确认）：若实现，留言提交成功后发送邮件通知管理员

### Key Entities

- **ContactMessage（联系留言）**: 访客提交的联系信息
  - name: 联系人姓名
  - email: 联系邮箱
  - message: 需求描述
  - isRead: 已读状态
  - createTime: 创建时间

## Success Criteria

### Measurable Outcomes

- **SC-001**: 表单提交成功率 ≥ 99%（正常网络条件下）
- **SC-002**: 前端校验响应时间 < 100ms
- **SC-003**: 频率限制生效，60秒内第4次提交返回 429

## Assumptions

- FEAT-004 的 ContactController、ContactService 已实现，无需重复开发
- t_contact_message 表已在 FEAT-001 创建，无数据库迁移需求
- 邮件通知（Q-03）暂不实现，待产品确认
- 前台为纯展示功能，无认证需求
