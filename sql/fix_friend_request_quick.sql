-- ========================================
-- 快速修复 t_friend_request 表字段名
-- ========================================
-- 此脚本直接修复列名问题，适用于大多数情况
-- ========================================

USE easychat;

-- 显示当前表结构（用于调试）
DESC t_friend_request;

-- 如果表不存在，创建它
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

-- 检查并修复列名（使用动态SQL避免错误）
-- 检查是否需要重命名 requester_id 为 from_user_id
SET @has_requester = (SELECT COUNT(*) FROM information_schema.COLUMNS 
    WHERE TABLE_SCHEMA = 'easychat' AND TABLE_NAME = 't_friend_request' AND COLUMN_NAME = 'requester_id');
SET @has_from = (SELECT COUNT(*) FROM information_schema.COLUMNS 
    WHERE TABLE_SCHEMA = 'easychat' AND TABLE_NAME = 't_friend_request' AND COLUMN_NAME = 'from_user_id');

SET @sql1 = IF(@has_requester > 0 AND @has_from = 0,
    'ALTER TABLE t_friend_request CHANGE COLUMN requester_id from_user_id BIGINT NOT NULL COMMENT ''请求者ID'';',
    'SELECT ''from_user_id column is OK'' AS message;');
PREPARE stmt FROM @sql1;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;

-- 检查是否需要重命名 receiver_id 为 to_user_id
SET @has_receiver = (SELECT COUNT(*) FROM information_schema.COLUMNS 
    WHERE TABLE_SCHEMA = 'easychat' AND TABLE_NAME = 't_friend_request' AND COLUMN_NAME = 'receiver_id');
SET @has_to = (SELECT COUNT(*) FROM information_schema.COLUMNS 
    WHERE TABLE_SCHEMA = 'easychat' AND TABLE_NAME = 't_friend_request' AND COLUMN_NAME = 'to_user_id');

SET @sql2 = IF(@has_receiver > 0 AND @has_to = 0,
    'ALTER TABLE t_friend_request CHANGE COLUMN receiver_id to_user_id BIGINT NOT NULL COMMENT ''接收者ID'';',
    'SELECT ''to_user_id column is OK'' AS message;');
PREPARE stmt FROM @sql2;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;

-- 检查并添加 from_user_id（如果仍不存在）
SET @has_from_after = (SELECT COUNT(*) FROM information_schema.COLUMNS 
    WHERE TABLE_SCHEMA = 'easychat' AND TABLE_NAME = 't_friend_request' AND COLUMN_NAME = 'from_user_id');

SET @sql3 = IF(@has_from_after = 0,
    'ALTER TABLE t_friend_request ADD COLUMN from_user_id BIGINT NOT NULL COMMENT ''请求者ID'' AFTER id;',
    'SELECT ''from_user_id already exists'' AS message;');
PREPARE stmt FROM @sql3;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;

-- 检查并添加 to_user_id（如果仍不存在）
SET @has_to_after = (SELECT COUNT(*) FROM information_schema.COLUMNS 
    WHERE TABLE_SCHEMA = 'easychat' AND TABLE_NAME = 't_friend_request' AND COLUMN_NAME = 'to_user_id');

SET @sql4 = IF(@has_to_after = 0,
    'ALTER TABLE t_friend_request ADD COLUMN to_user_id BIGINT NOT NULL COMMENT ''接收者ID'' AFTER from_user_id;',
    'SELECT ''to_user_id already exists'' AS message;');
PREPARE stmt FROM @sql4;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;

-- 删除旧索引（如果存在）
SET @idx1 = (SELECT COUNT(*) FROM information_schema.STATISTICS 
    WHERE TABLE_SCHEMA = 'easychat' AND TABLE_NAME = 't_friend_request' AND INDEX_NAME = 'idx_receiver_status');
SET @sql5 = IF(@idx1 > 0, 'ALTER TABLE t_friend_request DROP INDEX idx_receiver_status;', 
    'SELECT ''Index idx_receiver_status does not exist'' AS message;');
PREPARE stmt FROM @sql5;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;

SET @idx2 = (SELECT COUNT(*) FROM information_schema.STATISTICS 
    WHERE TABLE_SCHEMA = 'easychat' AND TABLE_NAME = 't_friend_request' AND INDEX_NAME = 'idx_requester_status');
SET @sql6 = IF(@idx2 > 0, 'ALTER TABLE t_friend_request DROP INDEX idx_requester_status;', 
    'SELECT ''Index idx_requester_status does not exist'' AS message;');
PREPARE stmt FROM @sql6;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;

-- 添加正确的索引（如果不存在）
SET @idx3 = (SELECT COUNT(*) FROM information_schema.STATISTICS 
    WHERE TABLE_SCHEMA = 'easychat' AND TABLE_NAME = 't_friend_request' AND INDEX_NAME = 'idx_to_user_status');
SET @sql7 = IF(@idx3 = 0, 'CREATE INDEX idx_to_user_status ON t_friend_request(to_user_id, status);', 
    'SELECT ''Index idx_to_user_status already exists'' AS message;');
PREPARE stmt FROM @sql7;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;

SET @idx4 = (SELECT COUNT(*) FROM information_schema.STATISTICS 
    WHERE TABLE_SCHEMA = 'easychat' AND TABLE_NAME = 't_friend_request' AND INDEX_NAME = 'idx_from_user_status');
SET @sql8 = IF(@idx4 = 0, 'CREATE INDEX idx_from_user_status ON t_friend_request(from_user_id, status);', 
    'SELECT ''Index idx_from_user_status already exists'' AS message;');
PREPARE stmt FROM @sql8;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;

-- 验证表结构
DESC t_friend_request;

SELECT 't_friend_request table fixed!' AS message;

