# Implementation Plan: 作品管理 CMS

**Branch**: `002-portfolio-cms-management` | **Date**: 2026-07-29 | **Spec**: [spec.md](./spec.md)

**Input**: Feature specification from `/specs/002-portfolio-cms-management/spec.md`

## Summary

FEAT-002 在 FEAT-001 骨架基础上，完成作品管理 CMS 模块（后端）与前台作品展示接口。后端实现：Portfolio + PortfolioImage 实体完整 CRUD、Service 层业务逻辑、Controller 层 CMS 管理接口与前台查询接口、图片处理（缩略图/中图/WebP 转换）、COS 文件级联删除、简化操作日志。前端不在本 feature 范围（FEAT-002 交付后端 API）。

## Technical Context

**Language/Version**: Java 17, Spring Boot 3.3.9

**Primary Dependencies**: MyBatis-Plus 3.5.7, JJWT 0.12.6, Thumbnailator 0.4.14, Tencent Cloud COS SDK (skeleton-only), Spring Boot Starter Validation

**Storage**: MySQL 8.0 (InnoDB, utf8mb4), Tencent Cloud COS (object storage)

**Testing**: JUnit 5 + Mockito (后端单测); 前端 E2E 由 FEAT-007+FEAT-008 覆盖

**Target Platform**: Linux server, single JAR deployment (port 8080)

**Project Type**: Web service (REST API, no frontend in this feature)

**Performance Goals**: 图片处理异步化，不阻塞主线程；前台列表 API 响应时间 < 200ms (p95)

**Constraints**: JWT 认证（FEAT-001）、COS 预签名上传（FEAT-001）、异步线程池（FEAT-001）；前端不在本 feature 范围

**Scale/Scope**: 单体应用，CMS 同时在线 < 10 人；前台峰值 QPS < 100

## Constitution Check

> **注**：本项目（品牌官网 `yysj-website`）为**单体 Spring Boot 应用**，非 `autopai-cloud` 微服务平台。宪法中 Spring Cloud / Nacos / Gateway / Feign / Sentinel 相关规则不适用。已适配至 Spring Boot 单体架构。

| 宪法规则 | 适用性 | 说明 |
|---------|--------|------|
| Spring Cloud / Nacos / Gateway | 不适用 | 单体应用，无微服务路由需求 |
| OpenFeign + Sentinel 熔断降级 | 不适用 | 无服务间 HTTP 调用 |
| 多服务数据库隔离（A3） | 不适用 | 单体共享 MySQL |
| Spring Cloud LoadBalancer | 不适用 | 单体部署 |
| 微服务链路追踪（Micrometer+Brave） | 部分适用 | 单体内部无需 trace 透传，保留 traceId 日志格式 |
| Vue 3 + Element Plus 前端 | 适用 | 前台 Vue 3，CMS Element Plus，FEAT-002 不交付前端 |
| MyBatis-Plus ORM | 适用 | FEAT-001 已建立 |
| JWT 认证 | 适用 | FEAT-001 已建立 |
| 统一 Result\<T\> 响应 | 适用 | FEAT-001 已建立 |
| 逻辑删除（BaseEntity is_deleted） | 适用 | FEAT-001 已建立 |
| RESTful API 规范 | 适用 | 路径 `/api/v1/...`，统一响应格式 |
| TDD（单测覆盖率 ≥ 70%） | 适用 | Service 层单元测试 |
| SQL 禁止 `${}` 拼接 | 适用 | MyBatis `#{}` 预编译 |
| 前端不耦合后端实现 | 适用 | 前端走 API 契约，不依赖后端类名 |

## Project Structure

### Documentation (this feature)

```
specs/002-portfolio-cms-management/
├── plan.md              # 本文件
├── research.md          # Phase 0（SFMEA API 401，无历史数据）
├── data-model.md        # Phase 1（实体 + 关系）
├── quickstart.md        # Phase 1（启动说明）
├── contracts/           # Phase 1（API 契约）
│   ├── cms-portfolio-api.md
│   └── site-portfolio-api.md
├── tasks.md             # Phase 2（由 /tc-tasks 生成）
└── sfmea-context.md    # Phase 0（SFMEA 上下文，无历史数据）
```

### Source Code (backend)

```
backend/src/main/java/com/yysj/modules/portfolio/
├── entity/
│   └── PortfolioImage.java        # 新增（FEAT-001 已建 Portfolio.java）
├── dao/
│   └── PortfolioImageDao.java      # 新增（FEAT-001 已建 PortfolioDao.xml）
├── service/
│   ├── PortfolioService.java      # 接口（FEAT-001 已建部分骨架）
│   ├── PortfolioServiceImpl.java  # 实现
│   ├── PortfolioImageService.java
│   └── PortfolioImageServiceImpl.java
├── controller/
│   ├── CmsPortfolioController.java   # CMS 管理接口
│   └── SitePortfolioController.java   # 前台查询接口
├── dto/
│   ├── PortfolioCreateDTO.java       # 新建入参
│   ├── PortfolioUpdateDTO.java        # 编辑入参
│   ├── PortfolioDetailDTO.java        # 详情出参
│   ├── PortfolioListDTO.java         # 列表分页出参
│   ├── PortfolioImageDTO.java
│   └── ImageProcessDTO.java           # 图片处理回调
├── vo/
│   ├── PortfolioCardVO.java           # 列表卡片展示
│   ├── PortfolioHomeFeaturedVO.java   # 首页精选
│   ├── PortfolioDetailVO.java         # 详情页完整数据
│   └── PortfolioNavigationVO.java    # 上下篇导航
├── enums/
│   └── PortfolioStatus.java          # 草稿/已发布枚举
└── constant/
    └── PortfolioErrorCode.java      # 错误码常量

backend/src/main/resources/
├── mapper/portfolio/
│   ├── PortfolioDao.xml               # 更新（新增查询 SQL）
│   └── PortfolioImageDao.xml          # 新增
└── db/migration/
    └── V2__add_portfolio_indexes.sql  # 新增索引（如有）
```

**Structure Decision**: Spring Boot 单体，模块化分包（controller/service/dao/entity/dto/vo），遵循宪法分层规则（Controller → Service → Dao）。

## Historical SFMEA Risks

> 无历史 SFMEA 数据（SFMEA API 返回 401 Unauthorized）。

**建议测试覆盖**：

| 风险 | 规避策略 | 测试场景 |
|------|---------|---------|
| 图片处理失败导致封面图为空 | 静默降级使用原图（Clarification 1） | 上传后校验 cover_image_thumb 非空 |
| COS 文件残留浪费存储 | 删除作品时级联删除 COS 文件（Clarification 2） | 删除作品后 COS 文件不存在 |
| 并发编辑同一作品 | 乐观锁（version 字段）或后覆盖前 | — |
| 详情图组拖拽排序冲突 | 前端拖拽后立即同步 sort 值 | 拖拽后列表顺序正确 |

## Technical Decisions

### TD-001: 图片处理触发方式

**Decision**: 后端接收到预签名上传成功的回调后，**同步提交到 FEAT-001 的 ImageProcessingTask 线程池**（`ImageProcessingConfig` 已有 core=2, queue=100 的线程池）。

**Rationale**: 复用 FEAT-001 已有基础设施，无需新建线程池。处理失败静默降级，不阻塞业务流程。

**Alternatives considered**:
- 同步处理：阻塞上传接口，用户等待过长 → rejected
- 消息队列：引入额外组件，单体应用过度复杂 → rejected

### TD-002: COS 文件删除时机

**Decision**: 删除作品时，**先删 COS 文件，再删数据库记录**（先清理存储再清理元数据）。

**Rationale**: COS 删除失败时数据库未删，可通过重跑补偿；若先删数据库再删 COS 失败，则文件孤立浪费存储。

### TD-003: 操作日志记录方式

**Decision**: 删除/发布/下架/精选状态变更操作，**写结构化 INFO 日志**（包含操作人、时间、操作类型、Portfolio ID）。普通编辑操作不打结构化日志。

**Rationale**: FEAT-001 已建立 `SecurityLogUtils`，复用其 INFO 日志规范，写入标准输出（ELK 收集）。

### TD-004: 作品名称唯一性校验

**Decision**: 后端 `PortfolioServiceImpl` 使用 `selectCount` + equals + `id != currentId` 校验，不依赖数据库唯一索引。

### TD-005: 前台无限滚动分页

**Decision**: 使用 **offset-based 分页**（`pageNum` + `pageSize`），上限 `pageSize=12`。

**Rationale**: 作品总量预计 < 500 条（品牌设计官网），offset 分页深度翻页性能问题不显著。实现简单。

## API Contracts

### CMS 接口（需 JWT 认证）

| 方法 | 路径 | 说明 |
|------|------|------|
| GET | `/api/v1/cms/portfolio` | 作品列表（分页+过滤+搜索） |
| POST | `/api/v1/cms/portfolio` | 新建作品 |
| PUT | `/api/v1/cms/portfolio/{id}` | 编辑作品（全量） |
| DELETE | `/api/v1/cms/portfolio/{id}` | 删除作品（逻辑删除+级联 COS） |
| PUT | `/api/v1/cms/portfolio/{id}/status` | 发布/下架 |
| PUT | `/api/v1/cms/portfolio/{id}/featured` | 设为/取消精选 |
| PUT | `/api/v1/cms/portfolio/{id}/sort` | 调整排序权重 |
| PUT | `/api/v1/cms/portfolio/images/sort` | 批量更新图组排序 |
| POST | `/api/v1/cms/portfolio/images` | 新增详情图片 |
| DELETE | `/api/v1/cms/portfolio/images/{id}` | 删除详情图片 |

### 前台接口（无需认证）

| 方法 | 路径 | 说明 |
|------|------|------|
| GET | `/api/v1/portfolio` | 作品列表（分类过滤+分页） |
| GET | `/api/v1/portfolio/{id}` | 作品详情（含上下篇+同分类推荐） |
| GET | `/api/v1/site/home` | 首页聚合数据（含精选作品，见 FEAT-001） |

详细接口契约见 `contracts/cms-portfolio-api.md` 和 `contracts/site-portfolio-api.md`。

## Data Model

### 实体：Portfolio（作品）

| 字段 | 类型 | 说明 |
|------|------|------|
| id | BIGINT | 主键，自增 |
| title | VARCHAR(100) | 作品名称，唯一约束（应用层校验） |
| category | VARCHAR(20) | `album`/`rollup` |
| cover_image | VARCHAR(500) | 封面图 URL（WebP） |
| cover_image_thumb | VARCHAR(500) | 封面缩略图 URL（400×300） |
| cover_image_medium | VARCHAR(500) | 封面中图 URL（800×600） |
| brief | VARCHAR(200) | 作品简介 |
| description | TEXT | 设计说明 |
| status | TINYINT | 0=草稿，1=已发布 |
| is_featured | TINYINT | 0=否，1=是 |
| sort | INT | 排序权重，默认 0 |
| publish_time | DATETIME | 发布时间（发布时写入） |
| view_count | INT | 浏览次数，默认 0 |
| creator | BIGINT | 创建人 ID |
| create_time | DATETIME | 创建时间 |
| updater | BIGINT | 更新人 ID |
| update_time | DATETIME | 更新时间 |
| is_deleted | TINYINT | 逻辑删除，0=未删 |

### 实体：PortfolioImage（作品图片）

| 字段 | 类型 | 说明 |
|------|------|------|
| id | BIGINT | 主键，自增 |
| portfolio_id | BIGINT | 关联作品 ID，级联删除 |
| image_url | VARCHAR(500) | 图片 URL |
| image_thumb | VARCHAR(500) | 缩略图 URL |
| sort | INT | 排序权重，默认 0 |
| create_time | DATETIME | 创建时间 |

### 索引（V2 migration）

| 索引名 | 字段 | 用途 |
|--------|------|------|
| idx_portfolio_category_status | category, status, is_deleted | CMS 分类+状态过滤 |
| idx_portfolio_featured | is_featured, status, sort | 首页精选查询 |
| idx_portfolio_publish_time | publish_time | 按发布时间排序 |
| idx_image_portfolio_id | portfolio_id, sort | 图组排序查询 |

详细数据模型见 `data-model.md`。

## Quickstart

### 启动前提

1. MySQL 8.0 运行中，执行 `backend/src/main/resources/db/migration/V1__init_schema.sql`（FEAT-001）及 `V2__add_portfolio_indexes.sql`（FEAT-002）
2. 环境变量 `JWT_SECRET` 已配置
3. 腾讯云 COS 配置（`COS_SECRET_ID`/`COS_SECRET_KEY`/`COS_BUCKET`/`COS_REGION`）已配置（可选，骨架模式跳过）
4. `mvn compile` 通过

### 启动命令

```bash
# 后端
mvn spring-boot:run -f backend/pom.xml

# 或 JAR 模式
java -DJWT_SECRET=your-secret -jar backend/target/yysj-backend-1.0.0.jar
```

### 验证接口

```bash
# CMS 登录（FEAT-001）
curl -X POST http://localhost:8080/api/v1/cms/auth/login \
  -H "Content-Type: application/json" \
  -d '{"username":"admin","password":"admin123"}'

# CMS 作品列表（带 JWT）
curl http://localhost:8080/api/v1/cms/portfolio \
  -H "Authorization: Bearer <token>"

# 前台作品列表
curl "http://localhost:8080/api/v1/portfolio?category=album&pageNum=1&pageSize=12"
```
