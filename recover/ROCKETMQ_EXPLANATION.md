# RocketMQ 技术详解 - EasyChat 项目

本文档详细解析了 **EasyChat** 项目中 RocketMQ 的使用场景、消息模型设计以及核心代码实现。

## 1. 核心作用

在 EasyChat 中，RocketMQ 主要用于**异步解耦**和**最终一致性**保障，核心场景是**消息发送后的副作用处理**：

1.  **异步更新会话 (Conversation)**: 发送消息是一个高频且对延迟敏感的操作。主流程（将消息插入 	_message）完成后，立即返回给前端。而“更新会话最后一条消息内容”、“更新会话时间”等操作通过 MQ 异步完成，避免阻塞主线程。
2.  **异步更新未读数 (Unread Count)**: 增加接收者的未读消息数也是通过 MQ 异步触发的。
3.  **流量削峰**: 在聊天高峰期，MQ 可以暂存大量更新请求，防止数据库瞬间压力过大。

## 2. Topic 与 Tag 设计 (MQConstants.java)

项目使用了 RocketMQ 的 Tag 机制来在一个 Topic 下区分不同的业务类型，这是一个很好的实践，可以减少 Topic 的数量，方便管理。

| Topic | Tag | 业务含义 | 消费者 |
| :--- | :--- | :--- | :--- |
| easychat-message | save-message | **保存消息** (目前未使用) | MessageConsumer |
| easychat-conversation | update-conversation | **更新会话详情** | ConversationUpdateConsumer |
| easychat-conversation | update-unread | **更新未读数** | UnreadCountUpdateConsumer |

## 3. 消息生产 (MessageQueueServiceImpl.java)

生产者负责将业务事件封装成消息发送到 RocketMQ。

### 3.1 异步更新会话 (syncUpdateConversation)
*   **触发时机**: 用户发送消息成功（写入 	_message 表）后。
*   **Payload**: { "conversationId": 123, "messageId": 456 }
*   **目的**: 通知系统，会话 123 有新消息 456 了，请更新 	_conversation 表的 last_message_id 和 updated_at 字段。

### 3.2 异步更新未读数 (syncUpdateUnreadCount)
*   **触发时机**: 用户发送消息成功后。
*   **Payload**: { "conversationId": 123, "userId": 789, "increment": 1 }
*   **目的**: 通知系统，给用户 789 在会话 123 中增加 1 个未读数。

### 3.3 關於 syncSaveMessage 的说明
*   代码中定义了 syncSaveMessage 方法，对应的消费者是 MessageConsumer，其逻辑是将消息插入数据库。
*   **现状**: 在当前的 MessageServiceImpl.sendMessage 逻辑中，消息是**直接同步插入数据库**的，**并没有**调用 syncSaveMessage。
*   **推测**: 这可能是为了未来实现“纯异步写库”（即先发 MQ，消费者再写库）预留的接口，或者是为了某些特定场景（如系统通知）设计的。目前主聊天流程未使用此路径，以保证消息落库的强一致性（防止 MQ 丢失导致消息丢失）。

## 4. 消息消费 (Consumer)

### 4.1 更新会话详情 (ConversationUpdateConsumer.java)
*   **监听**: easychat-conversation:update-conversation
*   **逻辑**: 收到消息后，调用 conversationMapper.updateLastMessage，将指定会话的最后一条消息 ID 更新为最新消息。
*   **容错**: 如果更新失败（如数据库繁忙），RocketMQ 会自动重试（默认 16 次，时间间隔递增），这保证了数据的**最终一致性**。即使 DB 暂时不可用，消息也不会丢失，待 DB 恢复后会继续处理。

### 4.2 更新未读数 (UnreadCountUpdateConsumer.java)
*   **监听**: easychat-conversation:update-unread
*   **逻辑**:
    1.  检查 	_conversation_member 表中是否存在该用户的记录。
    2.  如果不存在（可能是新加入的会话），则插入一条新记录，初始未读数为 increment。
    3.  如果存在，则原子性地增加未读数 (update ... set unread_count = unread_count + ?)。

## 5. 总结

EasyChat 采用了 **"同步核心逻辑 + 异步辅助逻辑"** 的架构：

*   **同步**: 消息内容落库 (	_message)。这是为了保证用户发的消息**一定**能被保存，避免消息丢失。
*   **异步 (RocketMQ)**: 
    *   更新会话列表的排序（通过 updated_at）。
    *   更新红点未读数。
    *   这些数据稍微延迟几百毫秒（Eventual Consistency）是可以接受的，不会严重影响用户体验，但能极大提升系统的吞吐量。
