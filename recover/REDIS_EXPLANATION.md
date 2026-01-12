# Redis 技术详解 - EasyChat 项目

本文档详细解析了 **EasyChat** 项目中 Redis 的使用场景、数据结构设计以及核心代码实现。

## 1. 核心作用

在 EasyChat 中，Redis 主要承担以下两个核心角色：

1.  **高速缓存 (Caching)**: 缓存高频访问的数据（如好友关系、会话信息、未读消息数），减少数据库查询压力，提升接口响应速度。
2.  **会话管理 (Session Management)**: 在 WebSocket 长连接场景下，维护用户的在线状态和 Session 映射关系，支持分布式部署（虽然目前是单机，但设计上支持）。

## 2. 配置与序列化 (RedisConfig.java)

项目使用了 StringRedisTemplate 和自定义的 RedisTemplate<String, Object>。

*   **序列化策略**:
    *   **Key**: 使用 StringRedisSerializer，保证 Key 在 Redis 中是可读的字符串。
    *   **Value**: 使用 StringRedisSerializer (注意：代码中 edisTemplate 的 Value 序列化器配置为 StringRedisSerializer，这意味着如果存储对象，可能需要手动转 JSON 字符串，或者代码中实际存储的 Value 都是 String 类型。但在 CacheServiceImpl 中我们看到直接存储了 Object，如果 RedisTemplate 配置的是 StringRedisSerializer，存储 Object 会报错，除非 Object 是 String。**建议检查：通常 Value 应该使用 GenericJackson2JsonRedisSerializer 或 Jackson2JsonRedisSerializer 以自动处理 Object 到 JSON 的转换。当前代码配置可能需要优化。**)

## 3. Key 设计与数据结构 (RedisConstant.java)

项目采用了规范的 Key 前缀命名方式：

| 业务场景 | Key 模式 | 数据类型 | 过期时间 | 作用 |
| :--- | :--- | :--- | :--- | :--- |
| **在线状态** | online:user:{userId} | String (sessionId) | 30分钟 | 记录用户是否在线以及当前的 WebSocket Session ID |
| **Session映射** | session:user:{sessionId} | String (userId) | 30分钟 | 根据 Session ID 反查用户 ID，用于 WebSocket 消息路由 |
| **好友关系** | riend:relation:{uid}:{fid} | String (Boolean) | 1小时 | 缓存两个用户是否为好友，优化权限校验 |
| **会话详情** | conversation:detail:{u1}:{u2} | String (JSON) | 1小时 | 缓存两个用户之间的会话基本信息 |
| **会话ID详情** | conversation:id:{id} | String (JSON) | 1小时 | 根据会话 ID 缓存会话信息 |
| **未读数** | message:unread:{uid}:{cid} | String (Integer) | 1小时 | 缓存特定用户在特定会话中的未读消息数 |
| **总未读数** | message:unread:total:{uid} | String (Integer) | 默认 | 缓存用户所有会话的总未读消息数（用于前端角标） |

## 4. 核心业务流程

### 4.1 WebSocket 连接与在线状态管理 (WebSocketServiceImpl.java)

当用户建立 WebSocket 连接时：
1.  **上线 (userOnline)**:
    *   set online:user:{userId} = {sessionId}
    *   set session:user:{sessionId} = {userId}
    *   设置 30 分钟过期时间（心跳机制会维持这个时间）。

2.  **下线 (userOffline)**:
    *   删除上述两个 Key。

3.  **判断在线 (isUserOnline)**:
    *   检查 online:user:{userId} 是否存在。

### 4.2 消息发送中的缓存更新 (MessageServiceImpl.java)

当用户发送一条消息时，除了写入数据库，还会更新缓存：
1.  **发送消息**:
    *   ... (写入 MySQL) ...
    *   调用 cacheService.incrementUnreadCount 增加接收者的未读数。
    *   调用 cacheService.deleteTotalUnreadCountCache 删除接收者的总未读数缓存（下次查询时重新计算，保证准确性）。

### 4.3 数据查询 (CacheServiceImpl.java)

系统采用了典型的 **Cache-Aside (旁路缓存)** 模式：
1.  先查询 Redis 缓存。
2.  如果命中（Hit），直接返回。
3.  如果未命中（Miss），查询数据库，将结果写入 Redis，然后返回。

**示例代码分析 (getCachedFriendRelation)**:
`java
// 先查 Redis
Object value = redisTemplate.opsForValue().get(key);
if (value instanceof Boolean) {
    return (Boolean) value;
}
// 如果这里返回 null，Service 层通常会接着查 DB 并回填 Cache
return null;
`

## 5. 潜在优化建议

1.  **序列化器**: 确认 RedisConfig 中的 ValueSerializer 是否真的应该是 StringRedisSerializer。如果 CacheServiceImpl 往里面存 Conversation 对象，使用 String 序列化器会导致类型转换异常 (ClassCastException)。建议改为 GenericJackson2JsonRedisSerializer。
2.  **缓存一致性**: 目前主要依赖过期时间 (expire) 和主动删除 (delete) 来保证一致性。在高并发下，"删除缓存"策略比"更新缓存"策略更稳健（防止脏数据）。项目代码中使用了 deleteTotalUnreadCountCache，符合最佳实践。
