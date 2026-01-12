-- --------------------------------------------------------
-- EasyChat 交友系统数据库 DDL (Data Definition Language) 脚本
-- --------------------------------------------------------
-- 说明：此脚本用于创建数据库和所有必要的表结构
-- 使用方法：mysql -u root -p < easychat.sql
-- --------------------------------------------------------

-- 1. 创建数据库（如果不存在则创建）
CREATE DATABASE IF NOT EXISTS easychat 
    DEFAULT CHARACTER SET utf8mb4 
    DEFAULT COLLATE utf8mb4_unicode_ci;

-- 2. 使用数据库
USE easychat;

-- ========================================
-- 3. 基础表结构
-- ========================================

-- 3.1 用户身份表 (t_user)
-- 存储用户的核心认证信息
CREATE TABLE IF NOT EXISTS t_user (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '主键，用户唯一标识符',
    phone_number VARCHAR(20) UNIQUE COMMENT '电话号码 (用于登录/注册)',
    email VARCHAR(100) UNIQUE COMMENT '邮箱地址',
    password_hash VARCHAR(255) NOT NULL COMMENT '加密后的密码 (如 BCrypt)',
    status VARCHAR(20) NOT NULL DEFAULT 'ACTIVE' COMMENT '账号状态 (ACTIVE, BANNED, PENDING)',
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '注册时间',
    updated_at TIMESTAMP NULL ON UPDATE CURRENT_TIMESTAMP COMMENT '最后更新时间'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='用户表';

-- 3.2 个人资料表 (t_profile)
-- 存储用户的详细个人资料
CREATE TABLE IF NOT EXISTS t_profile (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '主键',
    user_id BIGINT UNIQUE NOT NULL COMMENT '外键，关联用户表',
    nickname VARCHAR(50) NOT NULL COMMENT '昵称',
    gender VARCHAR(10) NOT NULL COMMENT '性别 (MALE, FEMALE, OTHER)',
    date_of_birth DATE NOT NULL COMMENT '出生日期',
    city VARCHAR(50) COMMENT '所在城市/区域',
    bio TEXT COMMENT '自我介绍',
    photos JSON COMMENT '存储照片URL列表（需序列化）',
    last_active_at TIMESTAMP NULL COMMENT '上次活跃时间',
    FOREIGN KEY (user_id) REFERENCES t_user(id) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='个人资料表';

-- 3.3 兴趣标签字典表 (t_interest)
-- 存储系统预设或用户自定义的兴趣标签
CREATE TABLE IF NOT EXISTS t_interest (
    id SMALLINT PRIMARY KEY AUTO_INCREMENT COMMENT '标签 ID',
    name VARCHAR(50) UNIQUE NOT NULL COMMENT '标签名称',
    category VARCHAR(50) COMMENT '标签分类'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='兴趣标签表';

-- 3.4 用户-兴趣关联表 (t_user_interest)
-- 记录用户和兴趣标签的多对多关系
CREATE TABLE IF NOT EXISTS t_user_interest (
    user_id BIGINT NOT NULL COMMENT '用户 ID',
    interest_id SMALLINT NOT NULL COMMENT '兴趣标签 ID',
    PRIMARY KEY (user_id, interest_id),
    FOREIGN KEY (user_id) REFERENCES t_user(id) ON DELETE CASCADE,
    FOREIGN KEY (interest_id) REFERENCES t_interest(id) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='用户兴趣关联表';

-- 3.5 喜欢/滑动记录表 (t_like_swipe)
-- 记录用户的单向滑动操作
CREATE TABLE IF NOT EXISTS t_like_swipe (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '主键',
    swiper_id BIGINT NOT NULL COMMENT '操作者用户 ID',
    target_id BIGINT NOT NULL COMMENT '被操作者用户 ID',
    action VARCHAR(10) NOT NULL COMMENT '操作类型 (LIKE, SKIP, SUPER_LIKE)',
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '操作时间',
    UNIQUE KEY uk_swiper_target (swiper_id, target_id),
    FOREIGN KEY (swiper_id) REFERENCES t_user(id) ON DELETE CASCADE,
    FOREIGN KEY (target_id) REFERENCES t_user(id) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='滑动记录表';

-- 3.6 匹配关系表 (t_match)
-- 记录双向喜欢成功建立的匹配关系
CREATE TABLE IF NOT EXISTS t_match (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '主键',
    user1_id BIGINT NOT NULL COMMENT '匹配双方 ID (约定 user1_id < user2_id)',
    user2_id BIGINT NOT NULL COMMENT '匹配双方 ID',
    match_time TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '匹配成功时间',
    status VARCHAR(20) NOT NULL DEFAULT 'ACTIVE' COMMENT '关系状态 (ACTIVE, CLOSED, BLOCKED)',
    UNIQUE KEY uk_match_pair (user1_id, user2_id),
    FOREIGN KEY (user1_id) REFERENCES t_user(id) ON DELETE CASCADE,
    FOREIGN KEY (user2_id) REFERENCES t_user(id) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='匹配关系表';

-- 3.7 关注关系表 (t_follow)
-- 记录用户的单向关注关系
CREATE TABLE IF NOT EXISTS t_follow (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '主键',
    follower_id BIGINT NOT NULL COMMENT '关注发起者的用户 ID',
    following_id BIGINT NOT NULL COMMENT '被关注目标的用户 ID',
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '关注时间',
    UNIQUE KEY uk_follower_following (follower_id, following_id),
    FOREIGN KEY (follower_id) REFERENCES t_user(id) ON DELETE CASCADE,
    FOREIGN KEY (following_id) REFERENCES t_user(id) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='关注关系表';

-- ========================================
-- 4. 好友系统相关表
-- ========================================

-- 4.1 好友关系表 (t_friend)
CREATE TABLE IF NOT EXISTS t_friend (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '主键',
    user_id BIGINT NOT NULL COMMENT '用户ID',
    friend_id BIGINT NOT NULL COMMENT '好友ID',
    remark VARCHAR(50) COMMENT '备注名',
    status VARCHAR(20) NOT NULL DEFAULT 'ACTIVE' COMMENT '状态 (ACTIVE, BLOCKED)',
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '成为好友时间',
    updated_at TIMESTAMP NULL ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    UNIQUE KEY uk_user_friend (user_id, friend_id),
    FOREIGN KEY (user_id) REFERENCES t_user(id) ON DELETE CASCADE,
    FOREIGN KEY (friend_id) REFERENCES t_user(id) ON DELETE CASCADE,
    INDEX idx_user_id (user_id),
    INDEX idx_friend_id (friend_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='好友关系表';

-- 4.2 好友请求表 (t_friend_request)
CREATE TABLE IF NOT EXISTS t_friend_request (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '主键',
    from_user_id BIGINT NOT NULL COMMENT '请求者ID',
    to_user_id BIGINT NOT NULL COMMENT '接收者ID',
    message VARCHAR(200) COMMENT '请求消息',
    status VARCHAR(20) NOT NULL DEFAULT 'PENDING' COMMENT '状态 (PENDING, ACCEPTED, REJECTED, CANCELLED)',
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    updated_at TIMESTAMP NULL ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    FOREIGN KEY (from_user_id) REFERENCES t_user(id) ON DELETE CASCADE,
    FOREIGN KEY (to_user_id) REFERENCES t_user(id) ON DELETE CASCADE,
    INDEX idx_to_user_status (to_user_id, status),
    INDEX idx_from_user_status (from_user_id, status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='好友请求表';

-- ========================================
-- 5. 消息系统相关表
-- ========================================

-- 5.1 会话表 (t_conversation)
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

-- 5.2 消息表 (t_message)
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

-- 5.3 会话成员表 (t_conversation_member)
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

-- 5.4 消息已读状态表 (t_message_read)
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
-- 6. 用户设置和系统配置表
-- ========================================

-- 6.1 用户设置表 (t_user_setting)
CREATE TABLE IF NOT EXISTS t_user_setting (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '主键',
    user_id BIGINT NOT NULL COMMENT '用户ID',
    setting_key VARCHAR(100) NOT NULL COMMENT '设置键',
    setting_value TEXT COMMENT '设置值',
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    updated_at TIMESTAMP NULL ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    UNIQUE KEY uk_user_setting (user_id, setting_key),
    FOREIGN KEY (user_id) REFERENCES t_user(id) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='用户设置表';

-- 6.2 系统参数表 (t_system_config)
CREATE TABLE IF NOT EXISTS t_system_config (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '主键',
    config_key VARCHAR(100) NOT NULL UNIQUE COMMENT '配置键',
    config_value TEXT COMMENT '配置值',
    config_type VARCHAR(50) DEFAULT 'STRING' COMMENT '配置类型 (STRING, NUMBER, BOOLEAN, JSON)',
    description VARCHAR(500) COMMENT '配置描述',
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    updated_at TIMESTAMP NULL ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='系统参数表';

-- ========================================
-- 7. 权限管理相关表
-- ========================================

-- 7.1 角色表 (t_role)
CREATE TABLE IF NOT EXISTS t_role (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '主键',
    role_name VARCHAR(50) NOT NULL UNIQUE COMMENT '角色名称',
    role_code VARCHAR(50) NOT NULL UNIQUE COMMENT '角色代码',
    description VARCHAR(500) COMMENT '角色描述',
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    updated_at TIMESTAMP NULL ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='角色表';

-- 7.2 权限表 (t_permission)
CREATE TABLE IF NOT EXISTS t_permission (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '主键',
    permission_name VARCHAR(100) NOT NULL UNIQUE COMMENT '权限名称',
    permission_code VARCHAR(100) NOT NULL UNIQUE COMMENT '权限代码',
    resource VARCHAR(100) COMMENT '资源',
    action VARCHAR(50) COMMENT '操作',
    description VARCHAR(500) COMMENT '权限描述',
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    updated_at TIMESTAMP NULL ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='权限表';

-- 7.3 用户角色关联表 (t_user_role)
CREATE TABLE IF NOT EXISTS t_user_role (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '主键',
    user_id BIGINT NOT NULL COMMENT '用户ID',
    role_id BIGINT NOT NULL COMMENT '角色ID',
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    UNIQUE KEY uk_user_role (user_id, role_id),
    FOREIGN KEY (user_id) REFERENCES t_user(id) ON DELETE CASCADE,
    FOREIGN KEY (role_id) REFERENCES t_role(id) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='用户角色关联表';

-- 7.4 角色权限关联表 (t_role_permission)
CREATE TABLE IF NOT EXISTS t_role_permission (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '主键',
    role_id BIGINT NOT NULL COMMENT '角色ID',
    permission_id BIGINT NOT NULL COMMENT '权限ID',
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    UNIQUE KEY uk_role_permission (role_id, permission_id),
    FOREIGN KEY (role_id) REFERENCES t_role(id) ON DELETE CASCADE,
    FOREIGN KEY (permission_id) REFERENCES t_permission(id) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='角色权限关联表';

-- ========================================
-- 初始化完成
-- ========================================
SELECT 'Database easychat initialized successfully!' AS message;
