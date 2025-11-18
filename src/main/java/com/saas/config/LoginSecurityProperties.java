package com.saas.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

/**
 * 登录安全配置属性
 * 将硬编码的常量外部化到配置文件
 */
@Data
@Configuration
@ConfigurationProperties(prefix = "app.security.login")
public class LoginSecurityProperties {
    
    /**
     * 最大登录尝试次数
     * 默认值：5
     */
    private int maxAttempts = 5;
    
    /**
     * 账户锁定时间（分钟）
     * 默认值：15
     */
    private int lockoutDurationMinutes = 15;
}

