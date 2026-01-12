# 用户资料管理 API 测试指南

## 📋 前置条件

1. 启动应用：`mvn spring-boot:run`
2. 确保数据库已创建并运行
3. 先登录获取 Access Token

## 🔐 获取 Token

```http
POST http://localhost:8080/api/auth/login
Content-Type: application/json

{
  "account": "13800138000",
  "password": "password123"
}
```

**响应：**
```json
{
  "code": 200,
  "data": {
    "accessToken": "eyJhbGci...",
    "userId": 1
  }
}
```

将 `accessToken` 保存，后续请求都需要携带。

## 📝 API 测试用例

### 1. 更新用户资料

**首次创建资料：**

```http
PUT http://localhost:8080/api/profile/me
Authorization: Bearer {accessToken}
Content-Type: application/json

{
  "nickname": "张三",
  "gender": "MALE",
  "dateOfBirth": "1995-01-01",
  "city": "深圳市",
  "bio": "热爱生活，喜欢交友",
  "interests": ["运动", "音乐", "旅游", "美食"]
}
```

**成功响应：**
```json
{
  "code": 200,
  "message": "更新成功",
  "data": {
    "userId": 1,
    "nickname": "张三",
    "gender": "MALE",
    "dateOfBirth": "1995-01-01",
    "city": "深圳市",
    "bio": "热爱生活，喜欢交友",
    "photos": [],
    "interests": ["运动", "音乐", "旅游", "美食"]
  }
}
```

### 2. 获取当前用户资料

```http
GET http://localhost:8080/api/profile/me
Authorization: Bearer {accessToken}
```

**成功响应：**
```json
{
  "code": 200,
  "message": "获取成功",
  "data": {
    "userId": 1,
    "nickname": "张三",
    "gender": "MALE",
    "dateOfBirth": "1995-01-01",
    "city": "深圳市",
    "bio": "热爱生活，喜欢交友",
    "photos": [],
    "interests": ["运动", "音乐", "旅游", "美食"]
  }
}
```

### 3. 获取其他用户资料

```http
GET http://localhost:8080/api/profile/2
Authorization: Bearer {accessToken}
```

**成功响应：** 同上

**失败响应（用户不存在）：**
```json
{
  "code": 404,
  "message": "用户资料不存在"
}
```

### 4. 上传照片

```http
POST http://localhost:8080/api/profile/photo
Authorization: Bearer {accessToken}
Content-Type: multipart/form-data

file: [选择图片文件]
```

**使用 cURL：**
```bash
curl -X POST http://localhost:8080/api/profile/photo \
  -H "Authorization: Bearer {accessToken}" \
  -F "file=@/path/to/photo.jpg"
```

**成功响应：**
```json
{
  "code": 200,
  "message": "上传成功",
  "data": "http://localhost:8080/uploads/photos/550e8400-e29b-41d4-a716-446655440000.jpg"
}
```

**失败响应（文件过大）：**
```json
{
  "code": 400,
  "message": "文件大小不能超过 10MB"
}
```

**失败响应（文件类型错误）：**
```json
{
  "code": 400,
  "message": "只能上传图片文件"
}
```

**失败响应（照片数量超限）：**
```json
{
  "code": 400,
  "message": "最多只能上传9张照片"
}
```

### 5. 删除照片

```http
DELETE http://localhost:8080/api/profile/photo?photoUrl=http://localhost:8080/uploads/photos/550e8400-e29b-41d4-a716-446655440000.jpg
Authorization: Bearer {accessToken}
```

**成功响应：**
```json
{
  "code": 200,
  "message": "删除成功",
  "data": null
}
```

## 🧪 完整测试流程

### 使用 IDEA HTTP Client

创建文件 `profile-test.http`：

```http
### 变量定义
@baseUrl = http://localhost:8080
@token = eyJhbGci...  # 替换为实际的 token

### 1. 登录获取 Token
POST {{baseUrl}}/api/auth/login
Content-Type: application/json

{
  "account": "13800138000",
  "password": "password123"
}

> {%
    client.global.set("token", response.body.data.accessToken);
%}

### 2. 更新资料
PUT {{baseUrl}}/api/profile/me
Authorization: Bearer {{token}}
Content-Type: application/json

{
  "nickname": "张三",
  "gender": "MALE",
  "dateOfBirth": "1995-01-01",
  "city": "深圳市",
  "bio": "热爱生活，喜欢交友",
  "interests": ["运动", "音乐", "旅游", "美食"]
}

### 3. 获取当前用户资料
GET {{baseUrl}}/api/profile/me
Authorization: Bearer {{token}}

### 4. 上传照片
POST {{baseUrl}}/api/profile/photo
Authorization: Bearer {{token}}
Content-Type: multipart/form-data; boundary=WebAppBoundary

--WebAppBoundary
Content-Disposition: form-data; name="file"; filename="photo.jpg"
Content-Type: image/jpeg

< ./test-photo.jpg
--WebAppBoundary--

### 5. 再次获取资料（查看照片）
GET {{baseUrl}}/api/profile/me
Authorization: Bearer {{token}}

### 6. 删除照片
DELETE {{baseUrl}}/api/profile/photo?photoUrl=http://localhost:8080/uploads/photos/xxx.jpg
Authorization: Bearer {{token}}

### 7. 查看其他用户资料
GET {{baseUrl}}/api/profile/2
Authorization: Bearer {{token}}
```

## ⚠️ 注意事项

### 1. 文件上传限制

- 最大文件大小：10MB
- 支持格式：JPG、JPEG、PNG、GIF、WEBP
- 最多上传 9 张照片

### 2. 字段验证

**nickname（昵称）：**
- 必填
- 长度：2-50 个字符

**gender（性别）：**
- 可选值：MALE、FEMALE、OTHER
- 必须是这三个值之一

**dateOfBirth（出生日期）：**
- 必须是过去的日期
- 格式：YYYY-MM-DD

**city（城市）：**
- 最大长度：50 个字符

**bio（个人简介）：**
- 最大长度：500 个字符

**interests（兴趣标签）：**
- 最多 10 个标签
- 每个标签会自动创建或关联

### 3. 权限控制

- 只能更新自己的资料
- 可以查看其他用户的资料
- 只能上传/删除自己的照片

### 4. 文件存储

- 文件存储路径：`d:/uploads/easychat/photos/`
- 访问URL：`http://localhost:8080/uploads/photos/{filename}`
- 文件名使用 UUID 生成，避免冲突

## 🐛 常见问题

### Q1: 上传照片失败，提示"请先完善基本资料"

**原因：** 用户还没有创建资料

**解决：** 先调用更新资料接口创建基本资料

### Q2: 照片上传成功但无法访问

**原因：** 文件存储路径不存在或配置错误

**解决：** 
1. 检查 `application.yml` 中的 `file.upload.path` 配置
2. 确保目录存在且有写入权限
3. 检查 `ResourceConfig` 是否正确配置

### Q3: 获取资料时 interests 为空

**原因：** 数据库中没有兴趣标签数据

**解决：** 调用更新资料接口，传入 interests 数组

### Q4: 删除照片后仍然可以访问

**原因：** 文件删除失败

**解决：** 检查文件路径和权限

## 📊 数据库验证

### 查看资料表

```sql
SELECT * FROM t_profile WHERE user_id = 1;
```

### 查看兴趣标签

```sql
SELECT i.* FROM t_interest i
JOIN t_user_interest ui ON i.id = ui.interest_id
WHERE ui.user_id = 1;
```

### 查看所有标签

```sql
SELECT * FROM t_interest;
```

## 🎯 测试检查清单

- [ ] 登录获取 Token
- [ ] 创建用户资料
- [ ] 获取当前用户资料
- [ ] 更新用户资料
- [ ] 上传第一张照片
- [ ] 上传多张照片
- [ ] 获取资料查看照片列表
- [ ] 删除照片
- [ ] 查看其他用户资料
- [ ] 测试各种验证错误（昵称太短、性别错误等）
- [ ] 测试文件上传限制（大小、格式、数量）

## 🚀 下一步

完成测试后，可以继续开发：

1. 添加头像单独上传接口
2. 添加资料搜索功能
3. 添加资料推荐功能
4. 添加资料隐私设置

---

**测试愉快！** 🎉
