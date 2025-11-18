package com.saas.service.auth;

import com.saas.dto.AuthResponse;
import com.saas.entity.User;

/**
 * 认证服务接口
 * 定义所有认证相关的操作
 */
public interface AuthenticationService {
    
    /**
     * 用户注册
     * 
     * @param email 邮箱
     * @param password 密码
     * @param name 用户名
     * @return 认证响应
     * @throws com.saas.exception.AuthenticationException 如果注册失败
     */
    AuthResponse signUp(String email, String password, String name);
    
    /**
     * 用户登录
     * 
     * @param email 邮箱
     * @param password 密码
     * @return 认证响应
     * @throws com.saas.exception.AuthenticationException 如果登录失败
     */
    AuthResponse signIn(String email, String password);
    
    /**
     * 用户登出
     * 
     * @param accessToken 访问令牌
     */
    void signOut(String accessToken);
    
    /**
     * 获取用户信息
     * 
     * @param accessToken 访问令牌
     * @return 用户信息
     * @throws com.saas.exception.AuthenticationException 如果 token 无效
     */
    User getUser(String accessToken);
    
    /**
     * 刷新访问令牌
     * 
     * @param refreshToken 刷新令牌
     * @return 新的认证响应
     * @throws com.saas.exception.AuthenticationException 如果刷新失败
     */
    AuthResponse refreshToken(String refreshToken);
    
    /**
     * 发送密码重置邮件
     * 
     * @param email 邮箱
     * @throws com.saas.exception.ExternalServiceException 如果发送失败
     */
    void resetPassword(String email);
    
    /**
     * 获取 OAuth 登录 URL
     * 
     * @param provider OAuth 提供者（如 "google"）
     * @param redirectTo 重定向地址
     * @return OAuth 登录 URL
     */
    String getOAuthUrl(String provider, String redirectTo);
}

