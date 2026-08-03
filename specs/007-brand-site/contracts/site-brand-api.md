# Interface Contracts: FEAT-007 前台品牌页面

## 1. GET /api/v1/site/home（首页聚合数据）

**接口ID**: IF-EXT-003

**路径**: `GET /api/v1/site/home`

**归属Feature**: FEAT-007

**用途**: 首页一次性获取 Hero 配置 + 精选作品 + 合作伙伴，无需多次请求

**认证**: 无（公开接口）

### 请求

无参数

### 响应

```json
{
  "code": 0,
  "msg": "success",
  "data": {
    "heroImage": "https://cdn.example.com/hero.jpg",
    "heroTitle": "专业品牌设计服务",
    "heroSubtitle": "为品牌赋能",
    "companyName": "某某品牌设计公司",
    "intro": "我们是专业的品牌设计公司...",
    "phone": "400-888-8888",
    "email": "info@example.com",
    "address": "上海市浦东新区某某路88号",
    "featuredWorks": [
      {
        "id": 1,
        "title": "企业画册设计",
        "category": "album",
        "categoryLabel": "画册设计",
        "coverImageThumb": "https://cdn.example.com/thumb.jpg",
        "brief": "企业品牌画册设计案例"
      }
    ],
    "partners": [
      {
        "id": 1,
        "name": "合作伙伴A",
        "logoUrl": "https://cdn.example.com/partner-a.png",
        "website": "https://partner-a.com"
      }
    ]
  }
}
```

### 业务规则

| 字段 | 规则 |
|------|------|
| featuredWorks | 最多 9 条，is_featured=1 AND status=1，sort DESC, create_time DESC |
| partners | 最多 20 条，del_flag=0，sort DESC |
| featuredWorks 为空 | 当 FEAT-006 未完成时返回空数组 |

### 错误码

| code | 说明 |
|------|------|
| 0 | 成功 |
| 500 | 服务器内部错误 |

---

## 2. GET /api/v1/site/company（公司信息）

**接口ID**: IF-EXT-007

**路径**: `GET /api/v1/site/company`

**归属Feature**: FEAT-007

**用途**: 获取公司联系信息（不含微信二维码）

**认证**: 无（公开接口）

### 请求

无参数

### 响应

```json
{
  "code": 0,
  "msg": "success",
  "data": {
    "companyName": "某某品牌设计公司",
    "intro": "我们是专业的品牌设计公司...",
    "phone": "400-888-8888",
    "email": "info@example.com",
    "address": "上海市浦东新区某某路88号",
    "heroImage": "https://cdn.example.com/hero.jpg",
    "heroTitle": "专业品牌设计服务",
    "heroSubtitle": "为品牌赋能"
  }
}
```

### 业务规则

- 取 `t_company_info` 表 `id=1` 的第一条记录
- `wechatQrcode` 字段不返回（仅 CMS 可见）
- 未配置字段返回 `null`，前端不展示

### 错误码

| code | 说明 |
|------|------|
| 0 | 成功 |
| 40401 | 公司信息未配置 |
| 500 | 服务器内部错误 |

---

## 3. GET /api/v1/partners（合作伙伴列表）

**接口ID**: IF-EXT-006

**路径**: `GET /api/v1/partners`

**归属Feature**: FEAT-007

**用途**: 获取合作伙伴 Logo 列表

**认证**: 无（公开接口）

### 请求

无参数

### 响应

```json
{
  "code": 0,
  "msg": "success",
  "data": [
    {
      "id": 1,
      "name": "合作伙伴A",
      "logoUrl": "https://cdn.example.com/partner-a.png",
      "website": "https://partner-a.com"
    },
    {
      "id": 2,
      "name": "合作伙伴B",
      "logoUrl": "https://cdn.example.com/partner-b.png",
      "website": null
    }
  ]
}
```

### 业务规则

- 返回 `del_flag=0` 的记录
- 按 `sort DESC, create_time DESC` 排序
- 最多返回 20 条
- `website` 为空时，前端 Logo 不可点击

### 错误码

| code | 说明 |
|------|------|
| 0 | 成功 |
| 500 | 服务器内部错误 |
