# Quickstart: FEAT-007 前台品牌页面

## 概述

FEAT-007 为品牌官网前台提供首页聚合数据、合作伙伴展示和公司信息展示能力。

## 已有代码分析

| 接口 | 状态 | 说明 |
|------|------|------|
| `GET /api/v1/site/company` | ✅ 已存在 | SiteCompanyController，缺 intro 字段 |
| `GET /api/v1/partners` | ✅ 已存在 | SitePartnerController，缺 LIMIT 20 |
| `GET /api/v1/site/home` | ❌ 需新建 | 首页聚合接口 |

## 改动文件清单

### 1. 新建 SiteHomeController

路径: `backend/src/main/java/com/yysj/modules/site/controller/SiteHomeController.java`

```java
package com.yysj.modules.site.controller;

import com.yysj.common.Result;
import com.yysj.modules.site.service.SiteHomeService;
import com.yysj.modules.site.vo.SiteHomeVO;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

@Slf4j
@RestController
@RequestMapping("/api/v1/site")
@RequiredArgsConstructor
public class SiteHomeController {

    private final SiteHomeService siteHomeService;

    @GetMapping("/home")
    public Result<SiteHomeVO> getHomeData() {
        return Result.ok(siteHomeService.getHomeData());
    }
}
```

### 2. 新建 SiteHomeService 接口

路径: `backend/src/main/java/com/yysj/modules/site/service/SiteHomeService.java`

```java
package com.yysj.modules.site.service;

import com.yysj.modules.site.vo.SiteHomeVO;

public interface SiteHomeService {
    SiteHomeVO getHomeData();
}
```

### 3. 新建 SiteHomeServiceImpl

路径: `backend/src/main/java/com/yysj/modules/site/service/impl/SiteHomeServiceImpl.java`

```java
package com.yysj.modules.site.service.impl;

import com.yysj.modules.company.service.ICompanyService;
import com.yysj.modules.company.vo.SiteCompanyVO;
import com.yysj.modules.partner.service.IPartnerService;
import com.yysj.modules.partner.vo.SitePartnerVO;
import com.yysj.modules.portfolio.service.PortfolioService;
import com.yysj.modules.portfolio.vo.PortfolioCardVO;
import com.yysj.modules.site.service.SiteHomeService;
import com.yysj.modules.site.vo.SiteHomeVO;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class SiteHomeServiceImpl implements SiteHomeService {

    private final ICompanyService companyService;
    private final PortfolioService portfolioService;
    private final IPartnerService partnerService;

    @Override
    public SiteHomeVO getHomeData() {
        SiteHomeVO vo = new SiteHomeVO();

        // 1. 公司信息
        SiteCompanyVO company = companyService.getSiteCompanyInfo();
        vo.setHeroImage(company.getHeroImage());
        vo.setHeroTitle(company.getHeroTitle());
        vo.setHeroSubtitle(company.getHeroSubtitle());
        vo.setCompanyName(company.getCompanyName());
        vo.setIntro(company.getIntro());
        vo.setPhone(company.getPhone());
        vo.setEmail(company.getEmail());
        vo.setAddress(company.getAddress());

        // 2. 精选作品（FEAT-006）
        List<PortfolioCardVO> featuredWorks = portfolioService.siteFeaturedWorks();
        vo.setFeaturedWorks(featuredWorks);

        // 3. 合作伙伴
        List<SitePartnerVO> partners = partnerService.listSitePartners();
        vo.setPartners(partners);

        return vo;
    }
}
```

### 4. 新建 SiteHomeVO

路径: `backend/src/main/java/com/yysj/modules/site/vo/SiteHomeVO.java`

```java
package com.yysj.modules.site.vo;

import lombok.Data;
import java.util.List;

@Data
public class SiteHomeVO {
    private String heroImage;
    private String heroTitle;
    private String heroSubtitle;
    private String companyName;
    private String intro;
    private String phone;
    private String email;
    private String address;
    private List<PortfolioCardVO> featuredWorks;
    private List<SitePartnerVO> partners;
}
```

### 5. 修改 SiteCompanyVO（新增 intro 字段）

路径: `backend/src/main/java/com/yysj/modules/company/vo/SiteCompanyVO.java`

```java
@Data
public class SiteCompanyVO {
    private String companyName;
    private String phone;
    private String email;
    private String address;
    private String heroImage;
    private String heroTitle;
    private String heroSubtitle;
    private String intro;  // 新增
}
```

### 6. 修改 CompanyServiceImpl（getSiteCompanyInfo 填充 intro）

路径: `backend/src/main/java/com/yysj/modules/company/service/impl/CompanyServiceImpl.java`

在 `getSiteCompanyInfo()` 方法中添加 `intro` 字段映射。

### 7. 修改 PartnerServiceImpl（添加 LIMIT 20）

路径: `backend/src/main/java/com/yysj/modules/partner/service/impl/PartnerServiceImpl.java`

```java
@Override
public List<SitePartnerVO> listSitePartners() {
    LambdaQueryWrapper<Partner> wrapper = new LambdaQueryWrapper<>();
    wrapper.eq(Partner::getIsDeleted, 0)
           .orderByDesc(Partner::getSort)
           .orderByDesc(Partner::getCreateTime)
           .last("LIMIT 20");  // 新增
    return partnerDao.selectList(wrapper)
            .stream()
            .map(this::toSiteVO)
            .collect(Collectors.toList());
}
```

## 验证方法

### 接口验证

```bash
# 首页聚合
curl http://localhost:18000/bus/api/v1/site/home

# 公司信息
curl http://localhost:18000/bus/api/v1/site/company

# 合作伙伴
curl http://localhost:18000/bus/api/v1/partners
```

### 预期响应

**GET /api/v1/site/home**:
```json
{
  "code": 0,
  "msg": "success",
  "data": {
    "heroImage": "...",
    "heroTitle": "...",
    "heroSubtitle": "...",
    "companyName": "...",
    "intro": "...",
    "phone": "...",
    "email": "...",
    "address": "...",
    "featuredWorks": [...],
    "partners": [...]
  }
}
```

## 回滚计划

| 变更 | 回滚方式 |
|------|----------|
| 新建 site 模块 | 删除 `com/yysj/modules/site/` 目录 |
| SiteCompanyVO 新增 intro | 删除 `intro` 字段及映射 |
| PartnerServiceImpl 添加 LIMIT | 删除 `.last("LIMIT 20")` |
