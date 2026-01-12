# Phase 3: 即时通讯基础 - 实施计划

## 📋 概述

本文档详细规划 Phase 3 的开发任务，包括 WebSocket 集成、消息系统、会话管理等核心功能。

**预计时间：7-10天**

---

## 🎯 核心功能清单

### 1. WebSocket 集成 ✅
- [ ] 添加 WebSocket 依赖
- [ ] WebSocket 配置类
- [ ] STOMP 协议配置
- [ ] 消息代理配置
- [ ] 跨域配置

### 2. 连接管理
- [ ] WebSocket 连接建立
- [ ] 连接断开处理
- [ ] 用户会话管理
- [ ] 连接状态监控

### 3. 在线状态管理
- [ ] 用户上线通知
- [ ] 用户下线通知
- [ ] 在线状态同步
- [ ] Redis 缓存在线用户列表

### 4. 心跳检测
- [ ] 客户端心跳发送
- [ ] 服务端心跳响应
- [ ] 超时断线处理
- [ ] 自动重连机制

### 5. 私聊消息
- [ ] 消息发送
- [ ] 消息接收
- [ ] 消息路由
- [ ] 消息确认机制

### 6. 消息持久化
- [ ] 消息存储到数据库
- [ ] 消息历史查询
- [ ] 消息分页加载
- [ ] 离线消息处理

### 7. 消息已读/未读状态
- [ ] 消息已读标记
- [ ] 未读消息统计
- [ ] 已读回执
- [ ] 批量标记已读

### 8. 会话列表
- [ ] 会话创建
- [ ] 会话列表查询
- [ ] 最后一条消息显示
- [ ] 会话排序（按最新消息时间）

### 9. 未读消息数统计
- [ ] 单个会话未读数
- [ ] 总未读消息数
- [ ] 未读数实时更新

---

## 🗄️ 数据库设计

### 1. 消息表 (t_message)

需要重新设计以适应好友系统：

```sql
CREATE TABLE t_message (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '消息ID',
    conversation_id BIGINT NOT NULL COMMENT '会话ID',
    sender_id BIGINT NOT NULL COMMENT '发送者ID',
    receiver_id BIGINT NOT NULL COMMENT '接收者ID',
    content TEXT NOT NULL COMMENT '消息内容',
    message_type VARCHAR(20) NOT NULL DEFAULT 'TEXT' COMMENT '消息类型 (TEXT, IMAGE, VOICE, FILE)',
    status VARCHAR(20) NOT NULL DEFAULT 'SENT' COMMENT '消息状态 (SENDING, SENT, DELIVERED, READ, FAILED)',
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '发送时间',
    updated_at TIMESTAMP NULL ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    
    FOREIGN KEY (sender_id) REFERENCES t_user(id) ON DELETE CASCADE,
    FOREIGN KEY (receiver_id) REFERENCES t_user(id) ON DELETE CASCADE,
    FOREIGN KEY (conversation_id) REFERENCES t_conversation(id) ON DELETE CASCADE,
    
    INDEX idx_conversation_time (conversation_id, created_at),
    INDEX idx_sender (sender_id),
    INDEX idx_receiver (receiver_id),
    INDEX idx_status (status)
) COMMENT '消息表';
```

### 2. 会话表 (t_conversation)

```sql
CREATE TABLE t_conversation (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '会话ID',
    user1_id BIGINT NOT NULL COMMENT '用户1 ID (较小的ID)',
    user2_id BIGINT NOT NULL COMMENT '用户2 ID (较大的ID)',
    last_message_id BIGINT COMMENT '最后一条消息ID',
    last_message_time TIMESTAMP NULL COMMENT '最后消息时间',
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    updated_at TIMESTAMP NULL ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    
    UNIQUE KEY uk_users (user1_id, user2_id),
    FOREIGN KEY (user1_id) REFERENCES t_user(id) ON DELETE CASCADE,
    FOREIGN KEY (user2_id) REFERENCES t_user(id) ON DELETE CASCADE,
    
    INDEX idx_user1_time (user1_id, last_message_time),
    INDEX idx_user2_time (user2_id, last_message_time)
) COMMENT '会话表';
```

### 3. 消息已读状态表 (t_message_read)

```sql
CREATE TABLE t_message_read (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '主键',
    message_id BIGINT NOT NULL COMMENT '消息ID',
    user_id BIGINT NOT NULL COMMENT '用户ID',
    read_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '阅读时间',
    
    UNIQUE KEY uk_message_user (message_id, user_id),
    FOREIGN KEY (message_id) REFERENCES t_message(id) ON DELETE CASCADE,
    FOREIGN KEY (user_id) REFERENCES t_user(id) ON DELETE CASCADE,
    
    INDEX idx_user (user_id),
    INDEX idx_message (message_id)
) COMMENT '消息已读状态表';
```

### 4. 会话成员表 (t_conversation_member)

用于扩展支持群聊：

```sql
CREATE TABLE t_conversation_member (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '主键',
    conversation_id BIGINT NOT NULL COMMENT '会话ID',
    user_id BIGINT NOT NULL COMMENT '用户ID',
    unread_count INT NOT NULL DEFAULT 0 COMMENT '未读消息数',
    last_read_message_id BIGINT COMMENT '最后已读消息ID',
    last_read_at TIMESTAMP NULL COMMENT '最后阅读时间',
    joined_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '加入时间',
    
    UNIQUE KEY uk_conversation_user (conversation_id, user_id),
    FOREIGN KEY (conversation_id) REFERENCES t_conversation(id) ON DELETE CASCADE,
    FOREIGN KEY (user_id) REFERENCES t_user(id) ON DELETE CASCADE,
    
    INDEX idx_user (user_id),
    INDEX idx_unread (user_id, unread_count)
) COMMENT '会话成员表';
```

---

## 📦 依赖配置

### pom.xml 新增依赖

```xml
<!-- WebSocket -->
<dependency>
    <groupId>org.springframework.boot</groupId>
    <artifactId>spring-boot-starter-websocket</artifactId>
</dependency>

<!-- Jackson for JSON -->
<dependency>
    <groupId>com.fasterxml.jackson.core</groupId>
    <artifactId>jackson-databind</artifactId>
</dependency>
```

---

## 🏗️ 代码结构

### 1. Entity 层

- `Message.java` - 消息实体
- `Conversation.java` - 会话实体
- `ConversationMember.java` - 会话成员实体
- `MessageStatus.java` - 消息状态枚举
- `MessageType.java` - 消息类型枚举

### 2. DTO 层

- `MessageDTO.java` - 消息传输对象
- `ConversationDTO.java` - 会话传输对象
- `SendMessageRequest.java` - 发送消息请求
- `MessageReadRequest.java` - 消息已读请求
- `OnlineStatusDTO.java` - 在线状态传输对象

### 3. Mapper 层

- `MessageMapper.java` - 消息数据访问
- `ConversationMapper.java` - 会话数据访问
- `ConversationMemberMapper.java` - 会话成员数据访问

### 4. Service 层

- `MessageService.java` - 消息业务逻辑
- `ConversationService.java` - 会话业务逻辑
- `WebSocketService.java` - WebSocket 连接管理
- `OnlineStatusService.java` - 在线状态管理

### 5. Controller 层

- `MessageController.java` - 消息 REST API
- `ConversationController.java` - 会话 REST API
- `WebSocketController.java` - WebSocket 消息处理

### 6. Config 层

- `WebSocketConfig.java` - WebSocket 配置
- `WebSocketEventListener.java` - WebSocket 事件监听

### 7. Handler 层

- `WebSocketHandshakeInterceptor.java` - WebSocket 握手拦截器
- `WebSocketChannelInterceptor.java` - WebSocket 通道拦截器

---

## 🔌 WebSocket 通信协议

### 1. 连接端点

- **连接地址**: `/ws`
- **协议**: STOMP over WebSocket
- **认证**: JWT Token (通过握手拦截器)

### 2. 消息主题

#### 订阅主题 (客户端订阅)

- `/user/queue/messages` - 接收私聊消息
- `/user/queue/notifications` - 接收系统通知
- `/user/queue/status` - 接收在线状态更新
- `/topic/online` - 全局在线用户广播

#### 发送目的地 (客户端发送)

- `/app/chat.sendMessage` - 发送私聊消息
- `/app/chat.markRead` - 标记消息已读
- `/app/chat.typing` - 正在输入状态
- `/app/heartbeat` - 心跳检测

### 3. 消息格式

#### 私聊消息

```json
{
  "type": "CHAT_MESSAGE",
  "conversationId": 123,
  "receiverId": 456,
  "content": "Hello!",
  "messageType": "TEXT",
  "timestamp": "2024-12-11T13:00:00Z"
}
```

#### 消息已读

```json
{
  "type": "MESSAGE_READ",
  "conversationId": 123,
  "messageId": 789,
  "timestamp": "2024-12-11T13:00:00Z"
}
```

#### 在线状态

```json
{
  "type": "ONLINE_STATUS",
  "userId": 123,
  "status": "ONLINE",
  "timestamp": "2024-12-11T13:00:00Z"
}
```

#### 心跳

```json
{
  "type": "HEARTBEAT",
  "timestamp": "2024-12-11T13:00:00Z"
}
```

---

## 🔄 业务流程

### 1. 用户上线流程

```
1. 客户端建立 WebSocket 连接
2. 握手拦截器验证 JWT Token
3. 连接成功，保存用户会话到 Redis
4. 更新用户在线状态
5. 广播用户上线通知给好友
6. 推送离线消息
```

### 2. 发送消息流程

```
1. 客户端发送消息到 /app/chat.sendMessage
2. 服务端验证用户权限（是否为好友）
3. 保存消息到数据库
4. 更新会话最后消息
5. 增加接收者未读消息数
6. 如果接收者在线，推送消息到 /user/queue/messages
7. 如果接收者离线，标记为离线消息
8. 返回发送成功确认
```

### 3. 消息已读流程

```
1. 客户端发送已读请求到 /app/chat.markRead
2. 服务端更新消息状态为 READ
3. 更新会话成员的未读数
4. 记录到消息已读状态表
5. 推送已读回执给发送者
```

### 4. 用户下线流程

```
1. 客户端断开连接
2. 事件监听器捕获断开事件
3. 从 Redis 移除用户会话
4. 更新用户在线状态
5. 广播用户下线通知给好友
```

---

## 🚀 开发步骤

### 第一步：数据库设计 (0.5天)

1. ✅ 创建数据库迁移脚本
2. ✅ 创建消息表
3. ✅ 创建会话表
4. ✅ 创建会话成员表
5. ✅ 创建消息已读状态表
6. ✅ 添加索引优化

### 第二步：WebSocket 集成 (1天)

1. ✅ 添加 WebSocket 依赖
2. ✅ 创建 WebSocket 配置类
3. ✅ 创建握手拦截器（JWT 认证）
4. ✅ 创建通道拦截器
5. ✅ 创建事件监听器
6. ✅ 测试 WebSocket 连接

### 第三步：实体和 DTO (0.5天)

1. ✅ 创建 Message 实体
2. ✅ 创建 Conversation 实体
3. ✅ 创建 ConversationMember 实体
4. ✅ 创建枚举类
5. ✅ 创建 DTO 类

### 第四步：Mapper 层 (1天)

1. ✅ MessageMapper 接口和 XML
2. ✅ ConversationMapper 接口和 XML
3. ✅ ConversationMemberMapper 接口和 XML
4. ✅ 复杂查询优化

### 第五步：Service 层 (2天)

1. ✅ WebSocketService - 连接管理
2. ✅ OnlineStatusService - 在线状态
3. ✅ ConversationService - 会话管理
4. ✅ MessageService - 消息处理
5. ✅ 离线消息处理
6. ✅ 未读消息统计

### 第六步：Controller 层 (1天)

1. ✅ WebSocketController - WebSocket 消息处理
2. ✅ MessageController - REST API
3. ✅ ConversationController - REST API

### 第七步：测试和优化 (2天)

1. ✅ 单元测试
2. ✅ 集成测试
3. ✅ WebSocket 连接测试
4. ✅ 消息发送接收测试
5. ✅ 性能测试
6. ✅ 并发测试
7. ✅ 边界情况处理

---

## 📡 API 接口设计

### REST API

#### 1. 会话管理

```
GET /api/conversations - 获取会话列表
GET /api/conversations/{id} - 获取会话详情
POST /api/conversations - 创建会话
DELETE /api/conversations/{id} - 删除会话
```

#### 2. 消息管理

```
GET /api/messages/conversation/{conversationId} - 获取会话消息（分页）
POST /api/messages - 发送消息（备用 REST 接口）
PUT /api/messages/{id}/read - 标记消息已读
PUT /api/messages/conversation/{conversationId}/read - 标记会话所有消息已读
DELETE /api/messages/{id} - 撤回消息
```

#### 3. 未读消息

```
GET /api/messages/unread/count - 获取总未读消息数
GET /api/messages/unread/conversations - 获取各会话未读数
```

### WebSocket API

#### 1. 订阅端点

```
/user/queue/messages - 接收私聊消息
/user/queue/notifications - 接收通知
/user/queue/status - 接收状态更新
```

#### 2. 发送端点

```
/app/chat.sendMessage - 发送消息
/app/chat.markRead - 标记已读
/app/chat.typing - 正在输入
/app/heartbeat - 心跳
```

---

## 🔒 安全考虑

1. **WebSocket 认证**
   - 握手时验证 JWT Token
   - 每条消息验证发送者身份

2. **权限控制**
   - 验证用户是否为好友
   - 验证会话访问权限
   - 防止跨会话消息发送

3. **消息验证**
   - 内容长度限制
   - 消息类型验证
   - XSS 防护

4. **频率限制**
   - 消息发送频率限制
   - 连接频率限制
   - 防止消息轰炸

---

## ⚡ 性能优化

1. **Redis 缓存**
   - 缓存在线用户列表
   - 缓存会话信息
   - 缓存未读消息数

2. **数据库优化**
   - 合理的索引设计
   - 消息分页查询
   - 批量操作优化

3. **消息推送优化**
   - 异步消息推送
   - 批量推送
   - 消息队列（可选）

4. **连接管理**
   - 心跳检测
   - 自动重连
   - 连接池管理

---

## 📊 监控指标

1. **连接指标**
   - 在线用户数
   - 连接成功率
   - 平均连接时长

2. **消息指标**
   - 消息发送量
   - 消息延迟
   - 消息送达率

3. **性能指标**
   - 响应时间
   - 吞吐量
   - 错误率

---

## 🧪 测试计划

### 1. 单元测试

- Service 层业务逻辑测试
- Mapper 层数据访问测试
- 工具类测试

### 2. 集成测试

- WebSocket 连接测试
- 消息发送接收测试
- 会话管理测试

### 3. 性能测试

- 并发连接测试（1000+ 用户）
- 消息吞吐量测试
- 数据库查询性能测试

### 4. 压力测试

- 高并发消息发送
- 大量离线消息推送
- 连接断开重连

---

## 📝 开发注意事项

1. **消息顺序**
   - 确保消息按时间顺序存储和显示
   - 处理时钟不同步问题

2. **离线消息**
   - 用户上线时推送离线消息
   - 离线消息数量限制
   - 离线消息过期处理

3. **会话管理**
   - 会话 ID 生成规则（user1_id < user2_id）
   - 会话创建时机
   - 会话删除策略

4. **未读消息**
   - 未读数实时更新
   - 已读状态同步
   - 未读数缓存策略

5. **错误处理**
   - 连接断开重连
   - 消息发送失败重试
   - 异常情况日志记录

---

## 🎯 预期成果

完成 Phase 3 后，系统将具备：

1. ✅ 稳定的 WebSocket 连接
2. ✅ 实时消息收发
3. ✅ 在线状态同步
4. ✅ 消息持久化存储
5. ✅ 会话列表管理
6. ✅ 未读消息统计
7. ✅ 消息已读回执
8. ✅ 离线消息推送

为 Phase 4（多媒体消息）和 Phase 5（群组功能）打下坚实基础。

---

## 📚 参考资料

- [Spring WebSocket Documentation](https://docs.spring.io/spring-framework/docs/current/reference/html/web.html#websocket)
- [STOMP Protocol](https://stomp.github.io/)
- [SockJS](https://github.com/sockjs/sockjs-client)

---

**准备好开始开发了吗？让我们从第一步开始！** 🚀
