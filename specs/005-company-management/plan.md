# Implementation Plan: 公司信息管理 CMS

**Branch**: `002-portfolio-cms-management` | **Date**: 2026-07-29 | **Spec**: [spec.md](./spec.md)

**Input**: Feature specification from `/specs/005-company-management/spec.md`

## Summary

FEAT-005为公司官网提供公司信息的CMS管理能力。CMS管理员可查询和更新公司名称、简介、联系方式、微信二维码、首页Hero配置；前台提供公开查询接口供FEAT-007消费。

**Technical approach**: 基于现有 `company` 模块（`com.yysj.modules.company`）扩展，Entity/DAO已在FEAT-001创建。实现CMS查询/更新接口（含JWT认证）和前台公开查询接口，使用MyBatis-Plus LambdaQueryWrapper，无自定义XML SQL。

## Technical Context

**Language/Version**: Java 17, Spring Boot 3.3.9

**Primary Dependencies**: MyBatis-Plus 3.5.7, Spring Security, JJWT (JWT处理)

**Storage**: MySQL 8.0+ — `t_company_info` 单行配置表（id=1固定），FEAT-001已建表

**Testing**: JUnit 5 + Mockito（Service层单元测试）

**Target Platform**: Linux server, JVM 17

**Project Type**: Spring Boot RESTful API service (new-server)

**Performance Goals**: 前台查询接口响应时间 <200ms，支持100并发

**Constraints**: <200ms p95延迟；JWT认证复用FEAT-001基础设施

**Scale/Scope**: 单行配置表，无列表分页，无并发更新冲突风险

## Constitution Check

| 规则 | 检查结果 | 说明 |
|------|----------|------|
| TDD | ✅ 通过 | 先写测试再实现，Service层公有方法必须有单元测试 |
| Result<T>统一返回 | ✅ 通过 | 所有接口使用 `Result.ok()` 包装返回 |
| MyBatis-Plus | ✅ 通过 | 使用LambdaQueryWrapper，无手写XML SQL |
| 禁止SELECT * | ✅ 通过 | 查询明确列出字段 |
| JWT认证复用 | ✅ 通过 | 复用FEAT-001的JwtConfig |
| 单行表无逻辑删除 | ✅ 通过 | t_company_info无is_deleted字段 |
| 分层架构 | ✅ 通过 | Controller → Service → Dao，禁止跨层 |
| CMS_OPER日志 | ✅ 通过 | FR-015要求记录操作日志 |

## Project Structure

### Documentation (this feature)

```
specs/005-company-management/
├── plan.md              # 本文件
├── spec.md              # Feature规格（已生成）
├── research.md          # 无需（spec无NEEDS CLARIFICATION）
├── data-model.md        # Phase 1: 实体模型（待生成）
├── quickstart.md        # Phase 1: 接口速览（待生成）
└── contracts/           # Phase 1: API契约（待生成）
    └── cms-company-api.md
```

### Source Code (backend)

```
backend/src/main/java/com/yysj/modules/company/
├── entity/
│   └── CompanyInfo.java          # 已存在（FEAT-001）
├── dao/
│   └── CompanyInfoDao.java      # 已存在（FEAT-001）
├── dto/                         # 待创建
│   ├── CompanyInfoUpdateDTO.java
│   └── CompanyInfoQueryDTO.java # (预留，CMS查询无需复杂参数)
├── vo/                          # 待创建
│   ├── CmsCompanyVO.java        # CMS完整返回（含wechatQrcode）
│   └── SiteCompanyVO.java       # 前台公开返回（不含wechatQrcode）
├── constant/                     # 待创建
│   └── CompanyErrorCode.java
└── service/
    ├── ICompanyService.java      # 待创建
    └── impl/
        └── CompanyServiceImpl.java  # 待创建

backend/src/main/java/com/yysj/modules/company/controller/  # 待创建
├── CmsCompanyController.java    # CMS接口（JWT认证）
└── SiteCompanyController.java   # 前台接口（公开）

backend/src/main/resources/mapper/company/
└── CompanyInfoDao.xml           # 已存在（空，仅含注释）
```

### 前端（FEAT-005仅完成后端）

后端接口完成后，前台Vue页面由FEAT-007负责。

## Complexity Tracking

> 无违反宪章约束的情况，无需Complexity Tracking。

## Phase 0: Research

**结论**: spec.md无 `[NEEDS CLARIFICATION]` 标记，所有技术决策已在clarify阶段明确。无需research.md。

---

## Phase 1: Design & Contracts

### 1.1 data-model.md

```markdown
# Data Model: 公司信息管理 CMS

## 实体

### CompanyInfo（公司信息）

| Java字段 | DB列名 | 类型 | 约束 | 说明 |
|----------|--------|------|------|------|
| id | id | Long | PK, INPUT(id=1固定) | 主键 |
| companyName | company_name | String(100) | NOT NULL | 公司名称 |
| intro | intro | Text | NULL | 公司简介 |
| phone | phone | String(20) | NULL | 联系电话 |
| email | email | String(50) | NULL | 联系邮箱 |
| address | address | String(200) | NULL | 公司地址 |
| wechatQrcode | wechat_qrcode | String(500) | NULL | 微信二维码URL |
| heroImage | hero_image | String(500) | NULL | Hero背景图URL |
| heroTitle | hero_title | String(100) | NULL | Hero标题 |
| heroSubtitle | hero_subtitle | String(100) | NULL | Hero副标题 |
| updateTime | update_time | LocalDateTime | NOT NULL | 更新时间 |

**继承关系**: 无（standalone entity，不继承BaseEntity）
**表名**: t_company_info
**注释**: 单行配置表，id=1固定，初始化时创建，不可删除

### 校验规则

| 字段 | 规则 |
|------|------|
| companyName | 必填，≤100字符 |
| phone | 选填，有效电话格式（国内手机号11位或固话区号-号码） |
| email | 选填，有效邮箱格式 |
| address | 选填，≤200字符 |
| wechatQrcode | 选填，有效URL格式 |
| heroImage | 选填，有效URL格式 |
| heroTitle | 选填，≤100字符 |
| heroSubtitle | 选填，≤100字符 |
```

### 1.2 contracts/cms-company-api.md

```markdown
# API Contract: 公司信息管理 CMS

## CMS接口

### GET /api/v1/cms/company

**认证**: JWT Bearer Token（必须）

**响应**: 200 OK
```json
{
  "code": 200,
  "message": "success",
  "data": {
    "id": 1,
    "companyName": "示例公司",
    "intro": "公司简介...",
    "phone": "13800138000",
    "email": "contact@example.com",
    "address": "北京市朝阳区...",
    "wechatQrcode": "https://cos.example.com/wechat.png",
    "heroImage": "https://cos.example.com/hero.jpg",
    "heroTitle": "领先的品牌",
    "heroSubtitle": "专注品质十年",
    "updateTime": "2026-07-29T10:00:00"
  }
}
```

**错误响应**: 401 Unauthorized（未登录）

---

### PUT /api/v1/cms/company

**认证**: JWT Bearer Token（必须）

**请求体**:
```json
{
  "companyName": "示例公司",
  "intro": "公司简介...",
  "phone": "13800138000",
  "email": "contact@example.com",
  "address": "北京市朝阳区...",
  "wechatQrcode": "https://cos.example.com/wechat.png",
  "heroImage": "https://cos.example.com/hero.jpg",
  "heroTitle": "领先的品牌",
  "heroSubtitle": "专注品质十年"
}
```

**校验规则**:
- companyName: 必填，≤100字符
- phone: 选填，格式校验
- email: 选填，格式校验
- address: ≤200字符
- wechatQrcode: 选填，有效URL
- heroImage: 选填，有效URL
- heroTitle: ≤100字符
- heroSubtitle: ≤100字符

**注意**: id字段在请求体中被忽略，固定为1

**响应**: 200 OK（返回更新后完整数据）

**错误响应**:
- 401 Unauthorized（未登录）
- 400 Bad Request（参数校验失败）

---

## 前台接口

### GET /api/v1/site/company

**认证**: 无（公开接口）

**响应**: 200 OK
```json
{
  "code": 200,
  "message": "success",
  "data": {
    "companyName": "示例公司",
    "phone": "13800138000",
    "email": "contact@example.com",
    "address": "北京市朝阳区...",
    "heroImage": "https://cos.example.com/hero.jpg",
    "heroTitle": "领先的品牌",
    "heroSubtitle": "专注品质十年"
  }
}
```

**注意**: 不返回wechatQrcode字段（仅CMS可见）
```

### 1.3 quickstart.md

```markdown
# Quickstart: 公司信息管理 CMS

## 接口一览

| 接口 | 方法 | 认证 | 说明 |
|------|------|------|------|
| `/api/v1/cms/company` | GET | JWT | CMS查询公司信息 |
| `/api/v1/cms/company` | PUT | JWT | CMS更新公司信息 |
| `/api/v1/site/company` | GET | 无 | 前台查询公司信息 |

## 验证步骤

### 1. CMS查询公司信息
```bash
curl -H "Authorization: Bearer <JWT_TOKEN>" \
     http://localhost:18000/bus/api/v1/cms/company
```

### 2. CMS更新公司信息
```bash
curl -X PUT -H "Authorization: Bearer <JWT_TOKEN>" \
     -H "Content-Type: application/json" \
     -d '{"companyName":"新公司名称","phone":"13900139000"}' \
     http://localhost:18000/bus/api/v1/cms/company
```

### 3. 前台查询（无需认证）
```bash
curl http://localhost:18000/bus/api/v1/site/company
```

## 关键实现点

1. **单行约束**: 所有操作针对id=1，不可新增或删除
2. **JWT认证**: CMS接口复用FEAT-001的JwtConfig
3. **字段过滤**: Site接口不返回wechatQrcode
4. **CMS_OPER日志**: 更新操作记录操作人、时间、变更字段
5. **phone/email校验**: 使用JSR303注解 @Pattern
```

## Agent Context Update

`CLAUDE.md` 无需更新（本feature沿用现有agent context）。
