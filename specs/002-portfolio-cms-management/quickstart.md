# Quickstart: 作品管理 CMS

## FEAT-002 启动说明

### 前提条件

1. **MySQL 8.0** 运行中，已执行：
   - `backend/src/main/resources/db/migration/V1__init_schema.sql`（FEAT-001 建表 + 初始数据）
   - `backend/src/main/resources/db/migration/V2__add_portfolio_indexes.sql`（FEAT-002 新增索引）

2. **环境变量**：
   - `JWT_SECRET`（必填）：JWT 签名密钥
   - `COS_SECRET_ID`（可选）：腾讯云 COS SecretId
   - `COS_SECRET_KEY`（可选）：腾讯云 COS SecretKey
   - `COS_BUCKET`（可选）：COS Bucket 名称
   - `COS_REGION`（可选）：COS Region

3. **编译通过**：`mvn compile -f backend/pom.xml`

### 启动命令

```bash
# 开发模式（推荐）
mvn spring-boot:run -f backend/pom.xml

# JAR 模式
java -DJWT_SECRET=your-256bit-secret -jar backend/target/yysj-backend-1.0.0.jar
```

### 启动验证

启动成功后，访问以下端点验证：

```bash
# 1. CMS 登录（FEAT-001）
curl -X POST http://localhost:8080/api/v1/cms/auth/login \
  -H "Content-Type: application/json" \
  -d '{"username":"admin","password":"admin123"}'
# 响应: { "code": 0, "msg": "success", "data": { "token": "eyJ..." } }

# 2. 提取 token
TOKEN="eyJ..."  # 替换为实际 token

# 3. CMS 作品列表（需 JWT）
curl http://localhost:8080/api/v1/cms/portfolio \
  -H "Authorization: Bearer $TOKEN"
# 响应: { "code": 0, "msg": "success", "data": { "total": 0, "list": [] } }

# 4. CMS 新建作品
curl -X POST http://localhost:8080/api/v1/cms/portfolio \
  -H "Authorization: Bearer $TOKEN" \
  -H "Content-Type: application/json" \
  -d '{"title":"测试作品","category":"album","status":0}'
# 响应: { "code": 0, "msg": "success", "data": { "id": 1, ... } }

# 5. CMS 发布作品（需先上传封面图 URL）
curl -X PUT http://localhost:8080/api/v1/cms/portfolio/1/status \
  -H "Authorization: Bearer $TOKEN" \
  -H "Content-Type: application/json" \
  -d '{"status":1}'
# 响应: { "code": 0, "msg": "success", "data": null }

# 6. 前台作品列表（无需认证）
curl "http://localhost:8080/api/v1/portfolio?category=album&pageNum=1&pageSize=12"
# 响应: { "code": 0, "msg": "success", "data": { "list": [...], "total": 1, "hasMore": false } }

# 7. 前台作品详情
curl http://localhost:8080/api/v1/portfolio/1
# 响应: { "code": 0, "msg": "success", "data": { "id": 1, "title": "测试作品", ... } }

# 8. Knife4j API 文档
# 浏览器访问: http://localhost:8080/doc.html
```

### 目录结构

```
backend/src/main/java/com/yysj/modules/portfolio/
├── controller/
│   ├── CmsPortfolioController.java   # CMS 管理接口
│   └── SitePortfolioController.java   # 前台查询接口
├── service/
│   ├── PortfolioService.java
│   ├── PortfolioServiceImpl.java
│   ├── PortfolioImageService.java
│   └── PortfolioImageServiceImpl.java
├── dao/
│   └── PortfolioImageDao.java         # 新增（PortfolioDao FEAT-001 已建）
├── entity/
│   └── PortfolioImage.java            # 新增（Portfolio FEAT-001 已建）
├── dto/
│   └── ...
└── ...

backend/src/main/resources/
├── mapper/portfolio/
│   ├── PortfolioDao.xml               # 更新
│   └── PortfolioImageDao.xml          # 新增
└── db/migration/
    └── V2__add_portfolio_indexes.sql  # 新增
```

### 错误码

| code | 说明 |
|------|------|
| 0 | 成功 |
| 10001 | 参数校验失败 |
| 10002 | 未认证（JWT 无效或过期） |
| 20001 | 作品名称已存在 |
| 40001 | 图片未上传（发布时封面图为空） |
| 40401 | 作品不存在 |
