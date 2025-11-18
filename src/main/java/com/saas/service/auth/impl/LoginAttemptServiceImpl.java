package com.saas.service.auth.impl;

import com.saas.config.LoginSecurityProperties;
import com.saas.service.auth.LoginAttemptService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * @author wangzhixuan
 * @version 1.0
 * @project java-saas-template
 * @description
 * @date 2025/11/17 22:34:38
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class LoginAttemptServiceImpl implements LoginAttemptService {

    private final LoginSecurityProperties securityProperties;

    // 使用内存缓存记录登录尝试（生产环境建议使用 Redis）
    private final Map<String, LoginAttempt> attemptsCache = new ConcurrentHashMap<>();


    @Override
    public void recordLoginFailure(String email) {
        String key = email.toLowerCase();
        LoginAttempt attempt = attemptsCache.getOrDefault(key, new LoginAttempt());
        attempt.incrementAttempts();
        attempt.setLastAttemptTime(LocalDateTime.now());
        attemptsCache.put(key, attempt);

        log.warn("登录失败记录: {} (尝试次数: {})", maskEmail(email), attempt.getAttempts());
    }

    @Override
    public void recordLoginSuccess(String email) {
        String key = email.toLowerCase();
        attemptsCache.remove(key);
        log.debug("清除登录失败记录: {}", maskEmail(email));
    }

    @Override
    public boolean isBlocked(String email) {
        String key = email.toLowerCase();
        LoginAttempt attempt = attemptsCache.get(key);

        if (attempt == null) {
            return false;
        }

        // 检查是否超过最大尝试次数
        if (attempt.getAttempts() < securityProperties.getMaxAttempts()) {
            return false;
        }

        // 检查锁定时间是否已过期
        LocalDateTime lockoutExpiry = attempt.getLastAttemptTime()
                .plusMinutes(securityProperties.getLockoutDurationMinutes());

        if (LocalDateTime.now().isAfter(lockoutExpiry)) {
            // 锁定时间已过，清除记录
            attemptsCache.remove(key);
            log.info("登录锁定已过期，清除记录: {}", maskEmail(email));
            return false;
        }

        // 仍在锁定期内
        long remainingMinutes = java.time.Duration.between(LocalDateTime.now(), lockoutExpiry).toMinutes();
        log.warn("账户被锁定: {} (剩余时间: {} 分钟)", maskEmail(email), remainingMinutes);
        return true;
    }

    @Override
    public long getRemainingLockoutMinutes(String email) {
        String key = email.toLowerCase();
        LoginAttempt attempt = attemptsCache.get(key);

        if (attempt == null || attempt.getAttempts() < securityProperties.getMaxAttempts()) {
            return 0;
        }

        LocalDateTime lockoutExpiry = attempt.getLastAttemptTime()
                .plusMinutes(securityProperties.getLockoutDurationMinutes());

        if (LocalDateTime.now().isAfter(lockoutExpiry)) {
            return 0;
        }

        return java.time.Duration.between(LocalDateTime.now(), lockoutExpiry).toMinutes();
    }


    /**
     * 隐藏邮箱的部分字符
     */
    private String maskEmail(String email) {
        if (email == null || email.isEmpty()) {
            return "***";
        }
        int atIndex = email.indexOf('@');
        if (atIndex > 0) {
            String localPart = email.substring(0, atIndex);
            String domain = email.substring(atIndex);
            if (localPart.length() > 2) {
                return localPart.charAt(0) + "***" + domain;
            } else {
                return "***" + domain;
            }
        }
        return "***";
    }

    /**
     * 登录尝试记录
     */
    private static class LoginAttempt {
        private int attempts = 0;
        private LocalDateTime lastAttemptTime;

        public void incrementAttempts() {
            this.attempts++;
        }

        public int getAttempts() {
            return attempts;
        }

        public LocalDateTime getLastAttemptTime() {
            return lastAttemptTime;
        }

        public void setLastAttemptTime(LocalDateTime lastAttemptTime) {
            this.lastAttemptTime = lastAttemptTime;
        }
    }
}
