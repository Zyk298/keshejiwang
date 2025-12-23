-- ========================================
-- Phase 3: 即时通讯基础 - 数据库迁移脚本
-- Version: V3
-- Description: 创建消息系统相关表
-- ========================================

-- 1. 会话表 (t_conversation)
-- 用于管理用户之间的聊天会话
CREATE TABLE IF NOT EXISTS t_conversation (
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
    
    INDEX idx_user1_time (user1_id, last_message_time DESC),
    INDEX idx_user2_time (user2_id, last_message_time DESC)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='会话表';

-- 2. 消息表 (t_message)
-- 存储所有聊天消息
CREATE TABLE IF NOT EXISTS t_message (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '消息ID',
    conversation_id BIGINT NOT NULL COMMENT '会话ID',
    sender_id BIGINT NOT NULL COMMENT '发送者ID',
    receiver_id BIGINT NOT NULL COMMENT '接收者ID',
    content TEXT NOT NULL COMMENT '消息内容',
    message_type VARCHAR(20) NOT NULL DEFAULT 'TEXT' COMMENT '消息类型 (TEXT, IMAGE, VOICE, FILE, SYSTEM)',
    status VARCHAR(20) NOT NULL DEFAULT 'SENT' COMMENT '消息状态 (SENDING, SENT, DELIVERED, READ, FAILED)',
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '发送时间',
    updated_at TIMESTAMP NULL ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    
    FOREIGN KEY (sender_id) REFERENCES t_user(id) ON DELETE CASCADE,
    FOREIGN KEY (receiver_id) REFERENCES t_user(id) ON DELETE CASCADE,
    FOREIGN KEY (conversation_id) REFERENCES t_conversation(id) ON DELETE CASCADE,
    
    INDEX idx_conversation_time (conversation_id, created_at DESC),
    INDEX idx_sender (sender_id),
    INDEX idx_receiver (receiver_id),
    INDEX idx_status (status),
    INDEX idx_receiver_status (receiver_id, status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='消息表';

-- 3. 会话成员表 (t_conversation_member)
-- 管理会话成员信息和未读消息数
CREATE TABLE IF NOT EXISTS t_conversation_member (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '主键',
    conversation_id BIGINT NOT NULL COMMENT '会话ID',
    user_id BIGINT NOT NULL COMMENT '用户ID',
    unread_count INT NOT NULL DEFAULT 0 COMMENT '未读消息数',
    last_read_message_id BIGINT COMMENT '最后已读消息ID',
    last_read_at TIMESTAMP NULL COMMENT '最后阅读时间',
    joined_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '加入时间',
    updated_at TIMESTAMP NULL ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    
    UNIQUE KEY uk_conversation_user (conversation_id, user_id),
    FOREIGN KEY (conversation_id) REFERENCES t_conversation(id) ON DELETE CASCADE,
    FOREIGN KEY (user_id) REFERENCES t_user(id) ON DELETE CASCADE,
    
    INDEX idx_user (user_id),
    INDEX idx_user_unread (user_id, unread_count),
    INDEX idx_conversation (conversation_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='会话成员表';

-- 4. 消息已读状态表 (t_message_read)
-- 记录消息的已读状态
CREATE TABLE IF NOT EXISTS t_message_read (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '主键',
    message_id BIGINT NOT NULL COMMENT '消息ID',
    user_id BIGINT NOT NULL COMMENT '用户ID',
    read_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '阅读时间',
    
    UNIQUE KEY uk_message_user (message_id, user_id),
    FOREIGN KEY (message_id) REFERENCES t_message(id) ON DELETE CASCADE,
    FOREIGN KEY (user_id) REFERENCES t_user(id) ON DELETE CASCADE,
    
    INDEX idx_user (user_id),
    INDEX idx_message (message_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='消息已读状态表';

-- ========================================
-- 数据初始化（可选）
-- ========================================

-- 可以在这里添加一些初始化数据
-- 例如：系统消息模板等

-- ========================================
-- 索引优化说明
-- ========================================
-- 1. t_conversation.uk_users: 确保同一对用户只有一个会话
-- 2. t_conversation.idx_user1_time/idx_user2_time: 优化会话列表查询
-- 3. t_message.idx_conversation_time: 优化消息历史查询
-- 4. t_message.idx_receiver_status: 优化未读消息查询
-- 5. t_conversation_member.uk_conversation_user: 确保用户在会话中唯一
-- 6. t_conversation_member.idx_user_unread: 优化未读消息统计
-- 7. t_message_read.uk_message_user: 确保消息已读状态唯一

-- ========================================
-- 注意事项
-- ========================================
-- 1. 会话表中 user1_id < user2_id，确保会话唯一性
-- 2. 消息状态流转：SENDING -> SENT -> DELIVERED -> READ
-- 3. 未读消息数通过触发器或应用层维护
-- 4. 考虑定期归档历史消息以优化性能
