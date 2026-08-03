# Data Model: 作品列表页

## 前后端数据模型

### 前端 TypeScript 类型

**PortfolioCardVO**（已在 `web/src/api/work-detail.ts` 定义，供复用）：

```typescript
interface PortfolioCardVO {
  id: number
  title: string
  category: string        // 'album' | 'rollup'
  categoryLabel: string   // '画册设计' | '易拉宝设计'
  coverThumb: string      // 缩略图 URL (400×300)
  brief?: string          // 简介，≤200字符
}
```

**PageData**（列表分页）：

```typescript
interface PageData<T> {
  list: T[]
  total: number       // 总记录数
  pageNum: number     // 当前页码
  pageSize: number    // 每页条数
  hasMore: boolean    // 是否有更多（前端计算: pageNum * pageSize < total）
}
```

### 分类枚举

| 枚举值 | categoryLabel | 说明 |
|--------|--------------|------|
| `''` | 全部 | 不传 category 参数 |
| `'album'` | 画册设计 | 画册设计分类 |
| `'rollup'` | 易拉宝设计 | 易拉宝设计分类 |

### 请求参数模型

```typescript
interface WorksListParams {
  category?: '' | 'album' | 'rollup'
  pageNum: number   // 默认 1
  pageSize: number  // 默认 12，上限 24
}
```

## 组件状态

### WorksView 状态机

```
INIT → LOADING → SUCCESS → (SCROLL_TO_LOAD_MORE → LOADING_MORE → SUCCESS) / (NOMORE)
     → ERROR
```

| 状态 | 说明 |
|------|------|
| INIT | 初始状态，显示骨架屏 |
| LOADING | 首次加载中，显示骨架屏 |
| SUCCESS | 加载成功，显示作品网格 |
| LOADING_MORE | 加载更多中，底部显示加载中指示器 |
| NOMORE | 已加载全部，显示「没有更多作品了」 |
| ERROR | 加载失败，显示错误提示+重试按钮 |

### WorksTabs 状态

| 值 | Tab 显示 |
|----|---------|
| `''` | 全部（选中） |
| `'album'` | 画册设计（选中） |
| `'rollup'` | 易拉宝设计（选中） |
