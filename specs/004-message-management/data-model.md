# Data Model: 留言管理 CMS

**Feature**: FEAT-004 | **Date**: 2026-07-29

## Entity: ContactMessage

对应数据库表 `t_contact_message`（FEAT-001 已创建），本 feature 不重复建表。

| 字段 | Java 字段 | 类型 | 约束 | 说明 |
|------|-----------|------|------|------|
| id | id | Long | PK, AUTO_INCREMENT | 主键 |
| name | name | String | @NotBlank, 2-50 字符 | 联系人姓名 |
| email | email | String | @NotBlank, 邮箱格式 | 联系邮箱 |
| message | message | String | @Size(max=500), 可为空 | 需求描述 |
| is_read | isRead | Integer | 默认 0，枚举: 0=未读, 1=已读 | 是否已读 |
| create_time | createTime | LocalDateTime | 自动填充 | 创建时间 |
| is_deleted | isDeleted | Integer | @TableLogic，默认 0 | 逻辑删除标记 |

## DTO: MessageQueryDTO

用于 CMS 留言列表分页查询条件。

| 字段 | 类型 | 默认值 | 说明 |
|------|------|--------|------|
| pageNum | Integer | 1 | 页码 |
| pageSize | Integer | 10 | 每页条数（上限 100） |
| name | String | null | 姓名关键词搜索（LIKE） |
| email | String | null | 邮箱关键词搜索（LIKE） |
| isRead | Integer | null | 筛选：0=未读, 1=已读，null=全部 |

## VO: CmsMessageVO

CMS 留言列表返回展示对象。

| 字段 | 类型 | 来源 | 说明 |
|------|------|------|------|
| id | Long | entity.id | 主键 |
| name | String | entity.name | 联系人姓名 |
| email | String | entity.email | 联系邮箱 |
| message | String | entity.message | 需求描述（列表截断，详情展示完整） |
| isRead | Integer | entity.isRead | 0=未读, 1=已读 |
| createTime | LocalDateTime | entity.createTime | 创建时间 |

## Index Design

| 索引名 | 字段 | 类型 | 用途 |
|--------|------|------|------|
| idx_message_is_read | is_read, create_time | 复合索引 | 覆盖 isRead 筛选 + createTime 排序 |

> 注：is_read 字段已由 FEAT-001 创建，`idx_message_is_read` 索引如不存在需新建 DDL 脚本（V4）。

## State Transitions

ContactMessage 状态机极简（无复杂状态流转）：

```
[新建] --(标记已读)--> [已读]
[正常] --(删除)--> [已删除，不可见]
```

**无状态字段**：isRead 只有 0/1 两种值，无中间态。

## Constraints

- name: 2-50 字符，后端 + 前端双重校验
- email: 有效邮箱格式，后端 @Email 校验
- message: ≤500 字符，后端 @Size(max=500) 校验
- isRead: 由系统自动管理，管理员不可编辑，只能标记
- 逻辑删除：物理查询自动过滤 `is_deleted=0`
