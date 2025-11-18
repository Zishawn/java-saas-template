package com.saas.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

/**
 * Spring Security 配置类
 * 使用 Supabase 进行用户认证
 */
@Configuration
@EnableWebSecurity
public class SecurityConfig {

    private final SupabaseAuthFilter supabaseAuthFilter;
    
    @Value("${app.security.csrf-enabled:true}")
    private boolean csrfEnabled;

    public SecurityConfig(SupabaseAuthFilter supabaseAuthFilter) {
        this.supabaseAuthFilter = supabaseAuthFilter;
    }

    /**
     * Security 过滤器链配置
     */
    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
                // CSRF 保护：根据配置启用或禁用
                // 生产环境必须启用，开发环境可以禁用以便测试
                .csrf(csrf -> {
                    if (csrfEnabled) {
                        // 启用 CSRF，但排除 Stripe Webhook（需要接收外部 POST 请求）
                        csrf.ignoringRequestMatchers("/webhook/stripe");
                    } else {
                        // 开发环境可以禁用
                        csrf.disable();
                    }
                })
                // 添加 Supabase 认证过滤器
                .addFilterBefore(supabaseAuthFilter, UsernamePasswordAuthenticationFilter.class)
                // 配置请求授权
                .authorizeHttpRequests(auth -> auth
                        // 公开访问的路径（包括 POST /login，因为我们使用自定义认证）
                        .requestMatchers("/", "/home", "/register", "/login", "/forgot-password", 
                                        "/auth/callback", "/auth/check-verification",
                                        "/test/upload", "/test/upload/**",
                                        "/css/**", "/js/**", "/images/**", "/favicon.ico", "/static/**")
                        .permitAll()
                        // Stripe Webhook 需要公开访问（不经过 CSRF 验证）
                        .requestMatchers("/webhook/stripe")
                        .permitAll()
                        // 其他请求需要认证（通过 Supabase 会话验证）
                        .anyRequest()
                        .authenticated()
                )
                // 不配置 formLogin，因为我们使用自定义的 AuthController 处理登录
                // Spring Security 的 formLogin 会拦截 POST /login，导致自定义控制器无法处理
                // 配置登出
                .logout(logout -> logout
                        .logoutUrl("/logout")
                        .logoutSuccessUrl("/login?logout")
                        .permitAll()
                );

        return http.build();
    }
}

