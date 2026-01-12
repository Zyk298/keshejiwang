# EasyChat - 现代实时聊天应用项目文档

## 1. 需求分析

EasyChat 是一个功能齐全的现代实时聊天应用，旨在为用户提供一个稳定、高效且用户体验良好的社交沟通平台。项目要解决的核心问题包括：

- **实时通讯**：实现用户之间一对一的即时消息传递，保证消息的低延迟和高可靠性。
- **用户与社交管理**：提供完整的用户生命周期管理（注册、登录、资料修改），以及核心的社交功能（好友添加、删除、搜索、推荐）。
- **状态同步**：实时同步用户在线状态、消息已读/未读状态、好友申请通知等，提升应用的互动性和实时性。
- **现代化体验**：提供一个简洁、优雅、响应迅速的前端界面，注重用户交互的每一个细节，如动画效果、即时反馈和清晰的视觉引导。
- **系统解耦与可扩展性**：后端架构需具备良好的扩展性，通过异步处理和缓存机制来应对高并发场景，确保系统的稳定和高效。

## 2. 技术栈和工具

本项目采用前后端分离的架构，整合了一系列现代、主流的技术和工具。

- **后端技术**:
    - **编程语言**: Java 17
    - **核心框架**: Spring Boot 3
    - **数据持久化**: MyBatis + MySQL
    - **实时通讯**: Spring WebSocket (STOMP over WebSocket)
    - **缓存**: Spring Data Redis (用于缓存会话、用户状态和热点数据)
    - **消息队列**: Apache RocketMQ (用于异步处理消息保存、会话更新和未读数计算，实现系统解耦)
    - **认证与授权**: JSON Web Tokens (JWT)
    - **构建工具**: Maven

- **前端技术**:
    - **核心技术**: 原生 HTML5, CSS3, JavaScript (ES6+)
    - **实时通讯库**: SockJS 和 Stomp.js (用于与后端 WebSocket 服务建立稳定连接)
    - **UI & 交互**:
        - 使用 Toastify.js 进行轻量级消息提醒。
        - 通过原生 CSS 动画（如 Flexbox, Grid, Transitions, Animations）实现现代化的布局和交互效果。

- **开发工具**:
    - **IDE**: Visual Studio Code / IntelliJ IDEA
    - **数据库管理**: MySQL Workbench / DBeaver
    - **API 测试**: Postman / Apifox

## 3. 设计和实现

### 3.1 架构设计

项目遵循经典的三层架构，并引入了缓存和消息队列来优化性能和可靠性。

```
+----------------+      +-----------------+      +----------------+
|   前端应用      |      |   Nginx/Gateway |      |    后端集群     |
| (HTML/JS/CSS)  |<---->|   (未来扩展)    |<---->| (Spring Boot)  |
+----------------+      +-----------------+      +----------------+
       |                                                 |
       | HTTP/WebSocket                                  |
       |                                                 |
+------v-------------------------------------------------v------+
|                          后端核心服务层                         |
|                                                                 |
|  +------------------+  +------------------+  +----------------+  |
|  |   Controller     |  | WebSocket Ctrl.  |  |    Service     |  |
|  | (REST API)       |  | (STOMP)          |  |  (业务逻辑)    |  |
|  +------------------+  +------------------+  +----------------+  |
|          |                      |                      |          |
|          +----------------------+----------------------+          |
|                                 |                                 |
+---------------------------------v---------------------------------+
|                         数据与中间件层                            |
|                                                                 |
|  +----------+   +-----------+   +----------+   +---------------+  |
|  |  MyBatis |   |   MySQL   |   |   Redis  |   |   RocketMQ    |  |
|  | (Mapper) |   | (数据库)  |   |  (缓存)  |   | (消息队列)    |  |
|  +----------+   +-----------+   +----------+   +---------------+  |
+-----------------------------------------------------------------+
```

- **前端 (Frontend)**: 负责用户界面和交互。它通过 RESTful API 与后端进行数据交换（如获取好友列表、修改个人资料），并通过 WebSocket 连接接收和发送实时消息。
- **后端 (Backend)**:
    - **Controller/WebSocket Controller**: 处理来自前端的 HTTP 请求和 WebSocket 消息。
    - **Service**: 封装核心业务逻辑，如用户管理、消息处理、好友关系等。
    - **Mapper**: 通过 MyBatis 与 MySQL 数据库交互。
    - **中间件集成**:
        - **Redis**: 用于高速缓存常用数据，如用户在线状态、会话信息、好友关系等，减少数据库压力。
        - **RocketMQ**: 用于将耗时或非核心操作（如更新会话最后一条消息、计算未读数）异步化，提高主流程（如发送消息）的响应速度。

### 3.2 数据库设计

数据库主要包含以下核心表：
- `users`: 存储用户信息（账号、密码、状态）。
- `profiles`: 存储用户详细资料（昵称、头像、简介、兴趣等）。
- `friends`: 存储好友关系。
- `friend_requests`: 记录好友申请的状态。
- `conversations`: 存储会话信息。
- `conversation_members`: 记录用户与会话的关联及未读消息数。
- `messages`: 存储所有聊天消息。

## 4. 关键功能实现

### 4.1 实时消息推送

实时消息是项目的核心。其流程经过了多次迭代和修复，最终确定为以下健壮的方案：

1.  **前端发送**: 用户通过 `stompClient.send()` 将消息发送到后端的 `/app/chat.sendMessage` 端点。
2.  **后端接收**: `WebSocketController` 接收到消息，并立即调用 `MessageService`。
3.  **核心处理 (`MessageServiceImpl.sendMessage`)**:
    - **持久化**: 将消息立即保存到 MySQL 数据库，确保消息不丢失。
    - **异步任务**: 将“更新会话”和“更新未读数”等非核心任务封装成消息，发送到 RocketMQ，由消费者异步处理。
    - **实时推送**: **直接调用 `WebSocketService.sendToUser`**，将消息实时推送给接收者的 `/user/queue/messages` 频道。

**关键代码片段 (`MessageServiceImpl.java`):**
```java
// ...
// 4. 同步保存消息到数据库
messageMapper.insert(message);

// 5. & 6. 发送到消息队列进行异步处理
messageQueueService.asyncUpdateConversation(conversation.getId(), message.getId());
messageQueueService.asyncUpdateUnreadCount(conversation.getId(), receiverId, 1);

// 7. 更新缓存
cacheService.incrementUnreadCount(receiverId, conversation.getId(), 1);

// 8. 通过 WebSocket 实时推送消息 (核心)
webSocketService.sendToUser(receiverId, "/queue/messages", message);
// ...
```

### 4.2 WebSocket 安全认证

为了确保 WebSocket 连接的安全性，项目实现了基于 JWT 的自定义认证流程，而非依赖传统的 Spring Security 会话。

1.  **前端连接**: 客户端在建立 WebSocket 连接时，将登录后获取的 JWT 作为查询参数附加到 URL 上。
    `new SockJS(CONFIG.WS_URL + '?token=' + token)`
2.  **握手拦截 (`WebSocketHandshakeInterceptor`)**: 后端在 WebSocket 握手阶段拦截请求，从 URL 中提取 Token 并进行验证。验证通过后，将 `userId` 存入 WebSocket 的会话属性（`attributes`）中。
3.  **绑定用户 (`WebSocketChannelInterceptor`)**: 在 `CONNECT` 帧到达时，此拦截器从会话属性中读取 `userId`，并创建一个 `Principal` 对象，通过 `accessor.setUser(principal)` 将用户身份与当前的 WebSocket 连接进行绑定。

**关键代码片段 (`WebSocketChannelInterceptor.java`):**
```java
if (StompCommand.CONNECT.equals(command)) {
    // 从 Session Attributes 中获取 userId (由 HandshakeInterceptor 设置)
    Object userIdObj = accessor.getSessionAttributes().get("userId");
    if (userIdObj != null) {
        String userId = userIdObj.toString();
        Principal principal = () -> userId;
        accessor.setUser(principal); // 关键：将 Principal 绑定到连接
    }
}
```
这个绑定是 `convertAndSendToUser` 方法能够正确定位并推送消息给特定用户的关键。

## 5. 挑战与解决方案

- **挑战1：实时消息重复或丢失**
    - **问题**: 初期版本中，用户会收到重复的消息，或者必须刷新才能看到新消息。
    - **原因分析**: 经过排查，发现了两个问题：
        1.  **重复发送**: `WebSocketController` 和 `MessageService` 两层都进行了 WebSocket 推送，导致重复。
        2.  **消息丢失**: 后端在推送前进行了不必要的“在线状态”检查（`isUserOnline`），由于 Redis 状态可能与 WebSocket 连接状态不同步，导致消息被错误地丢弃。同时，WebSocket 连接没有绑定 `Principal`，导致 `sendToUser` 无法找到目标。
    - **解决方案**:
        1.  **统一推送点**: 移除了 `WebSocketController` 中的推送逻辑，确保只有 `MessageService` 作为唯一的消息推送出口。
        2.  **移除在线检查**: 删除了 `sendToUser` 方法中对 Redis 在线状态的依赖，信任 STOMP 代理本身的消息投递能力。
        3.  **绑定 Principal**: 在 `WebSocketChannelInterceptor` 中为每个连接显式设置了用户 `Principal`，解决了消息路由的核心问题。

- **挑战2：前端 UI/UX 不佳**
    - **问题**: 项目初期，前端页面功能简陋，用户体验差，例如：登录/注册流程繁琐、兴趣选择方式原始、系统提醒遮挡内容、缺乏视觉吸引力等。
    - **解决方案**: 对前端进行了**彻底的 UI/UX 翻新**：
        1.  **重构登录/注册页**: 设计了带有翻转动画的双面板布局，美观且交互性强。
        2.  **重构资料设置页**: 重新设计了页面布局，解决了内容过长的问题，并将原始的复选框升级为现代化的**可点击标签云**。
        3.  **优化系统提醒**: 将 `Toast` 提醒的位置移至右下角，并缩短了显示时间，避免了对导航栏的遮挡。
        4.  **全局样式提升**: 实现了全新的 `style.css`，统一了颜色、字体、间距和阴影，并为按钮、输入框、卡片等组件添加了更平滑的过渡和悬停效果，使整体视觉风格简洁优雅。

- **挑战3：Redis 序列化 `LocalDateTime` 失败**
    - **问题**: 在缓存包含 `LocalDateTime` 字段的对象（如 `Conversation`）时，系统抛出 `SerializationException`。
    - **解决方案**: 修改 `RedisConfig.java`，为 `RedisTemplate` 提供了自定义的 `ObjectMapper`，并为其注册了 `JavaTimeModule`，同时启用了多态类型支持，从根本上解决了 Java 8+ 时间类型的序列化问题。

## 6. 项目成果

项目最终完成了一个功能完善、体验良好的实时聊天应用，其核心功能列表如下：

- **用户模块**:
    - [x] 用户注册与登录（采用 JWT 认证）
    - [x] 个人资料创建与编辑（包括头像上传、兴趣选择）
- **好友模块**:
    - [x] 按用户名、城市、兴趣等关键词搜索用户
    - [x] 发送/接受/拒绝好友申请
    - [x] 好友列表展示
    - [x] 基于共同兴趣的好友推荐
- **聊天模块**:
    - [x] **实时**一对一文字聊天
    - [x] **实时**图片/文件收发（上传后发送 `IMAGE/FILE` 消息，接收方可直接预览/下载）
    - [x] 会话列表展示，包含最后一条消息预览和时间
    - [x] **实时**更新的未读消息数（在会话列表和主标签上）
    - [x] 进入会话自动标记已读，并实时更新未读总数
- **前端体验**:
    - [x] 简洁、优雅、响应迅速的现代化 UI
    - [x] 流畅的登录/注册翻转动画
    - [x] 直观的标签云式兴趣选择
    - [x] 无干扰的右下角系统消息提醒
    - [x] 包含好友推荐和搜索功能的“发现”页面
    - [x] 在“Requests”和“Chats”标签上的实时未读计数徽章
