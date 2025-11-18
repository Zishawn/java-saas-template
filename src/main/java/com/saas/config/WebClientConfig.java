package com.saas.config;

import org.springframework.context.annotation.Configuration;

/**
 * WebClient 配置类
 * 用于 HTTP 请求（Supabase 和 Resend）
 * 
 * 注意：WebClient.Builder 现在由 JacksonConfig 配置，以支持正确的 LocalDateTime 序列化
 */
@Configuration
public class WebClientConfig {
    // WebClient.Builder 现在由 JacksonConfig 配置
    // 如果需要自定义配置，可以在这里添加
}

