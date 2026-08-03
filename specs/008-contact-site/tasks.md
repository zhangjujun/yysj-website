# Tasks: FEAT-008 联系留资与前台

**Feature**: 联系留资与前台（FEAT-008）
**Plan**: [plan.md](./plan.md)
**Spec**: [spec.md](./spec.md)

## Overview

FEAT-008 后台 API 已在 FEAT-004 实现，本次仅实现前台页面。
关键前置：`web/` 前端项目不存在，需从零搭建。

**用户故事**：
- US1: 访客提交联系留言 (P1)
- US2: 访客查看公司联系信息 (P2)

**MVP Scope**: US1（联系表单页面）

---

## Phase 1: Setup

### 1.1 Frontend Project Init

- [X] T001 Initialize Vue 3 + Vite + TypeScript project in `web/`

**Files**: `web/package.json`, `web/vite.config.ts`, `web/tsconfig.json`, `web/index.html`

- [X] T002 [P] Install dependencies: Vue 3, Element Plus, Pinia, Vue Router, Axios

---

## Phase 2: Foundational

### 2.1 Project Structure

- [X] T003 [P] Create base directory structure for `web/src/`

**Files**:
```
web/src/
├── api/
├── views/
│   └── contact-us/
├── router/
├── utils/
├── components/
```

- [X] T004 [P] Configure router in `web/src/router/index.ts`

- [X] T005 [P] Configure Axios HTTP client in `web/src/utils/http.ts`

---

## Phase 3: Core Implementation

### 3.1 Contact API

- [X] T006 [P] [US1] Create contact API module in `web/src/api/contact.ts`

### 3.2 ContactUs Page

- [X] T007 [P] [US1] Create `ContactUs.vue` page component in `web/src/views/contact-us/ContactUs.vue`

**Features**: 表单（姓名+邮箱+留言）、前端校验、提交成功提示、频率限制错误提示

- [X] T008 [US1] Add route for `/contact-us` in `web/src/router/index.ts`

---

## Phase 4: Incremental (US2)

### 4.1 Company Info (Optional Display)

- [X] T009 [P] [US2] Optionally call `GET /api/v1/site/company` to display company contact info

---

## Phase 5: Verification

### 5.1 Build verification

- [X] T010 Build project with `npm run build` and verify BUILD SUCCESS

### 5.2 Page verification

- [X] T011 [US1] Verify contact form page loads and validates input
- [X] T012 [US1] Verify successful submission shows success message

---

## Dependencies

```
T001 (Project Init)
  └─ T002 (Install deps)
       └─ T003 (Dir structure)
            ├─ T004 (Router)
            ├─ T005 (HTTP client)
            └─ T006 (Contact API)
                 ├─ T007 (ContactUs page)
                 └─ T009 (Company info)
                      ├─ T008 (Route)
                      └─ T010, T011, T012 (Verification)
```

**Parallel execution**: T002, T003, T004, T005, T006, T007, T009 can run in parallel

---

## Independent Test Criteria

| User Story | Test Criteria |
|------------|---------------|
| US1 (提交留言) | 页面加载、表单校验、提交成功提示、429 频率限制提示 |
| US2 (公司信息) | 可选展示公司名称+电话+邮箱+地址 |

---

## Summary

- **Total tasks**: 12
- **Parallel opportunities**: 6 (T002, T003, T004, T005, T006, T007, T009)
- **MVP scope**: T001 → T008 (联系表单页面)
