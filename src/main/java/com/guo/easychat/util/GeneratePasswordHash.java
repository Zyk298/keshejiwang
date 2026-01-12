package com.guo.easychat.util;

import cn.hutool.crypto.digest.BCrypt;

/**
 * 临时工具类：用于生成 SuperAdmin 密码的 BCrypt 哈希
 * 运行此类的 main 方法可以生成密码哈希
 */
public class GeneratePasswordHash {
    public static void main(String[] args) {
        String password = "123456";
        String hash = BCrypt.hashpw(password, BCrypt.gensalt());
        System.out.println("密码: " + password);
        System.out.println("BCrypt 哈希: " + hash);
        System.out.println("\n请将上述哈希值复制到 SQL 脚本中");
    }
}

