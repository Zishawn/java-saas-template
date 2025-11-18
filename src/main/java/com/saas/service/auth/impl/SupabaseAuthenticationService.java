package com.saas.service.auth.impl;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.saas.config.SupabaseConfig;
import com.saas.dto.AuthResponse;
import com.saas.entity.User;
import com.saas.exception.AuthenticationException;
import com.saas.exception.ExternalServiceException;
import com.saas.service.auth.AuthenticationService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Mono;

import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Map;

/**
 * Supabase 认证服务实现
 * 通过 REST API 调用 Supabase 的认证功能
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class SupabaseAuthenticationService implements AuthenticationService {
    
    private static final String AUTH_ENDPOINT = "/auth/v1";
    private static final String SERVICE_NAME = "Supabase";
    
    private final SupabaseConfig config;
    private final WebClient.Builder webClientBuilder;
    private final ObjectMapper objectMapper;
    
    @Override
    public AuthResponse signUp(String email, String password, String name) {
        try {
            Map<String, Object> body = buildSignUpBody(email, password, name);
            
            log.info("调用 Supabase 注册 API，email: {}", maskEmail(email));
            log.debug("请求体: {}", body);
            
            String response = getAuthWebClient()
                    .post()
                    .uri("/signup")
                    .header("Authorization", "Bearer " + config.getAnonKey())
                    .bodyValue(body)
                    .retrieve()
                    .onStatus(status -> status.is4xxClientError() || status.is5xxServerError(),
                        clientResponse -> handleErrorResponse(clientResponse, "注册"))
                    .bodyToMono(String.class)
                    .block();
            
            if (response == null || response.trim().isEmpty()) {
                throw new ExternalServiceException(SERVICE_NAME, "返回空响应");
            }
            
            AuthResponse authResponse = parseAuthResponse(response);
            
            // 检查用户是否已创建但需要邮箱验证
            if (authResponse.getUser() != null && authResponse.getAccessToken() == null) {
                log.info("用户已创建，需要邮箱验证。Supabase 应该已发送验证邮件到: {}", maskEmail(email));
            }
            
            return authResponse;
            
        } catch (ExternalServiceException e) {
            throw e;
        } catch (Exception e) {
            log.error("用户注册失败，email: {}", maskEmail(email), e);
            throw new AuthenticationException("注册失败: " + e.getMessage(), e);
        }
    }
    
    @Override
    public AuthResponse signIn(String email, String password) {
        try {
            Map<String, String> body = new HashMap<>();
            body.put("email", email);
            body.put("password", password);
            
            log.debug("调用 Supabase 登录 API，email: {}", maskEmail(email));
            
            String response = getAuthWebClient()
                    .post()
                    .uri("/token?grant_type=password")
                    .header("Authorization", "Bearer " + config.getAnonKey())
                    .bodyValue(body)
                    .retrieve()
                    .onStatus(status -> status.is4xxClientError() || status.is5xxServerError(),
                        clientResponse -> handleErrorResponse(clientResponse, "登录"))
                    .bodyToMono(String.class)
                    .block();
            
            if (response == null || response.trim().isEmpty()) {
                throw new ExternalServiceException(SERVICE_NAME, "返回空响应");
            }
            
            return parseAuthResponse(response);
            
        } catch (ExternalServiceException e) {
            throw new AuthenticationException("登录失败: " + e.getMessage(), e);
        } catch (Exception e) {
            log.error("用户登录失败，email: {}", maskEmail(email), e);
            throw new AuthenticationException("登录失败: " + e.getMessage(), e);
        }
    }
    
    @Override
    public void signOut(String accessToken) {
        try {
            getAuthWebClient()
                    .post()
                    .uri("/logout")
                    .header("Authorization", "Bearer " + accessToken)
                    .retrieve()
                    .onStatus(status -> status.is4xxClientError() || status.is5xxServerError(),
                        clientResponse -> handleErrorResponse(clientResponse, "登出"))
                    .bodyToMono(Void.class)
                    .block();
            
            log.debug("用户登出成功");
            
        } catch (Exception e) {
            log.warn("用户登出失败", e);
            // 登出失败不抛出异常，允许继续执行
        }
    }
    
    @Override
    public User getUser(String accessToken) {
        try {
            String response = getAuthWebClient()
                    .get()
                    .uri("/user")
                    .header("Authorization", "Bearer " + accessToken)
                    .retrieve()
                    .onStatus(status -> status.is4xxClientError() || status.is5xxServerError(),
                        clientResponse -> handleErrorResponse(clientResponse, "获取用户信息"))
                    .bodyToMono(String.class)
                    .block();
            
            JsonNode jsonNode = objectMapper.readTree(response);
            return parseUser(jsonNode);
            
        } catch (ExternalServiceException e) {
            throw new AuthenticationException("获取用户信息失败: " + e.getMessage(), e);
        } catch (Exception e) {
            log.error("获取用户信息失败", e);
            throw new AuthenticationException("获取用户信息失败: " + e.getMessage(), e);
        }
    }
    
    @Override
    public AuthResponse refreshToken(String refreshToken) {
        try {
            Map<String, String> body = new HashMap<>();
            body.put("refresh_token", refreshToken);
            
            String response = getAuthWebClient()
                    .post()
                    .uri("/token?grant_type=refresh_token")
                    .header("Authorization", "Bearer " + config.getAnonKey())
                    .bodyValue(body)
                    .retrieve()
                    .onStatus(status -> status.is4xxClientError() || status.is5xxServerError(),
                        clientResponse -> handleErrorResponse(clientResponse, "刷新令牌"))
                    .bodyToMono(String.class)
                    .block();
            
            if (response == null || response.trim().isEmpty()) {
                throw new ExternalServiceException(SERVICE_NAME, "返回空响应");
            }
            
            return parseAuthResponse(response);
            
        } catch (ExternalServiceException e) {
            throw new AuthenticationException("刷新令牌失败: " + e.getMessage(), e);
        } catch (Exception e) {
            log.error("刷新令牌失败", e);
            throw new AuthenticationException("刷新令牌失败: " + e.getMessage(), e);
        }
    }
    
    @Override
    public void resetPassword(String email) {
        try {
            Map<String, String> body = new HashMap<>();
            body.put("email", email);
            
            getAuthWebClient()
                    .post()
                    .uri("/recover")
                    .bodyValue(body)
                    .retrieve()
                    .onStatus(status -> status.is4xxClientError() || status.is5xxServerError(),
                        clientResponse -> handleErrorResponse(clientResponse, "重置密码"))
                    .bodyToMono(Void.class)
                    .block();
            
            log.info("密码重置邮件已发送到: {}", maskEmail(email));
            
        } catch (Exception e) {
            log.error("发送密码重置邮件失败，email: {}", maskEmail(email), e);
            throw new ExternalServiceException(SERVICE_NAME, "发送密码重置邮件失败: " + e.getMessage(), e);
        }
    }
    
    @Override
    public String getOAuthUrl(String provider, String redirectTo) {
        try {
            String baseUrl = config.getUrl() + AUTH_ENDPOINT;
            String encodedRedirectTo = URLEncoder.encode(redirectTo, StandardCharsets.UTF_8);
            String oauthUrl = String.format("%s/authorize?provider=%s&redirect_to=%s", 
                    baseUrl, provider, encodedRedirectTo);
            
            log.debug("生成 OAuth URL: provider={}, redirectTo={}", provider, redirectTo);
            return oauthUrl;
            
        } catch (Exception e) {
            log.error("生成 OAuth URL 失败", e);
            throw new ExternalServiceException(SERVICE_NAME, "生成 OAuth URL 失败: " + e.getMessage(), e);
        }
    }
    
    // ========== 私有辅助方法 ==========
    
    private WebClient getAuthWebClient() {
        return webClientBuilder
                .baseUrl(config.getUrl() + AUTH_ENDPOINT)
                .defaultHeader(HttpHeaders.CONTENT_TYPE, MediaType.APPLICATION_JSON_VALUE)
                .defaultHeader("apikey", config.getAnonKey())
                .build();
    }
    
    private Map<String, Object> buildSignUpBody(String email, String password, String name) {
        Map<String, Object> body = new HashMap<>();
        body.put("email", email);
        body.put("password", password);
        
        if (name != null && !name.isEmpty()) {
            Map<String, String> metadata = new HashMap<>();
            metadata.put("name", name);
            body.put("data", metadata);
        }
        
        return body;
    }
    
    private Mono<? extends Throwable> handleErrorResponse(
            org.springframework.web.reactive.function.client.ClientResponse clientResponse,
            String operation) {
        return clientResponse.bodyToMono(String.class)
                .flatMap(errorBody -> {
                    log.error("{} API 返回错误状态: {}, 响应: {}", 
                            SERVICE_NAME, clientResponse.statusCode(), errorBody);
                    return Mono.error(new ExternalServiceException(
                            SERVICE_NAME, 
                            String.format("%s失败: %s", operation, errorBody)));
                });
    }
    
    private AuthResponse parseAuthResponse(String response) {
        try {
            log.debug("解析认证响应: {}", response);
            
            if (response == null || response.trim().isEmpty()) {
                throw new ExternalServiceException(SERVICE_NAME, "返回空响应");
            }
            
            JsonNode jsonNode = objectMapper.readTree(response);
            
            // 检查是否有错误
            if (jsonNode.has("error")) {
                String error = jsonNode.get("error").asText();
                String errorDescription = jsonNode.has("error_description") 
                    ? jsonNode.get("error_description").asText() 
                    : error;
                String errorMessage = jsonNode.has("msg") 
                    ? jsonNode.get("msg").asText() 
                    : errorDescription;
                log.error("Supabase 返回错误: {} - {} - {}", error, errorDescription, errorMessage);
                throw new ExternalServiceException(SERVICE_NAME, "API 错误: " + errorMessage);
            }
            
            AuthResponse authResponse = new AuthResponse();
            
            // 解析用户信息
            JsonNode userNode = null;
            if (jsonNode.has("user")) {
                userNode = jsonNode.get("user");
            } else if (jsonNode.has("id") && jsonNode.has("email")) {
                userNode = jsonNode;
            }
            
            if (userNode != null && !userNode.isNull()) {
                User user = parseUser(userNode);
                if (user != null && (user.getId() != null || user.getEmail() != null)) {
                    authResponse.setUser(user);
                    log.debug("解析用户信息成功，用户ID: {}, 邮箱: {}", 
                        user.getId(), maskEmail(user.getEmail()));
                }
            }
            
            // 解析访问令牌
            if (jsonNode.has("access_token")) {
                authResponse.setAccessToken(jsonNode.get("access_token").asText());
            }
            
            // 解析刷新令牌
            if (jsonNode.has("refresh_token")) {
                authResponse.setRefreshToken(jsonNode.get("refresh_token").asText());
            }
            
            // 解析过期时间
            if (jsonNode.has("expires_in")) {
                authResponse.setExpiresIn(jsonNode.get("expires_in").asText());
            }
            
            // 解析令牌类型
            if (jsonNode.has("token_type")) {
                authResponse.setTokenType(jsonNode.get("token_type").asText());
            }
            
            return authResponse;
            
        } catch (ExternalServiceException e) {
            throw e;
        } catch (Exception e) {
            log.error("解析认证响应失败", e);
            throw new ExternalServiceException(SERVICE_NAME, "解析响应失败: " + e.getMessage(), e);
        }
    }
    
    private User parseUser(JsonNode userNode) {
        if (userNode == null || userNode.isNull()) {
            return null;
        }
        
        User user = new User();
        
        // 解析 ID
        if (userNode.has("id") && !userNode.get("id").isNull()) {
            user.setId(userNode.get("id").asText());
        }
        
        // 解析邮箱
        if (userNode.has("email") && !userNode.get("email").isNull()) {
            user.setEmail(userNode.get("email").asText());
        }
        
        // 解析用户名（从 user_metadata 中获取）
        if (userNode.has("user_metadata") && !userNode.get("user_metadata").isNull()) {
            JsonNode metadata = userNode.get("user_metadata");
            if (metadata.has("name") && !metadata.get("name").isNull()) {
                user.setName(metadata.get("name").asText());
            }
            if (user.getName() == null && metadata.has("full_name") && !metadata.get("full_name").isNull()) {
                user.setName(metadata.get("full_name").asText());
            }
        }
        
        // 解析邮箱验证状态
        if (userNode.has("email_confirmed_at")) {
            user.setEmailVerified(!userNode.get("email_confirmed_at").isNull());
        } else {
            user.setEmailVerified(false);
        }
        
        // 解析创建时间
        if (userNode.has("created_at") && !userNode.get("created_at").isNull()) {
            try {
                String createdAtStr = userNode.get("created_at").asText();
                createdAtStr = createdAtStr.replace("Z", "").replace("+00:00", "");
                user.setCreatedAt(java.time.LocalDateTime.parse(createdAtStr));
            } catch (Exception e) {
                log.warn("解析创建时间失败: {}", userNode.get("created_at").asText(), e);
            }
        }
        
        // 解析更新时间
        if (userNode.has("updated_at") && !userNode.get("updated_at").isNull()) {
            try {
                String updatedAtStr = userNode.get("updated_at").asText();
                updatedAtStr = updatedAtStr.replace("Z", "").replace("+00:00", "");
                user.setUpdatedAt(java.time.LocalDateTime.parse(updatedAtStr));
            } catch (Exception e) {
                log.warn("解析更新时间失败", e);
            }
        }
        
        // 验证至少要有 id 或 email
        if (user.getId() == null && user.getEmail() == null) {
            log.error("解析的用户对象无效：既没有 id 也没有 email");
            return null;
        }
        
        return user;
    }
    
    private String maskEmail(String email) {
        if (email == null || email.isEmpty()) {
            return "***";
        }
        int atIndex = email.indexOf('@');
        if (atIndex > 0) {
            String localPart = email.substring(0, atIndex);
            String domain = email.substring(atIndex);
            if (localPart.length() > 2) {
                return localPart.charAt(0) + "***" + domain;
            } else {
                return "***" + domain;
            }
        }
        return "***";
    }
}

