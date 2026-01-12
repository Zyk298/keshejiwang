-- ========================================
-- 创建 SuperAdmin 管理员账号
-- ========================================
-- 说明：此脚本用于创建写死的 SuperAdmin 管理员账号
-- 账号名：SuperAdmin
-- 密码：123456
-- 使用方法：mysql -u root -p easychat < sql/create_superadmin.sql
-- ========================================

USE easychat;

-- 注意：BCrypt 哈希每次生成都不同，这里使用一个预生成的哈希值
-- 密码 123456 的 BCrypt 哈希（使用 hutool BCrypt 生成）
-- 如果此哈希不工作，可以通过运行应用并调用 PasswordUtil.encode("123456") 生成新的哈希

-- 1. 创建 superadmin 角色（如果不存在）
INSERT INTO t_role (role_name, role_code, description, created_at, updated_at)
VALUES ('超级管理员', 'superadmin', '系统超级管理员，拥有所有权限', NOW(), NOW())
ON DUPLICATE KEY UPDATE role_name = '超级管理员', description = '系统超级管理员，拥有所有权限';

-- 2. 创建 SuperAdmin 用户（如果不存在）
-- 使用 email 作为账号（因为 SuperAdmin 不是有效的手机号格式）
-- BCrypt 哈希值：$2a$10$h9UOT9o7Nz33spZGuZxrPe4Jj1hxix4Bs1IPu4dK1KkbWM6es089m (123456)
INSERT INTO t_user (phone_number, email, password_hash, status, created_at, updated_at)
VALUES (NULL, 'SuperAdmin', '$2a$10$h9UOT9o7Nz33spZGuZxrPe4Jj1hxix4Bs1IPu4dK1KkbWM6es089m', 'ACTIVE', NOW(), NOW())
ON DUPLICATE KEY UPDATE 
    password_hash = '$2a$10$h9UOT9o7Nz33spZGuZxrPe4Jj1hxix4Bs1IPu4dK1KkbWM6es089m',
    status = 'ACTIVE';

-- 3. 获取 SuperAdmin 用户ID和 superadmin 角色ID
SET @superadmin_user_id = (SELECT id FROM t_user WHERE email = 'SuperAdmin' LIMIT 1);
SET @superadmin_role_id = (SELECT id FROM t_role WHERE role_code = 'superadmin' LIMIT 1);

-- 4. 为 SuperAdmin 用户分配 superadmin 角色（如果尚未分配）
INSERT INTO t_user_role (user_id, role_id, created_at)
VALUES (@superadmin_user_id, @superadmin_role_id, NOW())
ON DUPLICATE KEY UPDATE user_id = user_id;

-- 5. 创建 SuperAdmin 用户资料（如果不存在）
INSERT INTO t_profile (user_id, nickname, gender, date_of_birth, city, bio, photos, last_active_at)
VALUES (
    @superadmin_user_id,
    'SuperAdmin',
    'OTHER',
    '1990-01-01',
    '系统',
    '系统超级管理员',
    JSON_ARRAY(),
    NOW()
)
ON DUPLICATE KEY UPDATE 
    nickname = 'SuperAdmin',
    gender = 'OTHER',
    city = '系统',
    bio = '系统超级管理员';

-- 6. 验证创建结果
SELECT 
    u.id AS user_id,
    u.email AS account,
    u.status,
    r.role_name,
    r.role_code,
    p.nickname
FROM t_user u
LEFT JOIN t_user_role ur ON u.id = ur.user_id
LEFT JOIN t_role r ON ur.role_id = r.id
LEFT JOIN t_profile p ON u.id = p.user_id
WHERE u.email = 'SuperAdmin';

SELECT 'SuperAdmin 账号创建完成！' AS message;
SELECT '账号：SuperAdmin' AS account;
SELECT '密码：123456' AS password;

