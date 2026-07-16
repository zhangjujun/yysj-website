# Constitution

> **上位法 · 不可违反的约束与全局设计原则**
>
> 本宪法定义所有后续规格、方案、代码必须服从的底线。项目基于 Spring Cloud 和 Vue 3 构建前后端分离的企业级微服务平台（参考实现：`autopai-cloud`），采用\*\*规格驱动开发（SDD）\*\*模式，为二次开发与 AI 辅助编程提供事实锚点和基准参考。

---

## Core Principles

### 宪法精神

四条无论技术如何迭代都不能违背的底层信念：

1. **契约优于实现 (Contract over Implementation)** — 接口契约（API 签名、数据模型、事件格式）是系统间协作的唯一真相来源。实现可替换，契约不可随意变更。
2. **边界先于功能 (Boundaries before Features)** — 编写任何业务逻辑之前，先明确该逻辑归属哪个模块、依赖谁、被谁依赖。"放在哪里"比"怎么实现"更重要。
3. **可观测先于可运行 (Observability before Functionality)** — 每个服务自带健康检查、链路追踪、结构化日志——这是出厂标配，不是锦上添花。
4. **简单性是安全的选择 (Simplicity is the Safe Choice)** — 当复杂方案和简单方案都能解决问题时，选简单的。每引入一个新框架、新中间件，其收益必须显著大于认知负担。

### 核心原则

#### I. 测试驱动开发（TDD）

新增功能遵循 TDD 流程：先写测试 → 测试失败 → 实现功能 → 测试通过。Service 层每个公有方法必须有对应单元测试，覆盖率不低于 70%。前端核心业务组件必须有 Vitest 测试。单元测试不依赖外部环境（数据库、Redis、外部服务必须 Mock）。

#### II. 规范优于自由

Java 代码遵循《阿里巴巴 Java 开发手册》最新版；TypeScript 代码通过项目 ESLint 检查，零警告零错误。一切已有架构约定（基类继承、统一返回结构、分层模板）优先于个人偏好——若需偏离，必须在 PR 中明确理由。生产代码禁止包含 TODO/FIXME/XXX。

#### III. 微服务边界不可侵犯

服务间通信只能通过 HTTP RESTful 接口。**禁止**任何服务直接访问其他服务的数据库表。

#### IV. 实施前想清楚（Spec-Driven）

所有功能必须经过 Specify → Clarify → Plan → Tasks 流程方可开始编码。spec.md 只回答 **What & Why**（用户价值、业务需求、验收标准），**禁止**包含框架、库、技术选型等实现细节。plan.md 才回答 **How**（技术方案、数据模型、接口契约）。规格编写如遇模糊点，禁止自行假设，必须先澄清。

#### V. 安全第一

**禁止**在代码、配置文件、提交记录中硬编码密钥、密码、Token——敏感配置通过配置中心管理。用户密码使用不可逆算法加密存储。SQL 参数化（MyBatis `#{}`），禁止字符串拼接。敏感数据日志输出脱敏。

#### VI. 文档分层不混淆

严格区分 spec 和 plan 的职责边界：spec 不含实现细节，plan 不含模糊需求描述。过程文档使用中文。

#### VII. 进度连续性

仓库根目录维护 `PROGRESS.md`，记录 feature 列表与状态、当前焦点、进展、阻塞与决策日志。每次会话开始先读进度文件，关键节点及时更新。

#### VIII. 不可变数据偏好（Immutability Preference）

在语言和框架允许范围内，优先使用不可变数据结构。Java 优先用 `final` 修饰变量、参数和字段；TypeScript 优先用 `const`、`readonly` 和不可变更新模式（展开运算符而非直接修改）。

### 架构公理

以下公理是推导所有具体规则的逻辑前提，不可辩论、不可折中：

| 编号 | 公理                | 推论                                    |
| -- | ----------------- | ------------------------------------- |
| A1 | **依赖方向单向向下**      | 基础层不依赖表现层；DAO 不依赖 Service；公共模块不依赖业务模块 |
| A2 | **数据所有权归属单一服务**   | 一个数据表只允许一个服务写入；跨服务数据需求通过 API 解决       |
| A3 | **接口是契约，实现是细节**   | 前端不依赖后端实现细节，后端不依赖前端 UI 状态             |
| A4 | **故障是常态，不是异常**    | 每个外部调用都需超时、重试、降级策略；不存在"不会失败"的调用       |
| A5 | **幂等是分布式系统的基本要求** | 所有写操作支持幂等重试；重复请求不产生副作用                |
| A6 | **配置即代码**         | 所有环境差异通过配置中心管理，不通过代码分支或硬编码区分          |

## Technical Boundaries

> 技术栈作为不变的边界条件。变更需经评审方可执行。

| 层面       | 选型                                                  | 版本约束                                     |
| -------- | --------------------------------------------------- | ---------------------------------------- |
| 前端框架     | Vue 3                                               | ≥ 3.4，Composition API + `<script setup>` |
| 类型系统     | TypeScript                                          | 5.x                                      |
| 构建工具     | Vite                                                | ≥ 5.0                                    |
| UI 组件库   | Element Plus                                        | ≥ 2.9，中文语言包                              |
| 状态管理     | Pinia                                               | —                                        |
| 路由       | Vue Router                                          | 4.x                                      |
| HTTP 客户端 | Axios                                               | ≥ 1.7，统一拦截器封装                            |
| 表格组件     | VXE Table                                           | 复杂表格场景                                   |
| 图表库      | ECharts                                             | 数据可视化                                    |
| 流程设计     | Flowable 设计器                                        | 工作流场景                                    |
| 富文本      | WangEditor                                          | 内容编辑场景                                   |
| 后端框架     | Spring Boot                                         | 3.x（当前 3.3.9），JDK 17                     |
| 微服务治理    | Spring Cloud                                        | 2023.0.5                                 |
| 服务注册与配置  | Spring Cloud Alibaba Nacos                          | 2023.0.1.2                               |
| 网关       | Spring Cloud Gateway                                | —                                        |
| ORM      | MyBatis-Plus                                        | ≥ 3.5，禁止 JPA/Hibernate                   |
| 数据库      | MySQL                                               | 8.0+，InnoDB 引擎，utf8mb4 编码                |
| API 风格   | RESTful                                             | JSON 序列化，统一响应体格式                         |
| API 文档   | Knife4j                                             | —                                        |
| 版本控制     | Git                                                 | 主分支保护 + feature 分支开发                     |
| 服务间调用    | OpenFeign + Sentinel                                | connect 3s / read 10s                    |
| 熔断降级     | Sentinel                                            | 所有 Feign 接口配置 fallback                   |
| 健康检查     | Spring Boot Actuator                                | 暴露 health / readiness / liveness         |
| 负载均衡     | Spring Cloud LoadBalancer                           | —                                        |
| 本地缓存     | Redis                                               | —                                        |
| 对象存储     | 腾讯云 COS STS SDK                                     | —                                        |
| 链路追踪     | Micrometer Tracing + Brave（可升级 SkyWalking）          | traceId 贯穿所有服务，Zipkin 兼容                 |
| 基础设施     | Nacos · Redis · Docker · Elasticsearch · SkyWalking | —                                        |

---

## Project Structure

### System Layering Overview

```
┌─────────────────────────────────────────────────────────┐
│                    接入层 (Access Layer)                   │
│            Nginx / Ingress → Spring Cloud Gateway        │
│         (流量路由 · 跨域处理 · 统一鉴权 · 限流)              │
├─────────────────────────────────────────────────────────┤
│                  前端应用层 (Frontend)                     │
│              Vue 3 SPA (Element Plus + Pinia)           │
│         (用户交互 · 路由守卫 · useView CRUD 模板)           │
├─────────────────────────────────────────────────────────┤
│                业务微服务层 (Business Services)             │
│  ┌──────────┐  ┌──────────┐  ┌──────────────────────┐   │
│  │  admin   │  │ gateway  │  │  new (业务扩展服务)     │   │
│  │ 系统管理  │  │  网关     │  │  (按业务线横向扩展)     │   │
│  └────┬─────┘  └────┬─────┘  └──────────┬───────────┘   │
│       │              │                   │               │
│  ┌────┴──────────────┴───────────────────┴──────────┐   │
│  │           公共能力层 (Commons / Infrastructure)     │   │
│  │  tools · mybatis · security · log · tenant · swagger│   │
│  └───────────────────────┬───────────────────────────┘   │
├──────────────────────────┼──────────────────────────────┤
│              中间件与存储层 (Middleware & Storage)          │
│    Nacos (注册/配置) · MySQL (主存储) · Redis (缓存)       │
│    Elasticsearch (搜索) · Skywalking (链路追踪/监控)       │
└─────────────────────────────────────────────────────────┘
```

### 核心服务模块

- **`gateway`**：统一 API 网关。负责请求转发、跨域处理及统一鉴权（结合 Nacos 配置路由策略）。默认端口 `8080`。
- **`admin`** (`admin-server`)：核心管理后台服务。提供用户、角色、菜单、部门等基础系统管理能力。`context-path` 为 `/sys`，默认端口 `8082`。
- **`new`** (`new-server`)：**业务服务（开发主战场）**。所有新业务线功能依据 `new-server` 模板在同级目录新建微服务。`context-path` 为 `/bus` 或自定义业务名称，默认端口 `18000`。
- **`commons`** (`skill-common`)：公共能力提取模块，以 Maven POM 聚合：
  - `commons-tools`：基础工具类（`Result<T>` 统一返回体、`PageData` 等）。
  - `commons-mybatis`：数据层增强封装（`BaseDao<T>`、`BaseService<T>`）。
  - `commons-security`：统一安全与权限校验（租户上下文）。
  - `commons-log`：操作日志自动记录组件。
  - `commons-tenant`：多租户隔离支持。
  - `commons-swagger`：Knife4j OpenAPI 接口文档集成。

### Frontend

- **`web`**：独立前端工程目录。
  - `src/views`：页面视图组件库（按业务线分目录，如 `/sys`）。
  - `src/hooks`：通用组合式 API（核心：`useView.ts` 处理 CRUD 状态）。
  - `src/service` / `src/utils/http.ts`：请求封装与异常拦截。
  - `src/components`：通用业务组件。

### Data & Infrastructure

- **`db/`**：数据库初始化及增量迁移脚本。`db/mysql/*.sql` 包含所有历史增量 DDL/DML 和对应 Rollback 脚本。
- **`docker/` & `docker-compose/`**：容器化部署文件，包含 JDK 17 基础镜像 Dockerfile 和中间件 Compose 编排。
- **`specs/`**：SDD 规格文档存放地，包含历史需求的详细业务说明与技术方案。

### Module Responsibility Definitions

#### 接入层 — Spring Cloud Gateway

| 属性       | 定义                              |
| -------- | ------------------------------- |
| **职责**   | 统一 API 路由、跨域处理、访问鉴权、流量控制（限流）    |
| **端口**   | `8080`                          |
| **路由配置** | 存储于 Nacos `gateway.json`，支持动态刷新 |
| **禁止**   | 不包含任何业务逻辑；不直接访问数据库              |

#### 核心管理服务 — admin-server

| 属性     | 定义                         |
| ------ | -------------------------- |
| **职责** | 用户、角色、菜单、部门等基础系统管理能力       |
| **端口** | `8082`，context-path `/sys` |
| **边界** | 仅管理系统基础数据；业务功能不得放入此服务      |
| **依赖** | commons 全部子模块              |

#### 业务服务 — new

| 属性               | 定义                           |
| ---------------- | ---------------------------- |
| **职责**           | 所有不属于基础系统管理的新业务线功能           |
| **端口**           | `18000`（首个），后续递增             |
| **context-path** | `/bus` 或自定义业务缩写              |
| **扩展规则**         | 依据 `new-server` 模板在同级目录新建微服务 |
| **禁止**           | 不得修改 admin-server 的代码或数据库表   |

#### 公共能力层 — commons

| 子模块                | 职责                                                                        | 依赖方向      |
| ------------------ | ------------------------------------------------------------------------- | --------- |
| `commons-tools`    | `Result<T>` 统一返回体、`PageData` 分页封装、通用工具类                                   | 被所有业务模块依赖 |
| `commons-mybatis`  | `BaseDao<T>` / `BaseService<T>` / `BaseServiceImpl` 数据层增强、自动分页、逻辑删除、多租户插件 | 被所有业务模块依赖 |
| `commons-security` | 统一安全与权限校验、租户上下文注入                                                         | 被所有业务模块依赖 |
| `commons-log`      | 操作日志自动记录组件（AOP）                                                           | 被所有业务模块依赖 |
| `commons-tenant`   | 多租户隔离支持                                                                   | 被所有业务模块依赖 |
| `commons-swagger`  | Knife4j OpenAPI 接口文档集成                                                    | 被所有业务模块依赖 |

#### 前端工程 — web

| 目录                                  | 职责                                    |
| ----------------------------------- | ------------------------------------- |
| `src/views`                         | 页面视图组件（按业务线分目录）                       |
| `src/hooks`                         | 通用组合式 API（核心：`useView.ts` 处理 CRUD 状态） |
| `src/service` / `src/utils/http.ts` | 请求封装与异常拦截                             |
| `src/components`                    | 通用业务组件                                |

#### 数据与基建

| 目录                            | 职责                                       |
| ----------------------------- | ---------------------------------------- |
| `db/mysql/`                   | 数据库初始化及增量迁移脚本（含 DDL/DML 和对应 Rollback 脚本） |
| `docker/` · `docker-compose/` | 容器化部署文件（Dockerfile + 中间件 Compose 编排）     |
| `specs/`                      | SDD 规格文档存放地                              |

### Dependency Rules

#### 规则 1：分层依赖单向向下

```
前端 ──HTTP──→ 网关 ──HTTP──→ 业务服务 ──→ 公共模块 ──→ 中间件
                                         ↑
                                    （禁止反向依赖）
```

- **允许**：业务服务 → 公共模块 → 第三方库
- **禁止**：公共模块 → 业务服务；业务服务 A → 业务服务 B 内部代码（仅允许 Feign HTTP 调用）

#### 规则 2：调用链路不可倒置、不可跨层

唯一合法链路：

```
Controller → IService（接口）→ ServiceImpl（实现类）→ BaseDao → 数据库
```

- **禁止** Controller 直接调用 Dao 或操作数据库
- **禁止** Controller 直接注入 ServiceImpl（必须依赖 IService 接口）
- **禁止** Dao 层向上反向依赖 Service 或 Controller
- **禁止** Controller 层包含业务逻辑（参数校验、业务规则统一下沉至 Service）
- 前后端分离：前端独立部署，后端提供 RESTful API，跨域由网关或 Nginx 处理

#### 规则 3：公共模块零业务知识

公共模块（`commons-*`）只含技术基础设施代码：

- **允许**：通用工具类、数据访问基类、安全框架集成、日志组件
- **禁止**：任何特定业务概念（如"订单"、"用户审批流"）；引用任何业务模块的包路径

#### 规则 4：数据库所有权归属单一服务

- 每个微服务拥有独立数据库实例（或独立 Schema）
- **禁止**多服务共享同一数据库、跨服务直接 JOIN、一个服务写入另一服务的数据库表
- 数据一致性通过 API 编排或最终一致性方案解决，不依赖数据库事务跨服务

#### 规则 5：前端不耦合后端实现细节

- 前端仅依赖后端 API 契约（URL + 请求/响应结构）
- **禁止**前端引用后端包名、类名、枚举值（应通过 API 获取或在前端镜像定义）
- **禁止**前端硬编码后端域名（使用相对路径，由网关路由）

### Allowed Interaction Patterns

| 交互场景        | 允许的方式                               | 备注                   |
| ----------- | ----------------------------------- | -------------------- |
| 前端 → 后端     | HTTP RESTful API（经网关路由）             | 使用封装后的 Axios         |
| 服务 A → 服务 B | OpenFeign 声明式调用 + Sentinel 降级       | 必须使用 DTO，禁止传递 Entity |
| 服务 → 数据库    | MyBatis-Plus（BaseDao / XML SQL）     | 禁止 JPA/Hibernate     |
| 服务 → 缓存     | Redis（封装的 RedisTemplate）            | Key 必须设置 TTL         |
| 服务 → 配置     | Nacos 配置中心 + `@RefreshScope`        | 禁止本地硬编码环境配置          |
| 前端组件通信      | Props down / Events up + Pinia 全局状态 | 禁止 Event Bus         |

### Architecture Anti-Patterns

以下模式**严格禁止**，违反者 PR 驳回：

| 编号    | 反模式                           | 后果           | 正确做法                         |
| ----- | ----------------------------- | ------------ | ---------------------------- |
| AP-01 | Controller 直接写 SQL / 调 Dao    | 分层破坏，业务逻辑泄漏  | 走 Controller → Service → Dao |
| AP-02 | 服务 A 直接读服务 B 的数据库表            | 数据所有权混乱，耦合灾难 | 通过 Feign API 调用              |
| AP-03 | 公共模块引用业务模块                    | 公共模块失去复用性    | 业务逻辑下沉到业务模块                  |
| AP-04 | Feign 接口传递 Entity 对象          | 数据库结构暴露给调用方  | 使用 DTO 隔离                    |
| AP-05 | for 循环内调用 Feign 接口            | N+1 调用，性能灾难  | 批量接口或异步编排                    |
| AP-06 | Controller 层 try-catch 手动组装返回 | 异常处理不一致      | 全局 `@RestControllerAdvice`   |
| AP-07 | 前端硬编码后端域名                     | 环境切换困难       | 使用相对路径 + 网关路由                |
| AP-08 | 前端自行维护分页参数                    | 状态管理混乱       | 使用 `useView` Hook            |
| AP-09 | 物理删除数据                        | 审计断裂         | 使用 `del_flag` 逻辑删除           |
| AP-10 | 代码中硬编码密钥/密码                   | 安全漏洞         | 通过 Nacos 配置中心管理              |
| AP-11 | 使用 `RestTemplate` 裸调服务间接口     | 缺乏熔断降级       | OpenFeign + Sentinel         |
| AP-12 | Feign 接口传递 `MultipartFile`    | 序列化问题、性能差    | 文件走对象存储返回 URL                |

---

## API Design Standards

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

所有 API 返回固定结构 `Result<T>`，包含 `code`（业务状态码）、`message`（提示信息）、`data`（数据体）三段。禁止自行新建返回封装类。

```json
{
  "code": 200,
  "message": "success",
  "data": { ... }
}
```

### 分页响应体

所有列表查询统一使用以下结构：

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
- ❌ 禁止自定义分页字段名（如 `rows`、`records`）

### 排序与筛选

- 排序参数：`sortField` + `sortOrder`（`asc` / `desc`），后端做字段白名单校验
- 筛选参数：按业务字段命名，如 `?status=DRAFT&keyword=测试`

---

## Inter-Service Communication

### 调用方式

服务间调用统一使用 **OpenFeign**。禁止 `RestTemplate` 或 `WebClient` 裸调。

### 超时与重试

| 配置项            | 默认值                    |
| -------------- | ---------------------- |
| connectTimeout | 3 秒                    |
| readTimeout    | 10 秒                   |
| 重试次数           | 最多 2 次，仅幂等方法（GET/HEAD） |
| 重试间隔           | 1 秒，指数退避               |

### 熔断降级

- 所有 Feign 接口通过 **Sentinel** 配置 fallback 降级实现
- 降级逻辑至少返回明确错误码和降级标识，禁止吞异常返回空数据
- 关键路径需定义降级策略文档

### 禁止事项

- ❌ Feign 接口暴露 Entity 对象（必须使用 DTO）
- ❌ for 循环内调用 Feign 接口（改为批量接口或异步编排）
- ❌ 服务间调用传递 `MultipartFile`（文件走对象存储返回 URL）

---

## API Versioning

### 版本策略

- URL 路径版本：`/api/v1/skills` → `/api/v2/skills`
- 升级主版本号的情况：删除/重命名字段、修改字段类型、修改必填约束、修改业务语义
- 新增可选字段不视为不兼容变更，无需升级版本

### 废弃策略

- 旧版本 API 至少保留 **2 个大版本**过渡期（如 v3 上线后 v1 方可下线）
- 废弃接口需在响应头添加 `Deprecation: true` 和 `Sunset: <日期>`
- 废弃接口至少提前一个版本周期对外通知

---

## Naming Conventions

| 类别         | 规范                        | 示例                                |
| ---------- | ------------------------- | --------------------------------- |
| 数据库表名      | 小写 + 下划线，t\_ 前缀           | `t_skill`, `t_skill_version`      |
| Java 实体类   | 大驼峰                       | `Skill`, `SkillVersion`           |
| Controller | `XxxController`           | `SkillController`                 |
| Service 接口 | `IXxxService`             | `ISkillService`                   |
| Service 实现 | `XxxServiceImpl`          | `SkillServiceImpl`                |
| DAO        | `XxxDao`（继承 `BaseDao<T>`） | `SkillDao`                        |
| Java 包名    | 全小写                       | `com.platform.skill.controller`   |
| REST URL   | 小写 + 短横线，复数资源名            | `/api/v1/skills`                  |
| Vue 组件     | 大驼峰（文件），短横线（路由）           | `SkillList.vue` → `/skill-list`   |
| API 方法     | 小驼峰                       | `createSkill()`, `publishSkill()` |
| 测试类        | `业务类名 + Test`             | `SkillServiceImplTest`            |
| Redis Key  | `{服务名}:{业务域}:{标识}`        | `skill:cache:skill:{id}`          |

---

## ORM & Database

### 实体类 Entity

- 所有数据库实体继承框架基类 `BaseEntity`（含 id、createTime、updateTime、createBy、updateBy、delFlag 等公共字段，禁止重复定义）
- 添加 `@TableName` 注解显式绑定数据表
- 数据表前缀统一 `t_`

### DAO 层

- 所有 Dao 继承 `BaseDao<T>`（项目封装自 MyBatis-Plus `BaseMapper`）
- 禁止引入 JPA、Hibernate、MyBatis 原生等其他持久层框架
- 单表增删改查优先使用 MyBatis-Plus 内置方法，复杂多表关联查询可自定义 XML SQL

### 分页查询

- 分页对象使用 MyBatis-Plus 原生 `Page`，禁止手动拼接 LIMIT/OFFSET
- 分页参数由前端传递 `pageNum`、`pageSize`，Controller 组装 Page 对象传入 Service

### 数据库变更

- 涉及数据库结构变更的特性，提供 DDL 脚本和配套 `xxx.rollback.sql`
- 字段上线后不可物理删除，通过 `del_flag` 逻辑废弃
- 所有数据库操作有对应索引，禁止全表扫描

### 数据库版本迁移

- 推荐通过 **Flyway** 管理（当前手动脚本模式，推荐迁移至 Flyway 自动化管理）
- 迁移脚本命名：`V{版本号}__{描述}.sql`
- ❌ 禁止手动在数据库执行 DDL，一切变更走迁移脚本
- 迁移脚本随应用启动自动执行，与代码放在同一仓库

### 数据库表结构设计规范

#### 表级基础规范

- **存储引擎**：`InnoDB`
- **字符集与排序规则**：`utf8mb4` 和 `utf8mb4_general_ci`
- **行格式**：`Dynamic`
- **表命名**：小写，下划线分隔，统一 `t_` 前缀
- **表注释**：每个表提供准确简明的中文表注释
- **外键约束**：禁止物理外键（建表脚本执行 `SET FOREIGN_KEY_CHECKS = 0`），关系由业务代码维护

#### 字段设计规范

- **主键规范**：单列主键 `id`，类型 `bigint(20) UNSIGNED`，`NOT NULL AUTO_INCREMENT`
- **公共审计字段（必备）**：
  - `create_by` (`varchar(32) NULL COMMENT '创建人'`)
  - `create_time` (`datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间'`)
  - `update_by` (`varchar(32) NULL COMMENT '更新人'`)
  - `update_time` (`datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间'`)
- **逻辑删除**：`del_flag` (`tinyint(1) UNSIGNED DEFAULT 0 COMMENT '删除状态: 0-正常, 1-删除'`)
- **状态与枚举**：优先 `tinyint(1)` 或 `int(4)`，**必须在 COMMENT 中完整列出所有枚举值及含义**
- **字符串类型**：按需使用 `varchar`（长度阶梯：16, 32, 64, 128, 255），大段文本用 `text` 或 `longtext`
- **逻辑外键关联**：命名 `目标前缀_id`，数据类型与目标表主键一致

#### 索引设计规范

- **主键索引**：`PRIMARY KEY (id) USING BTREE`
- **常规索引**：对高频查询条件或逻辑外键创建 `INDEX`，命名 `idx_字段名`
- **唯一索引**：对业务唯一性字段建立 `UNIQUE INDEX`，命名 `uk_字段名`
- **复合索引**：遵循最左前缀匹配原则
- **租户索引**：多租户场景下，所有业务索引包含 `tenant_code` 作为前缀字段

---

## Persistence Layer

> MyBatis XML 映射层（`resources/mapper`）是数据持久化的最后一道防线。违反 **Critical** 规则即为 P0 级缺陷，CI 门禁直接拦截。

### 1. 文件组织与命名

#### XML 与 Dao 接口一一对应

- 每个 Dao 接口对应且仅对应一个 XML 映射文件
- XML 文件名与 Dao 接口类名一致：`UserDao.java` ↔ `UserDao.xml`
- **禁止**一个 XML 服务多个 Dao 接口、一个 Dao 拆分到多个 XML 文件

#### 分包策略

- XML 文件按**业务域**聚合放置：

```
resources/mapper/
├── system/          # 系统管理域
├── skill/           # 技能管理域
└── tenant/          # 租户管理域
```

- **禁止**将所有 XML 文件平铺在 `mapper/` 根目录

#### Namespace 规范

- XML 的 `namespace` 与 Dao 接口全限定名完全一致
- **禁止**硬编码 namespace 字符串

### 2. SQL 编写宪章（Critical）

#### 禁止 SELECT *

所有查询明确列出字段名。无例外。

```xml
<select id="getUserById" resultType="UserDO">
    SELECT id, username, email, status, del_flag
    FROM t_user
    WHERE id = #{id} AND del_flag = 0
</select>
```

#### 动态 SQL 限制

`<if>` 标签嵌套层级不超过 **3 层**。超出时重构为多个 `<choose>` 分支，或将条件预处理移至 Service 层。

#### 参数传递规范

- 所有参数使用 `#{}` 预编译占位符，严禁 `${}` 字符串拼接
- 允许 `${}` 的唯一场景：动态表名、动态排序字段——且必须注明风险并经安全评审
- LIKE 查询使用 `CONCAT('%', #{keyword}, '%')`

#### `<sql>` 片段复用标准

- 被 2 个及以上查询引用的 SQL 片段抽取为 `<sql>` 片段
- 命名规范：`<sql id="base_columns">`、`<sql id="where_condition">`
- **禁止**将 WHERE 条件整体抽取为公共片段后在不同表上复用

### 3. Dao 接口与 XML 一致性

- Dao 接口每个方法在 XML 中有对应标签，`id` 与方法名一致
- `resultType` 或 `resultMap` 显式声明
- 返回类型 `List<T>` 时，`resultType` 为元素类型 `T`

#### `@Param` 注解使用时机

| 场景               | 是否需要 `@Param` |
| ---------------- | ------------- |
| 单参数（基本类型/String） | 不需要           |
| 多参数              | **必须**        |
| 单参数为 Map/DTO     | 不需要           |

#### 批量操作性能红线

| 操作类型          | 单次提交上限      | 超限处理方式              |
| ------------- | ----------- | ------------------- |
| Batch Insert  | **500 条**   | 分批提交                |
| Batch Update  | **200 条**   | 分批提交                |
| IN 查询         | **1000 个值** | 拆分为多次查询，Service 层合并 |
| Delete by IDs | **500 条**   | 分批删除                |

- **禁止**在循环中逐条执行 Insert/Update
- 批量操作在 `@Transactional` 事务内执行

### 4. 反模式清单

| 编号    | 反模式                                 | 后果            | 正确做法                       |
| ----- | ----------------------------------- | ------------- | -------------------------- |
| AP-01 | Dao 中编写复杂业务逻辑                       | SQL 难以维护、职责越界 | 业务逻辑上浮至 Service 层          |
| AP-02 | 多表 JOIN 后返回泛型 `Map<String, Object>` | 丢失类型安全        | 返回强类型 DTO 或 VO             |
| AP-03 | XML 中拼接动态表名后未做白名单校验                 | SQL 注入风险      | 调用方做白名单校验                  |
| AP-04 | Dao 中执行跨服务数据 JOIN                   | 破坏微服务边界       | 通过 API 编排或数据冗余方案解决         |
| AP-05 | 使用 `SELECT *`                       | 字段冗余、结果集错位    | 明确列出所需字段                   |
| AP-06 | XML 中手写 LIMIT/OFFSET 分页             | 与分页插件冲突       | 使用 MyBatis-Plus `Page` 对象  |
| AP-07 | 一个 XML 文件包含多个 namespace             | 维护混乱          | 一个 XML 一个 namespace        |
| AP-08 | `<update>`/`<delete>` 不加 `WHERE` 条件 | 全表更新/删除       | 必须包含 WHERE + `del_flag` 过滤 |

### 5. 性能与安全

#### 大字段（Blob/Text）处理

- 列表查询禁止返回 `Blob`、`Text`、`LongText` 等大字段
- 列表查询使用独立 `<sql>` 片段排除大字段，详情查询走包含大字段的专用方法

#### 索引安全

- 所有 WHERE 条件字段有对应索引
- **禁止**在索引列上使用函数：`WHERE YEAR(create_time) = 2026` → 改为范围查询
- **禁止**隐式类型转换：字符串列查询条件传入 String 类型参数

#### SQL 注入防护

- 所有用户输入参数通过 `#{}` 预编译传递
- 使用 `${}` 的场景经白名单校验
- 动态排序字段从代码层白名单选取，禁止直接透传前端参数

---

## Configuration Management

### Nacos 配置中心

- 配置命名规范：`{service-name}-{profile}.yaml`
- 共享配置（多服务共用）放 `common.yaml`，服务独有配置放各自文件
- 环境隔离：`bootstrap.yml` 使用 profile 区分（`dev` / `test` / `prod`），对应三套独立 Nacos Namespace，禁止混用
- 路由配置：`gateway.json` 存储于 Nacos，动态管理服务的转发路由。新服务对外网可见必须确保 `gateway.json` 包含该微服务的路由配置

### 配置分类

| 类型   | 示例                    | 热更新                |
| ---- | --------------------- | ------------------ |
| 业务开关 | 功能灰度开关、阈值参数           | 支持，`@RefreshScope` |
| 基础设施 | 数据源、Redis 连接、Nacos 地址 | 不支持，需重启            |
| 密钥凭证 | 数据库密码、API Key         | 不支持，加密存储           |

- ❌ 禁止在 `application.yml` 或代码中硬编码环境相关配置
- ❌ 禁止将生产环境配置提交到 Git 仓库

---

## Service Registry & Health Check

### 服务注册

- 所有微服务启动后自动注册到 Nacos，服务名遵循 `{系统}-{模块}` 命名
- 服务配置 `spring.cloud.nacos.discovery.metadata`，至少包含 `version` 字段

### 健康检查

- 暴露 Spring Boot Actuator 端点：`/actuator/health`、`/actuator/health/readiness`、`/actuator/health/liveness`
- 健康检查包含数据库、Redis 连通性检测，禁止返回虚假 UP 状态
- 容器化部署时，`readiness` 和 `liveness` 探针接入 K8s

### 优雅停机

- 配置 `server.shutdown=graceful`，超时时间 30 秒
- 收到 SIGTERM 后：停止接收新请求 → 等待处理中请求完成 → 关闭连接池 → 退出进程

---

## Backend Coding Standards

### 遵循规范

Alibaba Java Coding Guidelines，使用 Lombok 简化代码。

### Controller 层

- 使用 `@RestController` 和 `@RequestMapping`。映射路径 = 服务 `context-path` + `/` + 短路径。
- **入参**：分页/列表请求使用 `@RequestParam Map<String, Object> params`；增改请求使用实体 DTO `@RequestBody`，配合 `ValidatorUtils` 校验（`AddGroup.class` / `UpdateGroup.class`）。
- **出参**：包装在 `Result<T>` 中返回，分页数据返回 `Result<PageData<DTO>>`。
- **鉴权**：使用 `@PreAuthorize("hasAuthority('xxx:yyy:zzz')")` 控制细粒度权限。

### Service 层

- 继承公共库基类：接口继承 `BaseService<Entity>`，实现类继承 `BaseServiceImpl<Dao, Entity>`。
- **分页查询**：调用 `paramsToLike(params, "field")` 处理模糊查询 → `getPage(params, ...)` 获取 `IPage` → `baseDao.getList(params)` 查询 → `getPageData(list, total, DTO.class)` 封装返回。
- **数据范围隔离**：Service 层在传入 DAO 的 `params` Map 中注入 `tenantCode` 或数据权限参数。
- **事务**：涉及多表写操作的方法添加 `@Transactional(rollbackFor = Exception.class)`。

### DAO 层

- 继承 `BaseDao<Entity>`。简单单表 CRUD 直接使用基类方法，不写 XML。
- 复杂查询 XML 放置于 `src/main/resources/mapper/XxxDao.xml`，namespace 匹配接口全限定名。
- SQL 风格：使用 `<if>` 标签做动态条件拼接，包含 `del_flag = 0` 基础过滤。分页由 MyBatis-Plus 插件自动处理。

### 编码规范

- **空值判断**：对象用 `Objects.isNull()` / `Objects.nonNull()`，字符串用 `StringUtils.isEmpty()` / `StringUtils.isBlank()`。❌ 禁用 `if (obj == null)` 等弱校验写法。
- **常量抽取**：固定状态码、业务类型、开关标识抽入 `XxxConstants` 常量类，禁止魔法数字、魔法字符串散落。
- **入参校验**：使用 JSR303 `@NotBlank` / `@NotNull` / `@Size` 注解，配合分组校验（`AddGroup.class`、`UpdateGroup.class`），全局统一返回校验提示。
- **不可变偏好**：优先用 `final` 修饰变量、参数和字段；DTO 尽量设计为不可变对象（Builder 模式或 record）；集合返回用 `Collections.unmodifiableList()` 或 Guava `ImmutableList`。

---

## Logging Standards

### 日志级别

| 级别      | 使用场景                                 |
| ------- | ------------------------------------ |
| `ERROR` | 需人工介入的系统异常（数据库连接失败、第三方服务不可用）         |
| `WARN`  | 可自动恢复的异常（重试成功、降级触发、参数校验失败）           |
| `INFO`  | 关键流程节点（请求进入/响应、服务间调用、状态变更、定时任务开始/结束） |
| `DEBUG` | 开发调试信息（方法入参出参、SQL 参数），生产环境默认关闭       |

### 日志格式

- 每条日志**包含** `traceId`，格式：`[traceId:xxx] 操作描述`
- Controller 层记录：请求方法 + URL + 耗时 + 响应状态码
- Service 层关键操作记录：操作类型 + 业务标识（如 Skill ID）

### 禁止事项

- ❌ `System.out.println` 或 `e.printStackTrace()`
- ❌ 日志中打印完整请求体/响应体
- ❌ 循环中打印 INFO 级别日志
- ❌ 打印用户密码、Token、身份证号等敏感字段；必要时脱敏（如 `138****1234`）

---

## Frontend Coding Standards

### 语法规范

- 禁用 `var`，变量声明仅允许 `const`（常量）、`let`（可变变量）
- 遵循项目 ESLint + Prettier 格式化配置
- API 请求使用框架自带 request 工具，禁止原生 axios 裸发起请求
- 页面路由、权限按钮由后端菜单权限控制，前端不硬编码权限放行逻辑
- 所有 HTTP 请求路径使用相对路径（如 `/bus/your-feature/...`），由网关自动处理域名

### 标准化页面模板

前端页面划分为**列表页**与**新增/编辑弹窗页**两种标准化模板。新页面拷贝并修改现有模板结构，不从零编写。

#### 列表页模式

参考文件：`src/views/sys/user.vue`

- 一个 `.vue` 文件中自上而下包含 Header、Table、Pagination 三块
- **核心逻辑集成**：`import useView from "@/hooks/useView"`，配置 `view` 对象（`getDataListURL`、`deleteURL`、`dataForm`），解构获取增删查改方法
- **权限控制**：按钮使用 `v-if="state.hasPermission('...')"` 控制显示
- **弹窗交互**：列表页通过模板 `ref` 调用弹窗子组件的 `init(id)` 方法打开窗口

#### 新增/编辑弹窗模式

参考文件：`src/views/sys/user-add-or-update.vue`

- 结构：`el-dialog` 包含 `el-form`
- **暴露入口**：`defineExpose({ init })` 供父级列表页调用
- **数据加载**：`init` 方法传入 `id` → Axios `GET` 请求获取详情回填 `dataForm`；无 `id` 则重置表单
- **提交与事件**：表单验证后发起 POST/PUT 请求；成功后关闭弹窗并触发 `emit("refreshDataList")`

---

## Exception Handling

- 所有业务校验失败、流程阻断场景，抛出 `BusinessException(String msg)` 或 `BusinessException(String code, String msg)`
- `code` 参数对应统一错误码（见 [Unified Error Codes](#unified-error-codes)），用于前端/调用方按错误码分支处理
- 全局 `@RestControllerAdvice` 统一捕获封装返回
- ❌ 禁止 Controller 层手写 try-catch 捕获异常并手动组装 Map/Result 返回
- ❌ 禁止自定义全新全局异常处理器

---

## Unified Error Codes

### 错误码分段规则

所有业务异常返回统一错误码，按模块分段：

| 错误码范围           | 归属               | 示例                                     |
| --------------- | ---------------- | -------------------------------------- |
| `1xxxx`         | 通用错误             | `10001` 参数校验失败、`10002` 未认证、`10003` 无权限 |
| `2xxxx`         | Skill 模块         | `20001` 名称重复、`20002` 状态不允许操作           |
| `3xxxx`         | Skill Version 模块 | `30001` 版本号冲突、`30002` 版本不存在            |
| `4xxxx ~ 9xxxx` | 预留               | 后续业务模块按序占位                             |

### 使用方式

```java
throw new BusinessException("20001", "Skill 名称已存在");
```

- 错误码定义在公共模块常量类中，各业务模块引用，禁止各自散落定义
- 新增错误码注册到公共常量类

---

## Security & Auth

- 本阶段 MVP 不接入完整认证系统，开发者字段由前端表单填写
- 后续迭代通过 Spring Security + JWT 接入统一登录，使用 `@PreAuthorize` 注解控制接口权限
- API 设计已在 DTO 中预留 `developer` 字段，切换时改动最小
- **JWT 令牌透传**：接入认证后，所有服务间调用透传 JWT 令牌（`Authorization` 请求头），下游服务负责验签和权限校验，不得信任上游传参替代鉴权
- **禁止**在 Security 配置中白名单批量放行接口
- 敏感配置通过配置中心管理，禁止硬编码
- 用户密码使用不可逆算法加密存储
- SQL 参数化（MyBatis `#{}`），禁止字符串拼接（`${}` 仅用于动态表名/列名，且需白名单校验）
- 敏感数据日志输出脱敏

---

## Distributed Tracing

### traceId 生成与透传

- 每个请求进入系统时自动生成 `traceId`，贯穿整个调用链
- 前端请求由网关/首个服务从 `X-Trace-Id` 请求头读取，无则生成新值
- 服务间 Feign 调用通过 `X-Trace-Id` 请求头自动透传，禁止各服务自行重置

### 日志输出

- 所有日志包含 `traceId`（通过 MDC 自动注入），格式：`[traceId:xxx] 日志内容`
- 响应体不对外暴露 traceId，仅内部日志使用

### 技术选型

- 链路追踪：**Micrometer Tracing** + Brave（Zipkin 兼容），后续可升级 SkyWalking
- 禁止各服务引入不同追踪框架

---

## Unit Testing

- 测试技术栈：JUnit 5 + Mockito（后端）、Vitest（前端）
- 测试代码路径：`src/test/java`，包路径与主业务代码对齐
- 测试类命名：业务类名 + Test
- 仅允许对 Service 层编写单元测试，Controller、Dao 不单独编写单测
- 单元测试不依赖外部环境（数据库、Redis、外部服务 Mock）
- Service 层覆盖率不低于 70%

---

## Idempotency

### 幂等性要求

- 所有写操作（POST / PUT / DELETE）支持幂等
- 前端/调用方传入 `X-Idempotent-Key` 请求头（UUID），后端基于该 key 做 Redis 去重

### 实现方式

```java
String idempotentKey = request.getHeader("X-Idempotent-Key");
if (redis.setIfAbsent("idempotent:" + idempotentKey, "1", 10, TimeUnit.MINUTES)) {
    // 执行业务逻辑
} else {
    return Result.ok(); // 重复请求，直接返回成功
}
```

- `X-Idempotent-Key` 必须传入，无则不处理（按新请求执行）
- 去重周期默认 10 分钟（Redis TTL），超时后视为新请求

---

## Rate Limiting

### 限流策略

- 网关层：全局 QPS 限流
- 敏感接口单独限流（如 Skill 发布接口：单用户每分钟不超过 10 次）
- 限流组件：Sentinel

### 限流响应

- 触发限流返回 HTTP `429 Too Many Requests`
- 响应体包含 `Retry-After` 头

---

## Redis Usage Standards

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

- 所有 Redis Key **设置 TTL**，禁止永久 Key
- 缓存类：5~30 分钟
- 幂等去重：10 分钟
- 限流计数器：按限流窗口设置

### 禁止事项

- ❌ `KEYS *` 命令（使用 `SCAN` 替代）
- ❌ 将 Redis 作为持久化数据库使用
- ❌ 在 Redis 中存储超过 1MB 的数据

---

## Docker Standards

### 基础镜像

- Java 服务统一使用 `eclipse-temurin:17-jre-alpine`
- 禁止 `latest` 标签，指定版本

### 镜像命名

```
{仓库地址}/{服务名}:{版本号}
```

示例：`registry.cn-hangzhou.aliyuncs.com/skill/skill-admin-server:1.0.0`

### 资源限制

- JVM 堆内存不超过容器内存限制的 75%
- 启动参数显式指定 `-Xms` 和 `-Xmx`，如 `-Xms256m -Xmx512m`

### Dockerfile 规范

- 禁止在镜像中存储密钥、证书等敏感文件
- 使用多阶段构建减小镜像体积
- 容器内以非 root 用户运行

---

## Project Startup Guide

> 基于参考实现 `autopai-cloud` 的标准化启动流程。新项目应参考此流程制定自身的启动指南。

### Service Configuration Overview

| 服务名称       | 类型 | 端口      | 上下文路径        | 模块目录                  |
| :--------- | :- | :------ | :----------- | :-------------------- |
| Web 前端     | 前端 | 动态      | `/`          | `web/`                |
| Gateway 网关 | 后端 | `8080`  | `/`          | `gateway/`            |
| Admin 管理服务 | 后端 | `8082`  | `/sys`       | `admin/admin-server/` |
| 新业务微服务     | 后端 | `18000` | `/bus`（或自定义） | `new/{module-name}/`  |

### Prerequisites

1. **中间件就绪**：Nacos、MySQL、Redis 已正常启动
2. **公共依赖构建**（首次启动前）：

```bash
mvn clean install -DskipTests
```

### Startup Commands

#### 前端

```bash
cd web
npm install
npm run dev
```

#### 后端微服务

**Gateway 网关**：

```bash
cd gateway
mvn spring-boot:run '-Dspring-boot.run.jvmArguments=-Dfile.encoding=UTF-8'
```

**Admin 管理服务**：

```bash
cd admin/admin-server
mvn spring-boot:run '-Dspring-boot.run.jvmArguments=-Dfile.encoding=UTF-8'
```

**新业务微服务**（替换 `{module-name}`）：

```bash
cd new/{module-name}
mvn spring-boot:run '-Dspring-boot.run.jvmArguments=-Dfile.encoding=UTF-8'
```

**Jar 包启动（备选）**：

```bash
java -Dfile.encoding=UTF-8 -jar {module-path}/target/{module-name}.jar
```

---

## Non-Negotiable Constraints

以下约束不可违反，适用于本项目所有模块和服务：

1. **名称全局唯一**：数据库唯一索引 + 应用层双重校验
2. **必填字段不可为空**：前端 + 后端双重校验
3. **已发布（PUBLISHED）状态不可直接编辑**：先下线或创建新版本，修改后状态回到草稿（DRAFT）
4. **软删除**：所有删除操作仅标记 `del_flag`，不做物理删除
5. **索引覆盖**：所有数据库查询操作有对应索引，禁止全表扫描
6. **状态机驱动**：状态流转通过枚举方法封装控制（`isEditable()`、`canPublish()`、`canOffline()`），禁止散落 if-else 判断
7. **版本号语义化**：严格遵循 `X.Y.Z`，自动递增仅限修订号（第三位），次版本升级需手动声明
8. **版本历史可追溯**：每次编辑已发布内容时，自动将当前内容快照到版本表
9. **微服务边界不可侵犯**：服务间通信只能通过 HTTP RESTful 接口，禁止直接访问其他服务的数据库表
10. **统一返回体**：所有 API 使用 `Result<T>` 包装返回

---

## AI Code Generation Red Lines

AI 生成代码时，以下行为**绝对禁止**：

- 合并、拆分原有项目模块结构
- 修改 BaseEntity、BaseDao、IService / BaseService 框架基类源码
- 替换持久层、全局异常处理器
- 跨层编写逻辑，简化分层架构
- 使用过时语法、引入未审核依赖
- 数据表新增不遵守 `t_` 前缀规则
- 分页、数据库操作不使用 MyBatis-Plus 原生 API
- 统一响应不使用 `Result<T>`，自行构建 `Map` 或其他响应实体
- 前端新页面不拷贝标准化模板（参考 `sys/user.vue` 和 `sys/user-add-or-update.vue`），不使用 `useView` 处理分页和表格状态
- 所有 HTTP 请求路径硬编码域名，不使用相对路径
- 所有产出代码违背本宪法任意一条规则

### AI 工具开发前置检查清单

完成代码后验证：

1. Nacos Gateway 路由配置是否包含新服务
2. 权限菜单 SQL 是否齐全
3. 数据库 DDL 脚本和 rollback 脚本是否配套
4. 公共依赖是否已构建（`mvn clean install -DskipTests`）

**未满足以上条件的特性视为未完成。**

若业务存在特殊场景需突破约束，须人工手动备注说明并确认修改方案，AI 不得自行越规编码。

---

## Code Governance

### 1. Git 提交规范

采用 **Conventional Commits**：

```
<type>(<scope>): <subject>

<body>

<footer>
```

#### Type 清单

| Type       | 语义          | 示例                                  |
| ---------- | ----------- | ----------------------------------- |
| `feat`     | 新增功能        | `feat(skill): 新增 Skill 列表分页功能`      |
| `fix`      | 修复 Bug      | `fix(skill): 修复发布状态下仍可编辑的 bug`      |
| `refactor` | 重构（不改变外部行为） | `refactor(skill): 重构状态机为枚举驱动`       |
| `docs`     | 文档变更        | `docs(api): 更新 API 接口文档`            |
| `test`     | 测试相关        | `test(skill): 补充 SkillService 单元测试` |
| `chore`    | 构建/工具/依赖变更  | `chore(deps): 升级 MyBatis-Plus`      |
| `perf`     | 性能优化        | `perf(query): 优化 Skill 列表查询索引`      |
| `style`    | 代码格式（不影响逻辑） | `style(format): 统一缩进为 2 空格`         |
| `ci`       | CI/CD 配置变更  | `ci(pipeline): 新增 SonarQube 扫描步骤`   |

#### 规则

- `subject` 简明描述变更内容，不超过 50 字符，使用祈使句
- `scope` 可选，标明影响范围
- `body` 可选，解释**为什么**做变更
- `footer` 标注 BREAKING CHANGE 或关联 Issue
- 一个提交只做一件事；提交信息使用中文

### 2. 分支策略

采用 **GitHub Flow 简化版**：

```
main (受保护)
 ├── feature/skill-crud       ← 功能分支
 ├── feature/skill-publish    ← 功能分支
 ├── fix/skill-edit-bug       ← 修复分支
 ├── refactor/status-machine  ← 重构分支
 └── chore/upgrade-deps       ← 杂项分支
```

| 前缀          | 用途       | 示例                                 |
| ----------- | -------- | ---------------------------------- |
| `feature/`  | 新功能开发    | `feature/skill-version-management` |
| `fix/`      | Bug 修复   | `fix/skill-publish-status-error`   |
| `refactor/` | 代码重构     | `refactor/extract-base-service`    |
| `chore/`    | 构建、依赖、配置 | `chore/upgrade-element-plus`       |
| `hotfix/`   | 生产紧急修复   | `hotfix/login-redirect-loop`       |

#### 规则

- `main` 分支受保护，禁止直接 push，仅通过 PR 合入
- 分支命名小写 + 短横线，语义清晰
- 功能分支生命周期不超过 **2 周**
- PR 合入前通过所有 CI 检查且至少 1 人 Code Review 通过
- `hotfix` 分支从 `main` 拉出，修复后合入 `main` 并打 tag

### 3. Code Review 检查清单

每个 PR 由至少 1 名开发者 Review 通过后方可合入：

#### 架构合规

- [ ] 代码遵循分层架构（Controller → Service → Dao），无跨层调用
- [ ] 新增模块/服务放置在正确目录下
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
- [ ] 新服务已配置 Nacos Gateway 路由
- [ ] 已提供菜单及权限字典 SQL 脚本
- [ ] Dockerfile 遵循规范（指定版本、非 root、多阶段构建）

### 4. CI/CD 门禁标准

PR 提交后通过以下 CI 流水线全部检查方可合入 `main`：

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

## Governance

### 宪法优先

本宪法优先于所有其他开发规范、文档和个人实践。任何规格、方案、代码与宪法冲突时，以宪法为准。与历史规范冲突时，以本文档为准。

### 修订程序

| 变更类型                | 流程                                  | 版本号变更   |
| ------------------- | ----------------------------------- | ------- |
| 重大变更（新增/删除原则、技术栈替换） | 核心技术决策者讨论 → 技术评审会决议 → 制定迁移计划 → 更新文档 | 主版本号 +1 |
| 中等变更（新增规则、补充约束）     | 核心技术决策者讨论确认 → 更新文档                  | 次版本号 +1 |
| 轻微变更（措辞修正、示例补充）     | PR 提交 → Reviewer 确认 → 合并            | 修订号 +1  |

### 合规检查

所有 PR 验证宪法合规性。违反原则但有充分理由的，在 PR 描述中详细说明违反原因、影响评估和替代方案分析，经核心技术决策者审批。

### 本文件作用

本文件作为 Spec Kit 的 Constitution 输入，属于长期记忆约束文件。后续执行需求分析、代码生成、模块新增、功能迭代、Bug 修复时，优先读取本规约。所有产出内容不得违背上述任意一条规则。

---
> **Version**: 5.4.0 | **Ratified**: 2026-01-15 | **Last Amended**: 2026-07-16