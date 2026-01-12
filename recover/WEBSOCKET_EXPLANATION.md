# WebSocket 技术详解 - EasyChat 项目

本文档详细解析了 **EasyChat** 项目中 WebSocket 的配置、鉴权流程、消息路由机制以及核心代码实现。

## 1. 核心作用

在 EasyChat 中，WebSocket 是实现**实时通信**的基石，主要用于以下场景：

1.  **即时消息推送**: 服务器主动将新消息推送到在线用户的客户端，无需客户端轮询。
2.  **状态同步**: 实时推送用户上线/下线状态、正在输入状态等。
3.  **消息确认**: 发送消息后，服务器实时返回发送成功确认回执。

## 2. 协议与配置 (WebSocketConfig.java)

项目使用 **STOMP (Simple Text Oriented Messaging Protocol)** 协议运行在 WebSocket 之上，这使得消息路由更加标准化。

*   **Endpoint (连接点)**: /ws
    *   客户端连接地址: ws://localhost:8080/ws
    *   支持 **SockJS** 回退机制（如果浏览器不支持 WebSocket，自动降级为轮询）。
*   **Prefixes (前缀)**:
    *   /app: 客户端发送消息的目标前缀（例如：发送到 /app/chat.sendMessage）。
    *   /topic, /queue: 客户端订阅消息的前缀（例如：订阅 /user/queue/messages）。
    *   /user: 点对点消息的前缀（Spring 自动处理，将 /user/{userId}/queue/xxx 转换为特定 Session 的队列）。

## 3. 连接鉴权流程 (WebSocketHandshakeInterceptor.java)

WebSocket 连接建立时的鉴权逻辑与 HTTP API 略有不同，因为 WebSocket 握手请求通常不带自定义 Header。

1.  **客户端**: 连接时将 JWT Token 放入 URL 参数中，例如：ws://host/ws?token=eyJhbG...
2.  **服务端 (eforeHandshake)**:
    *   拦截握手请求。
    *   从 ServletRequest 的参数中提取 	oken。
    *   使用 JwtUtil.validateToken(token) 验证合法性。
    *   验证通过后，解析 userId 并存入 **WebSocket Session Attributes** 中（Key 为 "userId"）。
    *   **拒绝连接**: 如果 Token 无效或缺失，直接返回 alse，握手失败。

## 4. 消息路由与处理 (WebSocketController.java)

控制器负责处理客户端发送到 /app 开头的消息。

### 4.1 发送消息 (/app/chat.sendMessage)
*   **流程**:
    1.  从 Session 中获取发送者 userId。
    2.  调用 MessageService 将消息持久化到 MySQL。
    3.  检查接收者是否在线 (webSocketService.isUserOnline)。
    4.  **如果在线**: 使用 messagingTemplate.convertAndSendToUser 将消息推送到接收者的 /queue/messages。
    5.  **回执**: 向发送者推送一条确认消息到 /queue/notifications。

### 4.2 标记已读 (/app/chat.markRead)
*   客户端阅读消息后发送此指令。
*   服务器更新数据库状态，并可能触发未读数更新通知。

### 4.3 正在输入 (/app/chat.typing)
*   **特点**: 这是一个**瞬时消息**，不会存入数据库。
*   **流程**: 直接转发给接收者，告诉对方“对方正在输入...”。

### 4.4 心跳保活 (/app/heartbeat)
*   客户端定期发送，用于刷新 Redis 中的在线状态过期时间，防止因长时间无数据传输而被判定为离线。

## 5. 事件监听 (WebSocketEventListener.java)

通过监听 Spring 的 WebSocket 事件来管理用户状态。

*   **SessionConnectedEvent**:
    *   用户连接成功。
    *   更新 Redis 中的 online:user:{userId}。
    *   触发“好友上线”通知。
*   **SessionDisconnectEvent**:
    *   用户断开连接（关闭网页或网络中断）。
    *   删除 Redis 中的在线状态 key。
    *   触发“好友下线”通知。

## 6. 客户端订阅指南

前端（使用 STOMP.js）应订阅以下频道：

| 订阅路径 | 用途 |
| :--- | :--- |
| /user/queue/messages | 接收私聊新消息 |
| /user/queue/notifications | 接收系统通知（如发送确认、好友请求、正在输入） |
| /user/queue/errors | 接收错误信息 |
| /topic/online | (可选) 接收公共在线状态更新 |

## 7. 总结

EasyChat 的 WebSocket 实现是一个标准的 **Spring Boot + STOMP + Redis** 架构：
*   **Spring Security (Interceptor)** 保证连接安全。
*   **Controller** 处理业务逻辑。
*   **Redis** 管理分布式 Session（支持多实例扩展）。
*   **RocketMQ** (虽然此处未直接体现，但在 Service 层配合) 保证消息的最终一致性和异步处理。
