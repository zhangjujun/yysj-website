# API Contract: 公司信息管理 CMS

## CMS接口

### GET /api/v1/cms/company

**认证**: JWT Bearer Token（必须）

**描述**: 获取公司信息完整记录（id=1），包含wechatQrcode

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

**错误响应**: 401 Unauthorized（未登录或token无效）

---

### PUT /api/v1/cms/company

**认证**: JWT Bearer Token（必须）

**描述**: 更新公司信息（id=1固定）

**请求头**:
- `Authorization: Bearer <JWT_TOKEN>`
- `Content-Type: application/json`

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
| 字段 | 规则 |
|------|------|
| companyName | 必填，≤100字符 |
| phone | 选填，格式：`1[3-9]\d{9}`（手机）或 `\d{3,4}-\d{7,8}`（固话） |
| email | 选填，格式：标准邮箱正则 |
| address | 选填，≤200字符 |
| wechatQrcode | 选填，有效URL |
| heroImage | 选填，有效URL |
| heroTitle | 选填，≤100字符 |
| heroSubtitle | 选填，≤100字符 |

**注意**: 请求体中的id字段被忽略，固定为1

**响应**: 200 OK（返回更新后完整数据，同GET格式）

**错误响应**:
- 401 Unauthorized（未登录或token无效）
- 400 Bad Request（参数校验失败）

---

## 前台接口

### GET /api/v1/site/company

**认证**: 无（公开接口，无需认证）

**描述**: 获取公司联系信息和Hero配置（不含wechatQrcode）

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

**注意**:
- 不返回id、intro、wechatQrcode、updateTime字段
