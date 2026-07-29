# CMS 留言管理接口

**Feature**: FEAT-004 | **Date**: 2026-07-29

## 基础信息

- **Base URL**: `/api/v1/cms/messages`
- **认证**: JWT Bearer Token（Header: `Authorization: Bearer <token>`）
- **统一响应**: `Result<T>` — `{"code": 200, "message": "success", "data": ...}`

---

## API 1: 留言列表（分页 + 筛选 + 搜索）

**Endpoint**: `GET /api/v1/cms/messages`

**请求参数**（Query）:

| 参数 | 类型 | 默认值 | 必填 | 说明 |
|------|------|--------|------|------|
| pageNum | Integer | 1 | 否 | 页码 |
| pageSize | Integer | 10 | 否 | 每页条数（上限 100） |
| name | String | null | 否 | 姓名关键词（LIKE 模糊搜索） |
| email | String | null | 否 | 邮箱关键词（LIKE 模糊搜索） |
| isRead | Integer | null | 否 | 筛选：0=未读, 1=已读，null=全部 |

**响应示例**:
```json
{
  "code": 200,
  "message": "success",
  "data": {
    "total": 150,
    "pageNum": 1,
    "pageSize": 10,
    "list": [
      {
        "id": 1,
        "name": "张三",
        "email": "zhangsan@example.com",
        "message": "我想咨询贵司的代理合作政策...",
        "isRead": 0,
        "createTime": "2026-07-29T10:30:00"
      }
    ]
  }
}
```

**业务错误码**:
| code | 说明 |
|------|------|
| 200 | 成功 |
| 401 | 未登录（JWT 无效或过期） |
| 403 | 无权限（CMS_EDITOR 不可访问此接口） |

---

## API 2: 标记已读

**Endpoint**: `PUT /api/v1/cms/messages/{id}/read`

**路径参数**:

| 参数 | 类型 | 必填 | 说明 |
|------|------|------|------|
| id | Long | 是 | 留言 ID |

**响应示例**:
```json
{
  "code": 200,
  "message": "标记成功",
  "data": null
}
```

**业务错误码**:
| code | 说明 |
|------|------|
| 200 | 成功 |
| 401 | 未登录 |
| 403 | 无权限（CMS_EDITOR 可正常调用） |
| 404 | 留言不存在或已删除 |

---

## API 3: 删除留言

**Endpoint**: `DELETE /api/v1/cms/messages/{id}`

**路径参数**:

| 参数 | 类型 | 必填 | 说明 |
|------|------|------|------|
| id | Long | 是 | 留言 ID |

**响应示例**:
```json
{
  "code": 200,
  "message": "删除成功",
  "data": null
}
```

**业务错误码**:
| code | 说明 |
|------|------|
| 200 | 成功 |
| 401 | 未登录 |
| 403 | 无权限（仅 CMS_ADMIN 可删除，CMS_EDITOR 返回 403） |
| 404 | 留言不存在或已删除 |

---

## 权限矩阵

| 操作 | CMS_ADMIN | CMS_EDITOR | 未登录 |
|------|-----------|------------|--------|
| 留言列表 | ✅ | ✅ | ❌ 401 |
| 标记已读 | ✅ | ✅ | ❌ 401 |
| 删除留言 | ✅ | ❌ 403 | ❌ 401 |

---

## 字段长度约束

| 字段 | 最小 | 最大 | 超限提示 |
|------|------|------|----------|
| name | 2 字符 | 50 字符 | 请输入 2-50 字符的姓名 |
| email | — | 有效邮箱格式 | 请输入有效的邮箱地址 |
| message | 0 | 500 字符 | 需求描述不超过 500 字符 |
