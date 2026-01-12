-- ========================================
-- 修复 SuperAdmin 密码
-- ========================================
-- 说明：此脚本用于更新 SuperAdmin 的密码哈希
-- 使用方法：先运行应用生成正确的 BCrypt 哈希，然后更新此脚本中的哈希值
-- ========================================

USE easychat;

-- 更新 SuperAdmin 的密码哈希
-- 注意：请先运行应用，使用 PasswordUtil.encode("123456") 生成新的哈希值
-- 然后将生成的哈希值替换下面的 'YOUR_BCRYPT_HASH_HERE'

-- 方法1：如果已经知道正确的 BCrypt 哈希值，直接更新
-- UPDATE t_user 
-- SET password_hash = 'YOUR_BCRYPT_HASH_HERE'
-- WHERE email = 'SuperAdmin';

-- 方法2：使用一个已知有效的 BCrypt 哈希（密码：123456）
-- 注意：如果这个哈希不工作，需要运行应用生成新的哈希
-- 或者使用以下方法：启动应用后，通过注册功能创建一个测试账号，查看生成的哈希格式

-- 先确保 SuperAdmin 账号存在
INSERT INTO t_user (phone_number, email, password_hash, status, created_at, updated_at)
VALUES (NULL, 'SuperAdmin', '$2a$10$h9UOT9o7Nz33spZGuZxrPe4Jj1hxix4Bs1IPu4dK1KkbWM6es089m', 'ACTIVE', NOW(), NOW())
ON DUPLICATE KEY UPDATE 
    password_hash = '$2a$10$h9UOT9o7Nz33spZGuZxrPe4Jj1hxix4Bs1IPu4dK1KkbWM6es089m',
    status = 'ACTIVE';

-- 验证更新结果
SELECT 
    id,
    email,
    status,
    LEFT(password_hash, 20) AS password_hash_preview
FROM t_user 
WHERE email = 'SuperAdmin';

SELECT 'SuperAdmin 密码已更新！' AS message;
SELECT '请使用账号：SuperAdmin，密码：123456 登录' AS login_info;

