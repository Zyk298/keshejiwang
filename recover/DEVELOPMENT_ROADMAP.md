# EasyChat 开发路线图

## 📋 项目概述
EasyChat 是一个现代化的交友聊天系统，提供用户认证、资料管理、好友系统和即时通讯功能。

## ✅ 已完成功能

### Phase 0: 用户认证 ✅ (已完成)
- ✅ 用户注册（手机号/邮箱）
- ✅ 用户登录
- ✅ JWT 令牌认证
- ✅ 令牌刷新
- ✅ 用户登出
- ✅ 验证码发送
- ✅ 密码重置
- ✅ 在线状态管理

### Phase 1: 用户资料管理 ✅ (已完成)
**实际完成时间：约3天**

#### 核心功能
- ✅ 用户资料完善（昵称、性别、生日、地区）
- ✅ 个人简介
- ✅ 兴趣标签管理（最多10个）
- ✅ 照片上传（最多9张）
- ✅ 照片删除
- ✅ 资料查看（自己/他人）
- ✅ 头像功能（photos第一张作为头像）

#### 技术实现
- ✅ 文件上传处理（本地存储）
- ✅ 文件格式验证（JPG/PNG/GIF/WEBP）
- ✅ 文件大小限制（10MB）
- ✅ 数据验证
- ✅ 权限控制

#### 数据库表
- ✅ `t_profile` 用户资料表
- ✅ `t_interest` 兴趣标签字典表
- ✅ `t_user_interest` 用户-兴趣关联表

#### API接口
- ✅ GET /api/profile/me - 获取当前用户资料
- ✅ GET /api/profile/{userId} - 获取其他用户资料
- ✅ PUT /api/profile/me - 更新当前用户资料
- ✅ POST /api/profile/photo - 上传照片
- ✅ DELETE /api/profile/photo - 删除照片

---

## 🚀 开发路线图

### Phase 2: 好友系统 ✅ (已完成)
**实际完成时间：约1天**

#### 核心功能
- ✅ 用户搜索（昵称/手机号/用户ID）
- ✅ 发送好友请求
- ✅ 接受/拒绝好友请求
- ✅ 删除好友
- ✅ 好友列表
- ✅ 好友请求列表（收到/发送）
- ✅ 推荐好友（基于地区/兴趣）
- ✅ 好友备注
- ⏳ 附近的人（可选，待实现）

#### 技术实现
- ✅ 好友关系双向存储
- ✅ 好友请求状态管理（PENDING/ACCEPTED/REJECTED）
- ✅ 推荐算法（基于兴趣标签、地区匹配）
- ✅ 分页查询优化
- ✅ 事务管理保证数据一致性

#### 数据库表
- ✅ `t_friend` 好友关系表
- ✅ `t_friend_request` 好友请求表

#### API接口
- ✅ POST /api/friends/search - 搜索用户
- ✅ POST /api/friends/request - 发送好友请求
- ✅ PUT /api/friends/request/{id} - 处理好友请求
- ✅ GET /api/friends - 获取好友列表
- ✅ GET /api/friends/requests/received - 获取收到的请求
- ✅ GET /api/friends/requests/sent - 获取发送的请求
- ✅ DELETE /api/friends/{friendId} - 删除好友
- ✅ PUT /api/friends/{friendId}/remark - 更新好友备注
- ✅ GET /api/friends/recommend - 推荐好友

---

### Phase 3: 即时通讯基础 ✅ (已完成)
**预计时间：7-10天**
**实际完成时间：1天**

#### 核心功能
- [x] WebSocket 集成
- [x] 连接管理
- [x] 在线状态同步
- [x] 心跳检测
- [x] 私聊消息发送/接收
- [x] 消息持久化
- [x] 消息已读/未读状态
- [x] 会话列表
- [x] 未读消息数统计

#### 技术要点
- Spring WebSocket ✅
- STOMP 协议 ✅
- Redis 缓存在线用户 ✅
- 消息分页加载 ✅

#### 数据库表
- `t_message` 消息表 ✅
- `t_conversation` 会话表 ✅
- `t_conversation_member` 会话成员表 ✅
- `t_message_read` 消息已读状态表 ✅

#### 已完成工作
- ✅ 数据库设计和迁移脚本
- ✅ 实体类和枚举（Message, Conversation, ConversationMember, MessageType, MessageStatus）
- ✅ DTO 类（MessageDTO, ConversationDTO, SendMessageRequest, OnlineStatusDTO）
- ✅ WebSocket 配置（WebSocketConfig, 握手拦截器, 通道拦截器, 事件监听器）
- ✅ Mapper 层（ConversationMapper, MessageMapper, ConversationMemberMapper + XML）
- ✅ Service 层（ConversationService, MessageService, WebSocketService, OnlineStatusService + 实现）
- ✅ Controller 层（ConversationController, MessageController, WebSocketController）

#### 相关文档
- [Phase 3 实施计划](PHASE3_MESSAGING_PLAN.md)
- [Phase 3 完成报告](PHASE3_COMPLETION_REPORT.md)
- [Phase 3 快速开始](PHASE3_QUICKSTART.md)
- [Phase 3 开发总结](PHASE3_SUMMARY.md)


---

### Phase 4: 多媒体消息
**预计时间：5-7天**

#### 核心功能
- [ ] 图片消息
- [ ] 语音消息
- [ ] 文件传输
- [ ] 表情包
- [ ] 消息撤回
- [ ] 消息转发

#### 技术要点
- 文件上传优化
- 大文件分片上传
- 音频录制和播放
- 消息类型扩展

#### 数据库表
- `t_message` 扩展（支持多种消息类型）
- `t_file` 文件信息表

---

### Phase 5: 群组功能
**预计时间：7-10天**

#### 核心功能
- [ ] 创建群组
- [ ] 邀请成员
- [ ] 加入/退出群组
- [ ] 群组信息管理
- [ ] 群主/管理员权限
- [ ] 群聊消息
- [ ] @提醒功能
- [ ] 群公告
- [ ] 群成员列表

#### 技术要点
- 群组权限管理
- 群消息广播
- @功能实现
- 群成员管理

#### 数据库表
- `t_group` 群组表
- `t_group_member` 群成员表
- `t_group_message` 群消息表

---

### Phase 6: 增强功能
**预计时间：5-7天**

#### 核心功能
- [ ] 消息推送（离线消息）
- [ ] 系统通知
- [ ] 黑名单
- [ ] 举报功能
- [ ] 敏感词过滤
- [ ] 消息搜索
- [ ] 聊天记录导出

#### 技术要点
- 推送服务集成
- 敏感词库
- 全文搜索（Elasticsearch）
- 数据导出

---

### Phase 7: 高级功能（可选）
**预计时间：根据需求定**

#### 核心功能
- [ ] 语音通话
- [ ] 视频通话
- [ ] 朋友圈/动态
- [ ] 实名认证
- [ ] VIP 功能
- [ ] 红包功能
- [ ] 小游戏

---

## 📊 技术栈

### 后端
- Spring Boot 3.x
- Spring Security
- MyBatis
- Redis
- WebSocket
- JWT

### 数据库
- MySQL 8.0

### 文件存储
- 本地存储 / 阿里云OSS

### 消息队列（可选）
- RabbitMQ / Kafka

### 搜索引擎（可选）
- Elasticsearch

---

## 🎯 当前建议

### 立即开始：Phase 2 - 好友系统

**为什么从这里开始？**
1. ✅ 用户认证和资料管理已完成
2. ✅ 好友系统是即时通讯的前置条件
3. ✅ 可以利用已有的用户资料数据
4. ✅ 相对独立，风险可控

**开发顺序：**
```
1. 数据库设计和迁移
   ↓
2. 实体类和DTO
   ↓
3. Mapper 层
   ↓
4. Service 层（核心业务逻辑）
   ↓
5. Controller 层（API接口）
   ↓
6. 推荐算法实现
   ↓
7. 测试和优化
```

**预期成果：**
- 用户可以搜索其他用户
- 用户可以发送和接收好友请求
- 用户可以管理好友列表
- 系统可以推荐潜在好友
- 为即时通讯功能准备好社交关系基础

---

## 📝 开发建议

### 1. 迭代开发
每个 Phase 都应该：
- 先实现核心功能
- 充分测试
- 再添加增强功能

### 2. 代码质量
- 保持代码简洁
- 遵循 SOLID 原则
- 编写单元测试
- 及时重构

### 3. 性能优化
- 合理使用缓存
- 数据库索引优化
- 异步处理
- 分页加载

### 4. 安全性
- 输入验证
- SQL 注入防护
- XSS 防护
- 权限控制

---

## 🔗 相关文档

- [用户资料功能总结](PROFILE_FEATURE_SUMMARY.md)
- [用户资料API测试](PROFILE_API_TEST.md)
- [API 测试指南](API_TEST_GUIDE.md)
- [Mapper开发指南](MAPPER_DEVELOPMENT_GUIDE.md)

---

## 📅 时间规划

| Phase | 功能 | 预计时间 | 状态 | 累计时间 |
|-------|------|----------|------|----------|
| 0 | 用户认证 | - | ✅ 已完成 | - |
| 1 | 用户资料 | 3-5天 | ✅ 已完成 | 3天 |
| 2 | 好友系统 | 5-7天 | 🎯 进行中 | 8-10天 |
| 3 | 即时通讯 | 7-10天 | ⏳ 待开始 | 15-20天 |
| 4 | 多媒体 | 5-7天 | ⏳ 待开始 | 20-27天 |
| 5 | 群组功能 | 7-10天 | ⏳ 待开始 | 27-37天 |
| 6 | 增强功能 | 5-7天 | ⏳ 待开始 | 32-44天 |

**总计：约 1-1.5 个月完成核心功能**

---

## 🎉 下一步行动

准备好开始好友系统的开发了吗？我可以帮你：

1. ✅ 创建数据库迁移脚本
2. ✅ 生成实体类和 DTO
3. ✅ 实现 Mapper 层
4. ✅ 实现 Service 和 Controller
5. ✅ 实现推荐算法
6. ✅ 编写测试用例

**建议的实施步骤：**

### 第一步：数据库设计（0.5天）
- 创建好友关系表
- 创建好友请求表
- 添加必要的索引

### 第二步：基础功能（2天）
- 用户搜索
- 发送好友请求
- 处理好友请求
- 好友列表查询

### 第三步：增强功能（2天）
- 好友推荐算法
- 好友备注
- 请求消息
- 分页优化

### 第四步：测试优化（1天）
- API测试
- 性能测试
- 边界情况处理

让我知道你想从哪里开始！🚀
