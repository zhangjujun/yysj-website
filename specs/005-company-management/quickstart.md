# Quickstart: 公司信息管理 CMS

## 接口一览

| 接口 | 方法 | 认证 | 说明 |
|------|------|------|------|
| `/api/v1/cms/company` | GET | JWT | CMS查询公司信息 |
| `/api/v1/cms/company` | PUT | JWT | CMS更新公司信息 |
| `/api/v1/site/company` | GET | 无 | 前台查询公司信息 |

## 验证步骤

### 1. CMS查询公司信息
```bash
curl -H "Authorization: Bearer <JWT_TOKEN>" \
     http://localhost:18000/bus/api/v1/cms/company
```

### 2. CMS更新公司信息
```bash
curl -X PUT -H "Authorization: Bearer <JWT_TOKEN>" \
     -H "Content-Type: application/json" \
     -d '{"companyName":"新公司名称","phone":"13900139000"}' \
     http://localhost:18000/bus/api/v1/cms/company
```

### 3. 前台查询（无需认证）
```bash
curl http://localhost:18000/bus/api/v1/site/company
```

## 关键实现点

1. **单行约束**: 所有操作针对id=1，不可新增或删除
2. **JWT认证**: CMS接口复用FEAT-001的JwtConfig
3. **字段过滤**: Site接口不返回wechatQrcode，通过独立的SiteCompanyVO实现
4. **CMS_OPER日志**: 更新操作记录操作人、时间
5. **phone/email校验**: 使用JSR303 @Pattern注解
6. **无数据库迁移**: t_company_info表已在FEAT-001创建

## 实现顺序

1. CompanyErrorCode（错误码常量）
2. CompanyInfoUpdateDTO（更新请求DTO，含校验注解）
3. CmsCompanyVO / SiteCompanyVO（响应VO）
4. ICompanyService / CompanyServiceImpl（业务逻辑）
5. CmsCompanyController / SiteCompanyController（接口层）
