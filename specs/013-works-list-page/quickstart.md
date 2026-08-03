# Quickstart: 作品列表页

## 验证清单

### 功能验证步骤

1. **启动服务**
   ```bash
   # 后端
   cd backend && mvn spring-boot:run

   # 前端
   cd web && npm run dev
   ```

2. **分类 Tab 切换**（US1-AC3/4/5）
   - 访问 `http://localhost:5173/works`
   - 点击「画册设计」Tab → URL 变为 `?category=album`，列表过滤
   - 点击「易拉宝设计」Tab → URL 变为 `?category=rollup`，列表过滤
   - 点击「全部」Tab → URL 清除 `category`，显示全部作品

3. **无限滚动**（US1-AC2）
   - 滚动到底部 → 自动加载下一页
   - 最后一页底部显示「没有更多作品了」

4. **骨架屏**（US3-AC1）
   - 首次加载或分页加载时，底部显示灰色骨架卡片占位

5. **空状态**（US2-AC1）
   - 某分类下无作品时，显示空状态插画和文案

6. **URL 参数恢复**（US1 边界）
   - 刷新页面后，URL `?category=album` 能正确恢复 Tab 选中状态

### 验收标准映射

| 验收标准 | 验证方式 |
|---------|---------|
| SC-001 分类切换 3 秒内 | 掐秒表验证 |
| SC-002 骨架屏 200ms 内显示 | Network 面板掐秒 |
| SC-003 Hover 动画 ≥ 50fps | DevTools Performance 面板 |
| SC-004 移动端单列无横向滚动 | Chrome DevTools 375px 模拟 |
| SC-005 空状态 1 秒切换分类 | 掐秒表验证 |
| SC-006 URL 参数刷新后恢复 | 手动刷新浏览器验证 |
