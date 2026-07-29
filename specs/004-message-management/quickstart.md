# Quickstart: 留言管理 CMS

**Feature**: FEAT-004 | **Date**: 2026-07-29

## 开发环境准备

### 前置依赖

- JDK 17+
- Maven 3.9+
- MySQL 8.0+（`t_contact_message` 表已由 FEAT-001 创建）
- FEAT-001 JWT 基础设施已就绪

### 构建公共依赖

```bash
mvn clean install -DskipTests
```

### 启动 new-server

```bash
cd backend/new/new-server
mvn spring-boot:run '-Dspring-boot.run.jvmArguments=-Dfile.encoding=UTF-8'
```

服务地址：`http://localhost:18000/bus`

---

## 接口快速验证

### 1. 获取 JWT Token（FEAT-001 已实现）

```bash
# 登录获取 token（FEAT-001 接口）
curl -X POST http://localhost:18000/bus/api/v1/auth/login \
  -H "Content-Type: application/json" \
  -d '{"username":"admin","password":"xxx"}'
```

### 2. 查询留言列表

```bash
curl -X GET "http://localhost:18000/bus/api/v1/cms/messages?pageNum=1&pageSize=10" \
  -H "Authorization: Bearer <token>"
```

### 3. 标记留言已读

```bash
curl -X PUT http://localhost:18000/bus/api/v1/cms/messages/1/read \
  -H "Authorization: Bearer <token>"
```

### 4. 删除留言（仅 CMS_ADMIN）

```bash
curl -X DELETE http://localhost:18000/bus/api/v1/cms/messages/1 \
  -H "Authorization: Bearer <token>"
```

---

## 测试账号

| 角色 | username | 权限 |
|------|----------|------|
| CMS_ADMIN | admin | 查看、标记已读、删除 |
| CMS_EDITOR | editor | 查看、标记已读，不可删除 |

---

## 关键实现文件

| 文件 | 说明 |
|------|------|
| `com.yysj.modules.message.controller.CmsMessageController` | CMS 留言管理 Controller |
| `com.yysj.modules.message.service.IMessageService` | Service 接口 |
| `com.yysj.modules.message.service.impl.MessageServiceImpl` | Service 实现 |
| `com.yysj.modules.message.dao.MessageDao` | DAO 接口 |
| `com.yysj.modules.message.entity.ContactMessage` | Entity（继承 BaseEntity） |
| `com.yysj.modules.message.constant.MessageErrorCode` | 错误码（4xxxx） |
| `resources/mapper/message/MessageDao.xml` | MyBatis XML |

---

## 错误码（4xxxx）

| 错误码 | 常量 | 说明 |
|--------|------|------|
| 40001 | MESSAGE_NOT_FOUND | 留言不存在或已删除 |
| 40002 | MESSAGE_ALREADY_READ | 留言已是已读状态（可选） |
