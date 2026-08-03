# Data Model: FEAT-011 作品详情页

## 概述

FEAT-011 为纯前端页面开发，数据来自已有后端 API（FEAT-006 已实现）。本文档定义前端 TypeScript 类型，与后端 API 响应体对应。

## 前端类型定义

### WorkDetailVO（作品详情）

**说明**: `/api/v1/site/portfolio/{id}` 接口返回的作品详情数据

| 字段 | 类型 | 约束 | 说明 |
|------|------|------|------|
| id | number | 必填 | 作品 ID |
| title | string | 必填，≤100字符 | 作品名称 |
| category | string | 必填，`album`/`rollup` | 作品分类 |
| categoryLabel | string | 必填 | 分类显示文本（如"画册设计"） |
| coverImage | string | 必填，有效 URL | 封面图 URL |
| coverImageMedium | string | 可选，有效 URL | 封面中图 URL（800×600） |
| brief | string | 可选，≤200字符 | 作品简介 |
| description | string | 可选 | 设计说明（长文本） |
| publishTime | string | 必填 | 发布时间（格式：YYYY-MM-DD） |
| viewCount | number | 必填 | 浏览次数 |
| images | WorkImageVO[] | 必填 | 详情图组列表 |

### WorkImageVO（作品图片）

**说明**: 作品详情页图组中的单张图片

| 字段 | 类型 | 约束 | 说明 |
|------|------|------|------|
| id | number | 必填 | 图片 ID |
| portfolioId | number | 必填 | 关联作品 ID |
| imageUrl | string | 必填，有效 URL | 图片 URL（原图） |
| imageThumb | string | 必填，有效 URL | 缩略图 URL |
| sort | number | 必填 | 排序序号 |

### WorkRelatedVO（推荐作品）

**说明**: `/api/v1/site/portfolio/{id}/related` 接口返回的同分类推荐作品

| 字段 | 类型 | 约束 | 说明 |
|------|------|------|------|
| id | number | 必填 | 作品 ID |
| title | string | 必填，≤100字符 | 作品名称 |
| category | string | 必填，`album`/`rollup` | 作品分类 |
| categoryLabel | string | 必填 | 分类显示文本 |
| coverThumb | string | 必填，有效 URL | 封面缩略图 URL |
| brief | string | 可选，≤200字符 | 作品简介 |

## API 接口契约

### GET /api/v1/site/portfolio/{id}

**请求**: 无参数，id 通过路径参数传递

**响应**:

```json
{
  "code": 0,
  "msg": "success",
  "data": {
    "id": 1,
    "title": "XX品牌年度画册",
    "category": "album",
    "categoryLabel": "画册设计",
    "coverImage": "https://cdn.example.com/portfolio/1/cover.webp",
    "coverImageMedium": "https://cdn.example.com/portfolio/1/cover-medium.webp",
    "brief": "极简排版风格的企业年度画册设计",
    "description": "本画册采用极简主义设计语言...",
    "publishTime": "2026-03-15",
    "viewCount": 128,
    "images": [
      {
        "id": 1,
        "portfolioId": 1,
        "imageUrl": "https://cdn.example.com/portfolio/1/1.webp",
        "imageThumb": "https://cdn.example.com/portfolio/1/1-thumb.webp",
        "sort": 1
      }
    ]
  }
}
```

**错误响应**（作品不存在或未发布）：

```json
{
  "code": 404,
  "msg": "作品不存在或已下架",
  "data": null
}
```

### GET /api/v1/site/portfolio/{id}/related

**请求**: 无参数，id 通过路径参数传递

**响应**:

```json
{
  "code": 0,
  "msg": "success",
  "data": [
    {
      "id": 2,
      "title": "YY品牌宣传册",
      "category": "album",
      "categoryLabel": "画册设计",
      "coverThumb": "https://cdn.example.com/portfolio/2/thumb.webp",
      "brief": "现代风格品牌宣传册设计"
    }
  ]
}
```

## 前端状态管理

### WorkDetailState（作品详情页状态）

| 字段 | 类型 | 说明 |
|------|------|------|
| detailData | WorkDetailVO \| null | 作品详情数据 |
| relatedWorks | WorkRelatedVO[] | 同分类推荐列表 |
| loading | boolean | 数据加载中 |
| error | string \| null | 错误信息 |
| currentWorkId | number \| null | 当前作品 ID |

## 路由配置

| 路由 | 页面组件 | 归属 Feature |
|------|----------|--------------|
| /works/:id | WorkDetailView.vue | FEAT-011 |
| /works | 作品列表页 | FEAT-006 |
| / | 首页 | FEAT-010 |
