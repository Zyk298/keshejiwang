# EasyChat API 接口文档

## 基础信息

- **Base URL**: `http://localhost:8080`
- **API 前缀**: `/api`
- **认证方式**: JWT Bearer Token
- **Content-Type**: `application/json`

## 统一响应格式

所有 API 响应都遵循以下格式：

```json
{
  "code": 200,
  "message": "操作成功",
  "data": {}
}
```

### 响应字段说明

| 字段 | 类型 | 说明 |
|------|------|------|
| code | Integer | 状态码，200 表示成功，其他表示失败 |
| message | String | 响应消息 |
| data | Object | 响应数据，根据接口不同而变化 |

### 状态码说明

| 状态码 | 说明 |
|--------|------|
| 200 | 操作成功 |
| 400 | 请求参数错误 |
| 401 | 未认证或令牌无效 |
| 403 | 无权限访问 |
| 404 | 资源不存在 |
| 500 | 服务器内部错误 |

## 认证说明

### 获取 Token

通过登录或注册接口获取 `accessToken` 和 `refreshToken`。

### 使用 Token

在需要认证的接口请求头中添加：

```
Authorization: Bearer {accessToken}
```

### Token 刷新

当 `accessToken` 过期时，使用 `refreshToken` 刷新：

```
Refresh-Token: {refreshToken}
```

## API 接口列表

### 1. 认证相关接口

#### 1.1 用户注册

**接口地址**: `POST /api/auth/register`

**是否需要认证**: 否

**请求参数**:

```json
{
  "account": "13800138000",
  "password": "123456",
  "captcha": "1234"
}
```

| 参数 | 类型 | 必填 | 说明 |
|------|------|------|------|
| account | String | 是 | 手机号或邮箱 |
| password | String | 是 | 密码，长度 6-20 位 |
| captcha | String | 否 | 验证码（可选） |

**响应示例**:

```json
{
  "code": 200,
  "message": "注册成功",
  "data": {
    "accessToken": "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...",
    "refreshToken": "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...",
    "tokenType": "Bearer",
    "userId": 1,
    "account": "13800138000"
  }
}
```

**错误响应**:

```json
{
  "code": 400,
  "message": "该手机号已被注册"
}
```

---

#### 1.2 用户登录

**接口地址**: `POST /api/auth/login`

**是否需要认证**: 否

**请求参数**:

```json
{
  "account": "13800138000",
  "password": "123456"
}
```

| 参数 | 类型 | 必填 | 说明 |
|------|------|------|------|
| account | String | 是 | 手机号或邮箱 |
| password | String | 是 | 密码 |

**响应示例**:

```json
{
  "code": 200,
  "message": "登录成功",
  "data": {
    "accessToken": "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...",
    "refreshToken": "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...",
    "tokenType": "Bearer",
    "userId": 1,
    "account": "13800138000"
  }
}
```

**错误响应**:

```json
{
  "code": 401,
  "message": "账号或密码错误"
}
```

---

#### 1.3 刷新令牌

**接口地址**: `POST /api/auth/refresh`

**是否需要认证**: 否

**请求头**:

```
Refresh-Token: {refreshToken}
```

**响应示例**:

```json
{
  "code": 200,
  "message": "令牌刷新成功",
  "data": {
    "accessToken": "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...",
    "refreshToken": "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...",
    "tokenType": "Bearer",
    "userId": 1,
    "account": "13800138000"
  }
}
```

**错误响应**:

```json
{
  "code": 401,
  "message": "刷新令牌无效或已过期"
}
```

---

#### 1.4 用户登出

**接口地址**: `POST /api/auth/logout`

**是否需要认证**: 是

**请求头**:

```
Authorization: Bearer {accessToken}
```

**响应示例**:

```json
{
  "code": 200,
  "message": "登出成功",
  "data": null
}
```

---

#### 1.5 忘记密码（发送验证码）

**接口地址**: `POST /api/auth/forgot-password`

**是否需要认证**: 否

**请求参数**:

| 参数 | 类型 | 必填 | 说明 |
|------|------|------|------|
| account | String | 是 | 手机号或邮箱（Query 参数） |

**请求示例**:

```
POST /api/auth/forgot-password?account=13800138000
```

**响应示例**:

```json
{
  "code": 200,
  "message": "验证码已发送",
  "data": null
}
```

**注意**: 此接口目前为预留接口，验证码发送逻辑待实现。

---

#### 1.6 重置密码

**接口地址**: `POST /api/auth/reset-password`

**是否需要认证**: 否

**请求参数**:

```json
{
  "account": "13800138000",
  "captcha": "1234",
  "newPassword": "newpassword123"
}
```

| 参数 | 类型 | 必填 | 说明 |
|------|------|------|------|
| account | String | 是 | 手机号或邮箱 |
| captcha | String | 是 | 验证码 |
| newPassword | String | 是 | 新密码，长度 6-20 位 |

**响应示例**:

```json
{
  "code": 200,
  "message": "密码重置成功",
  "data": null
}
```

**注意**: 此接口的验证码验证逻辑待完善。

---

### 2. 用户相关接口

#### 2.1 注销账号

**接口地址**: `DELETE /api/user/account`

**是否需要认证**: 是

**请求头**:

```
Authorization: Bearer {accessToken}
```

**响应示例**:

```json
{
  "code": 200,
  "message": "账号注销成功",
  "data": null
}
```

---

## 错误处理

### 参数验证错误

当请求参数不符合要求时，返回 400 状态码：

```json
{
  "code": 400,
  "message": "参数验证失败",
  "data": {
    "account": "账号格式不正确，请输入手机号或邮箱",
    "password": "密码长度必须在6-20位之间"
  }
}
```

### 认证错误

当 Token 无效或已过期时，返回 401 状态码：

```json
{
  "code": 401,
  "message": "令牌无效或已过期"
}
```

### 业务错误

当业务逻辑处理失败时，返回相应的错误码和消息：

```json
{
  "code": 400,
  "message": "该手机号已被注册"
}
```

---

## 账号格式说明

### 手机号格式

- 11 位数字
- 以 1 开头
- 第二位数字为 3-9

示例: `13800138000`

### 邮箱格式

- 标准邮箱格式
- 包含 @ 符号和域名

示例: `user@example.com`

---

## 注意事项

1. **Token 有效期**:
   - `accessToken`: 24 小时
   - `refreshToken`: 7 天

2. **密码要求**:
   - 长度: 6-20 位
   - 建议包含字母、数字和特殊字符

3. **CORS 配置**:
   - 当前配置允许所有来源（开发环境）
   - 生产环境需要配置具体的允许来源

4. **接口版本**:
   - 当前版本: v1
   - 后续如有重大变更，会通过版本号区分

---

## 更新日志

### 2024-01-XX
- 初始版本发布
- 实现用户注册、登录、登出功能
- 实现 JWT 令牌认证
- 实现令牌刷新机制
- 实现密码重置功能（验证码逻辑待完善）
- 实现账号注销功能
