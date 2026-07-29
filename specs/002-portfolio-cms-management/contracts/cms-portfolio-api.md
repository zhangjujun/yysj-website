# CMS 作品管理 API 契约

**Base Path**: `/api/v1/cms`
**认证**: JWT Bearer Token（`Authorization: Bearer <token>`）

---

## 作品列表

```
GET /api/v1/cms/portfolio
```

**Query Parameters**:

| 参数 | 类型 | 必填 | 默认值 | 说明 |
|------|------|------|--------|------|
| pageNum | int | 否 | 1 | 页码 |
| pageSize | int | 否 | 10 | 每页条数，上限 50 |
| category | string | 否 | — | `album` / `rollup`，不传=全部 |
| status | int | 否 | — | 0=草稿 / 1=已发布，不传=全部 |
| keyword | string | 否 | — | 按 title 关键词模糊搜索 |

**Response** `Result<PageData<PortfolioListItemVO>>`:

```json
{
  "code": 0,
  "msg": "success",
  "data": {
    "total": 36,
    "pageNum": 1,
    "pageSize": 10,
    "list": [
      {
        "id": 1,
        "title": "XX品牌年度画册",
        "category": "album",
        "coverThumb": "https://cdn.example.com/portfolio/1/thumb.webp",
        "status": 1,
        "isFeatured": 1,
        "sort": 10,
        "publishTime": "2026-07-10 14:30:00",
        "createTime": "2026-07-09 10:00:00"
      }
    ]
  }
}
```

---

## 新建作品

```
POST /api/v1/cms/portfolio
```

**Request Body** `PortfolioCreateDTO`:

| 字段 | 类型 | 必填 | 说明 |
|------|------|------|------|
| title | string | 是 | 作品名称，2~100字符，系统内唯一 |
| category | string | 是 | `album` / `rollup` |
| coverImage | string | 否 | 封面图 URL（草稿可空，发布时必填） |
| brief | string | 否 | 简介，≤200字符 |
| description | string | 否 | 设计说明 |
| sort | int | 否 | 排序权重，默认 0 |
| status | int | 否 | 0=草稿 / 1=已发布，默认 0 |

**Response** `Result<PortfolioDetailDTO>`:

```json
{
  "code": 0,
  "msg": "success",
  "data": { "id": 1, "title": "XX品牌年度画册", "status": 0, ... }
}
```

**Error Responses**:

| code | 说明 |
|------|------|
| 20001 | 作品名称已存在 |

---

## 编辑作品

```
PUT /api/v1/cms/portfolio/{id}
```

**Path Parameters**:

| 参数 | 类型 | 说明 |
|------|------|------|
| id | long | 作品 ID |

**Request Body** `PortfolioUpdateDTO`:

| 字段 | 类型 | 必填 | 说明 |
|------|------|------|------|
| title | string | 是 | 作品名称，2~100字符，排除自身 |
| category | string | 是 | `album` / `rollup` |
| coverImage | string | 否 | 封面图 URL |
| brief | string | 否 | 简介，≤200字符 |
| description | string | 否 | 设计说明 |
| sort | int | 否 | 排序权重 |
| status | int | 否 | 0=草稿 / 1=已发布 |

**Response** `Result<PortfolioDetailDTO>`: 同新建。

**Error Responses**:

| code | 说明 |
|------|------|
| 20001 | 作品名称已存在（编辑排除自身） |
| 40401 | 作品不存在 |

---

## 删除作品

```
DELETE /api/v1/cms/portfolio/{id}
```

**Path**: `DELETE /api/v1/cms/portfolio/{id}`

**Behavior**:
1. 逻辑删除（is_deleted=1）
2. 级联物理删除 `t_portfolio_image` 中 `portfolio_id=?` 的记录
3. 删除 COS 中该作品所有图片文件（封面图+详情图）

**Response** `Result<Void>`:

```json
{ "code": 0, "msg": "success", "data": null }
```

---

## 发布/下架

```
PUT /api/v1/cms/portfolio/{id}/status
```

**Request Body**:

```json
{ "status": 1 }
```

| status 值 | 操作 | 行为 |
|-----------|------|------|
| 1 | 发布 | coverImage 必填，否则 40001；写入 publish_time |
| 0 | 下架 | publish_time 保持不变 |

**Response** `Result<Void>`:

```json
{ "code": 0, "msg": "success", "data": null }
```

**Error Responses**:

| code | 说明 |
|------|------|
| 40001 | 发布时封面图为空 |

---

## 设为/取消精选

```
PUT /api/v1/cms/portfolio/{id}/featured
```

**Request Body**:

```json
{ "isFeatured": 1 }
```

| isFeatured 值 | 操作 |
|---------------|------|
| 1 | 设为精选 |
| 0 | 取消精选 |

**Response** `Result<Void>`: `{ "code": 0, "msg": "success", "data": null }`

---

## 调整排序权重

```
PUT /api/v1/cms/portfolio/{id}/sort
```

**Request Body**:

```json
{ "sort": 100 }
```

**Response** `Result<Void>`: `{ "code": 0, "msg": "success", "data": null }`

---

## 批量更新图组排序

```
PUT /api/v1/cms/portfolio/images/sort
```

**Request Body**:

```json
{
  "imageIds": [3, 1, 2]
}
```

**Behavior**: 将 imageIds 数组按顺序分配 sort 值（0, 1, 2...）。

**Response** `Result<Void>`: `{ "code": 0, "msg": "success", "data": null }`

---

## 新增详情图片

```
POST /api/v1/cms/portfolio/images
```

**Request Body**:

```json
{
  "portfolioId": 1,
  "imageUrl": "https://cdn.example.com/portfolio/1/detail/3.webp"
}
```

**Behavior**: 上传成功后提交异步处理任务，生成 image_thumb。

**Response** `Result<PortfolioImageDTO>`:

```json
{
  "code": 0,
  "msg": "success",
  "data": {
    "id": 3,
    "portfolioId": 1,
    "imageUrl": "https://cdn.example.com/portfolio/1/detail/3.webp",
    "imageThumb": null,
    "sort": 0
  }
}
```

---

## 删除详情图片

```
DELETE /api/v1/cms/portfolio/images/{id}
```

**Path**: `DELETE /api/v1/cms/portfolio/images/{id}`

**Behavior**: 物理删除图片记录 + 删除 COS 中的图片文件。

**Response** `Result<Void>`: `{ "code": 0, "msg": "success", "data": null }`

---

## VO 定义

### PortfolioListItemVO

```json
{
  "id": 1,
  "title": "XX品牌年度画册",
  "category": "album",
  "categoryLabel": "画册设计",
  "coverThumb": "https://cdn.example.com/portfolio/1/thumb.webp",
  "status": 1,
  "statusLabel": "已发布",
  "isFeatured": 1,
  "sort": 10,
  "publishTime": "2026-07-10 14:30:00",
  "createTime": "2026-07-09 10:00:00"
}
```

### PortfolioDetailDTO

```json
{
  "id": 1,
  "title": "XX品牌年度画册",
  "category": "album",
  "coverImage": "https://cdn.example.com/portfolio/1/cover.webp",
  "coverImageThumb": "https://cdn.example.com/portfolio/1/thumb.webp",
  "coverImageMedium": "https://cdn.example.com/portfolio/1/medium.webp",
  "brief": "极简排版风格的企业年度画册设计",
  "description": "本作品为 XX 品牌年度画册设计...",
  "status": 1,
  "isFeatured": 1,
  "sort": 10,
  "publishTime": "2026-07-10 14:30:00",
  "images": [
    {
      "id": 1,
      "imageUrl": "https://cdn.example.com/portfolio/1/detail/1.webp",
      "imageThumb": "https://cdn.example.com/portfolio/1/detail/1_thumb.webp",
      "sort": 0
    }
  ],
  "creator": 1,
  "createTime": "2026-07-09 10:00:00",
  "updater": 1,
  "updateTime": "2026-07-10 14:30:00"
}
```
