# 前台作品展示 API 契约

**Base Path**: `/api/v1`
**认证**: 无需认证（公开接口）

---

## 作品列表

```
GET /api/v1/portfolio
```

**Query Parameters**:

| 参数 | 类型 | 必填 | 默认值 | 说明 |
|------|------|------|--------|------|
| category | string | 否 | — | `album` / `rollup`，不传=全部 |
| pageNum | int | 否 | 1 | 页码 |
| pageSize | int | 否 | 12 | 每页条数，上限 24 |

**Response** `Result<PageData<PortfolioCardVO>>`:

```json
{
  "code": 0,
  "msg": "success",
  "data": {
    "total": 36,
    "pageNum": 1,
    "pageSize": 12,
    "list": [
      {
        "id": 1,
        "title": "XX品牌年度画册",
        "category": "album",
        "categoryLabel": "画册设计",
        "coverThumb": "https://cdn.example.com/portfolio/1/thumb.webp",
        "coverMedium": "https://cdn.example.com/portfolio/1/medium.webp",
        "brief": "极简排版风格的企业年度画册设计"
      }
    ],
    "hasMore": true
  }
}
```

**查询条件**: `is_deleted=0 AND status=1`
**排序**: `sort DESC, publish_time DESC`

---

## 作品详情

```
GET /api/v1/portfolio/{id}
```

**Response** `Result<PortfolioDetailVO>`:

```json
{
  "code": 0,
  "msg": "success",
  "data": {
    "id": 1,
    "title": "XX品牌年度画册",
    "category": "album",
    "categoryLabel": "画册设计",
    "description": "本作品为 XX 品牌年度画册设计...",
    "publishTime": "2026-07-10 14:30:00",
    "images": [
      {
        "imageUrl": "https://cdn.example.com/portfolio/1/detail/1.webp",
        "imageThumb": "https://cdn.example.com/portfolio/1/detail/1_thumb.webp",
        "sort": 0
      }
    ],
    "prevWork": {
      "id": 2,
      "title": "YY品牌易拉宝设计"
    },
    "nextWork": {
      "id": 3,
      "title": "ZZ品牌画册"
    },
    "relatedWorks": [
      {
        "id": 5,
        "title": "AA品牌画册",
        "coverThumb": "https://cdn.example.com/portfolio/5/thumb.webp"
      }
    ]
  }
}
```

**字段说明**:
- `prevWork` / `nextWork`: 同 sort + publish_time 排序的相邻作品；若已是最早/最晚，则 `id=0, title="已是最早"` 或 `id=0, title="已是最晚"`（不可点击）
- `relatedWorks`: 同 category 且 is_featured=1 且 status=1 的作品，取 3 条，按 sort DESC
- `images`: 按 sort ASC 排序

**Error Responses**:

| code | 说明 |
|------|------|
| 40401 | 作品不存在或已下架/已删除 |

---

## VO 定义

### PortfolioCardVO（列表卡片）

```json
{
  "id": 1,
  "title": "XX品牌年度画册",
  "category": "album",
  "categoryLabel": "画册设计",
  "coverThumb": "https://cdn.example.com/portfolio/1/thumb.webp",
  "coverMedium": "https://cdn.example.com/portfolio/1/medium.webp",
  "brief": "极简排版风格的企业年度画册设计"
}
```

### PortfolioDetailVO（详情页完整数据）

```json
{
  "id": 1,
  "title": "XX品牌年度画册",
  "category": "album",
  "categoryLabel": "画册设计",
  "description": "本作品为 XX 品牌年度画册设计...",
  "publishTime": "2026-07-10 14:30:00",
  "images": [
    {
      "imageUrl": "string",
      "imageThumb": "string",
      "sort": 0
    }
  ],
  "prevWork": {
    "id": 0,
    "title": "已是最早"
  },
  "nextWork": {
    "id": 2,
    "title": "YY品牌易拉宝设计"
  },
  "relatedWorks": [
    {
      "id": 5,
      "title": "AA品牌画册",
      "coverThumb": "https://cdn.example.com/portfolio/5/thumb.webp"
    }
  ]
}
```
