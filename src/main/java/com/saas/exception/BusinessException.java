package com.saas.exception;

import lombok.Getter;

/**
 * 业务异常基类
 * 所有业务异常都应该继承此类
 */
@Getter
public class BusinessException extends RuntimeException {
    
    private final String code;
    private final Object[] args;
    
    public BusinessException(String code, String message) {
        super(message);
        this.code = code;
        this.args = null;
    }
    
    public BusinessException(String code, String message, Object... args) {
        super(message);
        this.code = code;
        this.args = args;
    }
    
    public BusinessException(String code, String message, Throwable cause) {
        super(message, cause);
        this.code = code;
        this.args = null;
    }
    
    public BusinessException(String code, String message, Throwable cause, Object... args) {
        super(message, cause);
        this.code = code;
        this.args = args;
    }
}

