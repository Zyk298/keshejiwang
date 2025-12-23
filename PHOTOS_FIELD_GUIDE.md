# Photos 字段使用说明

## 📋 设计方案

### 当前实现

`t_profile` 表中的 `photos` 字段用于存储**用户的所有照片URL列表**，采用 JSON 格式存储。

### 头像处理方式

**photos 列表的第一张照片作为用户头像**

- `photos[0]` = 主头像
- `photos[1-8]` = 其他照片
- 最多支持 9 张照片

### ProfileDTO 结构

```java
public class ProfileDTO {
    private Long userId;
    private String nickname;
    private String avatar;        // 头像URL（从photos[0]提取）
    private String gender;
    private LocalDate dateOfBirth;
    private String city;
    private String bio;
    private List<String> photos;  // 所有照片列表（包含头像）
    private List<String> interests;
}
```

## 🎯 使用示例

### 1. 上传第一张照片（作为头像）

```http
POST /api/profile/photo
Authorization: Bearer {token}
Content-Type: multipart/form-data

file: [选择图片]
```

**响应：**
```json
{
  "code": 200,
  "message": "上传成功",
  "data": "http://localhost:8080/uploads/photos/uuid-1.jpg"
}
```

### 2. 查看资料

```http
GET /api/profile/me
Authorization: Bearer {token}
```

**响应：**
```json
{
  "code": 200,
  "data": {
    "userId": 1,
    "nickname": "张三",
    "avatar": "http://localhost:8080/uploads/photos/uuid-1.jpg",  // 第一张照片
    "photos": [
      "http://localhost:8080/uploads/photos/uuid-1.jpg"  // 所有照片列表
    ]
  }
}
```

### 3. 上传更多照片

```http
POST /api/profile/photo
Authorization: Bearer {token}
Content-Type: multipart/form-data

file: [选择第二张图片]
```

**查看资料：**
```json
{
  "code": 200,
  "data": {
    "userId": 1,
    "avatar": "http://localhost:8080/uploads/photos/uuid-1.jpg",  // 仍然是第一张
    "photos": [
      "http://localhost:8080/uploads/photos/uuid-1.jpg",  // 头像
      "http://localhost:8080/uploads/photos/uuid-2.jpg"   // 第二张照片
    ]
  }
}
```

## 💡 优势

### 1. 灵活性
- 用户可以有多张照片
- 第一张自动作为头像
- 可以展示照片墙

### 2. 简单性
- 不需要修改数据库
- 代码实现简单
- 前端处理方便

### 3. 扩展性
- 未来可以添加"设置为头像"功能
- 可以支持照片排序
- 可以添加照片标签

## 🔄 如果需要单独的头像字段

如果你确实需要一个独立的 `avatar` 字段，可以按以下步骤修改：

### 方案 A：修改数据库（推荐用于新项目）

1. **添加 avatar 字段**
```sql
ALTER TABLE t_profile ADD COLUMN avatar VARCHAR(255) COMMENT '头像URL';
```

2. **修改 Profile 实体**
```java
public class Profile {
    private String avatar;  // 新增
    private String photos;  // 保留，用于其他照片
}
```

3. **修改 ProfileMapper**
```java
@Update("UPDATE t_profile SET avatar = #{avatar}, ... WHERE user_id = #{userId}")
int update(Profile profile);
```

### 方案 B：保持当前设计（推荐）

**优点：**
- ✅ 不需要修改数据库
- ✅ 代码已经实现
- ✅ 灵活性更高

**使用方式：**
- 前端显示头像时使用 `avatar` 字段
- 前端显示照片墙时使用 `photos` 列表
- 第一张照片既是头像，也在照片列表中

## 📱 前端使用建议

### 显示头像

```javascript
// 使用 avatar 字段
<img src={profile.avatar} alt="头像" />
```

### 显示照片墙

```javascript
// 使用 photos 列表
{profile.photos.map((photo, index) => (
  <img key={index} src={photo} alt={`照片${index + 1}`} />
))}
```

### 更换头像

```javascript
// 方式1：删除第一张，重新上传（新照片会成为第一张）
deletePhoto(photos[0]);
uploadPhoto(newPhoto);

// 方式2：上传新照片后，调整顺序（需要额外实现）
// 这需要添加一个"设置为头像"的接口
```

## 🎨 推荐的完整流程

### 用户首次设置资料

1. 填写基本信息（昵称、性别等）
2. 上传头像（第一张照片）
3. 可选：上传更多照片

### 用户更新头像

**方式 1：替换第一张照片**
```
1. 删除当前头像（photos[0]）
2. 上传新头像
3. 新照片自动成为第一张
```

**方式 2：从现有照片中选择**
```
1. 调用"设置为头像"接口（需要实现）
2. 将选中的照片移到第一位
```

## 📊 数据库存储示例

### photos 字段内容

```json
[
  "http://localhost:8080/uploads/photos/uuid-1.jpg",
  "http://localhost:8080/uploads/photos/uuid-2.jpg",
  "http://localhost:8080/uploads/photos/uuid-3.jpg"
]
```

### 对应的 ProfileDTO

```json
{
  "avatar": "http://localhost:8080/uploads/photos/uuid-1.jpg",
  "photos": [
    "http://localhost:8080/uploads/photos/uuid-1.jpg",
    "http://localhost:8080/uploads/photos/uuid-2.jpg",
    "http://localhost:8080/uploads/photos/uuid-3.jpg"
  ]
}
```

## ✅ 总结

**当前方案（推荐）：**
- `photos` 字段存储所有照片（JSON数组）
- `photos[0]` 作为头像
- `ProfileDTO.avatar` 从 `photos[0]` 提取
- 简单、灵活、无需修改数据库

**这个方案完全满足你的需求：保存头像图片路径！** 🎉
