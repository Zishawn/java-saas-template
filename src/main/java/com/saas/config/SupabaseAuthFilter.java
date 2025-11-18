package com.saas.config;

import com.saas.entity.User;
import com.saas.service.auth.AuthenticationService;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.Collections;

/**
 * Supabase 认证过滤器
 * 验证用户会话和访问令牌
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class SupabaseAuthFilter extends OncePerRequestFilter {

    private final AuthenticationService authenticationService;

    private static final String SESSION_USER = "user";
    private static final String SESSION_ACCESS_TOKEN = "accessToken";
    private static final String SESSION_REFRESH_TOKEN = "refreshToken";

    @Override
    protected void doFilterInternal(
            HttpServletRequest request,
            HttpServletResponse response,
            FilterChain filterChain) throws ServletException, IOException {
        
        HttpSession session = request.getSession(false);
        
        // 如果会话存在且有访问令牌，验证令牌
        if (session != null && session.getAttribute(SESSION_ACCESS_TOKEN) != null) {
            String accessToken = (String) session.getAttribute(SESSION_ACCESS_TOKEN);
            User user = null;
            
            try {
                // 验证令牌并获取最新用户信息
                user = authenticationService.getUser(accessToken);
                if (user != null) {
                    // 更新会话中的用户信息
                    session.setAttribute(SESSION_USER, user);
                    
                    // 设置 Spring Security 认证上下文
                    Authentication authentication = new UsernamePasswordAuthenticationToken(
                        user,
                        accessToken,
                        Collections.singletonList(new SimpleGrantedAuthority("ROLE_USER"))
                    );
                    SecurityContextHolder.getContext().setAuthentication(authentication);
                    
                    log.debug("已设置 Spring Security 认证上下文，用户: {}", user.getEmail());
                }
            } catch (Exception e) {
                log.warn("验证访问令牌失败，尝试刷新令牌", e);
                
                // 如果访问令牌失效，尝试使用刷新令牌
                String refreshToken = (String) session.getAttribute(SESSION_REFRESH_TOKEN);
                if (refreshToken != null) {
                    try {
                        var authResponse = authenticationService.refreshToken(refreshToken);
                        if (authResponse.getAccessToken() != null) {
                            session.setAttribute(SESSION_ACCESS_TOKEN, authResponse.getAccessToken());
                            if (authResponse.getRefreshToken() != null) {
                                session.setAttribute(SESSION_REFRESH_TOKEN, authResponse.getRefreshToken());
                            }
                            if (authResponse.getUser() != null) {
                                user = authResponse.getUser();
                                session.setAttribute(SESSION_USER, user);
                                
                                // 设置 Spring Security 认证上下文
                                Authentication authentication = new UsernamePasswordAuthenticationToken(
                                    user,
                                    authResponse.getAccessToken(),
                                    Collections.singletonList(new SimpleGrantedAuthority("ROLE_USER"))
                                );
                                SecurityContextHolder.getContext().setAuthentication(authentication);
                                
                                log.debug("已刷新令牌并设置 Spring Security 认证上下文，用户: {}", user.getEmail());
                            }
                        }
                    } catch (Exception refreshException) {
                        log.error("刷新令牌失败，清除会话", refreshException);
                        session.invalidate();
                        SecurityContextHolder.clearContext();
                    }
                } else {
                    // 没有刷新令牌，清除会话
                    log.warn("访问令牌失效且无刷新令牌，清除会话");
                    session.invalidate();
                    SecurityContextHolder.clearContext();
                }
            }
        } else {
            // 没有会话或访问令牌，清除认证上下文
            SecurityContextHolder.clearContext();
        }
        
        filterChain.doFilter(request, response);
    }
}

