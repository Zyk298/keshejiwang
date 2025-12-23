# 好友系统开发计划

## 📋 概述

好友系统是EasyChat的核心社交功能，允许用户建立和管理好友关系。本文档详细规划了好友系统的实现方案。

---

## 🎯 功能需求

### 1. 核心功能
- ✅ 用户搜索（昵称/手机号/用户ID）
- ✅ 发送好友请求
- ✅ 接受/拒绝好友请求
- ✅ 删除好友
- ✅ 好友列表查询
- ✅ 好友请求列表
- ✅ 好友备注

### 2. 增强功能
- ✅ 推荐好友（基于兴趣标签、地区）
- ✅ 好友数量统计
- ✅ 请求消息
- ⏳ 附近的人（可选）

---

## 📊 数据库设计

### 1. 好友关系表 (t_friend)

```sql
CREATE TABLE t_friend (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '主键',
    user_id BIGINT NOT NULL COMMENT '用户ID',
    friend_id BIGINT NOT NULL COMMENT '好友ID',
    remark VARCHAR(50) COMMENT '好友备注',
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '添加时间',
    UNIQUE KEY uk_user_friend (user_id, friend_id),
    INDEX idx_user_id (user_id),
    INDEX idx_friend_id (friend_id),
    FOREIGN KEY (user_id) REFERENCES t_user(id) ON DELETE CASCADE,
    FOREIGN KEY (friend_id) REFERENCES t_user(id) ON DELETE CASCADE
) COMMENT '好友关系表';
```

**设计说明：**
- 双向存储：A添加B为好友时，需要插入两条记录（A->B 和 B->A）
- 唯一约束：防止重复添加
- 索引优化：user_id 和 friend_id 都需要索引
- 级联删除：用户删除时自动删除好友关系

### 2. 好友请求表 (t_friend_request)

```sql
CREATE TABLE t_friend_request (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '主键',
    from_user_id BIGINT NOT NULL COMMENT '发起者ID',
    to_user_id BIGINT NOT NULL COMMENT '接收者ID',
    message VARCHAR(200) COMMENT '请求消息',
    status VARCHAR(20) NOT NULL DEFAULT 'PENDING' COMMENT '状态：PENDING/ACCEPTED/REJECTED',
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    updated_at TIMESTAMP NULL ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    UNIQUE KEY uk_from_to (from_user_id, to_user_id),
    INDEX idx_to_user_status (to_user_id, status),
    INDEX idx_from_user (from_user_id),
    FOREIGN KEY (from_user_id) REFERENCES t_user(id) ON DELETE CASCADE,
    FOREIGN KEY (to_user_id) REFERENCES t_user(id) ON DELETE CASCADE
) COMMENT '好友请求表';
```

**设计说明：**
- 状态管理：PENDING（待处理）、ACCEPTED（已接受）、REJECTED（已拒绝）
- 唯一约束：同一对用户只能有一个未处理的请求
- 复合索引：优化接收者查询待处理请求的场景

---

## 🏗️ 代码结构

### 1. 实体类 (Entity)

#### Friend.java
```java
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Friend {
    private Long id;
    private Long userId;
    private Long friendId;
    private String remark;
    private LocalDateTime createdAt;
}
```

#### FriendRequest.java
```java
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class FriendRequest {
    private Long id;
    private Long fromUserId;
    private Long toUserId;
    private String message;
    private FriendRequestStatus status;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
```

#### FriendRequestStatus.java (枚举)
```java
public enum FriendRequestStatus {
    PENDING("待处理"),
    ACCEPTED("已接受"),
    REJECTED("已拒绝");
    
    private final String description;
}
```

### 2. DTO

#### FriendDTO.java
```java
@Data
@Builder
public class FriendDTO {
    private Long userId;
    private String nickname;
    private String avatar;
    private String gender;
    private String city;
    private String remark;
    private LocalDateTime friendSince;
}
```

#### FriendRequestDTO.java
```java
@Data
@Builder
public class FriendRequestDTO {
    private Long requestId;
    private Long fromUserId;
    private String fromNickname;
    private String fromAvatar;
    private String message;
    private FriendRequestStatus status;
    private LocalDateTime createdAt;
}
```

#### SendFriendRequestRequest.java
```java
@Data
public class SendFriendRequestRequest {
    @NotNull(message = "目标用户ID不能为空")
    private Long toUserId;
    
    @Size(max = 200, message = "请求消息不能超过200字")
    private String message;
}
```

#### HandleFriendRequestRequest.java
```java
@Data
public class HandleFriendRequestRequest {
    @NotNull(message = "请求ID不能为空")
    private Long requestId;
    
    @NotNull(message = "操作类型不能为空")
    private Boolean accept; // true=接受, false=拒绝
}
```

#### SearchUserRequest.java
```java
@Data
public class SearchUserRequest {
    @NotBlank(message = "搜索关键词不能为空")
    private String keyword; // 昵称/手机号/用户ID
    
    private Integer page = 1;
    private Integer pageSize = 20;
}
```

### 3. Mapper

#### FriendMapper.java
```java
@Mapper
public interface FriendMapper {
    
    // 插入好友关系
    @Insert("INSERT INTO t_friend (user_id, friend_id, remark) VALUES (#{userId}, #{friendId}, #{remark})")
    void insert(Friend friend);
    
    // 删除好友关系
    @Delete("DELETE FROM t_friend WHERE user_id = #{userId} AND friend_id = #{friendId}")
    void delete(@Param("userId") Long userId, @Param("friendId") Long friendId);
    
    // 更新好友备注
    @Update("UPDATE t_friend SET remark = #{remark} WHERE user_id = #{userId} AND friend_id = #{friendId}")
    void updateRemark(@Param("userId") Long userId, @Param("friendId") Long friendId, @Param("remark") String remark);
    
    // 检查是否是好友
    @Select("SELECT COUNT(*) FROM t_friend WHERE user_id = #{userId} AND friend_id = #{friendId}")
    int isFriend(@Param("userId") Long userId, @Param("friendId") Long friendId);
    
    // 查询好友列表（需要关联用户资料）
    List<FriendDTO> findFriendsByUserId(@Param("userId") Long userId);
    
    // 统计好友数量
    @Select("SELECT COUNT(*) FROM t_friend WHERE user_id = #{userId}")
    int countFriends(@Param("userId") Long userId);
}
```

#### FriendRequestMapper.java
```java
@Mapper
public interface FriendRequestMapper {
    
    // 插入好友请求
    @Insert("INSERT INTO t_friend_request (from_user_id, to_user_id, message, status) " +
            "VALUES (#{fromUserId}, #{toUserId}, #{message}, #{status})")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    void insert(FriendRequest request);
    
    // 更新请求状态
    @Update("UPDATE t_friend_request SET status = #{status}, updated_at = NOW() WHERE id = #{id}")
    void updateStatus(@Param("id") Long id, @Param("status") String status);
    
    // 根据ID查询请求
    @Select("SELECT * FROM t_friend_request WHERE id = #{id}")
    FriendRequest findById(@Param("id") Long id);
    
    // 检查是否存在待处理的请求
    @Select("SELECT COUNT(*) FROM t_friend_request " +
            "WHERE from_user_id = #{fromUserId} AND to_user_id = #{toUserId} AND status = 'PENDING'")
    int hasPendingRequest(@Param("fromUserId") Long fromUserId, @Param("toUserId") Long toUserId);
    
    // 查询收到的好友请求
    List<FriendRequestDTO> findReceivedRequests(@Param("userId") Long userId, @Param("status") String status);
    
    // 查询发送的好友请求
    List<FriendRequestDTO> findSentRequests(@Param("userId") Long userId, @Param("status") String status);
}
```

### 4. Service

#### FriendService.java
```java
public interface FriendService {
    
    /**
     * 搜索用户
     */
    List<ProfileDTO> searchUsers(String keyword, Integer page, Integer pageSize);
    
    /**
     * 发送好友请求
     */
    void sendFriendRequest(Long fromUserId, Long toUserId, String message);
    
    /**
     * 处理好友请求
     */
    void handleFriendRequest(Long requestId, Long userId, boolean accept);
    
    /**
     * 删除好友
     */
    void deleteFriend(Long userId, Long friendId);
    
    /**
     * 获取好友列表
     */
    List<FriendDTO> getFriendList(Long userId);
    
    /**
     * 获取收到的好友请求
     */
    List<FriendRequestDTO> getReceivedRequests(Long userId);
    
    /**
     * 获取发送的好友请求
     */
    List<FriendRequestDTO> getSentRequests(Long userId);
    
    /**
     * 更新好友备注
     */
    void updateRemark(Long userId, Long friendId, String remark);
    
    /**
     * 推荐好友
     */
    List<ProfileDTO> recommendFriends(Long userId, Integer limit);
}
```

### 5. Controller

#### FriendController.java
```java
@RestController
@RequestMapping("/api/friends")
@RequiredArgsConstructor
public class FriendController {
    
    private final FriendService friendService;
    
    /**
     * 搜索用户
     */
    @PostMapping("/search")
    public ApiResponse<List<ProfileDTO>> searchUsers(@Valid @RequestBody SearchUserRequest request) {
        List<ProfileDTO> users = friendService.searchUsers(
            request.getKeyword(), 
            request.getPage(), 
            request.getPageSize()
        );
        return ApiResponse.success("搜索成功", users);
    }
    
    /**
     * 发送好友请求
     */
    @PostMapping("/request")
    public ApiResponse<Void> sendFriendRequest(@Valid @RequestBody SendFriendRequestRequest request) {
        Long userId = UserContext.getUserId();
        friendService.sendFriendRequest(userId, request.getToUserId(), request.getMessage());
        return ApiResponse.success("好友请求已发送", null);
    }
    
    /**
     * 处理好友请求
     */
    @PutMapping("/request/{id}")
    public ApiResponse<Void> handleFriendRequest(
            @PathVariable Long id,
            @Valid @RequestBody HandleFriendRequestRequest request) {
        Long userId = UserContext.getUserId();
        friendService.handleFriendRequest(id, userId, request.getAccept());
        return ApiResponse.success(request.getAccept() ? "已接受好友请求" : "已拒绝好友请求", null);
    }
    
    /**
     * 获取好友列表
     */
    @GetMapping
    public ApiResponse<List<FriendDTO>> getFriendList() {
        Long userId = UserContext.getUserId();
        List<FriendDTO> friends = friendService.getFriendList(userId);
        return ApiResponse.success("获取成功", friends);
    }
    
    /**
     * 获取收到的好友请求
     */
    @GetMapping("/requests/received")
    public ApiResponse<List<FriendRequestDTO>> getReceivedRequests() {
        Long userId = UserContext.getUserId();
        List<FriendRequestDTO> requests = friendService.getReceivedRequests(userId);
        return ApiResponse.success("获取成功", requests);
    }
    
    /**
     * 获取发送的好友请求
     */
    @GetMapping("/requests/sent")
    public ApiResponse<List<FriendRequestDTO>> getSentRequests() {
        Long userId = UserContext.getUserId();
        List<FriendRequestDTO> requests = friendService.getSentRequests(userId);
        return ApiResponse.success("获取成功", requests);
    }
    
    /**
     * 删除好友
     */
    @DeleteMapping("/{friendId}")
    public ApiResponse<Void> deleteFriend(@PathVariable Long friendId) {
        Long userId = UserContext.getUserId();
        friendService.deleteFriend(userId, friendId);
        return ApiResponse.success("已删除好友", null);
    }
    
    /**
     * 更新好友备注
     */
    @PutMapping("/{friendId}/remark")
    public ApiResponse<Void> updateRemark(
            @PathVariable Long friendId,
            @RequestParam String remark) {
        Long userId = UserContext.getUserId();
        friendService.updateRemark(userId, friendId, remark);
        return ApiResponse.success("备注已更新", null);
    }
    
    /**
     * 推荐好友
     */
    @GetMapping("/recommend")
    public ApiResponse<List<ProfileDTO>> recommendFriends(@RequestParam(defaultValue = "10") Integer limit) {
        Long userId = UserContext.getUserId();
        List<ProfileDTO> recommendations = friendService.recommendFriends(userId, limit);
        return ApiResponse.success("获取成功", recommendations);
    }
}
```

---

## 💡 核心业务逻辑

### 1. 发送好友请求

**业务规则：**
1. 不能向自己发送请求
2. 不能向已经是好友的用户发送请求
3. 不能重复发送待处理的请求
4. 目标用户必须存在

**实现流程：**
```java
public void sendFriendRequest(Long fromUserId, Long toUserId, String message) {
    // 1. 验证不能向自己发送请求
    if (fromUserId.equals(toUserId)) {
        throw new BusinessException(400, "不能向自己发送好友请求");
    }
    
    // 2. 检查是否已经是好友
    if (friendMapper.isFriend(fromUserId, toUserId) > 0) {
        throw new BusinessException(400, "对方已经是你的好友");
    }
    
    // 3. 检查是否存在待处理的请求
    if (friendRequestMapper.hasPendingRequest(fromUserId, toUserId) > 0) {
        throw new BusinessException(400, "已经发送过好友请求，请等待对方处理");
    }
    
    // 4. 检查目标用户是否存在
    if (userMapper.findById(toUserId) == null) {
        throw new BusinessException(404, "用户不存在");
    }
    
    // 5. 创建好友请求
    FriendRequest request = FriendRequest.builder()
            .fromUserId(fromUserId)
            .toUserId(toUserId)
            .message(message)
            .status(FriendRequestStatus.PENDING)
            .build();
    friendRequestMapper.insert(request);
}
```

### 2. 处理好友请求

**业务规则：**
1. 只能处理发给自己的请求
2. 只能处理待处理状态的请求
3. 接受请求时需要建立双向好友关系

**实现流程：**
```java
@Transactional
public void handleFriendRequest(Long requestId, Long userId, boolean accept) {
    // 1. 查询请求
    FriendRequest request = friendRequestMapper.findById(requestId);
    if (request == null) {
        throw new BusinessException(404, "好友请求不存在");
    }
    
    // 2. 验证权限（只能处理发给自己的请求）
    if (!request.getToUserId().equals(userId)) {
        throw new BusinessException(403, "无权处理此请求");
    }
    
    // 3. 验证状态
    if (!FriendRequestStatus.PENDING.equals(request.getStatus())) {
        throw new BusinessException(400, "该请求已被处理");
    }
    
    // 4. 更新请求状态
    FriendRequestStatus newStatus = accept ? FriendRequestStatus.ACCEPTED : FriendRequestStatus.REJECTED;
    friendRequestMapper.updateStatus(requestId, newStatus.name());
    
    // 5. 如果接受，建立好友关系（双向）
    if (accept) {
        // A -> B
        Friend friend1 = Friend.builder()
                .userId(request.getFromUserId())
                .friendId(request.getToUserId())
                .build();
        friendMapper.insert(friend1);
        
        // B -> A
        Friend friend2 = Friend.builder()
                .userId(request.getToUserId())
                .friendId(request.getFromUserId())
                .build();
        friendMapper.insert(friend2);
    }
}
```

### 3. 删除好友

**业务规则：**
1. 删除好友时需要删除双向关系
2. 使用事务保证数据一致性

**实现流程：**
```java
@Transactional
public void deleteFriend(Long userId, Long friendId) {
    // 1. 检查是否是好友
    if (friendMapper.isFriend(userId, friendId) == 0) {
        throw new BusinessException(400, "对方不是你的好友");
    }
    
    // 2. 删除双向关系
    friendMapper.delete(userId, friendId);
    friendMapper.delete(friendId, userId);
}
```

### 4. 好友推荐算法

**推荐策略：**
1. 共同兴趣标签多的用户
2. 相同城市的用户
3. 排除已经是好友的用户
4. 排除已发送请求的用户

**实现流程：**
```java
public List<ProfileDTO> recommendFriends(Long userId, Integer limit) {
    // 1. 获取用户资料
    Profile userProfile = profileMapper.findByUserId(userId);
    if (userProfile == null) {
        return Collections.emptyList();
    }
    
    // 2. 获取用户兴趣标签
    List<Interest> userInterests = interestMapper.findByUserId(userId);
    List<Long> interestIds = userInterests.stream()
            .map(Interest::getId)
            .collect(Collectors.toList());
    
    // 3. 查询推荐用户（基于兴趣标签和城市）
    List<ProfileDTO> recommendations = profileMapper.findRecommendations(
            userId,
            interestIds,
            userProfile.getCity(),
            limit
    );
    
    return recommendations;
}
```

---

## 📝 API接口文档

### 1. 搜索用户
```
POST /api/friends/search
Authorization: Bearer {token}
Content-Type: application/json

Request:
{
  "keyword": "张三",
  "page": 1,
  "pageSize": 20
}

Response:
{
  "code": 200,
  "message": "搜索成功",
  "data": [
    {
      "userId": 1,
      "nickname": "张三",
      "avatar": "http://...",
      "gender": "MALE",
      "city": "深圳市"
    }
  ]
}
```

### 2. 发送好友请求
```
POST /api/friends/request
Authorization: Bearer {token}
Content-Type: application/json

Request:
{
  "toUserId": 2,
  "message": "你好，我想加你为好友"
}

Response:
{
  "code": 200,
  "message": "好友请求已发送",
  "data": null
}
```

### 3. 处理好友请求
```
PUT /api/friends/request/{requestId}
Authorization: Bearer {token}
Content-Type: application/json

Request:
{
  "accept": true
}

Response:
{
  "code": 200,
  "message": "已接受好友请求",
  "data": null
}
```

### 4. 获取好友列表
```
GET /api/friends
Authorization: Bearer {token}

Response:
{
  "code": 200,
  "message": "获取成功",
  "data": [
    {
      "userId": 2,
      "nickname": "李四",
      "avatar": "http://...",
      "gender": "FEMALE",
      "city": "深圳市",
      "remark": "同事",
      "friendSince": "2024-12-01T10:00:00"
    }
  ]
}
```

### 5. 获取好友请求列表
```
GET /api/friends/requests/received
Authorization: Bearer {token}

Response:
{
  "code": 200,
  "message": "获取成功",
  "data": [
    {
      "requestId": 1,
      "fromUserId": 3,
      "fromNickname": "王五",
      "fromAvatar": "http://...",
      "message": "你好",
      "status": "PENDING",
      "createdAt": "2024-12-07T10:00:00"
    }
  ]
}
```

---

## 🧪 测试计划

### 1. 单元测试
- [ ] FriendService 各方法测试
- [ ] FriendMapper 数据访问测试
- [ ] 业务规则验证测试

### 2. 集成测试
- [ ] 发送好友请求流程
- [ ] 接受/拒绝请求流程
- [ ] 删除好友流程
- [ ] 推荐算法测试

### 3. API测试
- [ ] 所有接口的正常流程
- [ ] 异常情况处理
- [ ] 权限验证
- [ ] 并发测试

---

## ⚠️ 注意事项

### 1. 数据一致性
- 使用 `@Transactional` 保证好友关系的双向一致性
- 删除好友时必须同时删除双向关系

### 2. 性能优化
- 好友列表查询需要关联用户资料，注意N+1问题
- 推荐算法可能比较耗时，考虑缓存
- 添加适当的数据库索引

### 3. 安全性
- 验证用户只能处理自己的请求
- 防止重复发送请求
- 验证目标用户存在性

### 4. 用户体验
- 提供清晰的错误提示
- 请求消息长度限制
- 好友备注长度限制

---

## 📅 开发时间表

| 任务 | 预计时间 | 负责人 |
|------|----------|--------|
| 数据库设计和迁移 | 0.5天 | - |
| 实体类和DTO | 0.5天 | - |
| Mapper层实现 | 1天 | - |
| Service层实现 | 2天 | - |
| Controller层实现 | 1天 | - |
| 推荐算法 | 1天 | - |
| 测试和优化 | 1天 | - |

**总计：约7天**

---

## 🚀 开始实施

准备好了吗？让我们开始实现好友系统！

**建议顺序：**
1. 创建数据库表
2. 创建实体类和枚举
3. 创建DTO
4. 实现Mapper
5. 实现Service
6. 实现Controller
7. 测试验证

让我知道你想从哪一步开始！
