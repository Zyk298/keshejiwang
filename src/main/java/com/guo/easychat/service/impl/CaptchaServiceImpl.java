package com.guo.easychat.service.impl;

import com.guo.easychat.exception.BusinessException;
import com.guo.easychat.service.CaptchaService;
import com.guo.easychat.util.AccountValidator;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

import java.util.Random;
import java.util.concurrent.TimeUnit;

/**
 * 验证码服务实现类
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class CaptchaServiceImpl implements CaptchaService {

    private final StringRedisTemplate redisTemplate;
    private final AccountValidator accountValidator;

    private static final String CAPTCHA_PREFIX = "captcha:";
    private static final int CAPTCHA_LENGTH = 6;
    private static final int CAPTCHA_EXPIRE_MINUTES = 5;

    @Override
    public String sendCaptcha(String account) {
        // 验证账号格式
        if (!accountValidator.isValidAccount(account)) {
            throw new BusinessException(400, "账号格式不正确");
        }

        // 生成6位数字验证码
        String captcha = generateCaptcha();

        // 存储到Redis，5分钟过期
        String key = CAPTCHA_PREFIX + account;
        redisTemplate.opsForValue().set(key, captcha, CAPTCHA_EXPIRE_MINUTES, TimeUnit.MINUTES);

        // 发送验证码（这里模拟发送，实际应该调用短信或邮件服务）
        if (accountValidator.isPhoneNumber(account)) {
            log.info("发送短信验证码到手机号: {}, 验证码: {}", account, captcha);
            // 调用短信服务发送验证码
        } else {
            log.info("发送邮件验证码到邮箱: {}, 验证码: {}", account, captcha);
            // 调用邮件服务发送验证码
        }

        return captcha;
    }

    @Override
    public boolean verifyCaptcha(String account, String captcha) {
        if (account == null || captcha == null) {
            return false;
        }

        String key = CAPTCHA_PREFIX + account;
        String storedCaptcha = redisTemplate.opsForValue().get(key);

        return captcha.equals(storedCaptcha);
    }

    @Override
    public void removeCaptcha(String account) {
        String key = CAPTCHA_PREFIX + account;
        redisTemplate.delete(key);
    }

    /**
     * 生成随机验证码
     */
    private String generateCaptcha() {
        Random random = new Random();
        StringBuilder captcha = new StringBuilder();
        for (int i = 0; i < CAPTCHA_LENGTH; i++) {
            captcha.append(random.nextInt(10));
        }
        return captcha.toString();
    }
}
