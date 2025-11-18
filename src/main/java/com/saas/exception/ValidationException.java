package com.saas.exception;

/**
 * 验证异常
 * 用于处理输入验证错误
 */
public class ValidationException extends BusinessException {
    
    public static final String CODE = "VALIDATION_ERROR";
    
    public ValidationException(String message) {
        super(CODE, message);
    }
    
    public ValidationException(String field, String message) {
        super(CODE, String.format("字段 '%s' 验证失败: %s", field, message));
    }
    
    public ValidationException(String message, Object... args) {
        super(CODE, message, args);
    }
}

