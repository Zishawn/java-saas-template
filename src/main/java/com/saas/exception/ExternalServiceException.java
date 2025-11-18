package com.saas.exception;

/**
 * 外部服务异常
 * 用于处理调用外部 API（Supabase、Resend、Stripe）时的错误
 */
public class ExternalServiceException extends BusinessException {
    
    public static final String CODE = "EXTERNAL_SERVICE_ERROR";
    
    private final String serviceName;
    
    public ExternalServiceException(String serviceName, String message) {
        super(CODE, String.format("[%s] %s", serviceName, message));
        this.serviceName = serviceName;
    }
    
    public ExternalServiceException(String serviceName, String message, Throwable cause) {
        super(CODE, String.format("[%s] %s", serviceName, message), cause);
        this.serviceName = serviceName;
    }
    
    public String getServiceName() {
        return serviceName;
    }
}

