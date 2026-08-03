# Data Model: FEAT-008 联系留资与前台

## 概述

FEAT-008 复用 FEAT-001 已创建的 ContactMessage 实体，不涉及新的数据库表创建。

## 实体清单

| 实体 | 表名 | 归属模块 | 来源 |
|------|------|----------|------|
| ContactMessage | t_contact_message | MOD-MESSAGE | FEAT-001 |

## ContactMessage（联系留言）

**表**: `t_contact_message`

**说明**: 访客提交的联系信息

| 字段名 | Java 字段 | 类型 | 约束 | 说明 |
|--------|-----------|------|------|------|
| id | id | Long | PK, NOT NULL | 主键 |
| name | name | String | varchar(50), NOT NULL | 联系人姓名 |
| email | email | String | varchar(50), NOT NULL | 联系邮箱 |
| message | message | String | varchar(2000) | 需求描述 |
| is_read | isRead | Integer | tinyint(1), NOT NULL, DEFAULT 0 | 已读状态：0-未读，1-已读 |
| del_flag | delFlag | Integer | tinyint(1), NOT NULL, DEFAULT 0 | 逻辑删除：0-正常，1-删除 |
| create_time | createTime | LocalDateTime | NOT NULL | 创建时间 |

## 前端表单模型

### ContactForm（联系表单）

| 字段 | 类型 | 约束 | 说明 |
|------|------|------|------|
| name | string | 必填，2-50字符 | 联系人姓名 |
| email | string | 必填，有效邮箱格式 | 联系邮箱 |
| message | string | 选填，≤500字符 | 需求描述 |
