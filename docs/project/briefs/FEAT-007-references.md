# FEAT-007 前台品牌页面 — references

## 需求依据

- `docs/project/requirements.md`
  - REQ-001: 首页Hero区展示（全屏背景图+品牌标语+CTA按钮）
  - REQ-007: 合作伙伴展示（Logo等高栅格4列展示）
  - REQ-015: CMS公司信息管理（前台首页/Footer同步）
  - REQ-016: 移动端适配（375px宽度下无横向滚动）
  - REQ-018: 首屏性能（LCP≤2.0s）
- `docs/project/feature-breakdown.md`
  - FEAT-007 依赖 FEAT-001 + FEAT-003（合作伙伴数据）+ FEAT-005（公司信息数据）

## 架构依据

- `docs/project/architecture.md`
  - MOD-SITE: 前台首页、公司介绍、合作伙伴、联系留资相关接口（FEAT-007, FEAT-008）
  - MOD-COMPANY: 公司信息查询与更新（FEAT-005, FEAT-007）
- `docs/project/interface-design.md`
  - IF-EXT-003: 首页聚合数据（FEAT-007提供）
  - IF-EXT-006: 合作伙伴列表（FEAT-007提供）
  - IF-EXT-007: 公司信息（FEAT-007消费FEAT-005）

## 数据依据

- `docs/project/data-design.md`
  - ENT-003: Partner（合作伙伴）实体 — t_partner 表
  - ENT-004: CompanyInfo（公司信息）实体 — t_company_info 表
- FEAT-003 和 FEAT-005 的 data-model.md

## 测试依据

- `docs/project/test-plan.md`
  - AC-01: Hero展示（背景图+标题+副标题+CTA按钮）
  - AC-08: Logo栅格（等高4列）
  - AC-10: 移动端无横向滚动
  - AC-11: 懒加载
  - AC-12: LCP性能
  - TC-001: 首页Hero区全屏展示
  - TC-008: 合作伙伴页Logo等高栅格4列展示

## Feature 依赖

- **Upstream（本 feature 依赖）**：
  - FEAT-001（数据库骨架，t_partner/t_company_info 表已建）
  - FEAT-003（合作伙伴CMS，Partner数据）
  - FEAT-005（公司信息CMS，CompanyInfo数据）
- **Downstream（谁依赖本 feature）**：
  - FEAT-007 是叶子 feature（前台展示，无下游依赖）
