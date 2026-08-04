# 项目进度

## 项目快照
- 一句话：品牌官网 CMS + 前台展示系统（Spring Boot 3 + Vue 3）
- 当前里程碑：FEAT-016 团队成员管理（CMS）完成

## feature 列表
- FEAT-001 数据库建模与基础架构骨架 — 已完成
- FEAT-002 作品管理 CMS — 已完成
- FEAT-003 合作伙伴管理 CMS — 已完成
- FEAT-004 留言管理 CMS — 已完成
- FEAT-005 公司信息管理 CMS — 已完成
- FEAT-006 前台作品展示 — 已完成
- FEAT-007 前台品牌页面 — 已完成
- FEAT-008 联系留资与前台 — 已完成
- FEAT-009 前台页面导航菜单 — 已完成
- FEAT-010 首页开发 — 已完成
- FEAT-011 作品详情页 — 已完成
- FEAT-012 SEO 优化 — 已完成
- FEAT-013 作品列表页 — 已完成
- FEAT-014 合作伙伴页 — 已完成
- FEAT-015 公司介绍页 — 已完成
- FEAT-016 团队成员管理（CMS）— 已完成

## 当前进度
- 焦点 feature：FEAT-016 团队成员管理（CMS）完成
- 做到哪一步：T001-T022 全部完成；backend mvn compile SUCCESS；frontend pre-existing TS错误（NavBar props）待修
- 最新提交：（待提交）
- 测试情况：mvn compile SUCCESS (12.77s)；vue-tsc 有 pre-existing errors（NavBar props 缺失）

## 下一步
- 手动验证（浏览器 DevTools）：
  - 团队成员 CMS: /cms/team-member 页面加载、分页、搜索、新增、编辑、删除
  - 前台 About 页: /about 页面展示团队成员卡片（API 集成）
  - API: GET /api/v1/site/team-members 返回成员列表
- 待处理：FEAT-016 提交 git；修复 pre-existing NavBar TypeScript 错误

## 阻塞
- 无

## 阻塞
- 无

## 决策日志
- 2026-08-03 FEAT-007 创建 `com.yysj.modules.site` 模块承载首页聚合——遵循现有 SiteXxxController 模式，职责清晰
- 2026-08-03 FEAT-007 聚合接口直接调用同模块 Service，不走 HTTP 代理——减少网络开销，简化部署架构
- 2026-08-03 FEAT-006 前台作品接口大部分已在 FEAT-002 实现（sitePage/siteDetail）——本次为增量修复，新增 featured-works 端点 + 修复 relatedWorks 查询条件 + 补齐 VO 字段 + view_count 异步更新
- 2026-08-03 FEAT-006 接口路径保持现有 `/api/v1/*` 不变（不调整为 `/api/v1/site/*`），避免前端适配成本
- 2026-07-29 FEAT-004 实现于现有 contact 模块而非独立 message 模块——复用 FEAT-001 已创建的 ContactMessage Entity 和 ContactMessageDao，减少重复代码
- 2026-07-29 FEAT-004 标记已读仅支持单条操作（不支持批量），删除无需详情页——Clarify 决议
- 2026-07-29 FEAT-004 分页默认值：每页 10 条，最大不超过 100 条——Clarify 决议
