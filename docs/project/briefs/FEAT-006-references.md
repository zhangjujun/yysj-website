# FEAT-006 前台作品展示 — references

## 需求依据

- `docs/project/requirements.md`
  - REQ-002: 首页精选作品九宫格
  - REQ-003: 作品列表分类过滤
  - REQ-004: 作品列表无限滚动
  - REQ-005: 作品详情页展示
  - REQ-006: 同分类推荐
  - REQ-017: 图片懒加载
  - REQ-018: 首屏性能（LCP≤2.0s）
- `docs/project/feature-breakdown.md`
  - FEAT-006 依赖 FEAT-001

## 架构依据

- `docs/project/architecture.md` — 前台前端模块结构、useView Hook
- `docs/project/interface-design.md`
  - IF-EXT-004: 作品列表（分页+分类过滤）
  - IF-EXT-005: 作品详情
  - IF-EXT-003: 首页聚合数据（FEAT-007提供，FEAT-006消费）

## 数据依据

- `docs/project/data-design.md`
  - ENT-001: Portfolio（作品）实体
  - ENT-002: PortfolioImage（作品图片）实体
- `backend/src/main/resources/db/migration/V1__init_schema.sql`
  - t_portfolio 表结构
  - t_portfolio_image 表结构

## 测试依据

- `docs/project/test-plan.md`
  - AC-02: 九宫格动画
  - AC-03: 分类Tab
  - AC-04: 无限滚动
  - AC-05: Hover遮罩
  - AC-06: 详情页
  - AC-07: 同分类推荐
  - AC-10: 移动端无横向滚动
  - AC-11: 懒加载
  - AC-12: LCP性能

## Feature 依赖

- **Upstream（本 feature 依赖）**：FEAT-001（数据库骨架，t_portfolio/t_portfolio_image 表已建，JWT 鉴权已实现）
- **Downstream（谁依赖本 feature）**：无（FEAT-006 是叶子 feature）
