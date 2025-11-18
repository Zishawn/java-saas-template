package com.saas.service.auth;

/**
 * @author wangzhixuan
 * @version 1.0
 * @project java-saas-template
 * @description
 * @date 2025/11/17 22:33:05
 */
public interface LoginAttemptService {

    /**
     * 记录登录失败
     */
    void recordLoginFailure(String email);

    /**
     * 清除登录失败记录（登录成功时调用）
     */
    void recordLoginSuccess(String email);

    /**
     * 检查是否被锁定
     * @return true 如果被锁定，false 如果未被锁定
     */
    boolean isBlocked(String email);

    /**
     * 获取剩余锁定时间（分钟）
     */
    long getRemainingLockoutMinutes(String email);
}
