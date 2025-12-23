-- --------------------------------------------------------
-- 交友系统数据库 DDL (Data Definition Language) 脚本
-- --------------------------------------------------------

-- 1. 用户身份表 (t_user)
-- 存储用户的核心认证信息
CREATE TABLE t_user (
                        id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '主键，用户唯一标识符',
                        phone_number VARCHAR(20) UNIQUE COMMENT '电话号码 (用于登录/注册)',
                        email VARCHAR(100) UNIQUE COMMENT '邮箱地址',
                        password_hash VARCHAR(255) NOT NULL COMMENT '加密后的密码 (如 BCrypt)',
                        status VARCHAR(20) NOT NULL DEFAULT 'ACTIVE' COMMENT '账号状态 (ACTIVE, BANNED, PENDING)',
                        created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '注册时间',
                        updated_at TIMESTAMP NULL ON UPDATE CURRENT_TIMESTAMP COMMENT '最后更新时间'
);

-- 2. 个人资料表 (t_profile)
-- 存储用户的详细个人资料
CREATE TABLE t_profile (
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
);

-- 3. 兴趣标签字典表 (t_interest)
-- 存储系统预设或用户自定义的兴趣标签
CREATE TABLE t_interest (
                            id SMALLINT PRIMARY KEY AUTO_INCREMENT COMMENT '标签 ID',
                            name VARCHAR(50) UNIQUE NOT NULL COMMENT '标签名称',
                            category VARCHAR(50) COMMENT '标签分类'
);

-- 4. 用户-兴趣关联表 (t_user_interest)
-- 记录用户和兴趣标签的多对多关系
CREATE TABLE t_user_interest (
                                 user_id BIGINT NOT NULL COMMENT '用户 ID',
                                 interest_id SMALLINT NOT NULL COMMENT '兴趣标签 ID',
                                 PRIMARY KEY (user_id, interest_id),
                                 FOREIGN KEY (user_id) REFERENCES t_user(id) ON DELETE CASCADE,
                                 FOREIGN KEY (interest_id) REFERENCES t_interest(id) ON DELETE CASCADE
);

-- 5. 喜欢/滑动记录表 (t_like_swipe)
-- 记录用户的单向滑动操作
CREATE TABLE t_like_swipe (
                              id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '主键',
                              swiper_id BIGINT NOT NULL COMMENT '操作者用户 ID',
                              target_id BIGINT NOT NULL COMMENT '被操作者用户 ID',
                              action VARCHAR(10) NOT NULL COMMENT '操作类型 (LIKE, SKIP, SUPER_LIKE)',
                              created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '操作时间',
                              UNIQUE KEY uk_swiper_target (swiper_id, target_id),
                              FOREIGN KEY (swiper_id) REFERENCES t_user(id) ON DELETE CASCADE,
                              FOREIGN KEY (target_id) REFERENCES t_user(id) ON DELETE CASCADE
);

-- 6. 匹配关系表 (t_match)
-- 记录双向喜欢成功建立的匹配关系
CREATE TABLE t_match (
                         id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '主键',
                         user1_id BIGINT NOT NULL COMMENT '匹配双方 ID (约定 user1_id < user2_id)',
                         user2_id BIGINT NOT NULL COMMENT '匹配双方 ID',
                         match_time TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '匹配成功时间',
                         status VARCHAR(20) NOT NULL DEFAULT 'ACTIVE' COMMENT '关系状态 (ACTIVE, CLOSED, BLOCKED)',
                         UNIQUE KEY uk_match_pair (user1_id, user2_id),
                         FOREIGN KEY (user1_id) REFERENCES t_user(id) ON DELETE CASCADE,
                         FOREIGN KEY (user2_id) REFERENCES t_user(id) ON DELETE CASCADE
);

-- 7. 消息记录表 (t_message)
-- 存储匹配成功后的聊天消息记录（长期持久化）
CREATE TABLE t_message (
                           id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '主键，消息 ID',
                           match_id BIGINT NOT NULL COMMENT '关联匹配关系 ID',
                           sender_id BIGINT NOT NULL COMMENT '消息发送者 ID',
                           content TEXT NOT NULL COMMENT '消息内容',
                           message_type VARCHAR(20) NOT NULL COMMENT '消息类型 (TEXT, IMAGE, VOICE)',
                           send_time TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '消息发送时间',
                           FOREIGN KEY (match_id) REFERENCES t_match(id) ON DELETE CASCADE,
                           FOREIGN KEY (sender_id) REFERENCES t_user(id) ON DELETE CASCADE,
                           INDEX idx_match_time (match_id, send_time)
);

-- 8. 关注关系表 (t_follow)
-- 记录用户的单向关注关系
CREATE TABLE t_follow (
                          id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '主键',
                          follower_id BIGINT NOT NULL COMMENT '关注发起者的用户 ID',
                          following_id BIGINT NOT NULL COMMENT '被关注目标的用户 ID',
                          created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '关注时间',
                          UNIQUE KEY uk_follower_following (follower_id, following_id),
                          FOREIGN KEY (follower_id) REFERENCES t_user(id) ON DELETE CASCADE,
                          FOREIGN KEY (following_id) REFERENCES t_user(id) ON DELETE CASCADE
);