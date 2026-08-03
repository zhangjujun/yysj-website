# Quickstart: FEAT-006 前台作品展示

## 概述

FEAT-006 为品牌官网前台提供作品展示能力。分析现有代码（FEAT-002 已实现）后发现：

- ✅ `GET /api/v1/site/portfolio` — 作品列表（已有）
- ✅ `GET /api/v1/site/portfolio/{id}` — 作品详情（已有）
- ❌ `GET /api/v1/site/featured-works` — 精选作品（**需新增**）
- ⚠️ `relatedWorks` 查询条件错误（isFeatured=1 应为 status=1）
- ⚠️ `SitePortfolioDetailVO` 缺少字段（coverImage/coverImageMedium/brief/viewCount）
- ⚠️ `view_count` 未实现自动 +1

## 改动文件清单

### 1. `PortfolioService.java`（新增方法）

路径: `backend/src/main/java/com/yysj/modules/portfolio/service/PortfolioService.java`

```java
/**
 * 首页精选作品
 */
List<PortfolioCardVO> siteFeaturedWorks();
```

### 2. `PortfolioServiceImpl.java`（新增 + 修复）

路径: `backend/src/main/java/com/yysj/modules/portfolio/service/impl/PortfolioServiceImpl.java`

**新增方法**:
```java
@Override
public List<PortfolioCardVO> siteFeaturedWorks() {
    List<Portfolio> list = portfolioDao.selectList(
            new LambdaQueryWrapper<Portfolio>()
                    .eq(Portfolio::getIsDeleted, 0)
                    .eq(Portfolio::getIsFeatured, 1)
                    .eq(Portfolio::getStatus, PortfolioStatus.PUBLISHED.getValue())
                    .orderByDesc(Portfolio::getSort)
                    .orderByDesc(Portfolio::getCreateTime)
                    .last("LIMIT 9")
    );
    return list.stream().map(this::toCardVO).collect(Collectors.toList());
}
```

**修复 relatedWorks**（第312行）:
```java
// 删除: .eq(Portfolio::getIsFeatured, 1)
// relatedWorks 只按 category + status=1 + id≠当前 过滤
List<Portfolio> related = portfolioDao.selectList(
        new LambdaQueryWrapper<Portfolio>()
                .eq(Portfolio::getCategory, portfolio.getCategory())
                .eq(Portfolio::getStatus, PortfolioStatus.PUBLISHED.getValue())
                .ne(Portfolio::getId, id)
                .orderByDesc(Portfolio::getSort)
                .last("LIMIT 3")
);
```

**新增 view_count 异步更新**（在 `siteDetail()` 方法内）:
```java
// 异步更新浏览次数，不阻塞主线程
final Long portfolioId = id;
CompletableFuture.runAsync(() -> {
    portfolioDao.updateViewCount(portfolioId);
});
```

### 3. `PortfolioDao.java`（新增方法）

路径: `backend/src/main/java/com/yysj/modules/portfolio/dao/PortfolioDao.java`

```java
/**
 * 浏览次数 +1
 */
void updateViewCount(@Param("id") Long id);
```

### 4. `PortfolioDao.xml`（新增 SQL）

路径: `backend/src/main/resources/mapper/portfolio/PortfolioDao.xml`

```xml
<update id="updateViewCount">
    UPDATE t_portfolio
    SET view_count = view_count + 1
    WHERE id = #{id}
</update>
```

### 5. `SitePortfolioController.java`（新增端点）

路径: `backend/src/main/java/com/yysj/modules/portfolio/controller/SitePortfolioController.java`

```java
/**
 * 首页精选作品九宫格
 */
@GetMapping("/featured-works")
public Result<List<PortfolioCardVO>> featuredWorks() {
    List<PortfolioCardVO> result = portfolioService.siteFeaturedWorks();
    return Result.ok(result);
}
```

### 6. `SitePortfolioDetailVO.java`（补齐字段）

```java
// 新增字段
private String coverImage;        // Portfolio.coverImage
private String coverImageMedium;  // Portfolio.coverImageMedium
private String brief;             // Portfolio.brief
private Integer viewCount;        // Portfolio.viewCount
```

### 7. `SitePortfolioController.java` 路径调整

当前 `SitePortfolioController` 挂载在 `/api/v1/portfolio`，spec 要求前台路径为 `/api/v1/site/portfolio`。

**两种方案**:

| 方案 | 做法 | 影响 |
|------|------|------|
| A（推荐） | 保持现有 `/api/v1/portfolio` 路径不变 | 前端需适配路径（FEAT-007 时统一处理） |
| B | 新增 `/api/v1/site/portfolio` 端点 | 重复代码，暂不推荐 |

**决定**: 采用方案 A，保持现有路径，复用现有 controller。

## 验证方法

### 本地验证

```bash
# 精选作品接口
curl http://localhost:18000/bus/api/v1/site/featured-works

# 作品列表接口
curl "http://localhost:18000/bus/api/v1/site/portfolio?category=album&pageNum=1&pageSize=12"

# 作品详情接口（需先插入数据）
curl http://localhost:18000/bus/api/v1/site/portfolio/1
```

### 编译验证

```bash
cd backend
mvn clean compile -DskipTests
# 预期: BUILD SUCCESS
```

## 与 FEAT-007 的对接

FEAT-006 完成后，前台页面（FEAT-007）将消费以下接口：

| 接口 | 用途 |
|------|------|
| `GET /api/v1/site/featured-works` | 首页精选九宫格 |
| `GET /api/v1/site/portfolio` | 作品列表页 |
| `GET /api/v1/site/portfolio/{id}` | 作品详情页 |

FEAT-006 仅实现后端 API，前端页面由 FEAT-007 负责。
