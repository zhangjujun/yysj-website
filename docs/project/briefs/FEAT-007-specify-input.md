# FEAT-007 前台品牌页面 — specify-input

## 使用方式

本文件为 `/speckit.specify` 的中文输入草稿，可直接复制"建议输入"章节内容作为 feature 描述。

## 建议输入

**feature 名称**：前台品牌页面（FEAT-007）

**业务目标**：为品牌官网前台提供首页聚合数据、合作伙伴展示和公司信息展示能力。访客打开官网首页，看到Hero区（背景图+标题+副标题+CTA按钮）和精选作品九宫格（FEAT-006已提供），点击导航可进入合作伙伴页查看合作企业Logo栅格，点击联系可查看公司联系信息。

**高层业务边界**：
- 范围内：首页Hero区展示（背景图+标题+副标题）、公司信息展示（联系信息）、合作伙伴Logo栅格展示、首页聚合数据接口（含Hero配置+精选作品+合作伙伴）、Footer公司信息
- 不属于本 feature：精选作品九宫格（FEAT-006）、作品列表/详情页（FEAT-006）、联系留言提交（FEAT-008）、CMS内容管理（FEAT-003/005）

**字段清单**：

| 字段 | 是否必填 | 长度/格式约束 | 默认值 | 枚举取值 | 说明 |
|------|----------|---------------|--------|----------|------|
| heroImage | 来自CMS | 有效URL | NULL | — | Hero区背景图URL |
| heroTitle | 来自CMS | ≤100字符 | NULL | — | Hero区标题文案 |
| heroSubtitle | 来自CMS | ≤100字符 | NULL | — | Hero区副标题文案 |
| companyName | 来自CMS | ≤100字符 | — | — | 公司名称 |
| intro | 来自CMS | 无限制 | NULL | — | 公司简介，长文本 |
| phone | 来自CMS | 20字符以内 | NULL | — | 联系电话 |
| email | 来自CMS | 50字符以内 | NULL | — | 联系邮箱 |
| address | 来自CMS | ≤200字符 | NULL | — | 公司地址 |
| wechatQrcode | 来自CMS | 有效URL | NULL | — | 微信二维码URL（前台不展示完整，仅CMS可见） |
| partnerName | 来自CMS | ≤100字符 | — | — | 合作伙伴名称 |
| partnerLogo | 来自CMS | 有效URL | — | — | 合作伙伴Logo URL |
| partnerWebsite | 来自CMS | ≤200字符 | NULL | — | 合作伙伴官网链接 |
| partnerSort | 来自CMS | ≥0整数 | 0 | — | 排序权重，数字越大越靠前 |
| featuredWorks[] | 来自FEAT-006 | — | [] | — | 精选作品列表（由FEAT-006 siteFeaturedWorks接口提供） |
| partners[] | 来自CMS | — | [] | — | 合作伙伴列表 |

**UI 提示文案**（来自需求文档原文）：
- 首页Hero区：全屏背景图（coverImage全宽铺满）+ 品牌标语（heroTitle）+ 副标题（heroSubtitle）+ CTA按钮"查看全部作品→"
- 首页Hero区：固定导航栏滚动时从透明渐变为纯白带阴影
- 合作伙伴页：Logo等高栅格4列展示，Hover时品牌名称Tooltip
- 公司信息页/联系我们：展示公司名称+简介+电话+邮箱+地址
- Footer：展示公司名称+联系电话+邮箱+地址

**列表/视图展示规则**：
- 首页Hero区：显示CMS配置的heroImage/heroTitle/heroSubtitle，无配置时显示默认占位图
- 首页聚合数据接口：返回精选作品列表（FEAT-006接口）+ 合作伙伴列表（≤20条）+ 公司信息（id=1）
- 合作伙伴页：未删除合作伙伴，sort DESC，4列等高栅格
- 公司信息页：单行配置表（id=1固定），展示公司联系信息

**完整业务规则**：

1. **首页聚合数据**（GET /api/v1/site/home）
   - 无需参数，返回公司信息（Hero配置+联系信息）+ 精选作品（FEAT-006接口代理）+ 合作伙伴列表
   - 无需认证，公开接口
   - 返回字段：公司信息（companyName/intro/phone/email/address/heroImage/heroTitle/heroSubtitle）、featuredWorks[]（由FEAT-006 siteFeaturedWorks提供）、partners[]（name/logo/website）
   - 合作伙伴最多返回20条，sort DESC

2. **公司信息查询**（GET /api/v1/site/company）
   - 无需参数，返回公司联系信息（不含wechatQrcode）
   - 无需认证，公开接口
   - 返回字段：companyName/intro/phone/email/address
   - 用于前台Footer和联系我们页面

3. **合作伙伴列表**（GET /api/v1/partners）
   - 无需参数，返回未删除合作伙伴
   - 无需认证，公开接口
   - 返回字段：id/name/logo/website/sort
   - sort DESC，限制20条

4. **首页Hero区展示规则**：
   - heroImage 为空时显示纯色背景（品牌主色调）
   - heroTitle/heroSubtitle 为空时显示默认文案（"专业品牌设计服务"）
   - CTA按钮固定文案"查看全部作品→"，点击跳转作品列表页

**完整待澄清问题**：

- Q-FEAT7-01：首页Hero区是否使用视频背景（REQ-001 原Q-04待确认）？还是固定静态图？当前设计为静态背景图，暂不支持视频。
- Q-FEAT7-02：Footer 公司信息展示是否包含微信二维码？CompanyInfo 表有 wechat_qrcode 字段，但 spec 要求"前台不展示完整，仅CMS可见"。当前设计为 Footer 不展示微信二维码，仅展示名称+电话+邮箱+地址。

## 输入边界

**可安全忽略的内容**（属于 HOW，由 plan 阶段处理）：
- 前端 Vue 组件结构、路由配置
- 首页 Hero 区动画实现方式（CSS transition）
- 合作伙伴 Logo 栅格布局实现（CSS Grid）
- 公司信息页的组件结构
- 性能优化（LCP ≤ 2.0s）
- 响应式布局（375px 无横向滚动）
