# 项目架构宪章 (Project Architecture Constitution)

> **上位法 · 不可违反的约束与全局设计原则**
>
> 本宪章是项目的最高治理文档。它定义了不可违背的架构约束、设计原则、技术决策及其理由。
> 所有后续规格（spec）、方案（plan）、代码（code）、配置（config）必须服从本宪章。
> 一份好宪章让团队在逐行写代码之前就对"底线"达成共识——像 Linux 内核文档那样具有权威性。

---

## 目录

- [第一章 顶层设计 (Guiding Principles)](#第一章-顶层设计-guiding-principles)
  - [1.1 宪法精神](#11-宪法精神)
  - [1.2 核心原则](#12-核心原则)
  - [1.3 架构公理](#13-架构公理)
- [第二章 架构决策记录 (ADRs)](#第二章-架构决策记录-adrs)
  - [ADR-001 微服务架构选型](#adr-001-微服务架构选型)
  - [ADR-002 前端框架 Vue 3 + Composition API](#adr-002-前端框架-vue-3--composition-api)
  - [ADR-003 ORM 选型 MyBatis-Plus](#adr-003-orm-选型-mybatis-plus)
  - [ADR-004 服务注册与配置中心 Nacos](#adr-004-服务注册与配置中心-nacos)
  - [ADR-005 服务间通信 OpenFeign + Sentinel](#adr-005-服务间通信-openfeign--sentinel)
  - [ADR-006 Maven 多模块结构](#adr-006-maven-多模块结构)
  - [ADR-007 前后端分离 SPA 架构](#adr-007-前后端分离-spa-架构)
  - [ADR-008 统一返回体 Result\<T>](#adr-008-统一返回体-resultt)
  - [ADR-009 逻辑删除策略](#adr-009-逻辑删除策略)
  - [ADR-010 多租户架构](#adr-010-多租户架构)
  - [ADR-011 Docker 容器化部署](#adr-011-docker-容器化部署)
- [第三章 项目结构（外部引用）](#第三章-项目结构外部引用)
- [第六章 API 设计标准 (API Design Standards)](#第六章-api-设计标准-api-design-standards)
- [第七章 服务间通信 (Inter-Service Communication)](#第七章-服务间通信-inter-service-communication)
- [第八章 API 版本管理 (API Versioning)](#第八章-api-版本管理-api-versioning)
- [第九章 数据库与 ORM (ORM & Database)](#第九章-数据库与-orm-orm--database)
- [第十章 数据持久化规范 (Persistence Layer Constitution)](#第十章-数据持久化规范-persistence-layer-constitution)
  - [10.1 文件组织与命名](#101-文件组织与命名)
  - [10.2 SQL 编写宪章（Critical）](#102-sql-编写宪章critical)
  - [10.3 Mapper 接口与 XML 的一致性](#103-mapper-接口与-xml-的一致性)
  - [10.4 反模式清单（Anti-patterns）](#104-反模式清单anti-patterns)
  - [10.5 性能与安全](#105-性能与安全)
- [第十一章 命名规范 (Naming Conventions)](#第十一章-命名规范-naming-conventions)
- [第十二章 后端编码标准 (Backend Coding Standards)](#第十二章-后端编码标准-backend-coding-standards)
- [第十三章 前端开发规约 (Frontend Development Standards)](#第十三章-前端开发规约-frontend-development-standards)
- [第十四章 配置管理 (Configuration Management)](#第十四章-配置管理-configuration-management)
- [第十五章 服务注册与健康检查 (Service Registry & Health Check)](#第十五章-服务注册与健康检查-service-registry--health-check)
- [第十六章 日志规范 (Logging Standards)](#第十六章-日志规范-logging-standards)
- [第十七章 异常处理与错误码 (Exception Handling & Error Codes)](#第十七章-异常处理与错误码-exception-handling--error-codes)
- [第十八章 安全与认证 (Security & Auth)](#第十八章-安全与认证-security--auth)
- [第十九章 分布式追踪 (Distributed Tracing)](#第十九章-分布式追踪-distributed-tracing)
- [第二十章 测试规范 (Testing Standards)](#第二十章-测试规范-testing-standards)
- [第二十一章 幂等性与限流 (Idempotency & Rate Limiting)](#第二十一章-幂等性与限流-idempotency--rate-limiting)
- [第二十二章 Redis 使用规范 (Redis Usage Standards)](#第二十二章-redis-使用规范-redis-usage-standards)
- [第二十三章 Docker 与容器化 (Docker Standards)](#第二十三章-docker-与容器化-docker-standards)
- [第二十四章 代码治理 (Code Governance)](#第二十四章-代码治理-code-governance)
  - [24.1 Git 提交规范](#241-git-提交规范)
  - [24.2 分支策略](#242-分支策略)
  - [24.3 Code Review 检查清单](#243-code-review-检查清单)
  - [24.4 CI/CD 门禁标准](#244-cicd-门禁标准)
- [第二十五章 不可协商约束 (Non-Negotiable Constraints)](#第二十五章-不可协商约束-non-negotiable-constraints)
- [第二十六章 AI 代码生成红线 (AI Code Generation Red Lines)](#第二十六章-ai-代码生成红线-ai-code-generation-red-lines)
- [第二十七章 治理与修订 (Governance)](#第二十七章-治理与修订-governance)
- [附录 A：Mapper XML 代码审查 Checklist](#附录-amapper-xml-代码审查-checklist)

---

## 第一章 顶层设计 (Guiding Principles)

### 1.1 宪法精神

本宪章的"宪法精神"是四条无论技术如何迭代都不能违背的底层信念：

1. **契约优于实现 (Contract over Implementation)**
   接口契约（API 签名、数据模型、事件格式）是系统间协作的唯一真相来源。实现可以替换，契约不可随意变更。任何接口变更必须经过显式的版本管理和评审——这意味着"向后兼容"不是可选项，而是默认义务。
2. **边界先于功能 (Boundaries before Features)**
   在编写任何业务逻辑之前，必须先明确该逻辑归属哪个模块、依赖谁、被谁依赖。模糊的边界是技术债的根源。一个功能"放在哪里"比"怎么实现"更重要——放错位置的功能会像癌细胞一样扩散耦合。
3. **可观测先于可运行 (Observability before Functionality)**
   一个能运行但无法被监控、无法被追踪的系统比一个不能运行的系统更危险。每个服务必须自带健康检查、链路追踪、结构化日志——这不是"锦上添花"，而是"出厂标配"。
4. **简单性是安全的选择 (Simplicity is the Safe Choice)**
   当面临复杂方案和简单方案都能解决问题时，选择简单方案。复杂性是安全漏洞、性能问题、维护灾难的温床。每引入一个新框架、新中间件、新抽象层，都必须证明其收益显著大于其带来的认知负担和运维成本。

### 1.2 核心原则

#### I. 测试驱动开发（TDD）

新增功能遵循 TDD 流程：先写测试 → 测试失败 → 实现功能 → 测试通过。Service 层每个公有方法必须有对应单元测试，覆盖率不低于 70%。前端核心业务组件必须有 Vitest 测试。单元测试不依赖任何外部环境（数据库、Redis、外部服务必须 Mock）。

#### II. 规范优于自由

Java 代码遵循《阿里巴巴 Java 开发手册》最新版；TypeScript 代码必须通过项目 ESLint 检查，零警告零错误。一切已有架构约定（基类继承、统一返回结构、分层模板）优先于个人偏好——若需偏离，必须在 PR 中明确理由。生产代码禁止包含 TODO/FIXME/XXX。

#### III. 微服务边界不可侵犯

服务间通信只能通过 HTTP RESTful 接口。**禁止**任何服务直接访问其他服务的数据库表。

#### IV. 实施前想清楚（Spec-Driven）

在动手实现之前，先想清楚要做什么。所有功能必须经过 Specify → Clarify → Plan → Tasks 流程方可开始编码。spec.md 只回答 **What & Why**（用户价值、业务需求、验收标准），**禁止**包含框架、库、技术选型等实现细节。plan.md 才回答 **How**（技术方案、数据模型、接口契约）。规格编写如遇模糊点，禁止自行假设，必须先澄清。

#### V. 安全第一

**禁止**在代码、配置文件、提交记录中硬编码密钥、密码、Token——敏感配置必须通过配置中心管理。用户密码必须使用不可逆算法加密存储。SQL 必须参数化（MyBatis `#{}`），禁止字符串拼接。敏感数据日志输出必须脱敏。

#### VI. 文档分层不混淆

使用中文编写过程文档，严格区分 spec 和 plan 的职责边界。spec 不含实现细节，plan 不含模糊需求描述。

#### VII. 进度连续性

长任务会被上下文压缩或重置。仓库根目录维护一份 `PROGRESS.md`，记录 feature 列表与状态、当前焦点、进展、阻塞与决策日志。每次会话开始先读进度文件，关键节点及时更新。

#### VIII. 不可变数据偏好（Immutability Preference）

在语言和框架允许的范围内，优先使用不可变数据结构。Java 中优先使用 `final` 修饰变量、参数和字段；前端 TypeScript 中优先使用 `const`、`readonly` 和不可变更新模式（展开运算符而非直接修改）。可变状态是并发 bug 的主要来源——减少可变状态就是减少 bug。

### 1.3 架构公理

以下公理是推导所有具体规则的逻辑前提，不可辩论、不可折中：

| 编号 | 公理                | 推论                                         |
| -- | ----------------- | ------------------------------------------ |
| A1 | **依赖方向必须单向向下**    | 基础层永远不能依赖表现层；DAO 不能依赖 Service；公共模块不能依赖业务模块 |
| A2 | **数据所有权归属单一服务**   | 一个数据表只允许一个服务写入；跨服务数据需求通过 API 解决            |
| A3 | **接口是契约，实现是细节**   | 前端不依赖后端实现细节（如 ORM 特性），后端不依赖前端 UI 状态        |
| A4 | **故障是常态，不是异常**    | 每个外部调用都必须有超时、重试、降级策略；不存在"不会失败"的调用          |
| A5 | **幂等是分布式系统的基本要求** | 所有写操作必须支持幂等重试；重复请求不得产生副作用                  |
| A6 | **配置即代码**         | 所有环境差异通过配置中心管理，不通过代码分支或硬编码区分               |

---

## 第二章 架构决策记录 (ADRs)

> 架构决策记录（Architecture Decision Record）采用标准三段式格式：**Context（背景）→ Decision（决策）→ Consequences（后果）**。
> 每个 ADR 编号永久占用，一经记录不可删除，仅可被后续 ADR 取代（标注 Superseded by ADR-xxx）。

### ADR-001 微服务架构选型

**Status**: Accepted | **Date**: 2026-01-15

**Context**:
平台需要支持多业务线并行开发、独立部署、按需扩缩容。单体架构在团队规模超过 5 人后出现严重的合并冲突、部署耦合和故障爆炸半径过大的问题。同时，不同业务模块的流量特征差异显著（管理后台低频高复杂度 vs 业务服务高频标准化），需要独立伸缩能力。

**Decision**:
采用 Spring Cloud 微服务架构。按业务领域拆分服务：网关层（`gateway`）、核心管理服务（`admin`）、业务服务（`new`，可按业务线横向扩展）。服务间通过 Nacos 注册发现，OpenFeign 声明式调用，Sentinel 熔断降级。

**Consequences**:

- **正面**：团队可并行开发不同服务而不互相阻塞；故障隔离到单个服务；可按服务独立扩缩容。
- **负面**：引入分布式复杂性（网络不可靠、数据一致性、调试困难）；运维成本上升（需监控更多服务实例）；服务间调用延迟增加（网络 hop）。
- **缓解**：强制链路追踪（Micrometer Tracing）、统一日志格式、Sentinel 降级策略、严格的服务间 API 契约管理。

---

### ADR-002 前端框架 Vue 3 + Composition API

**Status**: Accepted | **Date**: 2026-01-15

**Context**:
前端需要构建管理后台 SPA，要求组件复用性强、类型安全、构建速度快。候选方案：React 18、Vue 3、Angular 17。团队对 Vue 生态更熟悉，且 Vue 3 的 Composition API 解决了 Options API 在逻辑复用上的短板。

**Decision**:
选择 Vue 3.5+ 配合 `<script setup>` 语法（Composition API）。状态管理使用 Pinia（替代 Vuex），构建工具使用 Vite 5，UI 组件库使用 Element Plus。所有代码使用 TypeScript 5 编写。

**Consequences**:

- **正面**：Composition API 允许按功能而非选项组织代码，`useView` 等自定义 Hook 实现了 CRUD 逻辑的高效复用；Pinia 比 Vuex 更简洁且原生支持 TypeScript；Vite 冷启动快，HMR 毫秒级。
- **负面**：Vue 3 生态部分第三方库尚未完全适配 Composition API；Element Plus 的某些高级组件（如复杂表格）定制成本较高。
- **缓解**：封装标准化页面模板（列表页 + 弹窗页），减少逐页开发差异；使用 VXE Table 处理复杂表格场景。

---

### ADR-003 ORM 选型 MyBatis-Plus

**Status**: Accepted | **Date**: 2026-01-15

**Context**:
需要 ORM 框架处理数据库交互。候选方案：JPA/Hibernate、MyBatis、MyBatis-Plus。项目要求 SQL 完全可控（企业级系统需要精确调优查询），同时希望减少单表 CRUD 的样板代码。

**Decision**:
选择 MyBatis-Plus（≥ 3.5）。单表 CRUD 使用内置方法（`BaseMapper` / `IService`），复杂多表查询使用 XML SQL。在公共模块封装 `BaseDao<T>`（继承 `BaseMapper`）和 `BaseService<T>`（继承 `IService`），统一注入分页、逻辑删除、多租户等插件。**禁止**引入 JPA/Hibernate。

**Consequences**:

- **正面**：SQL 完全可控，便于性能调优；单表操作零样板代码；分页插件自动处理 LIMIT，无需手写；逻辑删除插件透明处理 `del_flag`。
- **负面**：复杂查询仍需手写 XML，维护成本高于 JPA 的方法名推导；XML SQL 中的拼写错误只能在运行时发现。
- **缓解**：公共 `BaseDao` 封装常用查询模式；XML SQL 必须通过单元测试覆盖；集成 Knife4j 文档减少接口对接成本。

---

### ADR-004 服务注册与配置中心 Nacos

**Status**: Accepted | **Date**: 2026-01-15

**Context**:
微服务架构需要服务注册发现和集中配置管理。候选方案：Eureka + Spring Cloud Config、Consul、Nacos、ZooKeeper。Eureka 已停止维护（2.x 闭源）；Consul 偏重基础设施编排；ZooKeeper 运维复杂且不适合配置管理场景。

**Decision**:
选择 Spring Cloud Alibaba Nacos（2023.0.1.2）同时承担服务注册发现和配置中心职责。配置按 `{service-name}-{profile}.yaml` 命名，共享配置放 `common.yaml` 和 `datasource.yaml`。环境隔离通过 Nacos Namespace 实现（dev / test / prod 三套独立 Namespace）。

**Consequences**:

- **正面**：注册发现与配置管理合一，减少中间件数量；配置支持热更新（`@RefreshScope`）；Nacos 自带健康检查机制。
- **负面**：Nacos 成为单点故障源（需集群部署）；配置变更无版本审计（需依赖 Nacos 自身历史版本功能）；网关路由配置（`gateway.json`）存储在 Nacos 中，配置错误会导致全站不可用。
- **缓解**：Nacos 生产环境至少 3 节点集群；关键配置变更需走评审流程；`gateway.json` 变更需在 test 环境验证后方可同步 prod。

---

### ADR-005 服务间通信 OpenFeign + Sentinel

**Status**: Accepted | **Date**: 2026-01-15

**Context**:
微服务间需要同步调用。候选方案：RestTemplate、OpenFeign、gRPC、Dubbo。RestTemplate 缺乏声明式能力且已不推荐；gRPC 性能优但与前端 RESTful 生态不兼容；Dubbo 引入额外注册中心且与 Spring Cloud Gateway 集成复杂。

**Decision**:
服务间调用统一使用 OpenFeign 声明式 HTTP 客户端。所有 Feign 接口必须配置 Sentinel fallback 降级实现。超时配置：connect 3s / read 10s。重试最多 2 次，仅限幂等方法（GET/HEAD），指数退避。**禁止**裸用 RestTemplate 或 WebClient。

**Consequences**:

- **正面**：声明式调用降低编码成本；Sentinel 提供熔断、降级、限流一体化能力；与 Spring Cloud 生态无缝集成。
- **负面**：同步调用导致服务间存在线程占用和超时传播风险；Feign 不支持流式传输大文件。
- **缓解**：强制 fallback 实现；禁止 for 循环内调用 Feign（改用批量接口）；大文件统一走对象存储返回 URL。

---

### ADR-006 Maven 多模块结构

**Status**: Accepted | **Date**: 2026-01-15

**Context**:
后端需要管理多个微服务和公共模块的依赖关系。候选方案：Maven 多模块、Gradle 多项目、Monorepo + Bazel。团队 Java 生态经验以 Maven 为主，Gradle 构建脚本灵活但学习曲线陡峭，Bazel 对 Java 项目过于重量级。

**Decision**:
采用 Maven 多模块结构。根 POM 统一管理依赖版本（BOM 模式）。公共能力提取为 `commons` 聚合模块（含 tools、mybatis、security、log、tenant、swagger 子模块）。新增业务模块必须在业务模块聚合目录下新建子模块，禁止污染公共模块或其他业务模块。

**Consequences**:

- **正面**：依赖版本集中管理，避免版本不一致；公共能力复用通过 Maven 依赖完成，无代码重复；模块边界由 Maven 依赖关系物理约束。
- **负面**：新增模块需修改父 POM 和聚合 POM；Maven 构建速度在大模块数量下变慢。
- **缓解**：提供模块脚手架模板；CI 使用 Maven 并行构建（`-T 1C`）；公共模块变更需全量构建验证。

---

### ADR-007 前后端分离 SPA 架构

**Status**: Accepted | **Date**: 2026-01-15

**Context**:
需要提供管理后台用户界面。候选方案：服务端渲染（SSR，如 Nuxt/Next）、前后端分离 SPA、BFF（Backend for Frontend）模式。管理后台以表格交互为主，SEO 需求为零，首屏加载速度不是核心指标。

**Decision**:
采用前后端分离 SPA 架构。前端工程独立部署（Nginx 静态托管），后端提供 RESTful API。跨域由网关（Spring Cloud Gateway）统一处理。不引入 BFF 层——管理后台场景下 BFF 增加了不必要的中间层。

**Consequences**:

- **正面**：前后端团队完全解耦，可独立部署和迭代；前端可独立扩缩容（CDN 加速静态资源）；后端不关心 UI 渲染逻辑。
- **负面**：首屏加载需下载 JS Bundle（Vite 代码分割缓解）；无 SEO 能力（管理后台不需要）；前端需自行处理路由鉴权。
- **缓解**：Vite 自动代码分割 + 按路由懒加载；路由守卫 + 后端菜单权限双重校验。

---

### ADR-008 统一返回体 Result\<T>

**Status**: Accepted | **Date**: 2026-01-15

**Context**:
微服务架构下，多个服务返回数据格式不统一会导致前端解析困难和 Feign 反序列化混乱。需要统一的响应封装。

**Decision**:
所有 API 返回固定结构 `Result<T>`，包含 `code`（业务状态码）、`message`（提示信息）、`data`（数据体）三段。分页数据使用 `Result<PageData<DTO>>`。**禁止**自行构建 `Map` 或其他响应实体返回给前端。`Result<T>` 定义在公共工具模块中，所有服务引用同一实现。

**Consequences**:

- **正面**：前端统一拦截器处理响应，减少重复代码；Feign 调用结果可统一反序列化；错误码集中管理。
- **负面**：HTTP 状态码与业务状态码分离（HTTP 始终 200，业务码在 body 中），不符合纯 RESTful 语义。
- **缓解**：网关层保留对 401/403/500 等 HTTP 状态码的正确返回；API 文档（Knife4j）明确标注业务码含义。

---

### ADR-009 逻辑删除策略

**Status**: Accepted | **Date**: 2026-01-15

**Context**:
企业级系统需要数据可追溯，物理删除会导致审计断裂和外键关联失效。但全量保留数据会导致表膨胀和查询性能下降。

**Decision**:
所有业务表必须包含 `del_flag` 字段（`tinyint(1) UNSIGNED DEFAULT 0`），删除操作仅标记为 `1`。MyBatis-Plus 逻辑删除插件自动在查询条件中追加 `del_flag = 0`。**禁止**业务代码执行 `DELETE` 语句。字段一旦上线不可物理删除，只能通过 `del_flag` 逻辑废弃。

**Consequences**:

- **正面**：数据可追溯、可恢复；外键关联不会因删除断裂；审计日志完整。
- **负面**：表数据持续增长，查询性能随时间下降；唯一索引需配合 `del_flag` 设计（如 `UNIQUE(name, del_flag)`）。
- **缓解**：定期归档历史数据到冷存储；复合唯一索引包含 `del_flag`；大表提前规划分表策略。

---

### ADR-010 多租户架构

**Status**: Accepted | **Date**: 2026-01-15

**Context**:
平台需要支持多租户数据隔离。候选方案：独立数据库 per 租户、共享数据库独立 Schema、共享数据库共享表（字段隔离）。租户数量预期较多但单租户数据量中等，独立数据库运维成本过高。

**Decision**:
采用共享数据库共享表 + 字段隔离策略。所有业务表包含 `tenant_code` 字段，MyBatis-Plus 多租户插件自动在 SQL 中注入租户过滤条件。租户上下文通过 `autopai-commons-tenant` 模块管理，从请求头/JWT 中解析租户标识并存入 ThreadLocal。

**Consequences**:

- **正面**：运维成本低（一套数据库实例）；新增租户零迁移成本；插件透明注入，业务代码无感知。
- **负面**：单表数据量大时查询性能受影响；租户间数据隔离完全依赖插件正确性（插件失效 = 数据泄露）。
- **缓解**：关键查询必须包含租户字段索引；定期审计 SQL 日志确认租户条件正确注入；超级管理员跨租户操作需额外权限校验。

---

### ADR-011 Docker 容器化部署

**Status**: Accepted | **Date**: 2026-01-15

**Context**:
微服务数量多，手动部署和环境差异导致"在我机器上能跑"问题频发。需要标准化的打包和部署方式。

**Decision**:
所有服务通过 Docker 容器化部署。Java 服务统一使用 `eclipse-temurin:17-jre-alpine` 基础镜像，多阶段构建减小镜像体积。容器内以非 root 用户运行。编排使用 Docker Compose（开发/测试环境）或 K8s（生产环境）。

**Consequences**:

- **正面**：环境一致性（开发=测试=生产）；部署可回滚（镜像版本化）；资源隔离。
- **负面**：镜像构建增加 CI 时间；容器网络引入额外延迟；调试需进入容器内部。
- **缓解**：多阶段构建 + .dockerignore 优化镜像大小；CI 并行构建多服务镜像；JVM 参数显式配置（`-Xms` / `-Xmx`）。

---

## 第三章 项目结构（外部引用）

> 本章内容已迁移至独立文档：[PROJECT_STRUCTURE.md](./PROJECT_STRUCTURE.md)
>
> 该文档包含以下原宪章章节：
> - **模块化与边界**：系统分层全景、模块权责定义、依赖规则、允许的交互模式、反模式清单
> - **技术栈边界**：技术栈清单、公共依赖库（skill-common）
> - **单体/微服务单体模块分层架构**：Controller-Service-DAO 调用链路、各层开发规范
>
> 该文档与宪章具有同等约束力，所有 spec、plan、code、config 必须同时遵守。

---

## 第六章 API 设计标准 (API Design Standards)

### HTTP 方法语义

| 方法       | 语义     | 示例                                         |
| -------- | ------ | ------------------------------------------ |
| `GET`    | 查询资源   | `GET /api/v1/skills?pageNum=1&pageSize=20` |
| `POST`   | 创建资源   | `POST /api/v1/skills`                      |
| `PUT`    | 全量更新资源 | `PUT /api/v1/skills/{id}`                  |
| `DELETE` | 删除资源   | `DELETE /api/v1/skills/{id}`               |

### HTTP 状态码

| 状态码   | 使用场景                |
| ----- | ------------------- |
| `200` | 查询/更新成功             |
| `201` | 创建成功                |
| `204` | 删除成功，无响应体           |
| `400` | 参数校验失败（JSR303 校验错误） |
| `401` | 未认证                 |
| `403` | 无权限                 |
| `404` | 资源不存在               |
| `409` | 业务冲突（名称重复、状态不允许操作）  |
| `429` | 触发限流                |
| `500` | 服务端内部异常             |

### 统一响应体

所有 API 返回固定结构 `Result<T>`：

```json
{
  "code": 200,
  "message": "success",
  "data": { ... }
}
```

**禁止**自行新建返回封装类。

### 分页响应体

```json
{
  "code": 200,
  "message": "success",
  "data": {
    "total": 150,
    "pageNum": 1,
    "pageSize": 20,
    "list": [...]
  }
}
```

- 请求参数：`pageNum`（默认 1）、`pageSize`（默认 20，上限 100）
- 禁止自定义分页字段名（如 `rows`、`records`）

### 排序与筛选

- 排序参数：`sortField` + `sortOrder`（`asc` / `desc`），后端必须做字段白名单校验，禁止前端传任意字段排序
- 筛选参数：按业务字段命名，如 `?status=DRAFT&keyword=测试`

---

## 第七章 服务间通信 (Inter-Service Communication)

### 调用方式

服务间调用统一使用 **OpenFeign**，禁止直接使用 `RestTemplate` 或 `WebClient` 裸调。

### 超时与重试

| 配置项            | 默认值                    |
| -------------- | ---------------------- |
| connectTimeout | 3 秒                    |
| readTimeout    | 10 秒                   |
| 重试次数           | 最多 2 次，仅幂等方法（GET/HEAD） |
| 重试间隔           | 1 秒，指数退避               |

### 熔断降级

- 所有 Feign 接口必须通过 **Sentinel** 配置 fallback 降级实现
- 降级逻辑至少返回明确错误码和降级标识，禁止吞掉异常返回空数据
- 关键路径（多服务编排）需定义降级策略文档

### 禁止事项

- 禁止 Feign 接口直接暴露 Entity 对象，必须使用 DTO
- 禁止在 for 循环内调用 Feign 接口，必须改为批量接口或异步编排
- 禁止服务间调用传递 `MultipartFile`，文件统一走对象存储返回 URL

---

## 第八章 API 版本管理 (API Versioning)

### 版本策略

- URL 路径版本：`/api/v1/skills` → `/api/v2/skills`
- 必须升级主版本号的情况：删除/重命名字段、修改字段类型、修改必填约束、修改业务语义
- 新增可选字段不视为不兼容变更，无需升级版本

### 废弃策略

- 旧版本 API 至少保留 **2 个大版本**过渡期（如 v3 上线后 v1 方可下线）
- 废弃接口需在响应头添加 `Deprecation: true` 和 `Sunset: <日期>`
- 废弃接口至少提前一个版本周期对外通知

---

## 第九章 数据库与 ORM (ORM & Database)

### 实体类 Entity

- 所有数据库实体必须继承框架基类 `BaseEntity`（含 id、createTime、updateTime、createBy、updateBy、delFlag 等公共字段，禁止重复定义）
- 必须添加 `@TableName` 注解显式绑定数据表
- 数据表前缀统一使用 `t_`（历史遗留 `apps_` 前缀表需逐步迁移至 `t_` 前缀）

### Mapper 层

- 所有 Mapper 必须继承 `BaseDao<T>`（项目封装，继承自 MyBatis-Plus `BaseMapper`）
- 禁止引入 JPA、Hibernate、MyBatis 原生等其他持久层框架
- 单表增删改查优先使用 MyBatis-Plus 内置方法，仅复杂多表关联查询可自定义 XML SQL

### 分页查询

- 分页对象强制使用 MyBatis-Plus 原生 `Page` 对象（由 `BaseService.getPage()` 封装）
- 禁止手动拼接 LIMIT、OFFSET 手写分页 SQL
- 分页参数统一由前端传递 `pageNum`、`pageSize`，由 Service 层组装 Page 对象

### 数据库变更

- 涉及数据库结构变更的特性，必须提供 DDL 脚本
- 字段一旦上线不可物理删除，只能通过 `del_flag` 逻辑废弃
- 所有数据库操作必须有对应索引，禁止全表扫描

### 数据库隔离（Database per Service）

每个微服务拥有独立数据库实例（或独立 Schema），服务间数据共享**仅通过 API 进行**：

- 禁止多个服务共享同一数据库
- 禁止跨服务直接 JOIN 查询
- 禁止一个服务写入另一个服务的数据库表
- 数据一致性通过 API 编排或最终一致性方案解决，不得依赖数据库事务跨服务

### 数据库版本迁移

- 数据库结构变更推荐通过 **Flyway** 管理（当前为手动脚本模式，推荐迁移至 Flyway 自动化管理）
- 迁移脚本命名：`V{版本号}__{描述}.sql`，如 `V1.0.0__init_schema.sql`
- 当前模式：DDL 脚本放置于 `db/mysql/` 目录，必须配套编写 `xxx.rollback.sql` 回滚脚本
- 禁止手动在数据库直接执行 DDL，一切变更走迁移脚本/版本化 SQL 文件

### 数据库表结构设计规范

#### 表级基础规范

- **存储引擎**：强制使用 `InnoDB`
- **字符集与排序规则**：强制使用 `utf8mb4` 和 `utf8mb4_general_ci`
- **行格式**：统一使用 `Dynamic`
- **表命名**：必须小写，多个单词用下划线 `_` 隔开，统一采用 `t_` 前缀
- **表注释**：每个表必须提供准确且简明的中文表注释
- **外键约束**：禁止使用物理外键（建表脚本需执行 `SET FOREIGN_KEY_CHECKS = 0;`），所有外键关系由业务代码逻辑维护

#### 字段设计规范

- **主键规范**：表必须有单列主键，名称统一为 `id`，类型 `bigint(20) UNSIGNED`，`NOT NULL AUTO_INCREMENT`
- **公共审计字段（必备）**：实体业务表必须包含：
  - `creator` (`varchar(32) NULL COMMENT '创建人'`)
  - `create_date` (`datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间'`)
  - `updater` (`varchar(32) NULL COMMENT '更新人'`)
  - `update_date` (`datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间'`)
- **逻辑删除**：`del_flag` (`tinyint(1) UNSIGNED DEFAULT 0 COMMENT '删除状态: 0-正常, 1-删除'`)
- **状态与枚举**：优先使用 `tinyint(1)` 或 `int(4)`，**必须**在 `COMMENT` 中完整列出所有枚举值及含义
- **字符串类型**：按需使用 `varchar`（长度阶梯：16, 32, 64, 128, 255），大段文本使用 `text` 或 `longtext`
- **逻辑外键关联**：命名 `目标前缀_id`（如 `app_id`），数据类型与目标表主键一致。为减少连表，可适度冗余展现核心字段

#### 索引设计规范

- **主键索引**：`PRIMARY KEY (id) USING BTREE`
- **常规索引**：对高频查询条件或逻辑外键创建普通 `INDEX`，命名 `idx_字段名`
- **唯一索引**：对业务唯一性字段建立 `UNIQUE INDEX`，命名 `uk_字段名`
- **复合索引**：遵循最左前缀匹配原则
- **租户索引**：多租户场景下，所有业务索引应包含 `tenant_code` 作为前缀字段

---

## 第十章 数据持久化规范 (Persistence Layer Constitution)

> MyBatis XML 映射层（`resources/mapper`）是数据持久化的最后一道防线。本章定义该层的文件组织、SQL 编写、接口一致性、反模式与性能安全的全部约束。本章是对[第九章](#第九章-数据库与-orm-orm--database)中 DAO/Mapper 层规范的细化和扩展。

### 10.1 文件组织与命名

#### 10.1.1 XML 与 Mapper 接口一一对应原则

- 每个 `BaseDao` 子接口对应且仅对应一个 XML 映射文件
- XML 文件名必须与 Mapper 接口类名一致：`UserDao.java` ↔ `UserDao.xml`
- **禁止**一个 XML 文件服务多个 Mapper 接口
- **禁止**一个 Mapper 接口拆分到多个 XML 文件

#### 10.1.2 分包策略

- XML 文件按**业务域**聚合放置，而非按单一 Entity 堆砌
- 目录结构示例：

```
resources/mapper/
├── system/          # 系统管理域
│   ├── UserDao.xml
│   ├── RoleDao.xml
│   └── MenuDao.xml
├── skill/           # 技能管理域
│   ├── SkillDao.xml
│   └── SkillCategoryDao.xml
└── tenant/          # 租户管理域
    └── TenantDao.xml
```

- **禁止**将所有 XML 文件平铺在 `mapper/` 根目录下
- 业务域划分应与微服务模块边界一致

#### 10.1.3 Namespace 规范

- XML 的 `namespace` 必须与 Mapper 接口的全限定名完全一致
- 示例：`com.skill.system.dao.UserDao` ↔ `<mapper namespace="com.skill.system.dao.UserDao">`
- **禁止**硬编码 namespace 字符串，应从 IDE 自动补全获取

### 10.2 SQL 编写宪章（Critical）

> 以下规则标记为 **Critical**，违反即为 P0 级缺陷，CI 门禁直接拦截。

#### 10.2.1 禁止使用 SELECT *

- **规则**：所有查询必须明确列出字段名，禁止使用 `SELECT *`
- **原因**：防止字段冗余传输、防止表结构变更后结果集错位、便于索引优化分析
- **正确示例**：

```xml
<select id="getUserById" resultType="UserDO">
    SELECT id, username, email, status, del_flag
    FROM t_user
    WHERE id = #{id} AND del_flag = 0
</select>
```

- **错误示例**：

```xml

<select id="getUserById" resultType="UserDO">
    SELECT * FROM t_user WHERE id = #{id}
</select>
```

- **例外**：无。即使在开发阶段也不允许，养成习惯比临时方便更重要。

#### 10.2.2 动态 SQL 限制

- **规则**：`<if>` 标签嵌套层级不得超过 **3 层**
- **原因**：过度嵌套的动态 SQL 难以阅读、难以调试、难以优化
- **正确做法**：当条件逻辑复杂时，将部分条件抽取为独立的 `<sql>` 片段或上浮至 Service 层预处理
- **示例**：

```xml

<select id="queryList" resultType="UserDO">
    SELECT id, username, email FROM t_user WHERE del_flag = 0
    <if test="username != null">
        AND username LIKE CONCAT('%', #{username}, '%')
    </if>
    <if test="status != null">
        <if test="status == 1">
            AND status = 1 AND enable_time &lt; NOW()
        </if>
    </if>
</select>
```

- **超出 3 层时的处理**：重构为多个 `<choose>` 分支，或将条件预处理逻辑移至 Service 层

#### 10.2.3 参数传递规范

- **规则**：所有参数必须使用 `#{}` 预编译占位符，严禁使用 `${}` 字符串拼接
- **原因**：`${}` 会导致 SQL 注入风险，且无法利用预编译缓存
- **允许 `${}` 的唯一场景**：动态表名、动态排序字段——且必须在注释中注明风险并经安全评审

```xml

<select id="queryByDynamicTable" resultType="map">

    SELECT id, name FROM ${tableName} WHERE del_flag = 0
</select>
```

- **LIKE 查询**：必须使用 `CONCAT('%', #{keyword}, '%')`，禁止字符串拼接

#### 10.2.4 `<sql>` 片段复用标准

- **规则**：被 2 个及以上 `<select>`/`<update>` 引用的 SQL 片段必须抽取为 `<sql>` 片段
- **命名规范**：`<sql id="base_columns">`、`<sql id="where_condition">`，语义化命名
- **引用方式**：使用 `<include refid="xxx"/>` 引用
- **示例**：

```xml
<sql id="userBaseColumns">
    id, username, email, phone, status, del_flag
</sql>

<select id="getUserById" resultType="UserDO">
    SELECT <include refid="userBaseColumns"/>
    FROM t_user
    WHERE id = #{id} AND del_flag = 0
</select>

<select id="listUsers" resultType="UserDO">
    SELECT <include refid="userBaseColumns"/>
    FROM t_user
    WHERE del_flag = 0
</select>
```

- **禁止**：将 WHERE 条件整体抽取为公共片段后在不同表上复用（表结构不同会导致错误）

### 10.3 Mapper 接口与 XML 的一致性

#### 10.3.1 方法签名与 XML 的映射规则

- Mapper 接口中的每个方法必须在对应的 XML 中有 `<select>`/`<insert>`/`<update>`/`<delete>` 标签，且 `id` 与方法名完全一致
- `resultType` 或 `resultMap` 必须显式声明，禁止依赖默认推断
- 返回类型为 `List<T>` 时，`resultType` 为元素类型 `T`，不是 `List<T>`

#### 10.3.2 `@Param` 注解使用时机

| 场景                          | 是否需要 `@Param` | 示例                                                                          |
| --------------------------- | ------------- | --------------------------------------------------------------------------- |
| 单参数（基本类型/String）            | 不需要           | `UserDO getById(Long id)`                                                   |
| 多参数                         | **必须**        | `List<UserDO> query(@Param("name") String name, @Param("age") Integer age)` |
| 单参数为 Map/DTO                | 不需要           | `List<UserDO> query(Map<String, Object> params)`                            |
| 单参数为 String 且需在 XML 中用属性名引用 | **建议**        | `List<UserDO> queryByName(@Param("name") String name)`                      |

#### 10.3.3 批量操作性能红线

| 操作类型          | 单次提交上限      | 超限处理方式                           |
| ------------- | ----------- | -------------------------------- |
| Batch Insert  | **500 条**   | 分批提交，每批 500 条                    |
| Batch Update  | **200 条**   | 分批提交，每批 200 条                    |
| IN 查询         | **1000 个值** | 超过 1000 个值时拆分为多次查询，Service 层合并结果 |
| Delete by IDs | **500 条**   | 分批删除                             |

- **禁止**：在循环中逐条执行 Insert/Update（必须使用批量操作）
- **强制**：批量操作必须在 Service 层的 `@Transactional` 事务内执行
- **建议**：大批量数据导入使用 `SqlSessionFactory.openSession(ExecutorType.BATCH)` 模式

### 10.4 反模式清单（Anti-patterns）

| 编号    | 反模式                                    | 后果                            | 正确做法                                |
| ----- | -------------------------------------- | ----------------------------- | ----------------------------------- |
| AP-01 | Mapper 中编写复杂业务逻辑（多重循环判断）               | SQL 难以维护、调试、优化；职责越界           | 业务逻辑上浮至 Service 层，Mapper 仅负责数据存取    |
| AP-02 | 多表 JOIN 后返回泛型 `Map<String, Object>`    | 丢失类型安全、字段名拼写错误无法在编译期发现        | 返回强类型 DTO 或 VO，通过 `resultMap` 映射    |
| AP-03 | 在 XML 中拼接动态表名后未做白名单校验                  | SQL 注入风险                      | 调用方必须做白名单校验，并在注释中注明风险               |
| AP-04 | 在 Mapper 中执行跨服务的数据 JOIN                | 破坏微服务边界、数据库耦合                 | 通过 API 编排或数据冗余方案解决                  |
| AP-05 | 使用 `SELECT *`                          | 字段冗余、表结构变更后结果错位               | 明确列出所需字段                            |
| AP-06 | 在 XML 中手写 LIMIT/OFFSET 分页              | 与 MyBatis-Plus 分页插件冲突、分页参数不一致 | 使用 MyBatis-Plus `Page` 对象，由插件自动处理   |
| AP-07 | 一个 XML 文件包含多个 namespace                | 维护混乱、定位困难                     | 一个 XML 一个 namespace，与 Mapper 接口一一对应 |
| AP-08 | 在 `<update>`/`<delete>` 中不加 `WHERE` 条件 | 全表更新/删除，数据灾难                  | 必须包含 `WHERE` 条件，且加上 `del_flag` 过滤   |

### 10.5 性能与安全

#### 10.5.1 分页规范

- **分页插件**：统一使用 MyBatis-Plus `PaginationInnerInterceptor`，禁止引入 PageHelper 等其他分页插件
- **分页对象**：强制使用 `Page<T>` 对象（由 `BaseService.getPage()` 封装）
- **参数传递**：前端传递 `pageNum`（页码，从 1 开始）和 `pageSize`（每页条数），由 Service 层组装 `Page` 对象
- **禁止**：在 XML 中手写 `LIMIT`、`OFFSET` 分页 SQL
- **count 查询**：MyBatis-Plus 分页插件自动执行 count 查询；若 count 性能不佳，可自定义 `countSql` 但必须保证结果准确
- **最大页数限制**：`pageSize` 上限为 **100**，超过时截断为 100 并记录 WARN 日志

#### 10.5.2 大字段（Blob/Text）处理

- **规则**：列表查询禁止返回 `Blob`、`Text`、`LongText` 等大字段
- **原因**：大字段会显著增加内存占用和网络传输量，导致列表接口性能劣化
- **正确做法**：
  - 列表查询使用独立 `<sql>` 片段排除大字段
  - 详情查询单独走包含大字段的专用方法
  - 超大文本考虑使用压缩或存储到 OSS/对象存储，数据库仅存引用路径
- **示例**：

```xml

<sql id="articleListColumns">
    id, title, author, status, create_date
</sql>


<sql id="articleDetailColumns">
    id, title, author, content, status, create_date
</sql>

<select id="listArticles" resultType="ArticleDO">
    SELECT <include refid="articleListColumns"/>
    FROM t_article WHERE del_flag = 0
</select>

<select id="getArticleDetail" resultType="ArticleDO">
    SELECT <include refid="articleDetailColumns"/>
    FROM t_article WHERE id = #{id} AND del_flag = 0
</select>
```

#### 10.5.3 索引安全

- 所有 WHERE 条件中的字段必须有对应索引（参见[第九章 索引设计规范](#第九章-数据库与-orm-orm--database)）
- **禁止**在索引列上使用函数：`WHERE YEAR(create_date) = 2026` → 改为 `WHERE create_date >= '2026-01-01' AND create_date < '2027-01-01'`
- **禁止**隐式类型转换：字符串列查询条件必须传入 String 类型参数

#### 10.5.4 SQL 注入防护

- 所有用户输入参数必须通过 `#{}` 预编译传递
- 使用 `${}` 的场景（动态表名/排序）必须经过白名单校验
- LIKE 查询必须使用 `CONCAT('%', #{keyword}, '%')`，禁止字符串拼接
- 动态排序字段必须从代码层白名单中选取，禁止直接透传前端参数

---

## 第十一章 命名规范 (Naming Conventions)

| 类别           | 规范                               | 示例                                |
| ------------ | -------------------------------- | --------------------------------- |
| 数据库表名        | 小写 + 下划线，`t_` 前缀                 | `t_skill`, `t_skill_version`      |
| Java 实体类     | 大驼峰                              | `Skill`, `SkillVersion`           |
| Controller   | `XxxController`                  | `SkillController`                 |
| Service 接口   | `IXxxService`（或继承 `BaseService`） | `ISkillService`                   |
| Service 实现   | `XxxServiceImpl`                 | `SkillServiceImpl`                |
| Mapper / DAO | `XxxDao`（继承 `BaseDao`）           | `SkillDao`                        |
| Java 包名      | 全小写                              | `com.platform.skill.controller`   |
| REST URL     | 小写 + 短横线，复数资源名                   | `/api/v1/skills`                  |
| Vue 组件       | 大驼峰（文件），短横线（路由）                  | `SkillList.vue` → `/skill-list`   |
| API 方法       | 小驼峰                              | `createSkill()`, `publishSkill()` |
| 测试类          | `业务类名 + Test`                    | `SkillServiceImplTest`            |
| Redis Key    | `{服务名}:{业务域}:{标识}`               | `skill:cache:skill:{id}`          |

---

## 第十二章 后端编码标准 (Backend Coding Standards)

### 遵循规范

阿里巴巴 Java 开发手册最新版，使用 Lombok 简化代码。

### 空值判断强约束

- 对象判空：统一使用 `java.util.Objects.isNull()` / `Objects.nonNull()`
- 字符串判空：统一使用 `org.apache.commons.lang3.StringUtils`（`isEmpty` / `isBlank`）
- 禁用裸判断 `if (obj == null)`、`if (str != "")` 等弱校验写法

### 常量抽取

固定状态码、业务类型、开关标识必须抽入 `XxxConstants` 常量类，禁止魔法数字、魔法字符串散落业务代码。

### 入参校验

接口入参使用 JSR303 `@NotBlank` / `@NotNull` / `@Size` 注解校验，配合分组校验（`AddGroup.class`、`UpdateGroup.class`），全局统一返回校验提示。

### 不可变偏好

- 优先使用 `final` 修饰变量、参数和字段
- DTO 尽量设计为不可变对象（使用 Builder 模式或 record）
- 集合返回使用 `Collections.unmodifiableList()` 或 Guava `ImmutableList`

---

## 第十三章 前端开发规约 (Frontend Development Standards)

### 语法规范

- 彻底禁用 `var`，变量声明仅允许 `const`（常量）、`let`（可变变量）
- 遵循项目 ESLint + Prettier 格式化配置，AI 生成代码必须自动对齐缩进、换行、引号风格
- API 请求统一封装框架自带 request 工具，禁止原生 axios 裸发起请求
- 页面路由、权限按钮由后端菜单权限控制，前端不自行编码权限放行逻辑
- 所有 HTTP 请求路径不要硬编码域名，使用 `baseService` 时只提供相对路径（如 `/bus/your-feature/...`），网关会自动处理

### 标准化页面模板

前端页面被严格划分为**列表页**与**新增/编辑弹窗页**两种标准化模板。新页面不应从零开始编写，必须拷贝并修改现有模版结构。

#### 列表页模式

参考文件：`src/views/sys/user.vue`

- 不单独拆分 Header、Table、Pagination 组件，而是在一个 `.vue` 文件中自上而下包含三块
- **核心逻辑集成**：使用 `import useView from "@/hooks/useView"`
  - 配置 `view` 对象，提供 `getDataListURL`, `deleteURL`, `dataForm` 等参数
  - 通过解构 `useView` 获取标准的增删查改方法（如 `getDataList`, `deleteHandle`, `pageSizeChangeHandle` 等）
- **权限控制**：按钮使用 `v-if="state.hasPermission('...')"` 控制显示
- **弹窗交互**：列表页通过模板 `ref` 调用弹窗子组件的 `init(id)` 方法打开窗口

#### 新增/编辑弹窗模式

参考文件：`src/views/sys/user-add-or-update.vue`

- 结构上是一个 `el-dialog` 包含一个 `el-form`
- **暴露入口**：使用 `defineExpose({ init })` 供父级列表页调用
- **数据加载**：`init` 方法中如果传入了 `id`，则通过 Axios `GET` 请求获取详情回填 `dataForm`；没有则重置表单为新增状态
- **提交与事件**：通过表单规则 `dataFormRef.validate` 验证后发起 POST/PUT 请求；成功后关闭弹窗并触发 `emit("refreshDataList")` 通知父级刷新表格

---

## 第十四章 配置管理 (Configuration Management)

### Nacos 配置中心

- 配置命名规范：`{service-name}-{profile}.yaml`，如 `skill-admin-server-dev.yaml`
- 共享配置（多服务共用）放 `common.yaml` / `datasource.yaml`，服务独有配置放各自文件
- 环境隔离：`dev` / `test` / `prod` 三套独立 Namespace，禁止混用
- 网关路由配置 `gateway.json` 存储于 Nacos，新服务如需对外网可见，必须确保 `gateway.json` 包含该微服务的路由配置

### 配置分类

| 类型   | 示例                    | 热更新                |
| ---- | --------------------- | ------------------ |
| 业务开关 | 功能灰度开关、阈值参数           | 支持，`@RefreshScope` |
| 基础设施 | 数据源、Redis 连接、Nacos 地址 | 不支持，需重启            |
| 密钥凭证 | 数据库密码、API Key         | 不支持，加密存储           |

- 禁止在 `application.yml` 或代码中硬编码环境相关配置
- 禁止将生产环境配置提交到 Git 仓库

---

## 第十五章 服务注册与健康检查 (Service Registry & Health Check)

### 服务注册

- 所有微服务启动后自动注册到 Nacos，服务名遵循 `{系统}-{模块}` 命名，如 `skill-admin-server`
- 服务必须配置 `spring.cloud.nacos.discovery.metadata`，至少包含 `version` 字段

### 健康检查

- 必须暴露 Spring Boot Actuator 端点：`/actuator/health`、`/actuator/health/readiness`、`/actuator/health/liveness`
- 健康检查必须包含数据库、Redis 连通性检测，禁止返回虚假 UP 状态
- 容器化部署时，`readiness` 和 `liveness` 探针接入 K8s

### 优雅停机

- 配置 `server.shutdown=graceful`，超时时间 30 秒
- 收到 SIGTERM 后：停止接收新请求 → 等待处理中请求完成 → 关闭连接池 → 退出进程

---

## 第十六章 日志规范 (Logging Standards)

### 日志级别使用约束

| 级别      | 使用场景                                 |
| ------- | ------------------------------------ |
| `ERROR` | 需人工介入的系统异常（数据库连接失败、第三方服务不可用）         |
| `WARN`  | 可自动恢复的异常（重试成功、降级触发、参数校验失败）           |
| `INFO`  | 关键流程节点（请求进入/响应、服务间调用、状态变更、定时任务开始/结束） |
| `DEBUG` | 开发调试信息（方法入参出参、SQL 参数），生产环境默认关闭       |

### 日志格式

- 每条日志**必须包含** `traceId`，格式参考：`[traceId:xxx] 操作描述`
- Controller 层必须记录：请求方法 + URL + 耗时 + 响应状态码
- Service 层关键操作必须记录：操作类型 + 业务标识（如 Skill ID）

### 禁止事项

- 禁止使用 `System.out.println` 或 `e.printStackTrace()`
- 禁止日志中打印完整请求体/响应体（敏感数据风险）
- 禁止在循环中打印 INFO 级别日志
- 禁止打印用户密码、Token、身份证号等敏感字段；必要时脱敏（如 `138****1234`）

---

## 第十七章 异常处理与错误码 (Exception Handling & Error Codes)

### 业务主动抛出异常

- 所有业务校验失败、流程阻断场景，统一抛出 `BusinessException(String msg)` 或 `BusinessException(String code, String msg)`
- `code` 参数对应统一错误码，用于前端/调用方按错误码分支处理
- 全局使用 `@RestControllerAdvice` 统一捕获封装返回

### 禁止行为

- Controller 层手写 try-catch 捕获异常并手动组装 Map/Result 返回
- 自定义全新全局异常处理器

### 错误码分段规则

所有业务异常返回统一错误码，按模块分段，避免多服务间错误码冲突：

| 错误码范围           | 归属               | 示例                                     |
| --------------- | ---------------- | -------------------------------------- |
| `1xxxx`         | 通用错误             | `10001` 参数校验失败、`10002` 未认证、`10003` 无权限 |
| `2xxxx`         | Skill 模块         | `20001` 名称重复、`20002` 状态不允许操作           |
| `3xxxx`         | Skill Version 模块 | `30001` 版本号冲突、`30002` 版本不存在            |
| `4xxxx ~ 9xxxx` | 预留               | 后续业务模块按序占位                             |

### 使用方式

```java
// 通用错误
throw new BusinessException("10001", "参数校验失败");

// Skill 模块错误
throw new BusinessException("20001", "Skill 名称已存在");

// 降级错误
throw new BusinessException("50001", "Skill 服务暂不可用，请稍后重试");
```

- 错误码定义在公共模块的常量类中，各业务模块引用，禁止各自散落定义
- 新增错误码必须注册到公共常量类

---

## 第十八章 安全与认证 (Security & Auth)

- 后续迭代通过 Spring Security + JWT 接入统一登录，使用 `@PreAuthorize` 注解控制接口权限
- **JWT 令牌透传**：接入认证后，所有服务间调用必须透传 JWT 令牌（通过 `Authorization` 请求头），下游服务负责验签和权限校验，不得信任上游传参替代鉴权
- **禁止**在 Security 配置中白名单批量放行接口
- 敏感配置必须通过配置中心管理，禁止硬编码
- 用户密码必须使用不可逆算法加密存储
- SQL 必须参数化（MyBatis `#{}`），禁止字符串拼接（`${}` 仅用于动态表名/列名，且必须白名单校验）
- 敏感数据日志输出必须脱敏

---

## 第十九章 分布式追踪 (Distributed Tracing)

### traceId 生成与透传

- 每个请求进入系统时自动生成 `traceId`，贯穿整个调用链
- 前端请求由网关/首个服务从 `X-Trace-Id` 请求头读取，无则生成新值
- 服务间 Feign 调用通过 `X-Trace-Id` 请求头自动透传，禁止各服务自行重置

### 日志输出

- 所有日志必须包含 `traceId`（通过 MDC 自动注入），格式：`[traceId:xxx] 日志内容`
- 响应体不对外暴露 traceId（安全考虑），仅内部日志使用

### 技术选型

- 链路追踪：**Micrometer Tracing** + Brave（Zipkin 兼容），后续可升级到 SkyWalking
- 禁止各服务引入不同追踪框架，必须统一

---

## 第二十章 测试规范 (Testing Standards)

- 测试技术栈：JUnit 5 + Mockito（后端）、Vitest（前端）
- 测试代码路径：`src/test/java`，包路径与主业务代码完全对齐
- 测试类命名规则：业务类名 + Test，例如 `SkillServiceImplTest`
- 仅允许对 Service 层编写单元测试，Controller、Mapper 一般不单独编写单测
- 单元测试不依赖任何外部环境（数据库、Redis、外部服务必须 Mock）
- Service 层覆盖率不低于 70%

---

## 第二十一章 幂等性与限流 (Idempotency & Rate Limiting)

### 幂等性要求

- 所有写操作（POST / PUT / DELETE）必须支持幂等
- 前端/调用方传入 `X-Idempotent-Key` 请求头（UUID），后端基于该 key 做 Redis 去重

### 实现方式

```java
// 伪代码示例
String idempotentKey = request.getHeader("X-Idempotent-Key");
if (redis.setIfAbsent("idempotent:" + idempotentKey, "1", 10, TimeUnit.MINUTES)) {
    // 执行业务逻辑
} else {
    return Result.ok(); // 重复请求，直接返回成功
}
```

- `X-Idempotent-Key` 必须传入，无则不处理（按新请求执行）
- 去重周期默认 10 分钟（Redis TTL），超时后视为新请求

### 限流策略

- 网关层：全局 QPS 限流，防止恶意请求打垮系统
- 敏感接口单独限流（如 Skill 发布接口：单用户每分钟不超过 10 次）
- 限流组件：Sentinel
- 触发限流时返回 HTTP `429 Too Many Requests`
- 响应体包含 `Retry-After` 头，提示客户端重试等待时间

---

## 第二十二章 Redis 使用规范 (Redis Usage Standards)

### Key 命名规范

```
{服务名}:{业务域}:{标识}
```

示例：

```
skill:cache:skill:{id}
skill:rate:user:{userId}:action
skill:idempotent:{key}
```

### TTL 强制要求

- 所有 Redis Key **必须设置 TTL**，禁止永久 Key
- 缓存类：建议 5~30 分钟
- 幂等去重：10 分钟
- 限流计数器：按限流窗口设置

### 禁止事项

- 禁止使用 `KEYS *` 命令（使用 `SCAN` 替代）
- 禁止将 Redis 作为持久化数据库使用
- 禁止在 Redis 中存储超过 1MB 的数据

---

## 第二十三章 Docker 与容器化 (Docker Standards)

### 基础镜像

- Java 服务统一使用 `eclipse-temurin:17-jre-alpine`
- 禁止使用 `latest` 标签，必须指定版本

### 镜像命名

```
{仓库地址}/{服务名}:{版本号}
```

示例：`registry.cn-hangzhou.aliyuncs.com/platform/skill-admin-server:1.0.0`

### 资源限制

- JVM 堆内存不超过容器内存限制的 75%
- 启动参数必须显式指定 `-Xms` 和 `-Xmx`，如 `-Xms256m -Xmx512m`

### Dockerfile 规范

- 禁止在镜像中存储密钥、证书等敏感文件
- 使用多阶段构建减小镜像体积
- 容器内以非 root 用户运行

---

## 第二十四章 代码治理 (Code Governance)

### 24.1 Git 提交规范

采用 **Conventional Commits** 规范：

```
<type>(<scope>): <subject>

<body>

<footer>
```

#### Type 清单

| Type       | 语义          | 示例                                     |
| ---------- | ----------- | -------------------------------------- |
| `feat`     | 新增功能        | `feat(skill): 新增 Skill 列表分页功能`         |
| `fix`      | 修复 Bug      | `fix(skill): 修复发布状态下仍可编辑的 bug`         |
| `refactor` | 重构（不改变外部行为） | `refactor(skill): 重构状态机为枚举驱动`          |
| `docs`     | 文档变更        | `docs(api): 更新 API 接口文档`               |
| `test`     | 测试相关        | `test(skill): 补充 SkillService 单元测试`    |
| `chore`    | 构建/工具/依赖变更  | `chore(deps): 升级 MyBatis-Plus 至 3.5.7` |
| `perf`     | 性能优化        | `perf(query): 优化 Skill 列表查询索引`         |
| `style`    | 代码格式（不影响逻辑） | `style(format): 统一缩进为 2 空格`            |
| `ci`       | CI/CD 配置变更  | `ci(pipeline): 新增 SonarQube 扫描步骤`      |

#### 规则

- `subject` 简明描述变更内容，不超过 50 字符，使用祈使句（中文：动宾结构）
- `scope` 可选，标明影响范围（模块名）
- `body` 可选，解释 **为什么** 做这个变更（而非 **做了什么**——diff 已经说明了）
- `footer` 用于标注 BREAKING CHANGE 或关联 Issue（如 `Closes #123`）
- 一个提交只做一件事——禁止将不相关的变更混合在同一 commit 中
- 提交信息使用中文

### 24.2 分支策略

采用 **GitHub Flow 简化版**（适合中小团队持续交付）：

```
main (受保护)
 ├── feature/skill-crud       ← 功能分支，完成后 PR 合入 main
 ├── feature/skill-publish    ← 功能分支
 ├── fix/skill-edit-bug       ← 修复分支
 ├── refactor/status-machine  ← 重构分支
 └── chore/upgrade-deps       ← 杂项分支
```

#### 分支命名规范

| 前缀          | 用途       | 示例                                 |
| ----------- | -------- | ---------------------------------- |
| `feature/`  | 新功能开发    | `feature/skill-version-management` |
| `fix/`      | Bug 修复   | `fix/skill-publish-status-error`   |
| `refactor/` | 代码重构     | `refactor/extract-base-service`    |
| `chore/`    | 构建、依赖、配置 | `chore/upgrade-element-plus`       |
| `hotfix/`   | 生产紧急修复   | `hotfix/login-redirect-loop`       |

#### 规则

- `main` 分支受保护，禁止直接 push，仅通过 PR 合入
- 所有开发工作在 feature/fix 分支上进行
- 分支命名使用小写 + 短横线，语义清晰
- 功能分支生命周期不超过 **2 周**——长期分支应及时 rebase 或拆分
- PR 合入前必须通过所有 CI 检查且至少 1 人 Code Review 通过
- `hotfix` 分支从 `main` 拉出，修复后合入 `main` 并打 tag

### 24.3 Code Review 检查清单

每个 PR 必须由至少 1 名开发者 Review 通过后方可合入。以下为强制检查项：

#### 架构合规

- [ ] 代码遵循分层架构（Controller → Service → Mapper），无跨层调用
- [ ] 新增模块/服务放置在正确目录下（业务功能在 `new` 下，非 `admin`）
- [ ] 未引入未经审核的第三方依赖
- [ ] 公共模块未被业务代码污染

#### API 与数据契约

- [ ] API 遵循 RESTful 规范，使用正确的 HTTP 方法和状态码
- [ ] 所有返回值使用 `Result<T>` 包装，无裸 Map 返回
- [ ] 分页使用 `PageData` 封装，字段名符合规范
- [ ] Feign 接口使用 DTO，不暴露 Entity

#### 数据库

- [ ] 新增/修改表结构有对应 DDL 脚本和 rollback 脚本
- [ ] 表名使用 `t_` 前缀，包含审计字段和 `del_flag`
- [ ] 查询字段有对应索引，无全表扫描风险
- [ ] SQL 使用 `#{}` 参数化，无 `${}` 字符串拼接（动态表名除外）

#### 安全

- [ ] 无硬编码密钥、密码、Token
- [ ] 接口有 `@PreAuthorize` 权限注解
- [ ] 敏感数据日志已脱敏
- [ ] 用户输入有校验（JSR303 或 ValidatorUtils）

#### 代码质量

- [ ] 无 `System.out.println` / `e.printStackTrace()`
- [ ] 无 TODO / FIXME / XXX（生产代码）
- [ ] 无魔法数字/字符串（已抽取为常量）
- [ ] 空值判断使用 `Objects.isNull` / `StringUtils.isBlank`
- [ ] ESLint / Checkstyle 零警告零错误

#### 测试

- [ ] Service 层公有方法有对应单元测试
- [ ] 测试不依赖外部环境（DB/Redis 已 Mock）
- [ ] 覆盖率不低于 70%

#### 前端专项

- [ ] 使用 `useView` Hook 处理 CRUD，未自行维护分页参数
- [ ] 页面遵循标准化模板（列表页 + 弹窗页）
- [ ] HTTP 请求使用相对路径，未硬编码域名
- [ ] 权限按钮使用 `v-if="state.hasPermission('...')"` 控制

#### 配置与部署

- [ ] 环境相关配置通过 Nacos 管理，未硬编码
- [ ] 新服务已配置 Nacos Gateway 路由（`gateway.json`）
- [ ] 已提供菜单及权限字典 SQL 脚本（`db/mysql/`）
- [ ] Dockerfile 遵循规范（指定版本、非 root、多阶段构建）

### 24.4 CI/CD 门禁标准

PR 提交后必须通过以下 CI 流水线全部检查，方可合入 `main`：

#### Stage 1: 静态检查（Fast Gate，< 1 分钟）

| 检查项             | 工具                       | 通过标准              |
| --------------- | ------------------------ | ----------------- |
| 后端代码风格          | Alibaba P3C / Checkstyle | 零 Block 级违规       |
| 前端代码风格          | ESLint + Prettier        | 零 error，零 warning |
| TypeScript 类型检查 | `tsc --noEmit`           | 零类型错误             |
| 敏感信息扫描          | GitLeaks / TruffleHog    | 零密钥泄露             |

#### Stage 2: 编译构建（< 5 分钟）

| 检查项    | 命令                                          | 通过标准          |
| ------ | ------------------------------------------- | ------------- |
| 后端编译   | `mvn clean compile -DskipTests`             | BUILD SUCCESS |
| 前端构建   | `npm run build`                             | 构建成功，无错误      |
| 公共模块安装 | `mvn clean install -DskipTests`（commons 模块） | BUILD SUCCESS |

#### Stage 3: 测试（< 10 分钟）

| 检查项    | 工具                       | 通过标准              |
| ------ | ------------------------ | ----------------- |
| 后端单元测试 | JUnit 5 + Maven Surefire | 100% 通过，覆盖率 ≥ 70% |
| 前端单元测试 | Vitest                   | 100% 通过           |
| 覆盖率报告  | JaCoCo / c8              | 生成报告并上传           |

#### Stage 4: 安全扫描（< 3 分钟）

| 检查项    | 工具                      | 通过标准               |
| ------ | ----------------------- | ------------------ |
| 依赖漏洞扫描 | OWASP Dependency-Check  | 无 Critical/High 漏洞 |
| 容器镜像扫描 | Trivy（如有 Dockerfile 变更） | 无 Critical 漏洞      |

#### Stage 5: 部署（仅 main 分支）

| 步骤          | 说明                       |
| ----------- | ------------------------ |
| 构建镜像        | 根据 Dockerfile 构建并推送到镜像仓库 |
| 部署到 dev     | 自动部署到 dev 环境             |
| 冒烟测试        | 执行核心接口自动化测试              |
| 人工审批 → test | 人工确认后部署到 test 环境         |
| 人工审批 → prod | 人工确认后部署到 prod 环境（需两人审批）  |

#### 门禁失败处理

- Stage 1-4 任一失败：PR 不可合入，需修复后重新推送
- Stage 5 冒烟测试失败：自动回滚 dev 部署，通知开发团队
- 所有失败需在 PR 中贴出错误日志和修复方案

---

## 第二十五章 不可协商约束 (Non-Negotiable Constraints)

以下约束不可违反，适用于本项目所有模块和服务：

1. **名称全局唯一**：数据库唯一索引 + 应用层双重校验
2. **必填字段不可为空**：前端 + 后端双重校验
3. **已发布（PUBLISHED）状态不可直接编辑**：必须先下线或创建新版本，修改后状态回到草稿（DRAFT）
4. **软删除**：所有删除操作仅标记 `del_flag`，不做物理删除
5. **索引覆盖**：所有数据库查询操作必须有对应索引，禁止全表扫描
6. **状态机驱动**：状态流转必须通过枚举的方法封装控制（`isEditable()`、`canPublish()`、`canOffline()`），禁止散落的 if-else 判断
7. **版本号语义化**：自动递增仅限修订号（第三位），次版本升级需手动声明
8. **版本历史可追溯**：每次编辑已发布内容时，自动将当前内容快照到版本表，审计追踪不丢失
9. **微服务边界不可侵犯**：服务间通信只能通过 HTTP RESTful 接口，禁止直接访问其他服务的数据库表
10. **统一返回体**：所有 API 必须使用 `Result<T>` 包装返回

---

## 第二十六章 AI 代码生成红线 (AI Code Generation Red Lines)

AI 生成代码时，以下行为**绝对禁止**：

- 不合并、不拆分原有项目模块结构
- 不修改 BaseEntity、BaseMapper、IService / BaseService 框架基类源码
- 不替换持久层、全局异常处理器
- 不跨层编写逻辑，不简化分层架构
- 不使用过时语法、不引入未审核依赖
- 数据表新增必须遵守 `t_` 前缀规则
- 分页、数据库操作严格绑定 MyBatis-Plus 原生 API
- 统一响应结果强制使用 `Result<T>`，禁止自行构建 `Map` 或其他响应实体
- 前端新页面必须拷贝并修改标准化模板（参考 `sys/user.vue` 和 `sys/user-add-or-update.vue`），保证使用 `useView` 处理分页和表格状态
- 所有 HTTP 请求路径不硬编码域名，使用相对路径
- 所有产出代码不得违背本宪章任意一条规则

### AI 工具开发前置检查清单

完成代码后，必须验证以下前置条件：

1. 检查 Nacos Gateway 路由配置是否包含新服务
2. 检查权限菜单 SQL 是否齐全（`db/mysql/` 目录下提供菜单及权限字典插入脚本）
3. 检查数据库 DDL 脚本和 rollback 脚本是否配套
4. 检查公共依赖是否已构建（`mvn clean install -DskipTests`）

未满足以上条件的特性视为**未完成**。

若业务存在特殊场景需突破约束，必须人工手动备注说明并确认修改方案，AI 不得自行越规编码。

---

## 第二十七章 治理与修订 (Governance)

### 宪法优先

本宪章优先于所有其他开发规范、文档和个人实践。任何规格、方案、代码与宪章冲突时，以宪章为准。本文档与历史规范冲突时，以本文档为准。

### 修订程序

| 变更类型                | 流程                                  | 版本号变更                    |
| ------------------- | ----------------------------------- | ------------------------ |
| 重大变更（新增/删除原则、技术栈替换） | 核心技术决策者讨论 → 技术评审会决议 → 制定迁移计划 → 更新文档 | 主版本号 +1（如 3.0.0 → 4.0.0） |
| 中等变更（新增规则、补充约束）     | 核心技术决策者讨论确认 → 更新文档                  | 次版本号 +1（如 3.0.0 → 3.1.0） |
| 轻微变更（措辞修正、示例补充）     | PR 提交 → Reviewer 确认 → 合并            | 修订号 +1（如 3.0.0 → 3.0.1）  |

### 合规检查

所有 PR 必须验证宪章合规性。违反原则但有充分理由的，必须在 PR 描述中详细说明违反原因、影响评估和替代方案分析，并经核心技术决策者审批。

### 本文件作用

本文件作为项目的最高治理文档，属于长期记忆约束文件。后续执行需求分析、代码生成、模块新增、功能迭代、Bug 修复时，必须优先读取本宪章。所有产出内容不得违背上述任意一条规则。

---

## 附录 A：Mapper XML 代码审查 Checklist

> 每次 PR 涉及 `resources/mapper` 目录变更时，Reviewer 必须逐项检查以下清单。任何一项不通过即要求修改。

### 文件组织

- [ ] XML 文件名与 Mapper 接口名一一对应（`XxxDao.xml` ↔ `XxxDao.java`）
- [ ] XML 文件按业务域分包放置，未平铺在根目录
- [ ] `namespace` 与 Mapper 接口全限定名完全一致
- [ ] 一个 XML 文件只包含一个 namespace

### SQL 编写

- [ ] 无 `SELECT *`，所有查询明确列出字段名
- [ ] `<if>` 嵌套层级不超过 3 层
- [ ] 所有参数使用 `#{}`，无 `${}`（或 `${}` 已注明风险并经白名单校验）
- [ ] 重复 SQL 已抽取为 `<sql>` 片段
- [ ] 所有查询包含 `del_flag = 0` 基础过滤
- [ ] LIKE 查询使用 `CONCAT('%', #{keyword}, '%')`
- [ ] WHERE 条件字段有对应索引
- [ ] 索引列上无函数调用
- [ ] 无隐式类型转换

### 接口一致性

- [ ] Mapper 接口方法在 XML 中有对应标签（`id` 一致）
- [ ] `resultType`/`resultMap` 显式声明
- [ ] 多参数方法使用 `@Param` 注解
- [ ] 返回类型为强类型 DTO/DO，非泛型 Map

### 批量操作

- [ ] Batch Insert ≤ 500 条/次
- [ ] Batch Update ≤ 200 条/次
- [ ] IN 查询 ≤ 1000 个值
- [ ] 无循环内逐条 Insert/Update
- [ ] 批量操作在 `@Transactional` 内

### 反模式检查

- [ ] XML 中无复杂业务逻辑（多重循环/判断）
- [ ] 无多表 JOIN 返回 `Map<String, Object>`
- [ ] 无跨服务数据 JOIN
- [ ] 无手写 LIMIT/OFFSET 分页
- [ ] `<update>`/`<delete>` 均有 WHERE 条件

### 性能与安全

- [ ] 列表查询未返回 Blob/Text 大字段
- [ ] 大字段有独立的详情查询方法
- [ ] 分页使用 MyBatis-Plus `Page` 对象
- [ ] `pageSize` ≤ 100
- [ ] 无 SQL 注入风险（参数全部预编译）
- [ ] 动态排序字段经过白名单校验

---

> **Version**: 4.3.0 | **Ratified**: 2026-07-15 | **Last Amended**: 2026-07-15
>
> *融合来源：ARCHITECTURE_CONTRACT.md（autopai-cloud 架构契约）+ web-dev-constitution.md v3.0.0（Skill 平台宪法）*
>
> *本文档以 Linux 内核文档风格为标杆：专业、简洁、无歧义、具有权威性。*
