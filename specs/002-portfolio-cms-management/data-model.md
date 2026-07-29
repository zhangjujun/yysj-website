# Data Model: 作品管理 CMS

## 实体关系

```
Portfolio (1) ──< PortfolioImage (多)
  └─ 级联删除：删除 Portfolio 时物理删除关联 PortfolioImage 记录
```

## Portfolio（作品）

| 字段名 | Java 类型 | MySQL 类型 |  nullable | 默认值 | 说明 |
|--------|----------|-----------|----------|--------|------|
| id | Long | BIGINT | NOT NULL | 自增 | 主键 |
| title | String | VARCHAR(100) | NOT NULL | — | 作品名称 |
| category | String | VARCHAR(20) | NOT NULL | — | `album`=画册设计 / `rollup`=易拉宝设计 |
| cover_image | String | VARCHAR(500) | NOT NULL | — | 封面图 URL（WebP，原图） |
| cover_image_thumb | String | VARCHAR(500) | NULL | — | 封面缩略图 URL（400×300 WebP） |
| cover_image_medium | String | VARCHAR(500) | NULL | — | 封面中图 URL（800×600 WebP） |
| brief | String | VARCHAR(200) | NULL | — | 作品简介（Hover 显示，≤200字） |
| description | String | TEXT | NULL | — | 设计说明（详情页长文本） |
| status | Integer | TINYINT | NOT NULL | 0 | 0=草稿 / 1=已发布 |
| is_featured | Integer | TINYINT | NOT NULL | 0 | 0=否 / 1=是（首页精选） |
| sort | Integer | INT | NOT NULL | 0 | 排序权重，数字越大越靠前 |
| publish_time | LocalDateTime | DATETIME | NULL | — | 发布时间（发布时自动写入） |
| view_count | Integer | INT | NOT NULL | 0 | 浏览次数（预留） |
| creator | Long | BIGINT | NOT NULL | — | 创建人 ID（CMS 用户 ID） |
| create_time | LocalDateTime | DATETIME | NOT NULL | CURRENT_TIMESTAMP | 创建时间 |
| updater | Long | BIGINT | NULL | — | 更新人 ID |
| update_time | LocalDateTime | DATETIME | NOT NULL | CURRENT_TIMESTAMP ON UPDATE | 更新时间 |
| is_deleted | Integer | TINYINT | NOT NULL | 0 | 逻辑删除，0=未删 / 1=已删 |

**唯一约束**：title 在系统内唯一（应用层校验，非数据库唯一索引）。

## PortfolioImage（作品图片）

| 字段名 | Java 类型 | MySQL 类型 | nullable | 默认值 | 说明 |
|--------|----------|-----------|----------|--------|------|
| id | Long | BIGINT | NOT NULL | 自增 | 主键 |
| portfolio_id | Long | BIGINT | NOT NULL | — | 关联作品 ID，级联删除 |
| image_url | String | VARCHAR(500) | NOT NULL | — | 图片 URL（原图） |
| image_thumb | String | VARCHAR(500) | NULL | — | 缩略图 URL（详情页缩略） |
| sort | Integer | INT | NOT NULL | 0 | 排序权重，数字越小越靠前（0,1,2...） |
| create_time | LocalDateTime | DATETIME | NOT NULL | CURRENT_TIMESTAMP | 创建时间 |

**外键约束**：物理外键 `portfolio_id` → `t_portfolio(id)`，ON DELETE CASCADE。

## PortfolioCategory（作品分类枚举）

无独立数据表，纯 Java 枚举：

```java
public enum PortfolioCategory {
    ALBUM("album", "画册设计"),
    ROLLUP("rollup", "易拉宝设计");
}
```

## 索引

| 索引名 | 类型 | 字段 | 用途 |
|--------|------|------|------|
| idx_portfolio_category_status | 普通 | `category, status, is_deleted` | CMS 分类+状态组合过滤 |
| idx_portfolio_featured | 普通 | `is_featured, status, sort` | 首页精选作品查询 |
| idx_portfolio_publish_time | 普通 | `publish_time` | 按发布时间排序 |
| idx_image_portfolio_id | 普通 | `portfolio_id, sort` | 图组按 portfolio 关联 + 排序查询 |

> FEAT-001 建表时已建 `PRIMARY KEY (id)`。V2 migration 新增上述 4 个普通索引。

## 状态流转

### Portfolio.status 状态机

```
草稿(0) --[发布]--> 已发布(1)
已发布(1) --[下架]--> 草稿(0)
草稿(0) --[删除]--> is_deleted=1
已发布(1) --[删除]--> is_deleted=1
```

**publish_time 行为**：
- 发布时：自动写入当前时间
- 下架时：保持不变（不清除）
- 再次发布：保持原值（保留首次发布时间）

### Portfolio.is_featured 行为

- 精选状态与发布状态**独立**
- 草稿作品即使设为精选也不在首页显示（前提：status=1）
- 取消精选后重新设为：sort 值保持不变

## DDL（V2 Migration）

```sql
-- V2__add_portfolio_indexes.sql

-- 分类+状态过滤索引
CREATE INDEX idx_portfolio_category_status ON t_portfolio (category, status, is_deleted);

-- 首页精选索引
CREATE INDEX idx_portfolio_featured ON t_portfolio (is_featured, status, sort);

-- 发布时间排序索引
CREATE INDEX idx_portfolio_publish_time ON t_portfolio (publish_time);

-- 图组排序查询索引
CREATE INDEX idx_image_portfolio_id ON t_portfolio_image (portfolio_id, sort);
```
