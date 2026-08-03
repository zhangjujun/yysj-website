# Interface Contracts: FEAT-008 联系留资与前台

## 1. POST /api/v1/contact（提交留言）

**接口ID**: IF-EXT-008

**路径**: `POST /api/v1/contact`

**归属Feature**: FEAT-008

**用途**: 访客提交联系留言

**认证**: 无（公开接口）

### 请求

```json
{
  "name": "张三",
  "email": "zhangsan@example.com",
  "message": "我想要咨询品牌设计服务..."
}
```

### 字段说明

| 字段 | 类型 | 必填 | 约束 | 说明 |
|------|------|------|------|------|
| name | string | 必填 | 2-50字符 | 联系人姓名 |
| email | string | 必填 | 有效邮箱格式 | 联系邮箱 |
| message | string | 选填 | ≤2000字符 | 需求描述 |

### 响应

**成功**:
```json
{
  "code": 0,
  "msg": "success",
  "data": null
}
```

**频率超限**:
```json
{
  "code": 429,
  "msg": "操作过于频繁，请稍后再试",
  "data": null
}
```

**参数校验失败**:
```json
{
  "code": 400,
  "msg": "姓名不能为空",
  "data": null
}
```

### 业务规则

- IP 频率限制：同一 IP 60秒内最多提交 3 次
- 第 4 次提交返回 HTTP 429
- 后端进行 XSS 过滤（HtmlUtils.escape）
- 留言写入 t_contact_message 表，is_read=0
