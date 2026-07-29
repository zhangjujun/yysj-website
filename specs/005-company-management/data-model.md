# Data Model: 公司信息管理 CMS

## 实体

### CompanyInfo（公司信息）

| Java字段 | DB列名 | 类型 | 约束 | 说明 |
|----------|--------|------|------|------|
| id | id | Long | PK, INPUT(id=1固定) | 主键 |
| companyName | company_name | String(100) | NOT NULL | 公司名称 |
| intro | intro | Text | NULL | 公司简介 |
| phone | phone | String(20) | NULL | 联系电话 |
| email | email | String(50) | NULL | 联系邮箱 |
| address | address | String(200) | NULL | 公司地址 |
| wechatQrcode | wechat_qrcode | String(500) | NULL | 微信二维码URL |
| heroImage | hero_image | String(500) | NULL | Hero背景图URL |
| heroTitle | hero_title | String(100) | NULL | Hero标题 |
| heroSubtitle | hero_subtitle | String(100) | NULL | Hero副标题 |
| updateTime | update_time | LocalDateTime | NOT NULL | 更新时间 |

**继承关系**: 无（standalone entity，不继承BaseEntity）
**表名**: t_company_info
**注释**: 单行配置表，id=1固定，初始化时创建，不可删除

## 校验规则

| 字段 | 规则 |
|------|------|
| companyName | 必填，≤100字符 |
| phone | 选填，有效电话格式（国内手机号11位或固话区号-号码） |
| email | 选填，有效邮箱格式 |
| address | 选填，≤200字符 |
| wechatQrcode | 选填，有效URL格式 |
| heroImage | 选填，有效URL格式 |
| heroTitle | 选填，≤100字符 |
| heroSubtitle | 选填，≤100字符 |

## DTO设计

### CompanyInfoUpdateDTO（CMS更新请求）

| 字段 | 类型 | 校验 | 说明 |
|------|------|------|------|
| companyName | String | @NotBlank, @Size(max=100) | 公司名称 |
| intro | String | @Size(max=65535) | 公司简介 |
| phone | String | @Pattern(phoneRegex) | 联系电话 |
| email | String | @Pattern(emailRegex) | 联系邮箱 |
| address | String | @Size(max=200) | 公司地址 |
| wechatQrcode | String | @Pattern(urlRegex) | 微信二维码URL |
| heroImage | String | @Pattern(urlRegex) | Hero背景图URL |
| heroTitle | String | @Size(max=100) | Hero标题 |
| heroSubtitle | String | @Size(max=100) | Hero副标题 |

### CmsCompanyVO（CMS查询返回）

包含CompanyInfo所有字段，用于CMS管理员查看完整信息（含wechatQrcode）。

### SiteCompanyVO（前台查询返回）

| 字段 | 来源 | 说明 |
|------|------|------|
| companyName | companyName | 公司名称 |
| phone | phone | 联系电话 |
| email | email | 联系邮箱 |
| address | address | 公司地址 |
| heroImage | heroImage | Hero背景图URL |
| heroTitle | heroTitle | Hero标题 |
| heroSubtitle | heroSubtitle | Hero副标题 |

**不含**: id, intro, wechatQrcode, updateTime

## 错误码

| 错误码 | 含义 | HTTP状态码 |
|--------|------|------------|
| 50101 | 公司信息记录不存在 | 404 |
| 50102 | 字段校验失败 | 400 |
