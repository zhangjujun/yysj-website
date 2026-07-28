<!-- SFMEA_CONTEXT_FOR_PLAN:BEGIN -->

# SFMEA 历史问题上下文

本块由 before_plan hook 自动生成。/tc-plan 生成 plan.md 时必须纳入这些历史问题。

## 写入要求

1. plan.md 必须体现 Historical SFMEA Risks
2. 技术方案必须说明 S/A/B 级历史问题的规避策略
3. 测试策略必须包含 SFMEA 回归覆盖
4. 后续 tasks 必须包含对应测试或实现任务
5. 如无命中，plan.md 写明“未命中相关 SFMEA 历史案例”

## 查询信息

- Endpoint: `https://api.auto-pai.cn/sfmea/api/sfmea/cases/search`
- Keywords: `001-database-skeleton, CORS, JWT, 环境变量注入（K8s, CI`
- Output: `F:\code\speccoding\yysj-website\specs\001-database-skeleton\sfmea-context.md`
- Injected cases: 0

## 查询警告

- 关键词 `001-database-skeleton` 查询失败：HTTP Error 401: Unauthorized
- 关键词 `CORS` 查询失败：HTTP Error 401: Unauthorized
- 关键词 `JWT` 查询失败：HTTP Error 401: Unauthorized
- 关键词 `环境变量注入（K8s` 查询失败：HTTP Error 401: Unauthorized
- 关键词 `CI` 查询失败：HTTP Error 401: Unauthorized

## 必须纳入 plan 的历史案例

- 未命中相关 SFMEA 历史案例。
<!-- SFMEA_CONTEXT_FOR_PLAN:END -->
