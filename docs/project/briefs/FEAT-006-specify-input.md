# FEAT-006 前台作品展示 — specify-input

## 使用方式

本文件为 `/speckit.specify` 的中文输入草稿，可直接复制"建议输入"章节内容作为 feature 描述。

## 建议输入

**feature 名称**：前台作品展示（FEAT-006）

**业务目标**：为品牌官网前台提供作品展示能力。访客可在首页浏览精选作品九宫格，进入作品列表页按分类（画册设计/易拉宝设计）过滤并无限滚动查看，点击作品卡片进入详情页查看完整设计说明和详情图组，通过上下篇导航浏览同分类其他作品。

**高层业务边界**：
- 范围内：首页精选作品九宫格展示、作品列表（分类过滤/无限滚动）、作品详情页、同分类推荐
- 不属于本 feature：首页Hero区（FEAT-007）、合作伙伴展示（FEAT-007）、联系留言提交（FEAT-008）

**字段清单**：

| 字段 | 是否必填 | 长度/格式约束 | 默认值 | 枚举取值 | 说明 |
|------|----------|---------------|--------|----------|------|
| id | 固定值 | — | — | — | 主键，来自数据库 |
| title | 来自CMS | ≤100字符 | — | — | 作品名称 |
| category | 来自CMS | — | — | album/rollup | 分类：画册设计/易拉宝设计 |
| coverImage | 来自CMS | 有效URL | — | — | 封面图URL（已生成多尺寸） |
| coverImageThumb | 来自CMS | 有效URL | — | — | 缩略图URL（400×300） |
| coverImageMedium | 来自CMS | 有效URL | — | — | 中图URL（800×600） |
| brief | 来自CMS | ≤200字符 | NULL | — | 作品简介 |
| description | 来自CMS | 无限制 | NULL | — | 设计说明，长文本 |
| status | 来自CMS | — | — | 0草稿/1已发布 | 发布状态：仅已发布显示 |
| isFeatured | 来自CMS | — | — | 0否/1是 | 是否精选：精选作品显示在首页九宫格 |
| sort | 来自CMS | ≥0整数 | 0 | — | 排序权重，数字越大越靠前 |
| publishTime | 来自CMS | 日期时间 | NULL | — | 发布时间 |
| viewCount | 来自CMS | ≥0整数 | 0 | — | 浏览次数 |
| images[] | 来自CMS | 图片URL列表 | [] | — | 详情图组，按sort排序 |

**UI 提示文案**（来自需求文档原文）：
- 首页精选作品九宫格：Hover时scale(1.03)+遮罩+标题/分类/简介/查看详情
- 作品列表页：每页12条，无限滚动加载，"没有更多作品了"提示
- 作品详情页：大图全宽展示+作品信息卡（含标题/分类/发布时间/设计说明）
- 分类Tab：「全部/画册设计/易拉宝设计」即时过滤，不刷新页面
- 同分类推荐：详情页底部展示同分类推荐作品3条

**列表/视图展示规则**：
- 首页精选区：is_featured=1 的作品，sort DESC + create_time DESC，取前9条，3列九宫格
- 作品列表页：status=1（已发布），按 sort DESC + publish_time DESC 排序
- 作品列表页支持按 category 过滤（album/rollup），不传表示全部
- 作品列表页分页：pageNum（默认1）、pageSize（默认12，上限24）
- 作品详情页：显示详情图组（PortfolioImage），按 sort ASC 排列
- 同分类推荐：同 category 且 id ≠ 当前作品，limit 3，sort DESC

**完整业务规则**：

1. **首页精选作品九宫格**（GET /api/v1/site/featured-works）
   - 无需参数，返回 is_featured=1 且 status=1 的作品
   - 无需认证，公开接口
   - 返回字段：id, title, category, coverImageThumb, brief
   - 最多返回9条，sort DESC + create_time DESC
   - 按3列网格布局返回，便于前端直接渲染

2. **作品列表查询**（GET /api/v1/site/portfolio）
   - 参数：pageNum（默认1），pageSize（默认12，上限24），category（可选，album/rollup）
   - 无需认证，公开接口
   - 只返回 status=1 的已发布作品
   - 按 sort DESC + publish_time DESC 排序
   - 返回字段：id, title, category, coverImageThumb, brief, publishTime
   - 支持无限滚动：前端传 pageNum 翻页

3. **作品详情查询**（GET /api/v1/site/portfolio/{id}）
   - 参数：作品id（路径参数）
   - 无需认证，公开接口
   - 只返回 status=1 的已发布作品，已删除作品返回404
   - 返回完整字段：id, title, category, coverImage, coverImageMedium, brief, description, publishTime, viewCount, images[]
   - images[] 为详情图组，按 sort ASC 排序

4. **同分类推荐**（GET /api/v1/site/portfolio/{id}/related）
   - 参数：作品id（路径参数）
   - 无需认证，公开接口
   - 返回同 category 的其他已发布作品（id ≠ 当前作品），limit 3，sort DESC
   - 返回字段：id, title, category, coverImageThumb, brief

5. **浏览次数更新**：作品详情页每次访问时，后端自动将 view_count +1（不阻塞返回）

**完整待澄清问题**：

- Q-FEAT6-01：作品列表无限滚动加载时，是"上拉加载更多"（追加下一页）还是"下拉刷新"（重置从头加载）？当前设计为追加模式（pageNum递增）。
- Q-FEAT6-02：作品详情页的"上下篇导航"是指当前作品的上一条/下一条（按 sort 排序），还是必须同分类？当前设计为同分类推荐（related接口），不含严格意义的"上下篇"。
- Q-FEAT6-03：view_count 是否在 FEAT-006 前台展示，还是仅在 CMS 详情页显示供运营参考？根据需求 REQ-005"作品浏览次数统计前台展示"为"待确认"状态，FEAT-006 暂不在前台展示 view_count，仅在后端累计。

## 输入边界

**可安全忽略的内容**（属于 HOW，由 plan 阶段处理）：
- 数据库表结构（t_portfolio / t_portfolio_image 已在 FEAT-001 创建）
- Java 类包名、Service/Controller 命名
- MyBatis XML 写法
- Vue 组件结构、路由配置
- 图片懒加载实现方式（loading="lazy" + Intersection Observer）
- 首屏性能优化（LCP ≤ 2.0s）
