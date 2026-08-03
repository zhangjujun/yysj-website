# 项目进度

## 项目快照
- 一句话：品牌官网 CMS + 前台展示系统（Spring Boot 3 + Vue 3）
- 当前里程碑：FEAT-013 作品列表页完成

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

## 当前进度
- 焦点 feature：FEAT-013 作品列表页完成
- 做到哪一步：T001-T015 完成，vite build SUCCESS；T016-T024 手动验证待执行
- 最新提交：c76d594 feat(FEAT-013): 完成作品列表页
- 测试情况：vite build SUCCESS (17.14s)

## 下一步
- 手动验证作品列表页（浏览器 DevTools）：
  - T016: 验证 /works 页面加载（3 列网格）
  - T017: 验证 Tab 切换过滤 + URL ?category= 同步
  - T018: 验证无限滚动加载更多作品
  - T019: 验证骨架屏首次加载
  - T020: 验证空状态（空分类显示）
  - T021: 验证错误 + 重试按钮
  - T022: 验证 WorksCard hover 动画（scale + overlay）
  - T023: 验证响应式布局（DevTools）
  - T024: 验证页面 title 和 meta 标签
- 可选：合并 FEAT-013 到 main 分支
- 待启动：FEAT-014 合作伙伴页 / FEAT-015 公司介绍页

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
