# SuperAdmin 登录问题修复指南

## 问题描述
SuperAdmin 账号（账号：SuperAdmin，密码：123456）无法登录，提示"账号或密码错误"。

## 可能的原因
1. **BCrypt 哈希值不正确** - SQL 脚本中的密码哈希值可能无法验证密码 "123456"
2. **账号不存在** - SuperAdmin 账号可能尚未创建
3. **密码验证失败** - BCrypt 哈希值与实际密码不匹配

## 解决方案

### 方案1：使用 SQL 脚本修复（推荐）

1. **执行修复脚本**：
   ```bash
   mysql -u root -p easychat < sql/fix_superadmin_password.sql
   ```

2. **如果仍然无法登录，需要生成新的 BCrypt 哈希**：
   - 启动应用
   - 注册一个测试账号（密码设为 123456）
   - 查看数据库中该账号的 `password_hash` 值
   - 将 SuperAdmin 的 `password_hash` 更新为相同的值

### 方案2：通过应用生成正确的哈希

1. **启动应用**

2. **创建一个测试账号**（账号可以是任意邮箱，密码：123456）

3. **查询数据库获取正确的哈希值**：
   ```sql
   SELECT email, password_hash FROM t_user WHERE email = '你的测试邮箱';
   ```

4. **更新 SuperAdmin 的密码哈希**：
   ```sql
   UPDATE t_user 
   SET password_hash = '从测试账号复制的哈希值'
   WHERE email = 'SuperAdmin';
   ```

### 方案3：直接重置密码（如果应用支持）

如果应用有密码重置功能，可以通过该功能重置 SuperAdmin 的密码。

## 验证修复

修复后，尝试使用以下信息登录：
- **账号：** SuperAdmin
- **密码：** 123456

## 注意事项

1. BCrypt 哈希每次生成都不同（因为 salt 是随机的），但同一个密码的不同哈希值都可以验证通过
2. 确保 SuperAdmin 账号的 `status` 字段为 `ACTIVE`
3. 确保 SuperAdmin 账号已分配 `superadmin` 角色

## 如果问题仍然存在

1. 检查数据库中是否存在 SuperAdmin 账号：
   ```sql
   SELECT * FROM t_user WHERE email = 'SuperAdmin';
   ```

2. 检查账号状态：
   ```sql
   SELECT id, email, status FROM t_user WHERE email = 'SuperAdmin';
   ```

3. 检查角色分配：
   ```sql
   SELECT u.email, r.role_code 
   FROM t_user u
   LEFT JOIN t_user_role ur ON u.id = ur.user_id
   LEFT JOIN t_role r ON ur.role_id = r.id
   WHERE u.email = 'SuperAdmin';
   ```

4. 查看应用日志，确认具体的错误信息

