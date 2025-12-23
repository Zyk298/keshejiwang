package com.guo.easychat.util;

import org.springframework.stereotype.Component;

import java.util.regex.Pattern;

/**
 * 账号验证工具类
 */
@Component
public class AccountValidator {
    
    // 手机号正则：11位数字，1开头
    private static final Pattern PHONE_PATTERN = Pattern.compile("^1[3-9]\\d{9}$");
    
    // 邮箱正则
    private static final Pattern EMAIL_PATTERN = Pattern.compile("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$");
    
    /**
     * 判断是否为手机号
     */
    public boolean isPhoneNumber(String account) {
        return account != null && PHONE_PATTERN.matcher(account).matches();
    }
    
    /**
     * 判断是否为邮箱
     */
    public boolean isEmail(String account) {
        return account != null && EMAIL_PATTERN.matcher(account).matches();
    }
    
    /**
     * 验证账号格式（手机号或邮箱）
     */
    public boolean isValidAccount(String account) {
        return isPhoneNumber(account) || isEmail(account);
    }
}

