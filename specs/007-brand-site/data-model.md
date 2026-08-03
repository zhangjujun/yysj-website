# Data Model: FEAT-007 前台品牌页面

## 概述

FEAT-007 复用 FEAT-003/FEAT-005 已创建的实体，不涉及新的数据库表创建。

## 实体清单

| 实体 | 表名 | 归属模块 | 来源 |
|------|------|----------|------|
| CompanyInfo | t_company_info | MOD-COMPANY | FEAT-005 |
| Partner | t_partner | MOD-PARTNER | FEAT-003 |

## CompanyInfo（公司信息）

**表**: `t_company_info`

**说明**: 单行配置表（id=1 固定），存储公司联系方式和首页 Hero 配置

| 字段名 | Java 字段 | 类型 | 约束 | 说明 |
|--------|-----------|------|------|------|
| id | id | Long | PK, NOT NULL | 主键（固定 id=1） |
| company_name | companyName | String | varchar(100) | 公司名称 |
| intro | intro | String | text | 公司简介 |
| phone | phone | String | varchar(20) | 联系电话 |
| email | email | String | varchar(50) | 联系邮箱 |
| address | address | String | varchar(200) | 公司地址 |
| hero_image | heroImage | String | varchar(500) | Hero背景图URL |
| hero_title | heroTitle | String | varchar(100) | Hero标题 |
| hero_subtitle | heroSubtitle | String | varchar(100) | Hero副标题 |
| wechat_qrcode | wechatQrcode | String | varchar(500) | 微信二维码（仅CMS可见） |
| del_flag | delFlag | Integer | tinyint(1), NOT NULL, DEFAULT 0 | 逻辑删除：0-正常，1-删除 |

## Partner（合作伙伴）

**表**: `t_partner`

**说明**: 官网展示的合作企业 Logo 列表

| 字段名 | Java 字段 | 类型 | 约束 | 说明 |
|--------|-----------|------|------|------|
| id | id | Long | PK, NOT NULL | 主键 |
| name | name | String | varchar(100), NOT NULL | 合作伙伴名称 |
| logo_url | logoUrl | String | varchar(500) | Logo URL |
| website | website | String | varchar(200) | 官网链接（可空） |
| sort | sort | Integer | int, NOT NULL, DEFAULT 0 | 排序权重（越大越靠前） |
| del_flag | delFlag | Integer | tinyint(1), NOT NULL, DEFAULT 0 | 逻辑删除：0-正常，1-删除 |

## VO 映射

### SiteHomeVO（首页聚合）

| 字段 | 类型 | 来源 |
|------|------|------|
| heroImage | String | CompanyInfo.heroImage |
| heroTitle | String | CompanyInfo.heroTitle |
| heroSubtitle | String | CompanyInfo.heroSubtitle |
| companyName | String | CompanyInfo.companyName |
| intro | String | CompanyInfo.intro |
| phone | String | CompanyInfo.phone |
| email | String | CompanyInfo.email |
| address | String | CompanyInfo.address |
| featuredWorks | List\<PortfolioCardVO\> | FEAT-006 siteFeaturedWorks() |
| partners | List\<SitePartnerVO\> | PartnerService.listSitePartners() |

### SiteCompanyVO（公司信息，修改）

| 字段 | 类型 | 说明 |
|------|------|------|
| companyName | String | 公司名称 |
| phone | String | 联系电话 |
| email | String | 联系邮箱 |
| address | String | 公司地址 |
| heroImage | String | Hero背景图URL |
| heroTitle | String | Hero标题 |
| heroSubtitle | String | Hero副标题 |
| intro | String | **新增**：公司简介 |

### SitePartnerVO（合作伙伴）

| 字段 | 类型 | 说明 |
|------|------|------|
| id | Long | 主键 |
| name | String | 合作伙伴名称 |
| logoUrl | String | Logo URL |
| website | String | 官网链接（可空） |
