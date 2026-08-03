# Implementation Plan: 前台品牌页面

**Branch**: `002-portfolio-cms-management` | **Date**: 2026-08-03 | **Spec**: [spec.md](./spec.md)

**Input**: Feature specification from `/specs/007-brand-site/spec.md`

## Summary

FEAT-007 为品牌官网前台提供首页聚合数据、合作伙伴展示和公司信息展示能力。分析现有代码发现：

- ✅ `GET /api/v1/site/company` — 已存在于 `SiteCompanyController`（company 模块），但 `SiteCompanyVO` 缺少 `intro` 字段
- ✅ `GET /api/v1/partners` — 已存在于 `SitePartnerController`（partner 模块），但缺少 `LIMIT 20`
- ❌ `GET /api/v1/site/home` — **不存在**，需要新建聚合接口

**本次实现内容**：
1. 新增 `GET /api/v1/site/home` 首页聚合接口（FR-001~FR-005）
2. `SiteCompanyVO` 补齐 `intro` 字段（FR-006）
3. `listSitePartners()` 添加 `LIMIT 20`（FR-008）
4. 创建 `SiteHomeController` 和 `SiteHomeService`

## Technical Context

**Language/Version**: Java 17, Spring Boot 3.3.9

**Primary Dependencies**: Spring Boot, MyBatis-Plus 3.5.7, MySQL 8.0+

**Storage**: MySQL (`t_company_info` 表，FEAT-005 已创建；`t_partner` 表，FEAT-003 已创建)

**Testing**: JUnit 5 + Mockito (后端单测)

**Target Platform**: Linux server (new 微服务，端口 18000，context-path `/bus`)

**Performance Goals**: 首页聚合接口响应 < 500ms；合作伙伴接口 < 200ms

**Constraints**: 所有前台接口公开无需认证；Footer 不展示微信二维码

**Scale/Scope**: 合作伙伴数量 ≤ 100；前台访客并发 ≤ 100

## Constitution Check

*GATE: Must pass before Phase 0 research. Re-check after Phase 1 design.*

| Gate | Status | Notes |
|------|--------|-------|
| 契约优于实现 | ✅ PASS | 接口契约已在 spec.md 定义 |
| 边界先于功能 | ✅ PASS | 聚合接口仅调用同模块 Service，不跨服务边界 |
| 简单性原则 | ✅ PASS | 复用现有 SiteCompanyController/PartnerService，新增 SiteHomeController |
| TDD | ⚠️ WAIVE | 后台接口 SDD；前台单测在 FEAT-007 前端实现时补充 |
| 禁止 SELECT * | ✅ PASS | 所有查询明确列出字段名 |
| SQL 参数化 | ✅ PASS | 使用 `#{}` 预编译，无 `${}` 字符串拼接 |
| 微服务边界 | ✅ PASS | 前台接口在 new-server 内，未跨服务边界 |

**Note**: TDD 对本次任务 waived — 前台 API 仅返回聚合数据，无复杂业务逻辑；Service 层覆盖率 ≥ 70% 仍需满足。

## Project Structure

### Documentation (this feature)

```
specs/007-brand-site/
├── plan.md              # 本文件
├── spec.md              # Feature 规格（已完成）
├── checklists/           # 质量检查清单
├── data-model.md        # Phase 1: 数据模型
├── quickstart.md        # Phase 1: 快速入门
└── contracts/           # Phase 1: 接口契约
    └── site-brand-api.md
```

### Source Code

```
backend/src/main/java/com/yysj/modules/site/
├── controller/
│   └── SiteHomeController.java         # [新建] 首页聚合端点 /api/v1/site/home
├── service/
│   ├── SiteHomeService.java            # [新建] Service 接口
│   └── impl/SiteHomeServiceImpl.java  # [新建] 实现聚合逻辑
└── vo/
    └── SiteHomeVO.java                # [新建] 聚合响应 VO

backend/src/main/java/com/yysj/modules/company/
└── vo/
    └── SiteCompanyVO.java             # [修改] 补齐 intro 字段

backend/src/main/java/com/yysj/modules/partner/
├── service/
│   └── impl/PartnerServiceImpl.java  # [修改] listSitePartners() 添加 LIMIT 20
```

**Structure Decision**: 创建 `site` 模块（`com.yysj.modules.site`）承载首页聚合逻辑，遵循现有 `SiteXxxController` 模式。

## Complexity Tracking

> 无复杂度违规。本次工作为新增模块 + 两处增量修改。

## Phase 1: Design & Contracts

### 1.1 Data Model

实体已在 FEAT-003/FEAT-005 创建，本次无需变更。

**CompanyInfo（公司信息）** — `t_company_info` 表（FEAT-005）：

| 字段 | 类型 | 说明 |
|------|------|------|
| id | bigint | 主键（固定 id=1） |
| company_name | varchar(100) | 公司名称 |
| intro | text | 公司简介 |
| phone | varchar(20) | 联系电话 |
| email | varchar(50) | 联系邮箱 |
| address | varchar(200) | 公司地址 |
| hero_image | varchar(500) | Hero背景图URL |
| hero_title | varchar(100) | Hero标题 |
| hero_subtitle | varchar(100) | Hero副标题 |
| wechat_qrcode | varchar(500) | 微信二维码（仅CMS可见） |
| del_flag | tinyint(1) | 逻辑删除 |

**Partner（合作伙伴）** — `t_partner` 表（FEAT-003）：

| 字段 | 类型 | 说明 |
|------|------|------|
| id | bigint | 主键 |
| name | varchar(100) | 合作伙伴名称 |
| logo_url | varchar(500) | Logo URL |
| website | varchar(200) | 官网链接（可空） |
| sort | int | 排序权重 |
| del_flag | tinyint(1) | 逻辑删除 |

### 1.2 Interface Contracts

#### 1. `GET /api/v1/site/home`（新建）

**用途**: 首页聚合数据（Hero配置+精选作品+合作伙伴）

**请求**: 无参数

**响应**:
```json
{
  "code": 0,
  "msg": "success",
  "data": {
    "heroImage": "https://.../hero.jpg",
    "heroTitle": "专业品牌设计服务",
    "heroSubtitle": "为品牌赋能",
    "companyName": "某某品牌设计公司",
    "intro": "我们是...",
    "phone": "400-xxx-xxxx",
    "email": "info@xxx.com",
    "address": "上海市浦东新区...",
    "featuredWorks": [
      {
        "id": 1,
        "title": "企业画册设计",
        "category": "album",
        "categoryLabel": "画册设计",
        "coverImageThumb": "https://.../thumb.jpg",
        "brief": "企业品牌画册设计案例"
      }
    ],
    "partners": [
      {
        "id": 1,
        "name": "合作伙伴A",
        "logoUrl": "https://.../logo.png",
        "website": "https://partner-a.com"
      }
    ]
  }
}
```

**业务规则**:
- featuredWorks: 最多 9 条，is_featured=1 AND status=1，sort DESC + create_time DESC
- partners: 最多 20 条，is_deleted=0，sort DESC
- 公司信息取 id=1 的第一条记录

**降级处理**: 若 FEAT-006 siteFeaturedWorks 不可用，featuredWorks 返回空数组

#### 2. `GET /api/v1/site/company`（已存在，需修改）

**用途**: 公司联系信息

**问题**: `SiteCompanyVO` 缺少 `intro` 字段

**修复**: `SiteCompanyVO` 新增 `intro` 字段

#### 3. `GET /api/v1/partners`（已存在，需修改）

**用途**: 合作伙伴列表

**问题**: `listSitePartners()` 缺少 `LIMIT 20`

**修复**: `PartnerServiceImpl.listSitePartners()` 添加 `.last("LIMIT 20")`

### 1.3 Key Implementation Notes

**聚合逻辑**:
```java
// SiteHomeServiceImpl.java
public SiteHomeVO getHomeData() {
    SiteHomeVO vo = new SiteHomeVO();
    // 1. 公司信息（Hero配置 + 联系信息）
    SiteCompanyVO company = companyService.getSiteCompanyInfo();
    vo.setHeroImage(company.getHeroImage());
    vo.setHeroTitle(company.getHeroTitle());
    vo.setHeroSubtitle(company.getHeroSubtitle());
    vo.setCompanyName(company.getCompanyName());
    vo.setIntro(company.getIntro());
    vo.setPhone(company.getPhone());
    vo.setEmail(company.getEmail());
    vo.setAddress(company.getAddress());

    // 2. 精选作品（代理 FEAT-006）
    List<PortfolioCardVO> featuredWorks = portfolioService.siteFeaturedWorks();
    vo.setFeaturedWorks(featuredWorks);

    // 3. 合作伙伴
    List<SitePartnerVO> partners = partnerService.listSitePartners();
    vo.setPartners(partners);

    return vo;
}
```

**跨模块调用**: SiteHomeService 需要注入 ICompanyService、IPartnerService、PortfolioService。由于 site 模块是新建模块，需确保 company 和 partner 模块先完成 FEAT-003/FEAT-005。

**SiteCompanyVO 缺失字段修复**:
```java
// SiteCompanyVO.java 新增
private String intro;  // 公司简介
```

**合作伙伴 LIMIT 修复**:
```java
// PartnerServiceImpl.listSitePartners() 修改
.last("LIMIT 20")
```

## Phase 2: Task Breakdown

> 由 `/tc-tasks` 命令生成详细任务列表。

1. [Task-1] 新建 `site` 模块（SiteHomeController、SiteHomeService、SiteHomeVO）
2. [Task-2] `SiteCompanyVO` 补齐 `intro` 字段
3. [Task-3] `PartnerServiceImpl.listSitePartners()` 添加 `LIMIT 20`
4. [Task-4] 编译验证 BUILD SUCCESS

## Dependency Analysis

| 依赖项 | 状态 | 说明 |
|--------|------|------|
| t_company_info 表 | ✅ 已创建 | FEAT-005 |
| t_partner 表 | ✅ 已创建 | FEAT-003 |
| CompanyInfoDao | ✅ 已存在 | FEAT-005 |
| PartnerDao | ✅ 已存在 | FEAT-003 |
| ICompanyService | ✅ 已存在 | FEAT-005 |
| IPartnerService | ✅ 已存在 | FEAT-003 |
| PortfolioService | ✅ 已存在 | FEAT-006 |
| SiteCompanyController | ✅ 已存在 | FEAT-005 |
| SitePartnerController | ✅ 已存在 | FEAT-003 |
| SitePortfolioController | ✅ 已存在 | FEAT-006 |
| siteFeaturedWorks() | ✅ 已实现 | FEAT-006 |

## Decision Log

| 日期 | 决策 | 理由 |
|------|------|------|
| 2026-08-03 | 创建 `com.yysj.modules.site` 模块承载首页聚合 | 遵循现有 SiteXxxController 模式，职责清晰 |
| 2026-08-03 | 聚合接口直接调用同模块 Service，不走 HTTP 代理 | 减少网络开销，简化部署架构 |
