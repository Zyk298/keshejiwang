package com.guo.easychat.util;

import cn.hutool.crypto.digest.BCrypt;

/**
 * 测试密码哈希工具类
 * 用于验证和生成 SuperAdmin 密码的 BCrypt 哈希
 */
public class TestPasswordHash {
    public static void main(String[] args) {
        String password = "123456";
        
        // 生成新的哈希
        String newHash = BCrypt.hashpw(password, BCrypt.gensalt());
        System.out.println("========================================");
        System.out.println("生成新的 BCrypt 哈希:");
        System.out.println("密码: " + password);
        System.out.println("哈希: " + newHash);
        System.out.println("========================================");
        
        // 测试 SQL 脚本中的哈希值
        String sqlHash = "$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy";
        boolean matches = BCrypt.checkpw(password, sqlHash);
        System.out.println("\n测试 SQL 脚本中的哈希值:");
        System.out.println("哈希: " + sqlHash);
        System.out.println("验证结果: " + (matches ? "✓ 匹配" : "✗ 不匹配"));
        System.out.println("========================================");
        
        if (!matches) {
            System.out.println("\n警告：SQL 脚本中的哈希值无法验证密码！");
            System.out.println("请使用上面生成的新哈希值更新数据库。");
            System.out.println("\nSQL 更新语句:");
            System.out.println("UPDATE t_user SET password_hash = '" + newHash + "' WHERE email = 'SuperAdmin';");
        }
    }
}

