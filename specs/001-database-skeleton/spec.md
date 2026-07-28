# Feature Specification: 数据库建模与基础架构骨架

**Feature Branch**: `001-database-skeleton`

**Created**: 2026-07-16

**Status**: Draft

## Clarifications

### Session 2026-07-16

- Q: CORS 白名单域名是什么？ → A: 前后台各自独立子域名，`www.yysj.com` 和 `admin.yysj.com`
- Q: JWT Secret 如何管理？ → A: 环境变量注入（K8s Secret / Docker Secret / CI/CD 变量），运行时读取
- Q: 日志与可观测性要求？ → A: 安全事件（登录成功/失败、频率限制触发、XSS 拦截、JWT 校验失败）记录 INFO 日志，输出 stdout，统一 ELK 采集
- Q: 图片处理失败后是否需要重试机制？ → A: 仅记录日志，不重试；前台 FEAT-006 阶段对封面图为空的卡片做占位图降级；后续阶段补充重试队列

**Input**: User description: "数据库建模与基础架构骨架：构建品牌设计展示官网的后端基础骨架，包括 CMS 登录认证模块（JWT）、图片上传预签名 URL 模块（CDN 直传）、五个核心业务数据实体（作品、作品图片、合作伙伴、公司信息、联系留言）的数据库建模与基础 CRUD 接口、统一响应格式、日志规范、后端全局配置。为后续所有 feature（FEAT-002~008）提供基础设施。"

## User Scenarios & Testing *(mandatory)*

### User Story 1 - CMS 管理员登录并获得访问令牌 (Priority: P1)

作为 CMS 管理员，我希望使用用户名和密码登录系统并获得 JWT 访问令牌，以便后续访问受保护的 CMS 管理接口。

**Why this priority**: 认证是所有 CMS 功能的前置条件，没有有效的 JWT 令牌，任何 CMS 接口都无法访问。

**Independent Test**: 可通过 POST 登录接口并验证返回的 JWT 令牌格式和有效期，完全独立测试。

**Acceptance Scenarios**:

1. **Given** 用户已拥有 CMS 账户（username=cms_admin, password=正确密码），**When** 提交用户名和密码到登录接口，**Then** 系统返回有效 JWT 令牌（长度 > 0，有效期 7 天），且后续请求携带该令牌可访问受保护接口

2. **Given** 用户提交了正确的用户名但错误的密码，**When** 提交登录请求，**Then** 系统返回错误提示"用户名或密码错误"，不泄露具体哪个字段错误

3. **Given** 用户提交了不存在的用户名，**When** 提交登录请求，**Then** 系统返回与错误密码相同的错误提示（防止用户名枚举攻击）

4. **Given** 用户持有一个过期的 JWT 令牌，**When** 访问任意 CMS 受保护接口，**Then** 系统返回 HTTP 401，前端收到后跳转至登录页

---

### User Story 2 - 前端获取图片上传预签名 URL (Priority: P1)

作为 CMS 前端或前台前端，我希望在上传图片前先请求后端获取一个预签名上传 URL，以便将图片直接上传到云存储（CDN），不经过后端服务器中转。

**Why this priority**: 预签名 URL 是图片上传流程的唯一入口，所有作品图片、Logo、封面图都依赖此接口，是 FEAT-002（作品管理）和 FEAT-003（合作伙伴管理）的前置依赖。

**Independent Test**: 可通过 POST 预签名接口并验证返回的 uploadUrl 和 accessUrl 格式与内容，完全独立测试。

**Acceptance Scenarios**:

1. **Given** 前端需要上传一张 JPG 格式、8MB 大小的图片，**When** 请求预签名 URL 接口并传入 filename 和 contentType，**Then** 系统返回有效的 uploadUrl（指向云存储）和 accessUrl（可访问的 CDN 地址），且 uploadUrl 在 15 分钟内有效

2. **Given** 前端尝试上传一个 GIF 格式的图片，**When** 请求预签名 URL 接口，**Then** 系统返回错误提示"仅支持 JPG、PNG、WebP 格式"，拒绝生成预签名

3. **Given** 前端尝试上传一个 12MB 大小的图片，**When** 请求预签名 URL 接口，**Then** 系统返回错误提示"图片大小不能超过 10MB"，拒绝生成预签名

4. **Given** 前端上传了非图片文件（如 .exe），**When** 请求预签名 URL 接口，**Then** 系统返回错误提示"不支持的媒体类型"

---

### User Story 3 - 后端异步处理图片生成多尺寸变体 (Priority: P1)

作为后端系统，我希望在图片上传成功后异步触发图片处理任务，自动生成缩略图（400×300）、中图（800×600）和 WebP 格式，以优化前台加载性能。

**Why this priority**: 没有多尺寸图片，前台九宫格瀑布流无法实现响应式图片加载，LCP 性能指标无法达标。

**Independent Test**: 可通过上传一张图片后检查数据库中 cover_image_thumb 和 cover_image_medium 字段是否被更新来独立验证。

**Acceptance Scenarios**:

1. **Given** 一张 1920×1080 的 JPG 作品封面图已上传至云存储，**When** 后端接收到图片处理任务，**Then** 系统异步生成缩略图（400×300，质量 85%，存储为 cover_image_thumb）和中图（800×600，质量 85%，存储为 cover_image_medium），并转换为 WebP 格式存储

2. **Given** 图片处理过程中云存储服务出现临时不可用，**When** 图片处理任务失败，**Then** 系统记录失败日志，不阻塞主业务请求（图片 URL 字段可稍后更新）

3. **Given** 上传的是 PNG 透明图片，**When** 后端处理图片，**Then** 生成的缩略图和中图保持透明度，WebP 转换保留 alpha 通道

---

### User Story 4 - 后端防护恶意输入 (Priority: P1)

作为后端系统，我希望对所有用户输入进行 XSS 字符转义防护，并对联系留言接口实施同 IP 频率限制，防止恶意攻击和接口滥用。

**Why this priority**: 留言表单（FEAT-008）是前台唯一用户输入入口，XSS 防护和频率限制是基本安全要求，Q-06 待确认的权限设计暂不实现。

**Independent Test**: 可通过 POST 恶意 XSS payload 到留言接口并检查数据库中存储的内容已被转义来独立验证。

**Acceptance Scenarios**:

1. **Given** 攻击者提交包含 `<script>alert(1)</script>` 的留言内容，**When** 后端处理留言提交，**Then** 数据库中存储的内容为转义后的字符串（`&lt;script&gt;...），前端展示时不会执行脚本

2. **Given** 同一 IP 在 60 秒内提交了 3 次留言，**When** 该 IP 尝试第 4 次提交，**Then** 系统返回 HTTP 429 和提示"操作过于频繁，请稍后再试"

3. **Given** 留言者输入了邮箱格式 `test@example.com`，**When** 后端处理留言提交，**Then** 邮箱地址正常存储，不被转义（只转义 `< > & " ' /` 等 HTML 特殊字符）

---

### User Story 5 - 后端提供统一响应格式与全局异常处理 (Priority: P2)

作为后端开发，我希望所有接口返回统一格式的响应（Result<T> 包装），并在出现未预期异常时返回友好的错误信息，便于前端统一处理。

**Why this priority**: 统一响应格式是前后端接口契约的基础，确保前端能统一解析成功/失败/异常状态。

**Independent Test**: 可通过调用任意接口并触发各类异常（业务异常、系统异常）来验证响应格式一致性。

**Acceptance Scenarios**:

1. **Given** 任意接口请求成功，**When** 后端处理请求，**Then** 响应体格式为 `{ code: 0, msg: "success", data: { ... } }`，其中 code=0 表示成功

2. **Given** 任意接口请求触发业务异常（如参数校验失败），**When** 后端处理请求，**Then** 响应体格式为 `{ code: 非0, msg: "错误说明", data: null }`，前端据此展示错误提示

3. **Given** 任意接口请求触发未预期系统异常（如 NPE），**When** 后端处理请求，**Then** 响应体格式为 `{ code: 500, msg: "系统繁忙，请稍后再试", data: null }`，不泄露内部异常堆栈，且系统记录错误日志

---

### Edge Cases

- **登录接口并发**：同一用户名在极短时间（1秒内）多次错误输入密码，系统应正确累计失败次数，不出现条件竞争
- **预签名 URL 被重复使用**：同一 uploadUrl 被尝试第二次上传时，云存储应拒绝（幂等性由云存储保证）
- **图片处理超时/失败**：图片处理任务超过 30 秒或云存储不可用导致失败，仅记录日志，不重试；前台 FEAT-006 阶段对 cover_image_thumb/medium 为空的卡片显示默认占位图
- **JWT 伪造令牌**：攻击者提交格式正确但签名无效的 JWT 令牌，系统必须返回 401
- **跨域请求**：来自非白名单域名的 CMS 请求，前端应收到 CORS 错误（OPTIONS 预检失败）
- **CMS 用户表为空**：系统初始化时必须保证存在至少一个 CMS_ADMIN 账户

## Requirements *(mandatory)*

### Functional Requirements

- **FR-001**: 系统必须支持 CMS 管理员使用用户名和密码（BCrypt 哈希存储）登录，返回有效期 7 天的 JWT 令牌
- **FR-002**: 系统必须对登录失败不泄露具体错误原因（防止用户名枚举）
- **FR-003**: 除登录接口外，所有 `/api/v1/cms/**` 接口必须验证 JWT 令牌有效性，无效或缺失返回 HTTP 401
- **FR-004**: 系统必须提供图片上传预签名 URL 接口，接受 filename 和 contentType 参数，校验格式（JPG/PNG/WebP）和大小（≤10MB），返回 uploadUrl 和 accessUrl
- **FR-005**: 系统必须在图片上传成功后异步触发图片处理，生成缩略图（400×300）、中图（800×600）、WebP 格式，并更新对应记录的相关 URL 字段
- **FR-006**: 系统必须对所有用户输入（留言 name / email / message）进行 XSS 字符转义，防止 HTML 注入
- **FR-007**: 系统必须对联系留言接口实施同 IP 频率限制，60 秒窗口内最多 3 次，超限返回 HTTP 429
- **FR-008**: 所有接口必须返回统一响应格式 `Result<T>`，成功时 code=0，失败时 code≠0 并附带 msg 说明
- **FR-009**: 系统必须提供全局异常处理器和安全日志，对业务异常返回结构化错误响应，对未预期异常返回通用错误响应；安全事件（登录成功/失败、频率限制触发、XSS 拦截、JWT 校验失败）必须记录 INFO 级日志输出至 stdout，供 ELK 采集
- **FR-010**: 系统必须配置 CORS 跨域策略，允许 `www.yysj.com`（前台）和 `admin.yysj.com`（CMS）的跨域请求
- **FR-011**: CMS 用户表在系统初始化时必须包含至少一个超级管理员账户
- **FR-012**: 所有实体的删除操作必须为逻辑删除（is_deleted=1），物理删除仅作为后台清理策略

### Key Entities *(include if feature involves data)*

- **CMS 用户（Admin）**: 代表拥有后台管理权限的登录用户，含用户名（唯一）、密码哈希、昵称、角色（cms_admin/cms_editor）。与作品实体的 creator/updater 字段关联。
- **作品（Portfolio）**: 品牌设计官网的核心展示对象，含标题、分类（album/rollup）、封面图（含缩略图/中图）、简介、详细描述、发布状态（草稿/已发布）、精选标记、排序权重、发布时间、浏览次数。与作品图片为一对多关系。
- **作品图片（PortfolioImage）**: 作品详情页的图组，属于 Portfolio 的子资源，含图片 URL（原始/缩略）、排序字段。与 Portfolio 为多对一关系。
- **合作伙伴（Partner）**: 在官网展示 Logo 的合作企业，含名称、Logo URL、官网链接、排序权重。与作品无直接关系。
- **公司信息（CompanyInfo）**: 单行配置表，存储公司联系方式和首页 Hero 配置，强制 id=1。与作品无直接关系。
- **联系留言（ContactMessage）**: 访客提交的咨询信息，含姓名、邮箱、需求描述、已读标记。与作品无直接关系。

## Success Criteria *(mandatory)*

### Measurable Outcomes

- **SC-001**: CMS 管理员从提交登录表单到获得 JWT 令牌的整个流程耗时不超过 1 秒（人工操作时间，不含网络延迟）
- **SC-002**: 预签名 URL 生成接口 P99 响应时间不超过 200ms
- **SC-003**: JWT 令牌校验拦截的 P99 延迟不超过 10ms（纯内存校验）
- **SC-004**: 图片上传后 5 分钟内，多尺寸变体（thumb/medium/WebP）必须在数据库中可查
- **SC-005**: XSS 恶意 payload（`<script>alert(1)</script>`）在留言提交后，前端页面展示时不会触发脚本执行
- **SC-006**: 频率限制生效后，同 IP 在 60 秒内第 4 次提交必然返回 429 错误
- **SC-007**: 未携带 JWT 令牌访问任意 CMS 接口，必须收到 HTTP 401 响应
- **SC-008**: 任何接口的业务异常必须在 500ms 内返回结构化错误响应，不得出现 500 空页面

## Assumptions

- 图片存储使用腾讯云 COS 或阿里云 OSS（具体厂商根据项目实际选择，FEAT-001 提供统一的预签名 URL 生成逻辑，不绑定特定云厂商 SDK）
- 前台前端和 CMS 前端各自署在独立域名，后端统一配置 CORS 白名单：`www.yysj.com`（前台）和 `admin.yysj.com`（CMS）
- CMS 用户表在 Flyway 数据库迁移脚本中初始化至少一条管理员数据（username=admin，密码为项目约定默认密码）
- 留言频率限制在单机 JVM 内存中实现（key=IP，value=时间戳列表），不依赖 Redis（FEAT-001 阶段假设为单机部署）
- JWT Secret 通过环境变量注入（K8s Secret / Docker Secret / CI/CD 变量），不在配置文件中硬编码
- 图片处理线程池大小固定为 2 线程，队列长度为 100（可配置）
- FEAT-001 阶段不实现 CMS 用户管理界面（增删改查管理员账户），仅提供登录认证基础设施
- FEAT-001 阶段不实现精细的权限控制（cms_admin 与 cms_editor 在接口权限上等价），FEAT-001 提供 role 字段但不作为权限判断依据（Q-06 待确认）
