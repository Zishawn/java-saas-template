package com.saas.exception;

/**
 * 资源未找到异常
 * 用于处理查询不存在的资源时的错误
 */
public class ResourceNotFoundException extends BusinessException {
    
    public static final String CODE = "RESOURCE_NOT_FOUND";
    
    public ResourceNotFoundException(String resourceType, String identifier) {
        super(CODE, String.format("%s 不存在: %s", resourceType, identifier));
    }
    
    public ResourceNotFoundException(String message) {
        super(CODE, message);
    }
}

