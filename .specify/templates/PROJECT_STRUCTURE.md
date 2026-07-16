# 项目结构规范 (Project Structure Specification)

> **本文件是 [Constitution.md](./Constitution.md) 的拆分子文档。**
>
> 原宪章第三、四、五章内容迁移至此，以控制主文档体积。
> 本文件与宪章具有同等约束力——所有 spec、plan、code、config 必须同时遵守两份文档。

---

## 目录

- [第三章 模块化与边界 (Module Boundaries)](#第三章-模块化与边界-module-boundaries)
  - [3.1 系统分层全景](#31-系统分层全景)
  - [3.2 模块权责定义](#32-模块权责定义)
  - [3.3 依赖规则 (Dependency Rules)](#33-依赖规则-dependency-rules)
  - [3.4 允许的交互模式](#34-允许的交互模式)
  - [3.5 反模式清单](#35-反模式清单)
- [第四章 技术栈边界 (Technical Boundaries)](#第四章-技术栈边界-technical-boundaries)
  - [4.1 技术栈清单](#41-技术栈清单)
  - [4.2 公共依赖库（skill-common）](#42-公共依赖库skill-common)
- [第五章 单体/微服务单体模块分层架构 (Architecture & Layering)](#第五章-单体微服务单体模块分层架构-architecture--layering)

---

## 第三章 模块化与边界 (Module Boundaries)

### 3.1 系统分层全景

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
│  ┌──────────┐  ┌──────────┐  ┌──────────────────────┐  │
│  │  admin   │  │ gateway  │  │  new (业务扩展服务)     │  │
│  │ 系统管理  │  │  网关     │  │  (按业务线横向扩展)     │  │
│  └────┬─────┘  └────┬─────┘  └──────────┬───────────┘  │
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

### 3.2 模块权责定义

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

#### 业务服务 — new (业务扩展服务)

| 属性       | 定义                                                |
| -------- | ------------------------------------------------- |
| **职责**   | 所有不属于基础系统管理的新业务线功能                                |
| **端口**   | `18000`（首个业务服务），后续递增                              |
| **扩展规则** | 依据 `new-server` 模板在同级目录新建微服务，采用业务缩写的 context-path |
| **禁止**   | 不得修改 admin-server 的代码或数据库表                        |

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
| `src/views`                         | 页面视图组件（按业务线分目录，如 `/sys`、`/bus`）       |
| `src/hooks`                         | 通用组合式 API（核心：`useView.ts` 处理 CRUD 状态） |
| `src/service` / `src/utils/http.ts` | 请求封装与异常拦截                             |
| `src/components`                    | 通用业务组件                                |

### 3.3 依赖规则 (Dependency Rules)

#### 规则 1：分层依赖必须单向向下

```
前端 ──HTTP──→ 网关 ──HTTP──→ 业务服务 ──→ 公共模块 ──→ 中间件
                                         ↑
                                    （禁止反向依赖）
```

- **允许**：业务服务 → 公共模块 → 第三方库
- **禁止**：公共模块 → 业务服务（公共模块不得引用任何业务模块的代码）
- **禁止**：业务服务 A → 业务服务 B 的内部代码（仅允许通过 Feign HTTP 调用）

#### 规则 2：调用链路不可倒置、不可跨层

唯一合法链路：

```
Controller → IService（接口）→ ServiceImpl（实现类）→ BaseDao/Mapper → 数据库
```

- **禁止** Controller 直接调用 Mapper 或操作数据库
- **禁止** Controller 直接注入 ServiceImpl（必须依赖 IService 接口）
- **禁止** Mapper 层向上反向依赖 Service 或 Controller
- **禁止** Controller 层包含业务逻辑（参数校验、业务规则统一下沉至 Service）

#### 规则 3：公共模块零业务知识

公共模块（`commons-*`）只能包含技术基础设施代码：

- **允许**：通用工具类、数据访问基类、安全框架集成、日志组件
- **禁止**：任何特定业务概念（如"订单"、"用户审批流"等业务实体不得出现在 commons 中）
- **禁止**：引用任何业务模块的包路径

#### 规则 4：数据库所有权归属单一服务

- 每个微服务拥有独立数据库实例（或独立 Schema）
- **禁止**多个服务共享同一数据库
- **禁止**跨服务直接 JOIN 查询
- **禁止**一个服务写入另一个服务的数据库表
- 数据一致性通过 API 编排或最终一致性方案解决，不得依赖数据库事务跨服务

#### 规则 5：前端不耦合后端实现细节

- 前端仅依赖后端的 API 契约（URL + 请求/响应结构）
- **禁止**前端代码引用后端包名、类名、枚举值（应通过 API 获取或在前端镜像定义）
- **禁止**前端硬编码后端域名（使用相对路径，由网关路由）

### 3.4 允许的交互模式

| 交互场景        | 允许的方式                               | 备注                   |
| ----------- | ----------------------------------- | -------------------- |
| 前端 → 后端     | HTTP RESTful API（经网关路由）             | 使用封装后的 Axios，禁止裸用    |
| 服务 A → 服务 B | OpenFeign 声明式调用 + Sentinel 降级       | 必须使用 DTO，禁止传递 Entity |
| 服务 → 数据库    | MyBatis-Plus（BaseDao / XML SQL）     | 禁止 JPA/Hibernate     |
| 服务 → 缓存     | Redis（通过封装的 RedisTemplate）          | Key 必须设置 TTL         |
| 服务 → 配置     | Nacos 配置中心 + `@RefreshScope`        | 禁止本地硬编码环境配置          |
| 前端组件通信      | Props down / Events up + Pinia 全局状态 | 禁止 Event Bus         |

### 3.5 反模式清单

以下模式在本项目中**严格禁止**，违反者 PR 一律驳回：

| 编号    | 反模式                           | 后果              | 正确做法                              |
| ----- | ----------------------------- | --------------- | --------------------------------- |
| AP-1  | Controller 直接写 SQL / 调 Mapper | 分层破坏，业务逻辑泄漏到接入层 | 严格走 Controller → Service → Mapper |
| AP-2  | 服务 A 直接读服务 B 的数据库表            | 数据所有权混乱，耦合灾难    | 通过 Feign API 调用                   |
| AP-3  | 公共模块引用业务模块                    | 公共模块失去复用性       | 业务逻辑下沉到业务模块                       |
| AP-4  | Feign 接口传递 Entity 对象          | 数据库结构暴露给调用方     | 使用 DTO 隔离                         |
| AP-5  | for 循环内调用 Feign 接口            | N+1 调用，性能灾难     | 改为批量接口或异步编排                       |
| AP-6  | Controller 层 try-catch 手动组装返回 | 异常处理不一致         | 使用全局 `@RestControllerAdvice`      |
| AP-7  | 前端硬编码后端域名                     | 环境切换困难          | 使用相对路径 + 网关路由                     |
| AP-8  | 前端自行维护分页参数                    | 状态管理混乱          | 使用 `useView` Hook                 |
| AP-9  | 物理删除数据                        | 审计断裂            | 使用 `del_flag` 逻辑删除                |
| AP-10 | 在代码中硬编码密钥/密码                  | 安全漏洞            | 通过 Nacos 配置中心管理                   |
| AP-11 | 使用 `RestTemplate` 裸调服务间接口     | 缺乏熔断降级保护        | 使用 OpenFeign + Sentinel           |
| AP-12 | Feign 接口传递 `MultipartFile`    | 序列化问题、性能差       | 文件走对象存储返回 URL                     |

---

## 第四章 技术栈边界 (Technical Boundaries)

> 技术栈作为不变的边界条件。变更需经评审并更新对应 ADR。

### 4.1 技术栈清单

| 层面       | 选型                                                  | 版本约束                                        |
| -------- | --------------------------------------------------- | ------------------------------------------- |
| 前端框架     | Vue 3                                               | ≥ 3.4，使用 Composition API + `<script setup>` |
| 类型系统     | TypeScript                                          | 5.x                                         |
| 构建工具     | Vite                                                | ≥ 5.0                                       |
| UI 组件库   | Element Plus                                        | ≥ 2.5，统一使用中文语言包                             |
| 状态管理     | Pinia                                               | —                                           |
| 路由       | Vue Router                                          | 4.x                                         |
| HTTP 客户端 | Axios                                               | ≥ 1.6，统一拦截器封装，禁止裸用原生 axios                  |
| 后端框架     | Spring Boot                                         | 3.x（当前 3.3.9），JDK 17                        |
| 微服务治理    | Spring Cloud                                        | 2023.0.5                                    |
| 服务注册与配置  | Spring Cloud Alibaba Nacos                          | 2023.0.1.2                                  |
| 网关       | Spring Cloud Gateway                                | —                                           |
| ORM      | MyBatis-Plus                                        | ≥ 3.5，禁止引入 JPA/Hibernate                    |
| 数据库      | MySQL                                               | 8.0+，InnoDB 引擎，utf8mb4 编码                   |
| API 风格   | RESTful                                             | JSON 序列化，统一响应体格式                            |
| API 文档   | Knife4j                                             | —                                           |
| 版本控制     | Git                                                 | 主分支保护 + feature 分支开发                        |
| 服务间调用    | OpenFeign + Sentinel                                | connect 3s / read 10s，禁止裸用 RestTemplate     |
| 熔断降级     | Sentinel                                            | 所有 Feign 接口必须配置 fallback                    |
| 链路追踪     | Micrometer Tracing                                  | traceId 贯穿所有服务                              |
| 健康检查     | Spring Boot Actuator                                | 必须暴露 health / readiness / liveness          |
| 负载均衡     | Spring Cloud LoadBalancer                           | —                                           |
| 本地缓存     | Caffeine                                            | —                                           |
| 对象存储     | 腾讯云 COS STS SDK                                     | —                                           |
| 基础设施     | Nacos · Redis · Docker · Elasticsearch · Skywalking | —                                           |

### 4.2 公共依赖库（skill-common）

公共依赖库是所有业务微服务共享的基础设施层，以 Maven 聚合 POM 形式管理。业务服务通过引用 `skill-common` 父 POM 自动获得全部子模块能力。**禁止**业务模块绕过公共库自行实现等价能力。

| 子模块                | 提供能力  | 关键类                                                  |
| ------------------ | ----- | ---------------------------------------------------- |
| `commons-tools`    | 基础工具  | `Result<T>`、`PageData<T>`、`ValidatorUtils`           |
| `commons-mybatis`  | 数据层增强 | `BaseDao<T>`、`BaseService<T>`、`BaseServiceImpl<D,T>` |
| `commons-security` | 安全与权限 | 租户上下文、`@PreAuthorize` 集成                             |
| `commons-log`      | 操作日志  | 日志切面                                                 |
| `commons-tenant`   | 多租户隔离 | 租户拦截器                                                |
| `commons-swagger`  | 接口文档  | Knife4j 配置                                           |

#### 使用约束

- **强制引用**：所有业务微服务必须依赖 `skill-common` 全部子模块，不得按需挑选子集引入
- **禁止修改**：业务模块不得修改公共库源码（参见 [Constitution.md 第二十七章 AI 代码生成红线](./Constitution.md#第二十七章-ai-代码生成红线-ai-code-generation-red-lines)）
- **禁止重复**：公共库已提供的能力（如统一返回体、分页封装、基类继承），业务模块禁止重复定义
- **版本同步**：公共库版本变更需全量构建验证所有业务服务，CI 流水线自动执行

---

## 第五章 单体/微服务单体模块分层架构 (Architecture & Layering)

### 标准调用链路（不可倒置、不可跨层越权）

唯一合法链路：

```
Controller → IService（接口）→ ServiceImpl（实现类）→ BaseDao/Mapper → 数据库
```

### 强制性约束

- 严禁 Controller 直接编写 SQL、调用 Mapper、操作数据库
- 严禁 ServiceImpl 直接被 Controller 注入，必须依赖 Service 顶层接口
- 严禁 Mapper 层向上反向依赖 Service、Controller
- 禁止在 Controller 层包含业务逻辑——参数校验、业务规则判断统一下沉至 Service 层
- **前后端分离**：前端独立部署，后端提供 RESTful API，跨域由网关或 Nginx 处理
- **版本号语义化**：严格遵循 `X.Y.Z`（主版本.次版本.修订号）

### 后端开发模式（Controller-Service-DAO）

#### Controller 层

- **风格**：强制使用 `@RestController` 和 `@RequestMapping`。映射路径为「服务 context-path + `/` + 短路径」
- **入参**：
  - 分页/列表请求使用 `@RequestParam Map<String, Object> params`
  - 增改请求使用实体 DTO `@RequestBody`，配合 JSR303 注解校验（如 `@Validated(AddGroup.class)`）
- **出参**：必须包装在 `Result<T>` 中返回。分页数据返回 `Result<PageData<DTO>>`
- **鉴权**：方法上使用 `@PreAuthorize("hasAuthority('xxx:yyy:zzz')")` 控制细粒度权限

#### Service 层

- **继承**：接口继承 `BaseService<Entity>`，实现类继承 `BaseServiceImpl<Dao, Entity>`
- **分页查询标准流程**：
  1. 调用 `paramsToLike(params, "field")` 处理模糊查询条件
  2. 调用 `getPage(params, ...)` 获取底层 `IPage` 对象（自动解析分页和排序参数）
  3. 调用 `baseDao.getList(params)` 查询数据
  4. 使用 `getPageData(list, total, DTO.class)` 封装返回结果
- **数据范围隔离**：Service 层负责在传入 DAO 的 `params` Map 中注入 `tenantCode` 或数据权限参数
- **事务**：涉及多表写操作的方法必须添加 `@Transactional(rollbackFor = Exception.class)`

#### DAO (Mapper) 层

- **接口**：必须继承 `BaseDao<Entity>`（它继承自 MyBatis-Plus `BaseMapper`）。简单单表 CRUD 直接使用基类方法，不写 XML
- **XML**：复杂查询放置在 `src/main/resources/mapper/XxxDao.xml`
  - **Namespace** 必须匹配接口全限定名
  - **SQL 风格**：使用 `<if>` 标签做动态条件拼接，必须加上 `del_flag = 0` 基础过滤
  - 分页条件不直接写在 XML 的 LIMIT 中，由 MyBatis-Plus 插件自动处理

---

> **关联文档**：[Constitution.md](./Constitution.md) — 项目架构宪章（上位法）
