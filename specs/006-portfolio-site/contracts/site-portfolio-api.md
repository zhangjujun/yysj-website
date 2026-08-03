# Site Portfolio API Contracts

> 前台作品展示接口契约。所有接口公开访问，无需认证。

## 基础信息

- **Base URL**: `/api/v1/site`
- **API 风格**: RESTful，统一响应体 `Result<T>`
- **分页约定**: `pageNum`（默认1）、`pageSize`（默认12，上限24）

---

## 1. GET /site/featured-works

首页精选作品九宫格接口。

### Request

```
GET /api/v1/site/featured-works
```

**Parameters**: 无

### Response

```json
{
  "code": 200,
  "message": "success",
  "data": [
    {
      "id": 1,
      "title": "企业品牌画册设计",
      "category": "album",
      "categoryLabel": "画册设计",
      "coverImageThumb": "https://cos.example.com/portfolio/1/thumb.jpg",
      "brief": "帮助企业建立专业品牌形象"
    }
  ]
}
```

| 字段 | 类型 | 说明 |
|------|------|------|
| id | Long | 作品主键 |
| title | String | 作品名称 |
| category | String | album（画册设计）/ rollup（易拉宝设计） |
| categoryLabel | String | 分类展示文案 |
| coverImageThumb | String | 缩略图 URL（400×300） |
| brief | String | 作品简介（≤200字符） |

**业务规则**:
- `is_featured = 1 AND status = 1`
- `sort DESC, create_time DESC`
- 最多返回 9 条
- 数据为空时返回空数组 `[]`，非错误

---

## 2. GET /site/portfolio

作品列表接口（支持分类过滤 + 无限滚动）。

### Request

```
GET /api/v1/site/portfolio?category=album&pageNum=1&pageSize=12
```

| 参数 | 类型 | 必填 | 默认值 | 说明 |
|------|------|------|--------|------|
| category | String | 否 | 全部 | album（画册设计）/ rollup（易拉宝设计） |
| pageNum | Integer | 否 | 1 | 页码 |
| pageSize | Integer | 否 | 12 | 每页条数，上限24 |

### Response

```json
{
  "code": 200,
  "message": "success",
  "data": {
    "total": 50,
    "pageNum": 1,
    "pageSize": 12,
    "list": [
      {
        "id": 1,
        "title": "企业品牌画册设计",
        "category": "album",
        "categoryLabel": "画册设计",
        "coverImageThumb": "https://cos.example.com/portfolio/1/thumb.jpg",
        "brief": "帮助企业建立专业品牌形象"
      }
    ]
  }
}
```

**业务规则**:
- `status = 1`（仅已发布作品）
- `sort DESC, publish_time DESC`
- `category` 非法值（不是 album/rollup）时视为全部不过滤
- 前端无限滚动追加模式：每次传 `pageNum` 递增

---

## 3. GET /site/portfolio/{id}

作品详情接口。

### Request

```
GET /api/v1/site/portfolio/{id}
```

| 参数 | 类型 | 位置 | 说明 |
|------|------|------|------|
| id | Long | Path | 作品主键 |

### Response

```json
{
  "code": 200,
  "message": "success",
  "data": {
    "id": 1,
    "title": "企业品牌画册设计",
    "category": "album",
    "categoryLabel": "画册设计",
    "coverImage": "https://cos.example.com/portfolio/1/cover.jpg",
    "coverImageMedium": "https://cos.example.com/portfolio/1/medium.jpg",
    "brief": "帮助企业建立专业品牌形象",
    "description": "本案为某科技公司设计的企业品牌画册，包含品牌视觉识别系统...",
    "publishTime": "2026-07-01T10:00:00",
    "viewCount": 128,
    "images": [
      {
        "id": 1,
        "imageUrl": "https://cos.example.com/portfolio/1/detail1.jpg",
        "imageThumb": "https://cos.example.com/portfolio/1/detail1_thumb.jpg",
        "sort": 1
      }
    ],
    "prevWork": { "id": 2, "title": "上一作品" },
    "nextWork": { "id": 3, "title": "下一作品" },
    "relatedWorks": [
      {
        "id": 5,
        "title": "同类画册设计案例",
        "category": "album",
        "coverImageThumb": "https://cos.example.com/portfolio/5/thumb.jpg",
        "brief": "精选案例"
      }
    ]
  }
}
```

| 字段 | 类型 | 说明 |
|------|------|------|
| id | Long | 作品主键 |
| title | String | 作品名称 |
| category | String | album/rollup |
| categoryLabel | String | 分类展示文案 |
| coverImage | String | 封面图原图 URL（**新增字段**） |
| coverImageMedium | String | 封面图中图 URL 800×600（**新增字段**） |
| brief | String | 作品简介（**新增字段**） |
| description | String | 设计说明 |
| publishTime | LocalDateTime | 发布时间 |
| viewCount | Integer | 浏览次数，后台累计，前台展示（**新增字段**） |
| images[] | Array | 详情图组，按 sort ASC 排列 |
| prevWork | Object | 上一篇作品（id=0 表示已是最早） |
| nextWork | Object | 下一篇作品（id=0 表示已是最晚） |
| relatedWorks[] | Array | 同分类推荐作品，至多3条（**修复查询条件**） |

**业务规则**:
- `status = 1`，否则返回 `404`
- `view_count` 访问时自动 +1（异步，不阻塞响应）
- images 按 `sort ASC` 排序
- relatedWorks：同 category、id ≠ 当前作品、status=1、limit 3、sort DESC
- prevWork/nextWork：按 sort + publish_time 邻近

**错误响应**:
```json
{
  "code": 50101,
  "message": "作品不存在或已下架/已删除",
  "data": null
}
```

---

## 统一错误码

| 错误码 | 含义 | HTTP Status |
|--------|------|-------------|
| 50101 | 作品不存在或已下架/已删除 | 404 |
| 400 | 参数校验失败 | 400 |

> 错误码定义在 `PortfolioErrorCode.PORTFOLIO_NOT_FOUND = 50101`
