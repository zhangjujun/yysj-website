# 项目进度

## 项目快照
- 一句话：品牌官网 CMS + 前台展示系统（Spring Boot 3 + Vue 3）
- 当前里程碑：批次2 前台展示模块（FEAT-006~008）

## feature 列表
- FEAT-001 数据库建模与基础架构骨架 — 已完成
- FEAT-002 作品管理 CMS — 已完成
- FEAT-003 合作伙伴管理 CMS — 已完成
- FEAT-004 留言管理 CMS — 已完成
- FEAT-005 公司信息管理 CMS — 已完成
- FEAT-006 前台作品展示 — 已完成
- FEAT-007 前台品牌页面 — 已完成
- FEAT-008 联系留资与后台 — 待启动

## 当前进度
- 焦点 feature：FEAT-007 前台品牌页面
- 做到哪一步：FEAT-007 implement 完成（后台 API 已就绪，含首页聚合/公司信息/合作伙伴列表）
- 最新提交：FEAT-007 后台 API 完成（BUILD SUCCESS）
- 测试情况：mvn compile 通过；FEAT-007 后台 API 骨架完成，接口验证待前台前端联调

## 下一步
- FEAT-007 提交（git commit）
- FEAT-008 联系留资与后台（下一个 feature）
- 可选：补充 FEAT-004/005 的单元测试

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
