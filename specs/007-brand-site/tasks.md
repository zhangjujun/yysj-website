# Tasks: FEAT-007 前台品牌页面

**Feature**: 前台品牌页面（FEAT-007）
**Plan**: [plan.md](./plan.md)
**Spec**: [spec.md](./spec.md)

## Overview

本任务为后台 API 实现，前台 Vue 页面不在本任务范围内。

**用户故事**：
- US1: 访客浏览首页Hero区 (P1)
- US2: 访客浏览合作伙伴 (P1)
- US3: 访客查看公司联系信息 (P1)
- US4: 访客浏览首页聚合数据 (P1)

**MVP Scope**: US4（首页聚合接口），其他 US 依赖同一套 API

---

## Phase 1: Setup

### 1.1 Create site module directory

- [X] T001 Create directory structure for `com.yysj.modules.site` module

**Files**:
```
backend/src/main/java/com/yysj/modules/site/
├── controller/
├── service/
│   └── impl/
└── vo/
```

---

## Phase 2: Foundational

### 2.1 SiteHomeVO

- [X] T002 [P] Create `SiteHomeVO` in `backend/src/main/java/com/yysj/modules/site/vo/SiteHomeVO.java`

### 2.2 SiteHomeService

- [X] T003 [P] Create `SiteHomeService` interface in `backend/src/main/java/com/yysj/modules/site/service/SiteHomeService.java`

---

## Phase 3: Core Implementation

### 3.1 SiteHomeServiceImpl

- [X] T004 [P] [US4] Create `SiteHomeServiceImpl` in `backend/src/main/java/com/yysj/modules/site/service/impl/SiteHomeServiceImpl.java`

**Implementation**: 聚合公司信息 + 精选作品 + 合作伙伴

### 3.2 SiteHomeController

- [X] T005 [P] [US4] Create `SiteHomeController` in `backend/src/main/java/com/yysj/modules/site/controller/SiteHomeController.java`

**Endpoint**: `GET /api/v1/site/home`

---

## Phase 4: Incremental Fixes

### 4.1 SiteCompanyVO intro field

- [X] T006 [P] [US3] Add `intro` field to `SiteCompanyVO` in `backend/src/main/java/com/yysj/modules/company/vo/SiteCompanyVO.java`

### 4.2 CompanyServiceImpl intro mapping

- [X] T007 [P] [US3] Modify `CompanyServiceImpl.getSiteCompanyInfo()` to populate `intro` field

**File**: `backend/src/main/java/com/yysj/modules/company/service/impl/CompanyServiceImpl.java`

### 4.3 PartnerServiceImpl LIMIT 20

- [X] T008 [P] [US2] Add `LIMIT 20` to `PartnerServiceImpl.listSitePartners()` in `backend/src/main/java/com/yysj/modules/partner/service/impl/PartnerServiceImpl.java`

---

## Phase 5: Verification

### 5.1 Build verification

- [X] T009 Build project with `mvn clean compile -DskipTests` and verify BUILD SUCCESS

### 5.2 API verification

- [X] T010 [US4] Verify `GET /api/v1/site/home` returns correct response structure
- [X] T011 [US3] Verify `GET /api/v1/site/company` includes `intro` field
- [X] T012 [US2] Verify `GET /api/v1/partners` returns maximum 20 records

---

## Dependencies

```
T001 (Setup)
  └─ T002 (SiteHomeVO)
  └─ T003 (SiteHomeService)
       └─ T004 (SiteHomeServiceImpl) ──→ T005 (SiteHomeController)
                                           T006 (SiteCompanyVO.intro) ──→ T007 (CompanyServiceImpl)
                                           T008 (PartnerServiceImpl)
                                                └─ T009 (Build)
                                                     └─ T010, T011, T012 (API Verification)
```

**Parallel execution**: T002, T003, T006, T007, T008 can run in parallel (different files)

---

## Independent Test Criteria

| User Story | Test Criteria |
|------------|---------------|
| US4 (首页聚合) | `GET /api/v1/site/home` 返回 heroImage/heroTitle/heroSubtitle + featuredWorks + partners |
| US3 (公司信息) | `GET /api/v1/site/company` 返回 companyName/intro/phone/email/address，不含 wechatQrcode |
| US2 (合作伙伴) | `GET /api/v1/partners` 返回最多20条，sort DESC，website 可为空 |

---

## Summary

- **Total tasks**: 12
- **Parallel opportunities**: 5 (T002, T003, T006, T007, T008)
- **MVP scope**: T001 → T005 (首页聚合 API)
