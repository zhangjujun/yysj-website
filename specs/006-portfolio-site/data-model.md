# Data Model: 前台作品展示

> 本文档描述 FEAT-006 涉及的数据实体，不含 FEAT-001 已创建的基础表结构。

## 实体清单

### Portfolio（作品）

| 字段名 | Java 字段 | 类型 | 约束 | 说明 |
|--------|----------|------|------|------|
| id | id | Long | PK, NOT NULL | 主键 |
| title | title | String | ≤100字符 | 作品名称 |
| category | category | String | album/rollup | 分类 |
| coverImage | coverImage | String | URL | 封面图原图 |
| coverImageThumb | coverImageThumb | String | URL | 缩略图 400×300 |
| coverImageMedium | coverImageMedium | String | URL | 中图 800×600 |
| brief | brief | String | ≤200字符, NULL | 作品简介 |
| description | description | String | TEXT, NULL | 设计说明 |
| status | status | Integer | 0草稿/1已发布 | 发布状态 |
| isFeatured | isFeatured | Integer | 0否/1是 | 是否精选 |
| sort | sort | Integer | ≥0 | 排序权重 |
| publishTime | publishTime | LocalDateTime | NULLABLE | 发布时间 |
| viewCount | viewCount | Integer | ≥0, 默认0 | 浏览次数 |
| createTime | createTime | LocalDateTime | NOT NULL | 创建时间 |

> 数据库表 `t_portfolio` 由 FEAT-001 创建，无需迁移。

### PortfolioImage（作品图片）

| 字段名 | Java 字段 | 类型 | 约束 | 说明 |
|--------|----------|------|------|------|
| id | id | Long | PK, NOT NULL | 主键 |
| portfolioId | portfolioId | Long | FK | 关联作品 ID |
| imageUrl | imageUrl | String | URL | 图片原图 URL |
| imageThumb | imageThumb | String | URL | 缩略图 URL |
| sort | sort | Integer | ≥0 | 排序字段 |

> 数据库表 `t_portfolio_image` 由 FEAT-001 创建，无需迁移。

## VO 对照表

### PortfolioCardVO（列表卡片）

| Spec 字段名 | Java 字段 | 来源 |
|------------|----------|------|
| id | id | Portfolio.id |
| title | title | Portfolio.title |
| category | category | Portfolio.category |
| categoryLabel | categoryLabel | 计算字段（album→画册设计，rollup→易拉宝设计） |
| coverImageThumb | coverThumb | Portfolio.coverImageThumb（alias） |
| coverImageMedium | coverMedium | Portfolio.coverImageMedium（alias） |
| brief | brief | Portfolio.brief |

### SitePortfolioDetailVO（详情页）

| Spec 字段名 | Java 字段 | 来源 | 备注 |
|------------|----------|------|------|
| id | id | Portfolio.id | |
| title | title | Portfolio.title | |
| category | category | Portfolio.category | |
| categoryLabel | categoryLabel | 计算字段 | |
| coverImage | — | Portfolio.coverImage | **待新增** |
| coverImageMedium | — | Portfolio.coverImageMedium | **待新增** |
| brief | — | Portfolio.brief | **待新增** |
| description | description | Portfolio.description | |
| publishTime | publishTime | Portfolio.publishTime | |
| viewCount | — | Portfolio.viewCount | **待新增** |
| images[] | images | PortfolioImage.list | sort ASC |

## 索引

| 索引名 | 字段 | 类型 | 用途 |
|--------|------|------|------|
| idx_category | category | 普通索引 | 分类过滤 |
| idx_status | status | 普通索引 | 发布状态过滤 |
| idx_is_featured | is_featured | 普通索引 | 精选过滤 |
| idx_publish_time | publish_time | 普通索引 | 时间排序 |
| idx_sort | sort | 普通索引 | 排序 |
| idx_category_status | category, status | 复合索引 | 同分类推荐查询 |

> 所有索引已在 FEAT-001 创建，无需新增。
