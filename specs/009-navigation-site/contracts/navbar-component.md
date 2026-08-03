# Interface Contracts: FEAT-009 前台页面导航菜单

## 1. NavBar 组件接口

**接口ID**: IF-FEAT-009-NAV

**用途**: 全局导航栏组件，供所有页面使用

### Props

| 属性 | 类型 | 必填 | 默认值 | 说明 |
|------|------|------|--------|------|
| brandName | string | 是 | — | 品牌名称 |
| menuItems | NavigationItem[] | 是 | — | 菜单项列表 |

### NavigationItem 类型

```typescript
interface NavigationItem {
  label: string      // 显示文本，如 "作品"
  route: string      // 路由路径，如 "/portfolio"
  icon?: string      // 图标名称（可选）
}
```

### CSS 样式类

| 类名 | 说明 |
|------|------|
| `.nav-bar` | 导航栏根容器 |
| `.nav-bar--scrolled` | 滚动后状态（背景变色+阴影） |
| `.nav-bar__brand` | 品牌区域 |
| `.nav-bar__menu` | 菜单区域（桌面端） |
| `.nav-bar__item` | 菜单项 |
| `.nav-bar__item--active` | 当前激活菜单项 |
| `.nav-bar__hamburger` | 汉堡菜单按钮 |
| `.nav-bar__drawer` | 移动端抽屉菜单 |

### 行为规范

1. **固定定位**: 导航栏 `position: fixed; top: 0; z-index: 1000`
2. **滚动变色**: 滚动超过 100px 时添加 `.nav-bar--scrolled` 类
3. **路由高亮**: 使用 `router-link-active` 类标记当前页面
4. **响应式断点**: 768px，桌面端显示完整菜单，移动端显示汉堡图标
5. **汉堡菜单**: 点击展开 Element Plus Drawer

## 2. 无新增后端 API

FEAT-009 为纯前端组件，复用已有 API：
- 品牌名称: `GET /api/v1/site/company` (FEAT-005/007)
- 页面路由: `/portfolio`, `/partners`, `/contact-us` (FEAT-006/007/008)
