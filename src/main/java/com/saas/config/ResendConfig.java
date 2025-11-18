package com.saas.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

/**
 * Resend 配置类
 */
@Data
@Configuration
@ConfigurationProperties(prefix = "resend")
public class ResendConfig {
    private String apiKey;
    private String fromEmail;
}

