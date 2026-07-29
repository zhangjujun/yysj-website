# 项目进度

## 项目快照
- 一句话：品牌官网 CMS + 前台展示系统（Spring Boot 3 + Vue 3）
- 当前里程碑：批次1 CMS 模块（FEAT-002~005）

## feature 列表
- FEAT-001 数据库建模与基础架构骨架 — 已完成
- FEAT-002 作品管理 CMS — 已完成
- FEAT-003 合作伙伴管理 CMS — 已完成
- FEAT-004 留言管理 CMS — 已完成
- FEAT-005 公司信息管理 CMS — 已完成
- FEAT-006 前台作品展示 — 待启动
- FEAT-007 前台品牌页面 — 待启动
- FEAT-008 联系留资与后台 — 待启动

## 当前进度
- 焦点 feature：批次1 CMS 模块（FEAT-002~005 已全部完成）
- 做到哪一步：FEAT-005 implement 完成
- 最新提交：b663348
- 测试情况：mvn compile 通过；FEAT-004/005 为纯后台 API，暂无单元测试

## 下一步
- 批次1 CMS 模块（FEAT-002~005）全部完成
- 批次2（FEAT-006~008）待启动：前台展示模块
- 可选：补充 FEAT-004/005 的单元测试

## 阻塞
- 无

## 决策日志
- 2026-07-29 FEAT-004 实现于现有 contact 模块而非独立 message 模块——复用 FEAT-001 已创建的 ContactMessage Entity 和 ContactMessageDao，减少重复代码
- 2026-07-29 FEAT-004 标记已读仅支持单条操作（不支持批量），删除无需详情页——Clarify 决议
- 2026-07-29 FEAT-004 分页默认值：每页 10 条，最大不超过 100 条——Clarify 决议
