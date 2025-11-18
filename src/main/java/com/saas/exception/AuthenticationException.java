package com.saas.exception;

/**
 * 认证异常
 * 用于处理登录、注册、token 验证等认证相关的错误
 */
public class AuthenticationException extends BusinessException {
    
    public static final String CODE = "AUTH_ERROR";
    
    public AuthenticationException(String message) {
        super(CODE, message);
    }
    
    public AuthenticationException(String message, Throwable cause) {
        super(CODE, message, cause);
    }
    
    public AuthenticationException(String message, Object... args) {
        super(CODE, message, args);
    }
}

