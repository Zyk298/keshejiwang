# Phase 3: 即时通讯系统 - 快速开始指南

## 📚 概述

本指南将帮助你快速了解和使用 Phase 3 即时通讯系统的已完成部分。

**当前进度**: 50% (数据库、实体、DTO、WebSocket 配置、Mapper 层已完成)

---

## 🗄️ 数据库设置

### 1. 执行迁移脚本

```bash
# 连接到 MySQL
mysql -u root -p

# 选择数据库
USE easychat;

# 执行迁移脚本
SOURCE sql/V3__messaging_system.sql;
```

### 2. 验证表创建

```sql
-- 查看所有表
SHOW TABLES;

-- 查看表结构
DESC t_conversation;
DESC t_message;
DESC t_conversation_member;
DESC t_message_read;

-- 查看索引
SHOW INDEX FROM t_conversation;
SHOW INDEX FROM t_message;
```

---

## 📊 数据库表说明

### t_conversation (会话表)

存储用户之间的聊天会话。

**重要字段**:
- `user1_id`, `user2_id`: 会话的两个用户（user1_id < user2_id）
- `last_message_id`: 最后一条消息ID
- `last_message_time`: 最后消息时间

**唯一约束**: `(user1_id, user2_id)` - 确保两个用户之间只有一个会话

### t_message (消息表)

存储所有聊天消息。

**重要字段**:
- `conversation_id`: 所属会话
- `sender_id`, `receiver_id`: 发送者和接收者
- `content`: 消息内容
- `message_type`: 消息类型（TEXT, IMAGE, VOICE, FILE, SYSTEM）
- `status`: 消息状态（SENDING, SENT, DELIVERED, READ, FAILED）

### t_conversation_member (会话成员表)

管理会话成员信息和未读消息数。

**重要字段**:
- `conversation_id`, `user_id`: 会话和用户
- `unread_count`: 未读消息数
- `last_read_message_id`: 最后已读消息ID
- `last_read_at`: 最后阅读时间

### t_message_read (消息已读状态表)

记录消息的已读状态（用于已读回执）。

**重要字段**:
- `message_id`, `user_id`: 消息和用户
- `read_at`: 阅读时间

---

## 🏗️ 代码结构

### 实体类 (Entity)

```
entity/
├── MessageType.java          # 消息类型枚举
├── MessageStatus.java        # 消息状态枚举
├── Conversation.java         # 会话实体
├── Message.java              # 消息实体
└── ConversationMember.java   # 会话成员实体
```

### DTO 类

```
dto/
├── MessageDTO.java           # 消息传输对象
├── ConversationDTO.java      # 会话传输对象
├── SendMessageRequest.java   # 发送消息请求
└── OnlineStatusDTO.java      # 在线状态传输对象
```

### WebSocket 配置

```
config/
├── WebSocketConfig.java      # WebSocket 和 STOMP 配置
└── WebSocketEventListener.java  # 连接事件监听器

interceptor/
├── WebSocketHandshakeInterceptor.java  # JWT 认证拦截器
└── WebSocketChannelInterceptor.java    # 消息通道拦截器
```

### Mapper 层

```
mapper/
├── ConversationMapper.java   # 会话数据访问接口
├── MessageMapper.java         # 消息数据访问接口
└── ConversationMemberMapper.java  # 会话成员数据访问接口

resources/mapper/
├── ConversationMapper.xml    # 会话 SQL 映射
└── MessageMapper.xml          # 消息 SQL 映射
```

---

## 🔌 WebSocket 配置说明

### 连接端点

- **WebSocket URL**: `ws://localhost:8080/ws?token={JWT_TOKEN}`
- **协议**: STOMP over WebSocket
- **认证**: JWT Token (通过 URL 参数传递)

### 消息主题

#### 订阅端点（客户端订阅）

```
/user/queue/messages       # 接收私聊消息
/user/queue/notifications  # 接收系统通知
/user/queue/status         # 接收在线状态更新
/topic/online              # 全局在线用户广播
```

#### 发送端点（客户端发送）

```
/app/chat.sendMessage      # 发送私聊消息
/app/chat.markRead         # 标记消息已读
/app/chat.typing           # 正在输入状态
/app/heartbeat             # 心跳检测
```

---

## 💻 Mapper 使用示例

### ConversationMapper

```java
@Autowired
private ConversationMapper conversationMapper;

// 创建会话
Conversation conversation = new Conversation();
conversation.setUser1Id(1L);  // 较小的ID
conversation.setUser2Id(2L);  // 较大的ID
conversationMapper.insert(conversation);

// 查询会话
Conversation conv = conversationMapper.findByUserIds(1L, 2L);

// 获取会话列表
List<ConversationDTO> conversations = 
    conversationMapper.findConversationsByUserId(1L, 0, 20);

// 更新最后消息
conversationMapper.updateLastMessage(
    conversation.getId(), 
    messageId, 
    LocalDateTime.now()
);
```

### MessageMapper

```java
@Autowired
private MessageMapper messageMapper;

// 发送消息
Message message = new Message();
message.setConversationId(conversationId);
message.setSenderId(1L);
message.setReceiverId(2L);
message.setContent("Hello!");
message.setMessageType(MessageType.TEXT);
message.setStatus(MessageStatus.SENT);
messageMapper.insert(message);

// 查询消息列表
List<MessageDTO> messages = 
    messageMapper.findMessagesByConversationId(conversationId, 0, 50);

// 标记消息已读
messageMapper.markMessagesAsRead(conversationId, userId);

// 统计未读消息
int unreadCount = messageMapper.countUnreadMessages(conversationId, userId);
```

### ConversationMemberMapper

```java
@Autowired
private ConversationMemberMapper memberMapper;

// 添加会话成员
ConversationMember member = new ConversationMember();
member.setConversationId(conversationId);
member.setUserId(userId);
member.setUnreadCount(0);
memberMapper.insert(member);

// 增加未读数
memberMapper.incrementUnreadCount(conversationId, userId, 1);

// 重置未读数
memberMapper.resetUnreadCount(conversationId, userId, LocalDateTime.now());

// 获取总未读数
int totalUnread = memberMapper.getTotalUnreadCount(userId);
```

---

## 🔐 WebSocket 认证流程

### 1. 客户端连接

```javascript
// 获取 JWT Token
const token = localStorage.getItem('jwtToken');

// 建立 WebSocket 连接（SockJS）
const socket = new SockJS(`http://localhost:8080/ws?token=${token}`);
const stompClient = Stomp.over(socket);
```

### 2. 服务端验证

```java
// WebSocketHandshakeInterceptor.java
@Override
public boolean beforeHandshake(...) {
    // 从 URL 参数获取 token
    String token = request.getParameter("token");
    
    // 验证 token
    if (!jwtUtil.validateToken(token)) {
        return false;  // 拒绝连接
    }
    
    // 提取用户ID并存储到会话属性
    Long userId = jwtUtil.getUserIdFromToken(token);
    attributes.put("userId", userId);
    
    return true;  // 允许连接
}
```

---

## 📝 消息状态流转

```
SENDING (发送中)
    ↓
SENT (已发送到服务器)
    ↓
DELIVERED (已送达接收者)
    ↓
READ (已读)

或者

SENDING → FAILED (发送失败)
```

---

## 🎯 会话管理规则

### 会话唯一性

为了确保两个用户之间只有一个会话，我们使用以下规则：

```java
// 创建会话时，确保 user1_id < user2_id
Long user1Id = Math.min(userId1, userId2);
Long user2Id = Math.max(userId1, userId2);

Conversation conversation = new Conversation();
conversation.setUser1Id(user1Id);
conversation.setUser2Id(user2Id);
```

### 获取对方用户ID

```java
// Conversation 实体提供了辅助方法
Long otherUserId = conversation.getOtherUserId(currentUserId);
```

---

## 🧪 测试数据

### 创建测试会话

```sql
-- 插入会话
INSERT INTO t_conversation (user1_id, user2_id, last_message_time)
VALUES (1, 2, NOW());

-- 插入会话成员
INSERT INTO t_conversation_member (conversation_id, user_id, unread_count)
VALUES 
    (1, 1, 0),
    (1, 2, 0);
```

### 创建测试消息

```sql
-- 插入消息
INSERT INTO t_message (conversation_id, sender_id, receiver_id, content, message_type, status)
VALUES 
    (1, 1, 2, 'Hello!', 'TEXT', 'SENT'),
    (1, 2, 1, 'Hi there!', 'TEXT', 'SENT'),
    (1, 1, 2, 'How are you?', 'TEXT', 'READ');

-- 更新会话最后消息
UPDATE t_conversation 
SET last_message_id = 3, last_message_time = NOW()
WHERE id = 1;
```

---

## 🔍 常用查询

### 查询用户的会话列表

```sql
SELECT 
    c.id,
    CASE WHEN c.user1_id = 1 THEN c.user2_id ELSE c.user1_id END AS other_user_id,
    CASE WHEN c.user1_id = 1 THEN p2.nickname ELSE p1.nickname END AS other_user_nickname,
    m.content AS last_message_content,
    c.last_message_time,
    COALESCE(cm.unread_count, 0) AS unread_count
FROM t_conversation c
LEFT JOIN t_profile p1 ON c.user1_id = p1.user_id
LEFT JOIN t_profile p2 ON c.user2_id = p2.user_id
LEFT JOIN t_message m ON c.last_message_id = m.id
LEFT JOIN t_conversation_member cm ON c.id = cm.conversation_id AND cm.user_id = 1
WHERE c.user1_id = 1 OR c.user2_id = 1
ORDER BY c.last_message_time DESC;
```

### 查询会话的消息列表

```sql
SELECT 
    m.*,
    p1.nickname AS sender_nickname,
    p2.nickname AS receiver_nickname
FROM t_message m
LEFT JOIN t_profile p1 ON m.sender_id = p1.user_id
LEFT JOIN t_profile p2 ON m.receiver_id = p2.user_id
WHERE m.conversation_id = 1
ORDER BY m.created_at ASC;
```

### 查询未读消息数

```sql
-- 单个会话未读数
SELECT COUNT(*) 
FROM t_message 
WHERE conversation_id = 1 
  AND receiver_id = 1 
  AND status != 'READ';

-- 总未读数
SELECT COUNT(*) 
FROM t_message 
WHERE receiver_id = 1 
  AND status != 'READ';
```

---

## 📚 下一步

### 即将完成的功能

1. **Service 层**
   - ConversationService - 会话业务逻辑
   - MessageService - 消息业务逻辑
   - WebSocketService - WebSocket 连接管理
   - OnlineStatusService - 在线状态管理

2. **Controller 层**
   - MessageController - 消息 REST API
   - ConversationController - 会话 REST API
   - WebSocketController - WebSocket 消息处理

3. **测试**
   - 单元测试
   - 集成测试
   - WebSocket 连接测试

---

## 🔗 相关文档

- [Phase 3 实施计划](PHASE3_MESSAGING_PLAN.md) - 详细的开发计划
- [Phase 3 开发总结](PHASE3_SUMMARY.md) - 开发进度和总结
- [开发路线图](DEVELOPMENT_ROADMAP.md) - 整体开发路线

---

## ❓ 常见问题

### Q: 为什么会话表中 user1_id < user2_id？

A: 这是为了确保两个用户之间只有一个会话。无论是用户A给用户B发消息，还是用户B给用户A发消息，都使用同一个会话。

### Q: 消息状态有什么用？

A: 消息状态用于跟踪消息的生命周期：
- SENDING: 客户端正在发送
- SENT: 服务器已接收
- DELIVERED: 已推送给接收者
- READ: 接收者已读

### Q: 未读消息数如何维护？

A: 未读消息数存储在 `t_conversation_member` 表中：
- 收到新消息时：`unread_count + 1`
- 标记已读时：`unread_count = 0`

### Q: WebSocket 如何认证？

A: 通过 URL 参数传递 JWT Token：
```
ws://localhost:8080/ws?token=eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...
```

握手拦截器会验证 token 并提取用户ID。

---

**更新时间**: 2025-12-11  
**版本**: v1.0
