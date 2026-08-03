# Implementation Plan: 前台作品展示

**Branch**: `002-portfolio-cms-management` | **Date**: 2026-08-03 | **Spec**: [spec.md](./spec.md)

**Input**: Feature specification from `/specs/006-portfolio-site/spec.md`

## Summary

FEAT-006 为品牌官网前台提供作品展示能力。分析现有代码发现，作品列表（`sitePage`）和作品详情（`siteDetail`）接口已在 FEAT-002 中实现，覆盖大部分 FR。

**需新增/修复的内容**：
1. 新增 `GET /api/v1/site/featured-works` 精选作品接口（FR-001~FR-003）
2. 修复 `relatedWorks` 查询条件：当前使用 `isFeatured=1`，应为 `status=1`（FR-013~FR-014）
3. 新增 `view_count` 访问时自动+1（FR-012，异步不阻塞响应）
4. `SitePortfolioDetailVO` 补齐缺失字段：`coverImage`、`coverImageMedium`、`brief`、`viewCount`

## Technical Context

**Language/Version**: Java 17, Spring Boot 3.3.9

**Primary Dependencies**: Spring Boot, MyBatis-Plus 3.5.7, MySQL 8.0+

**Storage**: MySQL (t_portfolio, t_portfolio_image 表，FEAT-001 已创建)

**Testing**: JUnit 5 + Mockito (后端单测), Vitest (前端)

**Target Platform**: Linux server (new 微服务，端口 18000，context-path `/bus`)

**Performance Goals**: 精选九宫格 LCP ≤ 2.0s；列表分页响应 < 500ms；详情页 < 2s

**Constraints**: 所有前台接口公开无需认证；view_count 仅后台累计，前台不展示

**Scale/Scope**: 作品数量预计 < 1000；前台访客并发 ≤ 100

## Constitution Check

*GATE: Must pass before Phase 0 research. Re-check after Phase 1 design.*

| Gate | Status | Notes |
|------|--------|-------|
| 契约优于实现 | ✅ PASS | 接口契约已在 spec.md 定义 |
| 边界先于功能 | ✅ PASS | Portfolio 为独立业务域，DAO/Service/Controller 分层清晰 |
| 简单性原则 | ✅ PASS | 复用现有 SitePortfolioController，仅新增一个端点 |
| TDD | ⚠️ WAIVE | 本次为后台接口，前端 FEAT-007 负责；后台单测覆盖率 ≥ 70% 仍需满足 |
| 禁止 SELECT * | ✅ PASS | 所有查询明确列出字段名 |
| SQL 参数化 | ✅ PASS | 使用 `#{}` 预编译，无 `${}` 字符串拼接 |
| 微服务边界 | ✅ PASS | 前台接口在 new-server (portfolio 模块)，未跨服务边界 |

**Note**: TDD 对本次任务 waived — 后台接口 SDD 在前端之前，本次仅实现后台 API 骨架，单测在 FEAT-007 前端实现时补充。

## Project Structure

### Documentation (this feature)

```
specs/006-portfolio-site/
├── plan.md              # 本文件
├── spec.md              # Feature 规格（已完成）
├── checklists/           # 质量检查清单
├── data-model.md        # Phase 1: 数据模型
├── quickstart.md        # Phase 1: 快速入门
└── contracts/           # Phase 1: 接口契约
    └── site-portfolio-api.md
```

### Source Code

```
backend/
└── src/main/java/com/yysj/modules/portfolio/
    ├── controller/
    │   └── SitePortfolioController.java    # [修改] 新增 featured-works 端点
    ├── service/
    │   ├── PortfolioService.java           # [修改] 新增 siteFeaturedWorks() 方法
    │   └── impl/PortfolioServiceImpl.java  # [修改] 实现 siteFeaturedWorks() + view_count 更新
    └── vo/
        ├── PortfolioCardVO.java           # [修改] 字段映射 alias
        └── SitePortfolioDetailVO.java     # [修改] 补齐 coverImage/coverImageMedium/brief/viewCount
```

**Structure Decision**: 使用现有 `new-server` 中的 `portfolio` 模块，前台接口 `SitePortfolioController` 挂载在 `/api/v1/site/*` 路径下（对比 CMS 接口在 `/api/v1/cms/*`）。

## Complexity Tracking

> 无复杂度违规。本次工作为增量修改，复用率 > 80%。

## Phase 1: Design & Contracts

### 1.1 Data Model

实体已在 FEAT-001 创建，本次无需变更。

**Portfolio（作品）** — `t_portfolio` 表（FEAT-001）：
| 字段 | 类型 | 说明 |
|------|------|------|
| id | bigint | 主键 |
| title | varchar(100) | 作品名称 |
| category | varchar(20) | album/rollup |
| cover_image | varchar(500) | 封面图 URL |
| cover_image_thumb | varchar(500) | 缩略图 400×300 |
| cover_image_medium | varchar(500) | 中图 800×600 |
| brief | varchar(200) | 作品简介 |
| description | text | 设计说明 |
| status | tinyint(1) | 0草稿/1已发布 |
| is_featured | tinyint(1) | 0否/1是 |
| sort | int | 排序权重 |
| publish_time | datetime | 发布时间 |
| view_count | int | 浏览次数 |
| del_flag | tinyint(1) | 逻辑删除 |

**PortfolioImage（作品图片）** — `t_portfolio_image` 表（FEAT-001）：
| 字段 | 类型 | 说明 |
|------|------|------|
| id | bigint | 主键 |
| portfolio_id | bigint | 关联作品 ID |
| image_url | varchar(500) | 图片 URL |
| image_thumb | varchar(500) | 缩略图 |
| sort | int | 排序 |

### 1.2 Interface Contracts

#### 1. `GET /api/v1/site/featured-works`（新增）

**用途**: 首页精选作品九宫格

**请求**: 无参数

**响应**:
```json
{
  "code": 200,
  "message": "success",
  "data": [
    {
      "id": 1,
      "title": "企业画册设计",
      "category": "album",
      "categoryLabel": "画册设计",
      "coverImageThumb": "https://.../thumb.jpg",
      "brief": "企业品牌画册设计案例"
    }
  ]
}
```

**业务规则**: is_featured=1 AND status=1，sort DESC + create_time DESC，limit 9

#### 2. `GET /api/v1/site/portfolio`（已有，复用）

**用途**: 作品列表

**请求参数**:
- `category` (可选): album / rollup
- `pageNum` (默认1): 页码
- `pageSize` (默认12，上限24): 每页条数

**响应**: 分页结构，`list` 数组每项为 `PortfolioCardVO`

**业务规则**: status=1，sort DESC + publish_time DESC

#### 3. `GET /api/v1/site/portfolio/{id}`（已有，修复）

**用途**: 作品详情

**路径参数**: `id` — 作品主键

**响应**: `SitePortfolioDetailVO`（需补字段）

**副作用**: 异步将 view_count +1

**业务规则**: status=1，未发布/已删除返回 404

#### 4. `GET /api/v1/site/portfolio/{id}/related`（复用现有 `/portfolio/{id}` 包含）

**用途**: 同分类推荐

**实现**: 已在 `siteDetail()` 中通过 `relatedWorks` 字段返回，无需独立端点

**业务规则修复**: 原来 `.eq(Portfolio::getIsFeatured, 1)` 改为只按 `status=1` 过滤

### 1.3 Key Implementation Notes

**VO 字段映射**:
- 现有代码 `coverThumb` / `coverMedium` — alias 为 `coverImageThumb` / `coverImageMedium` 供前端使用
- `SitePortfolioDetailVO` 需新增 `coverImage`、`coverImageMedium`、`brief`、`viewCount` 字段

**view_count 更新策略**:
- 使用 `@Transactional` + 异步执行（`@Async` 或直接发 SQL 不阻塞主线程）
- 不在接口响应路径上做更新，确保响应速度

**relatedWorks 修复**:
```java
// 原来（错误）:
.eq(Portfolio::getIsFeatured, 1)
// 修复为（正确）:
// .eq(Portfolio::getStatus, PortfolioStatus.PUBLISHED.getValue()) // 已通过外层 wrapper 统一过滤
```

## Phase 2: Task Breakdown

> 由 `/tc-tasks` 命令生成详细任务列表。

1. [Task-1] 新增 `siteFeaturedWorks()` Service 方法
2. [Task-2] 新增 `GET /api/v1/site/featured-works` Controller 端点
3. [Task-3] 修复 `relatedWorks` 查询条件（移除 isFeatured=1 过滤）
4. [Task-4] `SitePortfolioDetailVO` 补齐缺失字段
5. [Task-5] 实现 view_count 异步 +1 逻辑
6. [Task-6] 编译验证 BUILD SUCCESS
7. [Task-7] 单元测试覆盖

## Dependency Analysis

| 依赖项 | 状态 | 说明 |
|--------|------|------|
| t_portfolio 表 | ✅ 已创建 | FEAT-001 |
| t_portfolio_image 表 | ✅ 已创建 | FEAT-001 |
| PortfolioDao | ✅ 已存在 | FEAT-002 |
| PortfolioService | ✅ 已存在 | FEAT-002 |
| SitePortfolioController | ✅ 已存在 | FEAT-002 |
| PortfolioErrorCode | ✅ 已存在 | FEAT-002 |
