# Implementation Plan: 联系留资与前台

**Branch**: `002-portfolio-cms-management` | **Date**: 2026-08-03 | **Spec**: [spec.md](./spec.md)

**Input**: Feature specification from `/specs/008-contact-site/spec.md`

## Summary

FEAT-008 为品牌官网前台提供"联系我们"页面。**关键发现**：后台 API（`POST /api/v1/contact`）已在 FEAT-004 中实现，无需重复开发。但 `web/` 前端目录**不存在**，需先搭建前端项目基础架构。

**本次实现内容**：
1. 搭建前端项目基础（Vue 3 + Vite + Element Plus）
2. 创建"联系我们"页面组件

## Technical Context

**Language/Version**: JavaScript/TypeScript, Vue 3, Vite

**Primary Dependencies**: Vue 3 (Composition API + `<script setup>`), Element Plus, Pinia, Vue Router, Axios

**Backend Dependencies**: Spring Boot 3.3.9, MyBatis-Plus 3.5.7

**Storage**: MySQL (`t_contact_message` 表，FEAT-001 已创建)

**Testing**: Vitest (前端)

**Target Platform**: Linux server

**Performance Goals**: 表单提交响应 < 1s；前端校验 < 100ms

**Constraints**: 前台页面无需认证；邮件通知（Q-03）暂不实现

## Constitution Check

*GATE: Must pass before Phase 0 research.*

| Gate | Status | Notes |
|------|--------|-------|
| 契约优于实现 | ✅ PASS | 后端 API 契约已在 FEAT-004 定义，前端仅消费 |
| 边界先于功能 | ✅ PASS | 前端仅调用已有 API，不越界 |
| 简单性原则 | ✅ PASS | 复用现有 ContactController，复用 useView 模式 |
| TDD | ⚠️ DEFER | 前端基础架构搭建后补充 |
| 禁止 SELECT * | N/A | 后端 API 已有 |
| SQL 参数化 | N/A | 后端 API 已有 |
| 微服务边界 | ✅ PASS | 前端独立项目，不跨服务边界 |

## Project Structure

### Documentation (this feature)

```
specs/008-contact-site/
├── plan.md              # 本文件
├── spec.md              # Feature 规格（已完成）
├── checklists/          # 质量检查清单
├── data-model.md        # Phase 1: 数据模型（ContactMessage）
└── contracts/          # Phase 1: 接口契约
    └── contact-api.md
```

### Source Code (前端)

```
web/                          # [新建] 前端项目根目录
├── src/
│   ├── api/
│   │   └── contact.ts       # [新建] 联系表单 API 调用
│   ├── views/
│   │   └── contact-us/      # [新建] 联系我们页面
│   │       └── ContactUs.vue
│   ├── router/
│   │   └── index.ts         # [修改] 添加 /contact-us 路由
│   └── main.ts
├── package.json
├── vite.config.ts
└── tsconfig.json
```

**Structure Decision**: 创建独立前端项目 `web/`，遵循 Vue 3 + Vite + Element Plus 技术栈（宪法规定）。

## Complexity Tracking

> **前端基础架构缺失** — `web/` 目录不存在，需要搭建完整前端项目。这是 FEAT-008 实施的前置条件，也是整个批次2前台开发的基础设施。

## Phase 1: Design & Contracts

### 1.1 Data Model

实体已在 FEAT-001 创建，本次无需变更。

**ContactMessage（联系留言）** — `t_contact_message` 表（FEAT-001）：

| 字段 | 类型 | 说明 |
|------|------|------|
| id | bigint | 主键 |
| name | varchar(50) | 联系人姓名 |
| email | varchar(50) | 联系邮箱 |
| message | varchar(2000) | 需求描述 |
| is_read | tinyint(1) | 已读状态：0-未读，1-已读 |
| del_flag | tinyint(1) | 逻辑删除 |
| create_time | datetime | 创建时间 |

### 1.2 Interface Contracts

#### 1. `POST /api/v1/contact`（已存在，FEAT-004）

**用途**: 提交联系留言

**请求**:
```json
{
  "name": "张三",
  "email": "zhangsan@example.com",
  "message": "我想要咨询品牌设计服务..."
}
```

**响应**:
```json
{
  "code": 0,
  "msg": "success",
  "data": null
}
```

**错误码**:
| code | 说明 |
|------|------|
| 0 | 成功 |
| 429 | 频率超限（60秒内第4次提交） |
| 400 | 参数校验失败 |

## Phase 2: Task Breakdown

> 由 `/tc-tasks` 命令生成详细任务列表。

## Dependency Analysis

| 依赖项 | 状态 | 说明 |
|--------|------|------|
| t_contact_message 表 | ✅ 已创建 | FEAT-001 |
| ContactController | ✅ 已存在 | FEAT-004 |
| ContactService | ✅ 已存在 | FEAT-004 |
| ContactRequest DTO | ✅ 已存在 | FEAT-004 |
| web/ 前端项目 | ❌ 不存在 | **需新建** |

## Decision Log

| 日期 | 决策 | 理由 |
|------|------|------|
| 2026-08-03 | 前端 `web/` 目录不存在，需先搭建 Vue 3 项目 | 宪法规定 Vue 3 + Vite + Element Plus 技术栈 |
| 2026-08-03 | FEAT-008 后端 API 已在 FEAT-004 实现，无需重复开发 | ContactController.submitMessage() 已完整实现 |
