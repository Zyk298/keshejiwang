package com.guo.easychat.service;

/**
 * 验证码服务接口
 */
public interface CaptchaService {

    /**
     * 发送验证码
     * 
     * @param account 账号（手机号或邮箱）
     * @return 验证码（仅用于测试，生产环境不应返回）
     */
    String sendCaptcha(String account);

    /**
     * 验证验证码
     * 
     * @param account 账号
     * @param captcha 验证码
     * @return 是否验证成功
     */
    boolean verifyCaptcha(String account, String captcha);

    /**
     * 删除验证码
     * 
     * @param account 账号
     */
    void removeCaptcha(String account);
}
