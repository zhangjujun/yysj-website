# Data Model: FEAT-009 前台页面导航菜单

## 概述

FEAT-009 为纯前端组件，无数据库变更。数据模型为前端 TypeScript 类型定义。

## 前端类型定义

### NavigationItem（导航菜单项）

**说明**: 单个导航菜单项

| 字段 | 类型 | 约束 | 说明 |
|------|------|------|------|
| label | string | 必填，≤10字符 | 菜单显示文本 |
| route | string | 必填，有效路由路径 | 路由路径 |
| icon | string | 选填 | 图标名称（可选） |

### NavigationMenuConfig（导航菜单配置）

**说明**: 导航菜单完整配置

| 字段 | 类型 | 约束 | 说明 |
|------|------|------|------|
| brandName | string | 必填，≤100字符 | 品牌名称 |
| items | NavigationItem[] | 必填，4-6项 | 菜单项列表 |

### NavBarState（导航栏状态）

**说明**: 导航栏运行时状态

| 字段 | 类型 | 说明 |
|------|------|------|
| isScrolled | boolean | 是否已滚动（触发背景变色） |
| isMobileMenuOpen | boolean | 移动端菜单是否展开 |
| currentRoute | string | 当前路由路径 |

## 路由配置

| 路由 | 页面 | 归属 Feature |
|------|------|--------------|
| / | 首页 | FEAT-010（待建） |
| /portfolio | 作品列表 | FEAT-006 |
| /partners | 合作伙伴 | FEAT-007 |
| /contact-us | 联系我们 | FEAT-008 |
