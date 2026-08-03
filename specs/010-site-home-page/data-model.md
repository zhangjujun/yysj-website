# Data Model: FEAT-010 首页开发

## 概述

FEAT-010 为纯前端页面开发，数据来自已有后端 API `GET /api/v1/site/home`（FEAT-007 已实现）。本文档定义前端 TypeScript 类型，与后端 API 响应体对应。

## 前端类型定义

### SiteHomeVO（首页聚合数据）

**说明**: `/api/v1/site/home` 接口返回的完整首页数据

| 字段 | 类型 | 约束 | 说明 |
|------|------|------|------|
| hero | HeroVO | 必填 | Hero 区域配置 |
| featuredWorks | FeaturedWorkVO[] | 必填 | 精选作品列表（最多6条） |
| partners | PartnerVO[] | 必填 | 合作伙伴 Logo 列表 |

### HeroVO（Hero 区域配置）

**说明**: 首页 Hero 区域展示内容

| 字段 | 类型 | 约束 | 说明 |
|------|------|------|------|
| title | string | 必填，≤100字符 | 主标语 |
| subtitle | string | 必填，≤100字符 | 副标语 |
| image | string | 必填，有效 URL | Hero 背景图 URL |

### FeaturedWorkVO（精选作品）

**说明**: 首页精选作品展示项

| 字段 | 类型 | 约束 | 说明 |
|------|------|------|------|
| id | number | 必填 | 作品 ID |
| title | string | 必填，≤100字符 | 作品名称 |
| category | string | 必填，`album`/`rollup` | 作品分类 |
| categoryLabel | string | 必填 | 分类显示文本（如"画册设计"） |
| coverThumb | string | 必填，有效 URL | 封面缩略图 URL（400×300） |
| coverMedium | string | 必填，有效 URL | 封面中图 URL（800×600） |
| brief | string | 可选，≤500字符 | 作品简介（Hover 显示） |

### PartnerVO（合作伙伴）

**说明**: 首页合作伙伴 Logo 展示项

| 字段 | 类型 | 约束 | 说明 |
|------|------|------|------|
| id | number | 必填 | 合作伙伴 ID |
| name | string | 必填，≤100字符 | 合作伙伴名称 |
| logoUrl | string | 必填，有效 URL | Logo 图片 URL |
| website | string | 可选，有效 URL | 官网链接（点击跳转） |

## API 接口契约

### GET /api/v1/site/home

**请求**: 无参数

**响应**:

```json
{
  "code": 0,
  "msg": "success",
  "data": {
    "hero": {
      "title": "以设计驱动品牌价值",
      "subtitle": "Brand by Design",
      "image": "https://cdn.example.com/hero/banner.webp"
    },
    "featuredWorks": [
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
    "partners": [
      {
        "id": 1,
        "name": "客户A",
        "logoUrl": "https://cdn.example.com/partners/1.webp",
        "website": "https://www.example.com"
      }
    ]
  }
}
```

## 前端状态管理

### HomeState（首页状态）

| 字段 | 类型 | 说明 |
|------|------|------|
| homeData | SiteHomeVO \| null | 首页聚合数据 |
| loading | boolean | 数据加载中 |
| error | string \| null | 错误信息 |
| currentRoute | string | 当前路由路径 |

## 路由配置

| 路由 | 页面组件 | 归属 Feature |
|------|----------|--------------|
| / | HomeView.vue | FEAT-010 |
| /works | HomeView.vue（复用 FEAT-006） | FEAT-006 |
| /works/:id | 作品详情页 | FEAT-012 |
| /partners | 合作伙伴页 | FEAT-007 |
| /contact | 联系我们页 | FEAT-008 |
