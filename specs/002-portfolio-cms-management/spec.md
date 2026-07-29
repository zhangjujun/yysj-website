# Feature Specification: 作品管理 CMS

<!-- speckit-custom-extensions: auto-injected context refs -->

## Context References

> 由 speckit-custom-extensions 在 /specify 后自动注入。如需更新引用，请改 docs/project/ 下对应文件。

- Project Requirements: `docs/project/requirements.md`
- Project Architecture: `docs/project/architecture.md`
- Data Design: `docs/project/data-design.md`
- Interface Design: `docs/project/interface-design.md`
- Test Plan: `docs/project/test-plan.md`
- Feature Breakdown: `docs/project/feature-breakdown.md`

## Module Dependencies

- Upstream（本 feature 依赖谁）：_请人工填充（参考 feature-breakdown.md 中本 Feature ID 的依赖列）_
- Downstream（谁依赖本 feature）：_请人工填充_

<!-- /speckit-custom-extensions: auto-injected context refs -->

**Feature Branch**: `002-portfolio-cms-management`

**Created**: 2026-07-29

**Status**: Draft

**Input**: User description: "作品管理 CMS：为品牌设计展示官网 CMS 后台实现作品内容管理模块，使内容运营人员能够自主管理作品内容，包括：作品新增/编辑/删除（逻辑删除）、作品分类管理（画册设计/易拉宝设计）、封面图上传（含缩略图/中图自动生成）、详情图组上传与拖拽排序、作品发布/下架控制、作品精选设置（首页展示）、作品排序权重调整。前台同步提供作品列表（分类过滤/无限滚动）、作品详情（上下篇导航/同分类推荐）、首页精选作品接口。"

## User Scenarios & Testing *(mandatory)*

### User Story 1 - CMS 作品完整生命周期管理 (Priority: P1)

作为 CMS 内容运营人员，我希望在后台创建、编辑、发布、下架和删除作品，使前台网站内容保持最新状态。

**Why this priority**: 这是作品管理模块的核心价值链——如果无法完成作品从创建到发布的全流程，内容运营工作无法开展。

**Independent Test**: 可通过 CMS 界面完成新建草稿→编辑→上传封面图→发布→前台列表验证→下架→删除的全流程，无需其他功能配合。

**Acceptance Scenarios**:

1. **Given** CMS 已登录，**When** 新建作品并填写"测试作品"、分类选择"画册设计"、保存为草稿，**Then** 作品出现在 CMS 列表，状态显示"草稿"，前台列表不显示该作品
2. **Given** 存在草稿作品，**When** 点击"发布"，**Then** 状态变为"已发布"，publish_time 写入当前时间，前台作品列表立即显示该作品
3. **Given** 存在已发布作品，**When** 点击"下架"，**Then** 状态变为"草稿"，publish_time 保持不变，前台作品列表不再显示该作品
4. **Given** 存在作品，**When** 点击"删除"并确认，**Then** 作品从 CMS 列表消失（逻辑删除），前台列表同步消失

---

### User Story 2 - 封面图与详情图组上传处理 (Priority: P1)

作为 CMS 内容运营人员，我希望上传封面图和详情图组后系统自动生成多尺寸缩略图，无需手动处理图片。

**Why this priority**: 图片优化是前台性能的核心指标（LCP ≤ 2.0s），自动生成缩略图是体验和性能的基础。

**Independent Test**: 上传一张 JPG 封面图后，检查数据库中 cover_image、cover_image_thumb、cover_image_medium 三个字段均有值，且 cover_image 为 WebP 格式。

**Acceptance Scenarios**:

1. **Given** 草稿作品，**When** 上传一张 800×600 的 JPG 封面图（5MB），**Then** 后端异步生成缩略图（400×300）和中图（800×600），全部转为 WebP 格式，图片处理完成后三个 URL 字段均有值
2. **Given** 作品详情图组，**When** 上传 3 张图片，**Then** 每张图片均生成缩略图（image_thumb），详情页可按上传顺序展示
3. **Given** 上传一张 GIF 图片，**Then** 上传被拒绝，前端提示"仅支持 JPG、PNG、WebP 格式"
4. **Given** 上传一张 11MB 的 JPG 图片，**Then** 上传被拒绝，前端提示"图片大小不能超过 10MB"

---

### User Story 3 - 作品精选与首页精选区联动 (Priority: P2)

作为 CMS 内容运营人员，我希望将优秀作品设为精选，精选作品自动展示在首页精选区。

**Why this priority**: 首页精选区是品牌官网的核心展示模块，直接影响访客的第一印象。

**Independent Test**: 将 3 个作品设为精选+发布后，访问首页精选区，确认恰好展示这 3 个作品，顺序按 sort 倒序。

**Acceptance Scenarios**:

1. **Given** 存在已发布但未精选的作品，**When** 点击"设为精选"，**Then** 作品出现在首页精选区，CMS 列表中 is_featured 变为 1
2. **Given** 存在已精选且已发布的作品，**When** 点击"取消精选"，**Then** 作品从首页精选区消失，is_featured 变为 0
3. **Given** 存在精选但处于草稿状态的作品，**When** 作品为草稿，**Then** 首页精选区不显示该作品（草稿作品无论是否精选都不对外展示）
4. **Given** 首页精选区已有 6 个精选作品，**When** 新增第 7 个精选作品，**Then** 首页精选区显示全部 7 个（无数量上限，按 sort 排序）

---

### User Story 4 - 前台作品列表浏览与分类过滤 (Priority: P1)

作为访客，我希望浏览作品列表，并能按分类快速过滤，快速找到感兴趣的作品。

**Why this priority**: 作品列表是官网的核心内容消费入口，分类过滤是用户查找内容的首要方式。

**Independent Test**: 访问前台作品列表页，点击"画册设计" Tab，列表立即只显示画册类作品（无需刷新页面）；滚动到底部，自动加载下一页（12 条/页）。

**Acceptance Scenarios**:

1. **Given** 作品列表页，**When** 点击"全部" Tab，**Then** 显示全部已发布作品（按 sort 倒序）
2. **Given** 作品列表页，**When** 点击"画册设计" Tab，**Then** 立即只显示 album 分类作品，URL 参数变为 ?category=album，前端不刷新
3. **Given** 作品列表页，**When** 点击"易拉宝设计" Tab，**Then** 立即只显示 rollup 分类作品，URL 参数变为 ?category=rollup
4. **Given** 作品列表已加载 12 条，**When** 滚动到页面底部，**Then** 自动加载下一页 12 条作品，无卡顿，无重复
5. **Given** 某个分类下无作品，**When** 切换到该分类 Tab，**Then** 显示"暂无作品，敬请期待"插画

---

### User Story 5 - 前台作品详情页浏览 (Priority: P2)

作为访客，我希望查看作品详情，包括设计说明，并通过上下篇导航和同分类推荐继续浏览。

**Why this priority**: 详情页是作品展示的最终落地页，上下篇导航和同分类推荐是内容深度浏览的关键路径。

**Independent Test**: 点击作品卡片进入详情页，验证详情图组、设计说明完整显示；测试上下篇导航跳转到正确作品；滚动到页面底部，验证同分类推荐展示 3 条作品。

**Acceptance Scenarios**:

1. **Given** 作品详情页，**When** 页面加载，**Then** 详情图组按 sort 顺序展示，标题、分类标签（"画册设计"或"易拉宝设计"）、发布时间、设计说明均正确显示
2. **Given** 作品详情页，**When** 存在同分类其他作品，**Then** 页面底部"更多作品"区域展示 3 条同分类精选作品（按 sort 倒序）
3. **Given** 作品详情页，**When** 处于列表中最早发布的作品，**Then** "上一篇"显示"已是最早"（不可点击）
4. **Given** 作品详情页，**When** 处于列表中最晚发布的作品，**Then** "下一篇"显示"已是最晚"（不可点击）
5. **Given** 作品详情页，**When** 点击"查看详情"按钮，**Then** 跳转回作品列表页（上一个页面）

---

### User Story 6 - 作品排序权重管理 (Priority: P3)

作为 CMS 内容运营人员，我希望调整作品的排序权重，控制作品在列表中的前后顺序。

**Why this priority**: 运营人员需要按业务重要性调整作品展示顺序，sort 字段是唯一的排序控制手段。

**Independent Test**: 将作品 A 的 sort 从 0 改为 100，保存后前台列表中 A 排到最前面。

**Acceptance Scenarios**:

1. **Given** 多个作品，**When** 将某作品的 sort 值调大，**Then** 该作品在 CMS 列表和前台列表中均更靠前
2. **Given** 同 sort 值的多个作品，**When** 按 publish_time 倒序排列（最新发布的排前面）

---

### Edge Cases

- 作品名称恰好 2 字：保存成功；作品名称恰好 100 字：保存成功；101 字：保存被拒，提示"作品名称需为 2-100 字符"
- 简介恰好 200 字：保存成功；201 字：保存被拒，提示"简介不超过 200 字符"
- 发布时封面图为空：发布按钮不可用，或发布被拒，提示"请上传封面图"
- 作品名称重复（系统内唯一）：保存时报错"作品名称已存在"
- 删除作品时：关联的 portfolio_image 记录同步物理删除
- 取消精选后重新设为精选：sort 顺序保持不变（仅 is_featured 状态切换）
- 下架后再次发布：publish_time 不变（保留首次发布时间）

## Requirements *(mandatory)*

### Functional Requirements

- **FR-001**: CMS 内容运营人员（CMS_EDITOR / CMS_ADMIN）能够创建新作品，自动分配 creator=当前登录用户，status=0（草稿）
- **FR-002**: CMS 内容运营人员能够编辑已有作品的所有字段（名称、分类、封面图、详情图组、简介、排序权重、状态）
- **FR-003**: 作品名称在系统内唯一，重复时报错"作品名称已存在"，编辑时排除自身
- **FR-004**: 发布作品时（status=1），若 cover_image 为空则拒绝，发布成功后写入 publish_time=当前时间
- **FR-005**: 下架作品时（status=0），publish_time 保持不变，不清除
- **FR-006**: 删除作品执行逻辑删除（is_deleted=1），同时物理删除关联的 portfolio_image 记录
- **FR-007**: 设为精选（is_featured=1）仅标记状态，已发布+精选的作品才在首页精选区展示
- **FR-008**: 封面图上传成功后，后端异步生成缩略图（400×300 WebP）→ cover_image_thumb、中图（800×600 WebP）→ cover_image_medium、原图转 WebP → cover_image
- **FR-009**: 详情图组支持多图上传，每张图片生成缩略图（image_thumb），详情页按 sort 字段升序（0,1,2...）展示
- **FR-010**: 详情图组支持拖拽排序，前端拖拽后 sort 值重新分配（0,1,2...），排序结果同步后端
- **FR-011**: 作品列表支持按 category（album/rollup）和 status（草稿/已发布）组合过滤，支持按 title 关键词模糊搜索
- **FR-012**: 前台作品列表仅返回 is_deleted=0 且 status=1 的作品，按 sort 倒序+publish_time 倒序排列
- **FR-013**: 前台作品列表支持分类 Tab 过滤（全部/画册设计/易拉宝设计），即时前端过滤（不刷新页面），URL 参数同步更新
- **FR-014**: 前台作品列表支持无限滚动分页，每页 12 条，进入视口前 200px 开始预加载下一页
- **FR-015**: 前台作品详情页返回作品信息、详情图组（同 sort 顺序）、上下篇导航（同 sort+publish_time 排序的相邻作品）、同分类推荐（同 category + is_featured=1 + status=1，取 3 条按 sort 倒序）
- **FR-016**: 首页精选作品接口返回 is_featured=1 且 status=1 的作品，按 sort 倒序，取最多 6 条
- **FR-017**: 图片上传校验：格式仅支持 JPG/PNG/WebP，大小≤10MB，contentType 必须为 image/jpeg/image/png/image/webp，校验失败返回对应提示文案
- **FR-018**: CMS 作品列表分页显示，每页 10 条，支持排序和过滤；前台列表无限滚动，每页 12 条

### Key Entities *(include if feature involves data)*

- **Portfolio（作品）**: 品牌设计作品实体，包含标题、分类、封面图（原始+缩略+中图）、简介、设计说明、发布状态、精选标记、排序权重、发布时间。唯一约束：title 不允许重复。
- **PortfolioImage（作品图片）**: 作品的详情图片，支持多图上传和排序。与 Portfolio 为物理级联关系（删除作品时自动删除图片记录）。排序字段 sort 为整数，值越小越靠前。
- **PortfolioCategory（作品分类）**: 枚举类型，两种取值：`album`（画册设计）和 `rollup`（易拉宝设计），无独立表，纯业务枚举。

## Success Criteria *(mandatory)*

### Measurable Outcomes

- **SC-001**: CMS 内容运营人员可在 5 分钟内完成从新建到发布一个作品的全流程（上传图片除外）
- **SC-002**: 作品发布后，前台作品列表在 5 秒内同步可见（数据库一致可见性）
- **SC-003**: 前台作品列表页在 3G 网络下，首页 12 条作品 + 首图加载完成时间 ≤ 3.0s
- **SC-004**: 作品详情页图片（详情图组）全部为 WebP 格式，缩略图（thumb）文件大小 ≤ 50KB，中图（medium）≤ 150KB
- **SC-005**: 访客可在 3 次点击内从首页进入任意一个作品详情页（首页精选 → 点击卡片 → 详情页）
- **SC-006**: 前台作品列表无限滚动加载 36 条作品（3 页）过程中，无重复加载、无遗漏、无明显卡顿（滚动流畅度主观评估"正常"）
- **SC-007**: CMS 作品删除后，前台列表立即不再显示该作品（逻辑删除一致性）

## Assumptions

- 图片存储使用腾讯云 COS（或等效对象存储），通过预签名 URL 直传到 CDN，不经过后端带宽；FEAT-001 已实现预签名 URL 机制
- 异步图片处理使用 FEAT-001 建立的线程池基础设施（core=2, max=2, queue=100）；图片处理任务为 ImageProcessingTask（FEAT-001 已实现触发接口）
- JWT 认证已由 FEAT-001 实现，CMS 接口通过 SecurityConfig 中的 JwtAuthenticationFilter 校验；未登录或 token 失效返回 HTTP 200 with Result.fail(401, "未登录或登录已过期")
- 前台 API 无需登录鉴权（CORS 配置中已包含 www.yysj.com 和 localhost 开发端口）；所有前台接口返回统一 Result<T> 格式
- 作品名称唯一性在后端 service 层通过 selectCount + 校验实现，不依赖数据库唯一索引（FEAT-001 建表时未建 unique 索引）
- 前台无限滚动分页使用 offset-based 分页（pageNum/pageSize），不存在深度分页性能问题（需求上限远低于 1000 条）
- 移动端适配（响应式断点 375px/768px/1200px）属于前台前端范畴，后端 API 响应数据与端设备无关

## Clarifications

### Session 2026-07-29

- Q: 图片异步处理失败（线程池满/超时/云存储写入失败）时降级策略？ → A: 降级使用原图（cover_image_thumb=cover_image_medium=cover_image），不阻塞用户，静默降级
- Q: 删除作品时 COS 中的图片文件是否需要同步删除？ → A: 级联删除 COS 图片文件（封面图+详情图组），不残留孤立文件
- Q: CMS 作品增删改操作是否需要记录操作日志？ → A: 简化日志：删除和状态变更（发布/下架/精选）操作记录结构化日志（INFO），其他编辑操作不打结构化日志，仅框架级 INFO
