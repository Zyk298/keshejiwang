# 好友系统 API 测试指南

## 📋 测试环境

- **Base URL**: `http://localhost:8080`
- **认证方式**: Bearer Token (JWT)
- **Content-Type**: `application/json`

---

## 🔑 前置条件

### 1. 获取认证Token

首先需要登录获取Token：

```bash
curl -X POST http://localhost:8080/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{
    "account": "13800138000",
    "password": "password123"
  }'
```

**响应示例：**
```json
{
  "code": 200,
  "message": "登录成功",
  "data": {
    "token": "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...",
    "userId": 1
  }
}
```

将返回的 `token` 用于后续请求的 `Authorization` 头。

---

## 📝 API 测试用例

### 1. 搜索用户

**接口**: `POST /api/friends/search`

**描述**: 搜索用户，支持昵称、手机号、用户ID搜索

**请求示例**:
```bash
curl -X POST http://localhost:8080/api/friends/search \
  -H "Authorization: Bearer YOUR_TOKEN" \
  -H "Content-Type: application/json" \
  -d '{
    "keyword": "张三",
    "page": 1,
    "pageSize": 20
  }'
```

**响应示例**:
```json
{
  "code": 200,
  "message": "搜索成功",
  "data": [
    {
      "userId": 2,
      "nickname": "张三",
      "avatar": "http://localhost:8080/uploads/photos/xxx.jpg",
      "gender": "MALE",
      "dateOfBirth": "1995-01-01",
      "city": "深圳市",
      "bio": "热爱生活"
    }
  ]
}
```

**测试场景**:
- ✅ 按昵称搜索
- ✅ 按手机号搜索
- ✅ 按用户ID搜索
- ✅ 空关键词处理
- ✅ 分页功能

---

### 2. 发送好友请求

**接口**: `POST /api/friends/request`

**描述**: 向指定用户发送好友请求

**请求示例**:
```bash
curl -X POST http://localhost:8080/api/friends/request \
  -H "Authorization: Bearer YOUR_TOKEN" \
  -H "Content-Type: application/json" \
  -d '{
    "toUserId": 2,
    "message": "你好，我想加你为好友"
  }'
```

**响应示例**:
```json
{
  "code": 200,
  "message": "好友请求已发送",
  "data": null
}
```

**错误场景测试**:

1. **向自己发送请求**:
```json
{
  "code": 400,
  "message": "不能向自己发送好友请求"
}
```

2. **向已经是好友的用户发送**:
```json
{
  "code": 400,
  "message": "对方已经是你的好友"
}
```

3. **重复发送请求**:
```json
{
  "code": 400,
  "message": "已经发送过好友请求，请等待对方处理"
}
```

4. **目标用户不存在**:
```json
{
  "code": 404,
  "message": "用户不存在"
}
```

---

### 3. 获取收到的好友请求

**接口**: `GET /api/friends/requests/received`

**描述**: 获取收到的待处理好友请求

**请求示例**:
```bash
curl -X GET http://localhost:8080/api/friends/requests/received \
  -H "Authorization: Bearer YOUR_TOKEN"
```

**响应示例**:
```json
{
  "code": 200,
  "message": "获取成功",
  "data": [
    {
      "requestId": 1,
      "fromUserId": 3,
      "fromNickname": "王五",
      "fromAvatar": "http://localhost:8080/uploads/photos/xxx.jpg",
      "fromGender": "MALE",
      "fromCity": "深圳市",
      "message": "你好，我想加你为好友",
      "status": "PENDING",
      "createdAt": "2024-12-07T10:00:00"
    }
  ]
}
```

---

### 4. 获取发送的好友请求

**接口**: `GET /api/friends/requests/sent`

**描述**: 获取自己发送的好友请求（包括所有状态）

**请求示例**:
```bash
curl -X GET http://localhost:8080/api/friends/requests/sent \
  -H "Authorization: Bearer YOUR_TOKEN"
```

**响应示例**:
```json
{
  "code": 200,
  "message": "获取成功",
  "data": [
    {
      "requestId": 2,
      "fromUserId": 2,
      "fromNickname": "李四",
      "fromAvatar": "http://localhost:8080/uploads/photos/xxx.jpg",
      "fromGender": "FEMALE",
      "fromCity": "深圳市",
      "message": "你好",
      "status": "PENDING",
      "createdAt": "2024-12-07T09:00:00"
    }
  ]
}
```

---

### 5. 处理好友请求（接受）

**接口**: `PUT /api/friends/request/{id}`

**描述**: 接受或拒绝好友请求

**接受请求示例**:
```bash
curl -X PUT http://localhost:8080/api/friends/request/1 \
  -H "Authorization: Bearer YOUR_TOKEN" \
  -H "Content-Type: application/json" \
  -d '{
    "accept": true
  }'
```

**响应示例**:
```json
{
  "code": 200,
  "message": "已接受好友请求",
  "data": null
}
```

**拒绝请求示例**:
```bash
curl -X PUT http://localhost:8080/api/friends/request/1 \
  -H "Authorization: Bearer YOUR_TOKEN" \
  -H "Content-Type: application/json" \
  -d '{
    "accept": false
  }'
```

**响应示例**:
```json
{
  "code": 200,
  "message": "已拒绝好友请求",
  "data": null
}
```

**错误场景测试**:

1. **请求不存在**:
```json
{
  "code": 404,
  "message": "好友请求不存在"
}
```

2. **无权处理（不是发给自己的请求）**:
```json
{
  "code": 403,
  "message": "无权处理此请求"
}
```

3. **请求已被处理**:
```json
{
  "code": 400,
  "message": "该请求已被处理"
}
```

---

### 6. 获取好友列表

**接口**: `GET /api/friends`

**描述**: 获取当前用户的好友列表

**请求示例**:
```bash
curl -X GET http://localhost:8080/api/friends \
  -H "Authorization: Bearer YOUR_TOKEN"
```

**响应示例**:
```json
{
  "code": 200,
  "message": "获取成功",
  "data": [
    {
      "userId": 2,
      "nickname": "李四",
      "avatar": "http://localhost:8080/uploads/photos/xxx.jpg",
      "gender": "FEMALE",
      "city": "深圳市",
      "remark": "同事",
      "friendSince": "2024-12-01T10:00:00"
    },
    {
      "userId": 3,
      "nickname": "王五",
      "avatar": "http://localhost:8080/uploads/photos/yyy.jpg",
      "gender": "MALE",
      "city": "广州市",
      "remark": null,
      "friendSince": "2024-12-05T15:30:00"
    }
  ]
}
```

---

### 7. 删除好友

**接口**: `DELETE /api/friends/{friendId}`

**描述**: 删除指定好友

**请求示例**:
```bash
curl -X DELETE http://localhost:8080/api/friends/2 \
  -H "Authorization: Bearer YOUR_TOKEN"
```

**响应示例**:
```json
{
  "code": 200,
  "message": "已删除好友",
  "data": null
}
```

**错误场景**:
```json
{
  "code": 400,
  "message": "对方不是你的好友"
}
```

---

### 8. 更新好友备注

**接口**: `PUT /api/friends/{friendId}/remark`

**描述**: 更新好友备注

**请求示例**:
```bash
curl -X PUT "http://localhost:8080/api/friends/2/remark?remark=我的同事" \
  -H "Authorization: Bearer YOUR_TOKEN"
```

**响应示例**:
```json
{
  "code": 200,
  "message": "备注已更新",
  "data": null
}
```

**错误场景**:
```json
{
  "code": 400,
  "message": "对方不是你的好友"
}
```

---

### 9. 推荐好友

**接口**: `GET /api/friends/recommend`

**描述**: 获取推荐好友列表（基于兴趣标签和城市）

**请求示例**:
```bash
curl -X GET "http://localhost:8080/api/friends/recommend?limit=10" \
  -H "Authorization: Bearer YOUR_TOKEN"
```

**响应示例**:
```json
{
  "code": 200,
  "message": "获取成功",
  "data": [
    {
      "userId": 5,
      "nickname": "赵六",
      "avatar": "http://localhost:8080/uploads/photos/zzz.jpg",
      "gender": "MALE",
      "dateOfBirth": "1996-05-10",
      "city": "深圳市",
      "bio": "喜欢运动和音乐",
      "interests": ["运动", "音乐"]
    }
  ]
}
```

**推荐规则**:
1. 排除已经是好友的用户
2. 排除已发送请求的用户
3. 优先推荐共同兴趣多的用户
4. 优先推荐相同城市的用户

---

## 🧪 完整测试流程

### 场景1：用户A添加用户B为好友

```bash
# 1. 用户A登录
TOKEN_A=$(curl -X POST http://localhost:8080/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{"account":"13800138000","password":"password123"}' \
  | jq -r '.data.token')

# 2. 用户A搜索用户B
curl -X POST http://localhost:8080/api/friends/search \
  -H "Authorization: Bearer $TOKEN_A" \
  -H "Content-Type: application/json" \
  -d '{"keyword":"李四","page":1,"pageSize":20"}'

# 3. 用户A向用户B发送好友请求
curl -X POST http://localhost:8080/api/friends/request \
  -H "Authorization: Bearer $TOKEN_A" \
  -H "Content-Type: application/json" \
  -d '{"toUserId":2,"message":"你好，我想加你为好友"}'

# 4. 用户B登录
TOKEN_B=$(curl -X POST http://localhost:8080/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{"account":"13800138001","password":"password123"}' \
  | jq -r '.data.token')

# 5. 用户B查看收到的好友请求
curl -X GET http://localhost:8080/api/friends/requests/received \
  -H "Authorization: Bearer $TOKEN_B"

# 6. 用户B接受好友请求（假设请求ID为1）
curl -X PUT http://localhost:8080/api/friends/request/1 \
  -H "Authorization: Bearer $TOKEN_B" \
  -H "Content-Type: application/json" \
  -d '{"accept":true}'

# 7. 用户A查看好友列表
curl -X GET http://localhost:8080/api/friends \
  -H "Authorization: Bearer $TOKEN_A"

# 8. 用户B查看好友列表
curl -X GET http://localhost:8080/api/friends \
  -H "Authorization: Bearer $TOKEN_B"
```

### 场景2：好友推荐

```bash
# 1. 用户登录
TOKEN=$(curl -X POST http://localhost:8080/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{"account":"13800138000","password":"password123"}' \
  | jq -r '.data.token')

# 2. 获取推荐好友
curl -X GET "http://localhost:8080/api/friends/recommend?limit=10" \
  -H "Authorization: Bearer $TOKEN"
```

---

## ⚠️ 注意事项

### 1. 数据库准备
确保已执行数据库迁移脚本：
```bash
mysql -u root -p easychat < sql/friend_system_migration.sql
```

### 2. 测试数据准备
需要至少2个用户账号进行测试：
- 用户A: 13800138000 / password123
- 用户B: 13800138001 / password123

### 3. 好友关系验证
- 好友关系是双向的
- 删除好友时会同时删除双向关系
- 接受好友请求后会自动建立双向关系

### 4. 请求状态说明
- `PENDING`: 待处理
- `ACCEPTED`: 已接受
- `REJECTED`: 已拒绝

---

## 📊 测试检查清单

### 基础功能测试
- [ ] 用户搜索（昵称/手机号/ID）
- [ ] 发送好友请求
- [ ] 查看收到的请求
- [ ] 查看发送的请求
- [ ] 接受好友请求
- [ ] 拒绝好友请求
- [ ] 查看好友列表
- [ ] 删除好友
- [ ] 更新好友备注
- [ ] 推荐好友

### 异常场景测试
- [ ] 向自己发送请求
- [ ] 向已是好友的用户发送请求
- [ ] 重复发送请求
- [ ] 处理不存在的请求
- [ ] 处理他人的请求
- [ ] 重复处理同一请求
- [ ] 删除不存在的好友

### 边界测试
- [ ] 空关键词搜索
- [ ] 超大分页参数
- [ ] 特殊字符处理
- [ ] 并发请求处理

---

## 🐛 常见问题

### 1. Token过期
**问题**: 401 Unauthorized  
**解决**: 重新登录获取新Token

### 2. 用户不存在
**问题**: 404 用户不存在  
**解决**: 确认目标用户ID正确，且用户已注册

### 3. 数据库连接失败
**问题**: 500 Internal Server Error  
**解决**: 检查数据库连接配置和服务状态

### 4. 好友关系不一致
**问题**: 单向好友关系  
**解决**: 检查事务是否正常提交，确保双向插入成功

---

## 📈 性能测试建议

### 1. 并发测试
使用 Apache JMeter 或 Gatling 进行并发测试：
- 同时发送多个好友请求
- 并发处理好友请求
- 大量用户搜索

### 2. 压力测试
- 测试好友列表查询性能（大量好友）
- 测试推荐算法性能
- 测试搜索功能性能

### 3. 数据库优化
- 检查索引使用情况
- 分析慢查询
- 优化复杂查询

---

**测试完成后，请记录测试结果并报告任何发现的问题！** ✅
