# FEAT-004 留言管理 CMS — references

## 需求依据

- **docs/all-requirement.md §10.3**：CMS 留言管理接口（列表/标记已读/删除），CRUD 操作说明
- **docs/all-requirement.md §11.3**：留言管理 CMS 功能说明（列表、标记已读、删除）
- **docs/all-requirement.md §12.2**：CMS 校验规则（留言 name/email/描述长度校验）
- **docs/all-requirement.md §13**：验收标准 AC-19（留言列表→标记已读→删除）

## 架构依据

- **docs/project/feature-breakdown.md**：FEAT-004 依赖 FEAT-001，留言管理属于批次1 CMS 模块之一

## 数据依据

- **docs/project/data-design.md §ENT-005**：ContactMessage 实体定义（name/email/message/isRead/createTime）
- **docs/project/data-design.md 索引设计**：idx_message_is_read（is_read, create_time）覆盖列表筛选+排序
- **docs/project/data-design.md 数据约束**：ContactMessage 频率限制在应用层（FEAT-001 已有前端校验），逻辑删除保留6个月
- **docs/project/interface-design.md IF-EXT-010/011**：前台提交留言接口（POST /api/v1/contact）、CMS 留言接口（GET /api/v1/cms/messages 等）

## 测试依据

- **docs/project/test-plan.md**：FEAT-004 对应测试场景（TBD）

## Feature 依赖

- **前置依赖**：FEAT-001（已完成）—— t_contact_message 表已建，JWT 鉴权已实现
- **下游依赖**：FEAT-008（联系留资与后台）—— FEAT-008 依赖 FEAT-004 的前台留言提交接口
