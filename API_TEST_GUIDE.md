# API 测试指南

本文档提供了重构后的登录注册和验证码功能的API测试示例。

## 环境准备

确保应用已启动，默认端口为 8080。

## 1. 用户注册

### 请求
```bash
POST http://localhost:8080/api/auth/register
Content-Type: application/json

{
  "account": "13800138000",
  "password": "password123"
}
```

### 响应
```json
{
  "code": 200,
  "message": "注册成功",
  "data": {
    "accessToken": "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...",
    "refreshToken": "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...",
    "userId": 1,
    "account": "13800138000"
  }
}
```

## 2. 用户登录

### 请求
```bash
POST http://localhost:8080/api/auth/login
Content-Type: application/json

{
  "account": "13800138000",
  "password": "password123"
}
```

### 响应
```json
{
  "code": 200,
  "message": "登录成功",
  "data": {
    "accessToken": "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...",
    "refreshToken": "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...",
    "userId": 1,
    "account": "13800138000"
  }
}
```

## 3. 发送验证码（新功能）

### 使用手机号发送
```bash
POST http://localhost:8080/api/auth/captcha/send?account=13800138000
```

### 使用邮箱发送
```bash
POST http://localhost:8080/api/auth/captcha/send?account=user@example.com
```

### 响应
```json
{
  "code": 200,
  "message": "验证码已发送",
  "data": null
}
```

**注意：** 开发环境下，验证码会在日志中打印出来，方便测试。

## 4. 重置密码（完善功能）

### 请求
```bash
POST http://localhost:8080/api/auth/password/reset
Content-Type: application/json

{
  "account": "13800138000",
  "captcha": "123456",
  "newPassword": "newPassword123"
}
```

### 成功响应
```json
{
  "code": 200,
  "message": "密码重置成功",
  "data": null
}
```

### 错误响应 - 验证码错误
```json
{
  "code": 400,
  "message": "验证码错误或已过期",
  "data": null
}
```

### 错误响应 - 账号不存在
```json
{
  "code": 404,
  "message": "账号不存在",
  "data": null
}
```

## 5. 刷新令牌

### 请求
```bash
POST http://localhost:8080/api/auth/refresh
Refresh-Token: eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...
```

### 响应
```json
{
  "code": 200,
  "message": "令牌刷新成功",
  "data": {
    "accessToken": "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...",
    "refreshToken": "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...",
    "userId": 1,
    "account": "13800138000"
  }
}
```

## 6. 用户登出

### 请求
```bash
POST http://localhost:8080/api/auth/logout
Authorization: Bearer eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...
```

### 响应
```json
{
  "code": 200,
  "message": "登出成功",
  "data": null
}
```

## 完整测试流程

### 场景1：新用户注册并登录
```bash
# 1. 注册
POST http://localhost:8080/api/auth/register
{
  "account": "13900139000",
  "password": "password123"
}

# 2. 登出
POST http://localhost:8080/api/auth/logout
Authorization: Bearer {accessToken}

# 3. 重新登录
POST http://localhost:8080/api/auth/login
{
  "account": "13900139000",
  "password": "password123"
}
```

### 场景2：忘记密码重置
```bash
# 1. 发送验证码
POST http://localhost:8080/api/auth/captcha/send?account=13900139000

# 2. 查看日志获取验证码（开发环境）
# 日志输出: 发送短信验证码到手机号: 13900139000, 验证码: 123456

# 3. 重置密码
POST http://localhost:8080/api/auth/password/reset
{
  "account": "13900139000",
  "captcha": "123456",
  "newPassword": "newPassword456"
}

# 4. 使用新密码登录
POST http://localhost:8080/api/auth/login
{
  "account": "13900139000",
  "password": "newPassword456"
}
```

### 场景3：使用邮箱注册
```bash
# 1. 注册
POST http://localhost:8080/api/auth/register
{
  "account": "test@example.com",
  "password": "password123"
}

# 2. 登录
POST http://localhost:8080/api/auth/login
{
  "account": "test@example.com",
  "password": "password123"
}
```

## 错误处理测试

### 测试验证码过期
```bash
# 1. 发送验证码
POST http://localhost:8080/api/auth/captcha/send?account=13900139000

# 2. 等待5分钟后尝试使用验证码
POST http://localhost:8080/api/auth/password/reset
{
  "account": "13900139000",
  "captcha": "123456",
  "newPassword": "newPassword456"
}

# 预期响应：
{
  "code": 400,
  "message": "验证码错误或已过期"
}
```

### 测试账号已存在
```bash
# 1. 注册第一次
POST http://localhost:8080/api/auth/register
{
  "account": "13900139000",
  "password": "password123"
}

# 2. 使用相同账号再次注册
POST http://localhost:8080/api/auth/register
{
  "account": "13900139000",
  "password": "password456"
}

# 预期响应：
{
  "code": 400,
  "message": "该手机号已被注册"
}
```

### 测试密码错误
```bash
POST http://localhost:8080/api/auth/login
{
  "account": "13900139000",
  "password": "wrongPassword"
}

# 预期响应：
{
  "code": 401,
  "message": "账号或密码错误"
}
```

## 使用 Postman 测试

1. 导入以下环境变量：
   - `baseUrl`: `http://localhost:8080`
   - `accessToken`: 登录后获取的访问令牌
   - `refreshToken`: 登录后获取的刷新令牌

2. 创建请求集合，包含所有上述API

3. 使用 Pre-request Script 自动设置 Authorization header：
```javascript
pm.request.headers.add({
    key: 'Authorization',
    value: 'Bearer ' + pm.environment.get('accessToken')
});
```

## 使用 cURL 测试

### 注册
```bash
curl -X POST http://localhost:8080/api/auth/register \
  -H "Content-Type: application/json" \
  -d '{"account":"13900139000","password":"password123"}'
```

### 登录
```bash
curl -X POST http://localhost:8080/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{"account":"13900139000","password":"password123"}'
```

### 发送验证码
```bash
curl -X POST "http://localhost:8080/api/auth/captcha/send?account=13900139000"
```

### 重置密码
```bash
curl -X POST http://localhost:8080/api/auth/password/reset \
  -H "Content-Type: application/json" \
  -d '{"account":"13900139000","captcha":"123456","newPassword":"newPassword456"}'
```

## 注意事项

1. **验证码有效期**：验证码在Redis中存储5分钟后自动过期
2. **开发环境**：验证码会在日志中打印，方便测试
3. **生产环境**：需要集成真实的短信/邮件服务
4. **安全建议**：
   - 添加验证码发送频率限制
   - 添加验证码重试次数限制
   - 使用HTTPS传输敏感信息
   - 实施IP限流策略
