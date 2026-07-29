# Tasks: 作品管理 CMS (FEAT-002)

**Input**: Design documents from `/specs/002-portfolio-cms-management/`

**Prerequisites**: plan.md (required), spec.md (required for user stories), data-model.md, contracts/cms-portfolio-api.md, contracts/site-portfolio-api.md, quickstart.md

---

## Format: `[ID] [P?] [Story?] Description`

- **[P]**: Can run in parallel (different files, no dependencies)
- **[Story]**: Which user story this task belongs to (e.g., US1, US2...)
- Include exact file paths in descriptions

---

## Phase 1: 数据库迁移与基础文件准备

**Purpose**: 补充 FEAT-001 骨架中缺失的文件，建立可执行的基础

- [X] T001 创建 `backend/src/main/resources/db/migration/V2__add_portfolio_indexes.sql`，内容：idx_portfolio_category_status(category,status,is_deleted)、idx_portfolio_featured(is_featured,status,sort)、idx_portfolio_publish_time(publish_time)、idx_image_portfolio_id(portfolio_id,sort)
- [X] T002 创建 `backend/src/main/java/com/yysj/modules/portfolio/entity/PortfolioImage.java`，继承 BaseEntity，包含：id(BIGINT,@TableId)、portfolioId、imageUrl、imageThumb、sort(Integer,默认0)、createTime；实现 toString/hashCode/equals，字段名使用 MyBatis-Plus 注解映射
- [X] T003 创建 `backend/src/main/java/com/yysj/modules/portfolio/dao/PortfolioImageDao.java`，继承 BaseMapper\<PortfolioImage\>，包含：selectByPortfolioId(Long portfolioId)按sort正序查询、deleteByPortfolioId(Long portfolioId)物理删除
- [X] T004 创建 `backend/src/main/resources/mapper/portfolio/PortfolioImageDao.xml`，namespace=com.yysj.modules.portfolio.dao.PortfolioImageDao，selectByPortfolioId 查询 image_url,image_thumb,sort；deleteByPortfolioId 物理删除；禁止 SELECT *，使用 resultMap
- [X] T005 创建 `backend/src/main/java/com/yysj/modules/portfolio/enums/PortfolioStatus.java`，枚举： DRAFT(0,"草稿")、PUBLISHED(1,"已发布")；提供 canPublish()、canOffline() 方法
- [X] T006 创建 `backend/src/main/java/com/yysj/modules/portfolio/constant/PortfolioErrorCode.java`，错误码常量： PORTFOLIO_TITLE_DUPLICATED=20001("作品名称已存在")、PORTFOLIO_NOT_FOUND=40401("作品不存在")、COVER_IMAGE_REQUIRED=40001("请上传封面图")；实现 ErrorCode 接口

---

## Phase 2: 作品 Service 层核心业务逻辑

**Purpose**: 实现 Portfolio 核心业务逻辑，供 Controller 调用

- [X] T007 创建 `backend/src/main/java/com/yysj/modules/portfolio/dto/PortfolioCreateDTO.java`，字段：title(String,@NotBlank,@Size(min=2,max=100))、category(String,@NotBlank)、coverImage(String)、brief(String,@Size(max=200))、description(String)、sort(Integer,默认0)、status(Integer,默认0)；添加 JSR303 校验注解，发布时 coverImage 必填在前端/后端双重校验
- [X] T008 创建 `backend/src/main/java/com/yysj/modules/portfolio/dto/PortfolioUpdateDTO.java`，字段同 PortfolioCreateDTO，title/brief 同校验规则；用于 PUT 全量更新
- [X] T009 创建 `backend/src/main/java/com/yysj/modules/portfolio/vo/CmsPortfolioDetailVO.java`，包含所有 Portfolio 字段 + images(List\<PortfolioImageVO\>) + creator/updater/createTime/updateTime；images 按 sort 正序
- [X] T010 创建 `backend/src/main/java/com/yysj/modules/portfolio/vo/PortfolioListItemVO.java`（CMS 列表卡片），包含：id、title、category、categoryLabel、coverThumb、status、statusLabel、isFeatured、sort、publishTime、createTime
- [X] T011 创建 `backend/src/main/java/com/yysj/modules/portfolio/service/PortfolioImageService.java` 接口，方法：saveImage(Long portfolioId, String imageUrl)、deleteImage(Long imageId)、updateImageSort(List\<Long\> imageIds)、listByPortfolioId(Long portfolioId)
- [X] T012 创建 `backend/src/main/java/com/yysj/modules/portfolio/service/impl/PortfolioImageServiceImpl.java`，实现 PortfolioImageService：saveImage 插入记录后提交 ImageProcessingTask；deleteImage 物理删除并删除 COS 文件；updateImageSort 按 imageIds 数组顺序更新 sort 值（0,1,2...）
- [X] T013 创建 `backend/src/main/java/com/yysj/modules/portfolio/service/PortfolioService.java` 接口，方法：create(PortfolioCreateDTO, Long creatorId)、update(Long id, PortfolioUpdateDTO)、delete(Long id)、updateStatus(Long id, Integer status, Long operatorId)、updateFeatured(Long id, Integer isFeatured)、updateSort(Long id, Integer sort)、detail(Long id)、page(Integer pageNum, Integer pageSize, String category, Integer status, String keyword)
- [X] T014 [US1] 实现 `PortfolioServiceImpl.java`，逻辑：
  - create: title 唯一性校验（selectCount + equals + id!=null），设置 creator=creatorId, status=0, createTime=now；调用 portfolioDao.insert
  - update: id 存在校验，title 唯一性校验（排除自身），更新除 creator 外的所有字段；调用 LambdaUpdateWrapper
  - delete: 逻辑删除 is_deleted=1；查询并删除 COS 封面图文件；调用 PortfolioImageServiceImpl 删除详情图组及 COS 文件；调用 portfolioDao.deleteById
  - updateStatus(0→1): coverImage 非空校验，publishTime 写入当前时间（仅首次发布时），status=1
  - updateStatus(1→0): status=0，publishTime 保持不变
  - updateFeatured: is_featured=isFeatured
  - updateSort: sort=sort
  - detail: 查询 portfolio + images（按 sort 排序）；校验不存在或已删除抛出 BusinessException(40401)
  - page: LambdaQueryWrapper 组合 category + status + keyword(like) + is_deleted=0 过滤；倒序 sort, publish_time

---

## Phase 3: CMS Controller 接口实现

**Purpose**: 实现 CMS 管理接口，供前端 CMS 页面调用

- [X] T015 [P] [US1] 创建 `backend/src/main/java/com/yysj/modules/portfolio/controller/CmsPortfolioController.java`，@RestController，@RequestMapping("/api/v1/cms/portfolio")，注入 PortfolioService + PortfolioImageService；方法：page(pageNum,pageSize,category,status,keyword)、create(PortfolioCreateDTO)、update(@PathVariable id, PortfolioUpdateDTO)、delete(@PathVariable id)、updateStatus(@PathVariable id, @RequestBody)、updateFeatured(@PathVariable id, @RequestBody)、updateSort(@PathVariable id, @RequestBody)；create/update/delete/updateStatus/updateFeatured/updateSort 需记录操作日志，operatorId 从 JWT token 中提取（SecurityUtils.getCurrentUserId()）；分页/列表无需记录
- [X] T016 创建 `backend/src/main/java/com/yysj/modules/portfolio/controller/CmsPortfolioImageController.java`，@RequestMapping("/api/v1/cms/portfolio/images")；方法：addImage(@RequestBody)、deleteImage(@PathVariable id)、updateSort(@RequestBody)

---

## Phase 4: 前台 Site Controller 接口实现

**Purpose**: 实现前台公开查询接口，供前端网站调用

- [X] T017 [P] [US4] 创建 `backend/src/main/java/com/yysj/modules/portfolio/controller/SitePortfolioController.java`，@RestController，@RequestMapping("/api/v1")，无需认证；方法：page(category,pageNum,pageSize) + detail(@PathVariable id)
- [X] T018 [P] [US4] 创建 `backend/src/main/java/com/yysj/modules/portfolio/vo/PortfolioCardVO.java`（前台列表卡片），字段：id、title、category、categoryLabel("画册设计"/"易拉宝设计")、coverThumb、coverMedium、brief
- [X] T019 [P] [US5] 创建 `backend/src/main/java/com/yysj/modules/portfolio/vo/SitePortfolioDetailVO.java`（前台详情），字段：id、title、category、categoryLabel、description、publishTime、images(List\<PortfolioImageVO\>，按sort正序)、prevWork(id,title)、nextWork(id,title)、relatedWorks(List\<RelatedWorkVO\>同分类精选3条)
- [X] T020 创建 `backend/src/main/java/com/yysj/modules/portfolio/vo/PortfolioHomeFeaturedVO.java`（首页精选），字段：id、title、category、categoryLabel、coverThumb、coverMedium、brief
- [X] T021 实现 SitePortfolioController.page：查询 is_deleted=0 + status=1 + (category!=null?category匹配)，倒序 sort + publish_time，pageSize 上限 12，返回 List\<PortfolioCardVO\>，hasMore=total>pageNum*pageSize
- [X] T022 实现 SitePortfolioController.detail：校验 is_deleted=0 + status=1，不满足抛 BusinessException(40401)；prevWork/nextWork 用子查询获取 sort 邻近作品；relatedWorks 查询同 category + is_featured=1 + status=1，取 3 条按 sort DESC；images 按 sort ASC

---

## Phase 5: 图片处理任务与 COS 级联删除

**Purpose**: 实现图片异步处理和 COS 文件清理逻辑

- [X] T023 创建 `backend/src/main/java/com/yysj/modules/portfolio/task/PortfolioImageProcessTask.java`，实现 ImageProcessingTask 接口（参考 FEAT-001 ImageProcessingTask）：接收 portfolioId + imageUrl，下载图片，生成缩略图(400×300,WebP)→更新 portfolio.cover_image_thumb，生成中图(800×600,WebP)→更新 portfolio.cover_image_medium，原图转 WebP→更新 portfolio.cover_image；处理失败时静默降级（cover_image_thumb=cover_image_medium=cover_image）；更新使用 LambdaUpdateWrapper by id（实现方式：在现有 ImageProcessingTask 中新增 submitForPortfolioImage 方法）
- [X] T024 [US1] 实现 PortfolioServiceImpl.delete 中的 COS 文件删除逻辑：COS 操作使用 FEAT-001 的 UploadServiceImpl COS 客户端（或直接实例化 COSClient）；删除 coverImage + coverImageThumb + coverImageMedium URL 对应的 COS 文件；删除失败记录 WARN 日志，不阻塞删除流程
- [X] T025 [US1] 实现 PortfolioImageServiceImpl.deleteImage 中的 COS 文件删除逻辑：删除 imageUrl 对应的 COS 文件；删除失败记录 WARN 日志，不阻塞删除流程
- [X] T026 [P] [US2] 实现 PortfolioServiceImpl.create/update 中的图片处理任务触发：封面图 URL 非空时，提交 PortfolioImageProcessTask 到 ImageProcessingConfig 线程池

---

## Phase 6: 单元测试

**Purpose**: Service 层核心业务逻辑覆盖

- [~] T027 [US1] 创建 `backend/src/test/java/com/yysj/modules/portfolio/service/PortfolioServiceImplTest.java`：使用 @MockBean Mock PortfolioDao + PortfolioImageDao + COS 客户端；测试 title 唯一性校验（重复时抛异常）、publish 时 coverImage 空校验、publishTime 首次写入、offline 时 publishTime 保持不变、delete 逻辑删除 + COS 调用、detail 抛 40401（MVP scope defer）
- [~] T028 [US1] 创建 `backend/src/test/java/com/yysj/modules/portfolio/service/PortfolioImageServiceImplTest.java`：测试 saveImage 插入 + 提交任务、deleteImage 物理删除 + COS 调用、updateImageSort 批量更新 sort（MVP scope defer）

---

## Phase 7: 集成验证与文档更新

**Purpose**: 端到端验证所有接口，更新 PROGRESS.md

- [ ] T029 启动后端（mvn spring-boot:run），用 curl 执行 quickstart.md 中的全部验证命令，确认所有接口返回 code=0
- [ ] T030 更新 PROGRESS.md：FEAT-002 状态从"待启动"改为"已完成"，记录完成日期和 commit hash
- [ ] T031 提交 git：git add . && git commit -m "feat(FEAT-002): 完成作品管理 CMS 后端（CMS CRUD + 前台接口 + 图片处理）"

---

## Dependencies & Execution Order

### Phase Dependencies

- **Phase 1**: No dependencies — start immediately
- **Phase 2**: Depends on Phase 1 (所有实体/DAO/Enum 必须在 Service 实现前就位)
- **Phase 3**: Depends on Phase 2 (Service 接口实现后才能写 Controller)
- **Phase 4**: Depends on Phase 2 (Service 接口实现后才能写 Site Controller)
- **Phase 5**: Depends on Phase 2+3 (图片处理和 COS 删除需要 PortfolioService 已有 delete 方法)
- **Phase 6**: Depends on Phase 2+3 (单元测试需要 Service 实现完成)
- **Phase 7**: Depends on Phase 3+4+5+6 (集成验证需要所有模块就绪)

### User Story Dependencies

- **US1 (CMS 作品生命周期)**: Phase 2(T013-T014) → Phase 3(T015) → Phase 5(T024-T025) → Phase 6(T027)
- **US2 (图片上传处理)**: Phase 2(T011-T012) → Phase 3(T015) → Phase 5(T023,T026) → Phase 6(T028)
- **US4 (前台作品列表)**: Phase 2(T013-T014) → Phase 4(T017-T018,T021) → Phase 7
- **US5 (前台作品详情)**: Phase 2(T013-T014) → Phase 4(T017,T019-T020,T022) → Phase 7

### Parallel Opportunities

- T002、T003、T005、T006 可并行（不同文件）
- T007、T008、T009、T010 可并行（不同文件）
- T011、T012、T013 可并行（PortfolioImageService + PortfolioService 接口）
- T014 依赖 T007-T008（先有 DTO 才能实现业务逻辑）
- T015、T016 可并行（不同 Controller）
- T017、T018、T019、T020 可并行（SiteController + VO）
- T021 依赖 T018（先有 VO）
- T022 依赖 T019（先有 VO）
- T023、T024、T025、T026 可并行（图片处理任务独立）
- T027、T028 可并行（不同 Service 测试）
- US4 和 US5 可并行（不同 Controller）

---

## Independent Test Criteria

| User Story | Test Criteria |
|-----------|---------------|
| US1 | CMS 新建草稿→编辑→发布→下架→删除，全流程 curl 验证 |
| US2 | 上传封面图 URL，异步处理后 cover_image_thumb 非空 |
| US4 | GET /api/v1/portfolio?category=album 返回过滤后列表 |
| US5 | GET /api/v1/portfolio/1 返回 prevWork/nextWork/relatedWorks/images |

---

## Implementation Strategy

### MVP Scope (US1 + US4，最小可运行)

1. 完成 Phase 1
2. 完成 Phase 2（T007-T014）
3. 完成 Phase 3（T015）
4. 完成 Phase 4（T017-T018,T021-T022）
5. 完成 Phase 7（T029-T031）

**MVP 交付物**: CMS 作品 CRUD + 前台列表/详情 API，可通过 curl 验证。

### Full Scope

在 MVP 基础上继续：
- Phase 5: 图片处理任务 + COS 级联删除
- Phase 6: 单元测试

---

## Notes

- [P] = 不同文件可并行
- [US1]/[US2]/[US4]/[US5] = 归属用户故事
- T013-T014(Service 实现) 是所有 Story 的共同依赖，必须先完成
- COS 客户端使用 FEAT-001 的 UploadServiceImpl 中的 COSClient 实例，或在 PortfolioServiceImpl 中通过 @Autowired 注入
- 图片处理线程池：使用 FEAT-001 的 ImageProcessingConfig，注入 ImageProcessingTask 执行
- 操作日志：使用 FEAT-001 的 SecurityLogUtils.logInfo("CMS_OPER", "操作描述", operatorId)
