# Implementation Plan: 数据库建模与基础架构骨架

**Branch**: `001-database-skeleton` | **Date**: 2026-07-28 | **Spec**: [spec.md](./spec.md)

**Input**: Feature specification from `/specs/001-database-skeleton/spec.md`

## Summary

构建品牌设计展示官网的后端基础骨架，包括：
- CMS 登录认证模块（JWT）
- 图片上传预签名 URL 模块（CDN 直传）
- 五个核心业务数据实体（作品、作品图片、合作伙伴、公司信息、联系留言）的数据库建模与基础 CRUD 接口
- 统一响应格式、日志规范、后端全局配置

为后续所有 feature（FEAT-002~008）提供基础设施。

## Technical Context

**Language/Version**: Java 17, Spring Boot 3.3.9

**Primary Dependencies**: Spring Boot Starter Web, Spring Boot Starter Security, MyBatis-Plus 3.5+, JJWT 0.12.x, BCrypt, Thumbnailator 0.4.x, Tencent Cloud COS SDK

**Storage**: MySQL 8.0+ (InnoDB, utf8mb4), 腾讯云 COS/OSS

**Testing**: JUnit 5, Mockito

**Target Platform**: Linux Server (single JAR deployment, no containers required for MVP)

**Project Type**: REST API Web Service (前后分离单体，Spring Boot 单JAR + Vue 3 SPA)

**Performance Goals**: 预签名URL生成 P99<200ms, JWT校验 P99<10ms

**Constraints**: JVM堆内存<512MB, 图片处理线程池=2线程/队列=100

**Scale/Scope**: 单机部署，作品≤10,000条，留言≤100,000条

## Constitution Check

> **GATE**: Must pass before Phase 0 research. Re-check after Phase 1 design.

### 适用性评估

本项目为**前后分离单体架构**（Spring Boot 单JAR + Vue 3 SPA），宪章原设计目标为 `autopai-cloud` Spring Cloud 微服务平台。以下规则需要适配：

| 宪章规则 | 适用性 | 决策 |
|---------|-------|------|
| Spring Cloud + Nacos | ❌ 不适用 | 单机无服务注册与配置中心，配置写入 `application.yml` |
| Spring Cloud Gateway | ❌ 不适用 | CORS 通过 `@CrossOrigin` 或 Filter 在应用内处理 |
| OpenFeign + Sentinel | ❌ 不适用 | 单服务无内部RPC调用需求 |
| 多服务数据库隔离 | ❌ 不适用 | 单MySQL实例，所有表在同一Schema |
| 微服务边界不可侵犯 | ⚠️ 简化 | 不适用（本项目为单体） |
| 前端经网关路由 | ⚠️ 简化 | 前端独立部署，API直连后端端口（8080） |

### 通过的规则（保持不变）

- **ORM**: MyBatis-Plus（`BaseDao<T>` / `BaseService<T>`）
- **逻辑删除**: `del_flag` 字段，物理删除作为后台清理策略
- **统一响应格式**: `Result<T>` 包装
- **JWT 认证**: BCrypt密码哈希，7天有效期，Bearer Token
- **API 风格**: RESTful，URL路径版本 `/api/v1/`
- **数据库规范**: `t_` 前缀，`utf8mb4`，InnoDB，公共审计字段
- **编码规范**: Alibaba Java Coding Guidelines, Lombok
- **分层架构**: Controller → IService → ServiceImpl → BaseDao → 数据库
- **XSS防护**: HTML特殊字符转义（`< > & " ' /`）
- **频率限制**: IP维度，60秒窗口，3次上限
- **日志规范**: 结构化日志，INFO记录安全事件，traceId贯穿

### Constitution Gates

| Gate | 状态 | 说明 |
|------|------|------|
| G1: 禁止物理删除 | ✅ PASS | 所有实体使用 `del_flag` 逻辑删除 |
| G2: 统一返回格式 | ✅ PASS | 所有接口使用 `Result<T>` |
| G3: JWT Secret外部管理 | ✅ PASS | 通过环境变量注入，不硬编码 |
| G4: MyBatis-Plus ORM | ✅ PASS | 使用 `BaseDao<T>` 和 `BaseService<T>` |
| G5: CORS白名单配置 | ✅ PASS | `www.yysj.com` + `admin.yysj.com` |

## Project Structure

### Documentation (this feature)

```
specs/001-database-skeleton/
├── plan.md              # 本文件
├── research.md          # Phase 0 输出（本项目无需Phase 0研究，所有澄清已resolve）
├── data-model.md        # Phase 1 输出
├── quickstart.md        # Phase 1 输出
├── contracts/           # Phase 1 输出
│   ├── IF-EXT-001-cms-login.md
│   └── IF-EXT-002-presign-upload.md
└── tasks.md             # Phase 2 输出（/tc-tasks命令生成）
```

### Source Code (repository root)

```
backend/                          # 后端 Spring Boot 项目
├── src/main/java/com/yysj/
│   ├── YysjApplication.java       # 启动类
│   ├── config/
│   │   ├── CorsConfig.java       # CORS跨域配置
│   │   ├── SecurityConfig.java   # Spring Security配置
│   │   ├── JwtConfig.java        # JWT配置（BCrypt, JwtTools）
│   │   ├── ImageProcessingConfig.java  # 图片处理线程池配置
│   │   └── ResultConfig.java     # 统一响应封装配置
│   ├── common/
│   │   ├── Result.java           # 统一响应体 Result<T>
│   │   ├── PageData.java         # 分页数据封装
│   │   ├── BaseEntity.java       # 实体基类（id, createTime, updateTime, delFlag...）
│   │   ├── GlobalExceptionHandler.java  # 全局异常处理器
│   │   └── BusinessException.java # 业务异常
│   ├── modules/
│   │   ├── auth/                 # CMS认证模块
│   │   │   ├── controller/
│   │   │   │   └── AuthController.java
│   │   │   ├── service/
│   │   │   │   ├── IAuthService.java
│   │   │   │   └── AuthServiceImpl.java
│   │   │   └── dao/
│   │   │       └── CmsUserDao.java
│   │   ├── upload/               # 图片上传预签名模块
│   │   │   ├── controller/
│   │   │   │   └── UploadController.java
│   │   │   ├── service/
│   │   │   │   ├── IUploadService.java
│   │   │   │   └── UploadServiceImpl.java
│   │   │   └── task/
│   │   │       └── ImageProcessingTask.java  # 异步图片处理
│   │   ├── portfolio/            # 作品模块（FEAT-002依赖）
│   │   │   ├── entity/
│   │   │   │   └── Portfolio.java
│   │   │   ├── controller/
│   │   │   ├── service/
│   │   │   └── dao/
│   │   ├── portfolioimage/       # 作品图片模块（FEAT-002依赖）
│   │   ├── partner/             # 合作伙伴模块（FEAT-003依赖）
│   │   ├── company/             # 公司信息模块（FEAT-005依赖）
│   │   ├── contact/              # 联系留言模块（FEAT-004/008依赖）
│   │   └── cmsuser/             # CMS用户模块
│   │       ├── entity/
│   │       │   └── CmsUser.java
│   │       └── service/
│   │           └── CmsUserService.java  # 初始化管理员账户
│   └── util/
│       ├── HtmlUtils.java        # XSS转义工具
│       └── RateLimitUtils.java   # IP频率限制工具
├── src/main/resources/
│   ├── application.yml           # 主配置（数据库/Redis/业务开关）
│   ├── mapper/                   # MyBatis XML映射
│   │   ├── auth/
│   │   ├── upload/
│   │   └── portfolio/
│   └── db/migration/             # Flyway迁移脚本（如采用）
│       └── V1__init_schema.sql   # 初始化DDL
├── src/test/java/                # 单元测试
│   └── com/yysj/
│       ├── auth/
│       ├── upload/
│       └── util/
└── pom.xml

frontend/                        # 前台Vue 3 SPA（FEAT-006起）
web/                             # 管理后台Vue 3 SPA（FEAT-002起）
```

**Structure Decision**: 单体前后分离架构，后端为单一 Spring Boot JAR（端口8080），前端独立部署。CORS在应用内通过 `@CrossOrigin` 或 `CorsFilter` 处理，不依赖网关。

## Complexity Tracking

> **Fill ONLY if Constitution Check has violations that must be justified**

| Violation | Why Needed | Simpler Alternative Rejected Because |
|-----------|------------|-------------------------------------|
| 无 | FEAT-001 为基础骨架，无额外复杂度 | — |

## Phase 0: Research

### 执行说明

所有技术选型已在澄清阶段确定（Q1-CORS域名, Q2-JWT Secret管理, Q3-可观测性, Q4-图片失败处理），spec.md 中无 `[NEEDS CLARIFICATION]` 标记。

**无需额外研究**，Phase 0 输出为空。

## Phase 1: Design & Contracts

### 1.1 数据模型 (data-model.md)

实体设计遵循 `docs/project/data-design.md` 的项目级约束。本阶段生成 feature 级别细粒度表结构。

### 1.2 接口契约 (contracts/)

| 接口 | 方法 | 路径 | 说明 |
|------|------|------|------|
| IF-EXT-001 | POST | `/api/v1/cms/auth/login` | CMS管理员登录 |
| IF-EXT-002 | POST | `/api/v1/upload/presign` | 图片上传预签名 |

### 1.3 快速开始 (quickstart.md)

本地开发环境启动指南，依赖服务说明。

---

## Completion Report

**Branch**: `001-database-skeleton`

**Generated Artifacts**:
- `specs/001-database-skeleton/plan.md` (本文件)
- `specs/001-database-skeleton/data-model.md` (Phase 1)
- `specs/001-database-skeleton/contracts/IF-EXT-001-cms-login.md`
- `specs/001-database-skeleton/contracts/IF-EXT-002-presign-upload.md`
- `specs/001-database-skeleton/quickstart.md`

**Next Step**: 执行 `/tc-tasks` 生成 tasks.md，然后执行 `/tc-implement` 落实实现计划。

---

## Extension Hooks

**Automatic Post-Hook**: ext-update-progress
Command: `/tc-ext-update-progress`

Prompt: 更新 PROGRESS.md，记录 FEAT-001 plan 阶段完成，即将进入 tasks 阶段。
To execute: `/tc-ext-update-progress`

---

*Plan generated by /tc-plan · Constitution v5.4.0 · Adapted for 单体架构*
