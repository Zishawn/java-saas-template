package com.saas.service.email.impl;

import com.saas.config.ResendConfig;
import com.saas.exception.ExternalServiceException;
import com.saas.service.email.EmailService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Mono;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Resend 邮件服务实现
 * 通过 Resend API 发送邮件
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class ResendEmailServiceImpl implements EmailService {
    
    private static final String RESEND_API_URL = "https://api.resend.com";
    private static final String SERVICE_NAME = "Resend";
    
    private final ResendConfig config;
    private final WebClient.Builder webClientBuilder;
    
    @Override
    public String sendEmail(String to, String subject, String html) {
        return sendEmail(List.of(to), subject, html, null);
    }
    
    @Override
    public String sendEmail(List<String> to, String subject, String html, String from) {
        try {
            Map<String, Object> body = new HashMap<>();
            body.put("from", from != null ? from : config.getFromEmail());
            body.put("to", to);
            body.put("subject", subject);
            body.put("html", html);
            
            log.debug("发送邮件到: {}, 主题: {}", to, subject);
            
            Map<String, Object> response = getWebClient()
                    .post()
                    .uri("/emails")
                    .bodyValue(body)
                    .retrieve()
                    .onStatus(status -> status.is4xxClientError() || status.is5xxServerError(),
                        clientResponse -> {
                            log.error("Resend API 返回错误状态: {}", clientResponse.statusCode());
                            return clientResponse.bodyToMono(String.class)
                                .flatMap(errorBody -> {
                                    log.error("错误响应体: {}", errorBody);
                                    
                                    // 特别处理 401 错误
                                    if (clientResponse.statusCode().value() == 401) {
                                        return Mono.error(new ExternalServiceException(
                                            SERVICE_NAME, 
                                            "API Key 无效，请检查 RESEND_API_KEY 配置"));
                                    }
                                    
                                    return Mono.error(new ExternalServiceException(
                                        SERVICE_NAME, 
                                        "发送邮件失败: " + errorBody));
                                });
                        })
                    .bodyToMono(Map.class)
                    .block();
            
            if (response != null && response.containsKey("id")) {
                String emailId = (String) response.get("id");
                log.info("邮件发送成功，邮件 ID: {}", emailId);
                return emailId;
            } else {
                log.warn("邮件发送响应中没有 ID，响应: {}", response);
                return null;
            }
            
        } catch (ExternalServiceException e) {
            throw e;
        } catch (Exception e) {
            log.error("发送邮件失败", e);
            throw new ExternalServiceException(SERVICE_NAME, "发送邮件失败: " + e.getMessage(), e);
        }
    }
    
    @Override
    public void sendWelcomeEmail(String to, String name) {
        try {
            String subject = "欢迎加入 " + config.getFromEmail().split("@")[0] + "！";
            String html = buildWelcomeEmailHtml(name);
            
            sendEmail(to, subject, html);
            log.info("欢迎邮件已发送到: {}", maskEmail(to));
            
        } catch (Exception e) {
            log.warn("发送欢迎邮件失败，但不影响注册流程: {}", maskEmail(to), e);
            // 欢迎邮件发送失败不应该影响注册流程
            // 只记录警告，不抛出异常
        }
    }
    
    // ========== 私有辅助方法 ==========
    
    private WebClient getWebClient() {
        return webClientBuilder
                .baseUrl(RESEND_API_URL)
                .defaultHeader(HttpHeaders.CONTENT_TYPE, MediaType.APPLICATION_JSON_VALUE)
                .defaultHeader("Authorization", "Bearer " + config.getApiKey())
                .build();
    }
    
    private String buildWelcomeEmailHtml(String name) {
        return String.format("""
            <!DOCTYPE html>
            <html>
            <head>
                <meta charset="UTF-8">
                <style>
                    body { font-family: Arial, sans-serif; line-height: 1.6; color: #333; }
                    .container { max-width: 600px; margin: 0 auto; padding: 20px; }
                    .header { background-color: #4CAF50; color: white; padding: 20px; text-align: center; }
                    .content { padding: 20px; background-color: #f9f9f9; }
                    .footer { text-align: center; padding: 20px; font-size: 12px; color: #666; }
                </style>
            </head>
            <body>
                <div class="container">
                    <div class="header">
                        <h1>欢迎加入！</h1>
                    </div>
                    <div class="content">
                        <p>亲爱的 %s，</p>
                        <p>感谢您注册我们的服务！我们很高兴您能加入我们。</p>
                        <p>如果您有任何问题，请随时联系我们。</p>
                        <p>祝您使用愉快！</p>
                    </div>
                    <div class="footer">
                        <p>此邮件由系统自动发送，请勿回复。</p>
                    </div>
                </div>
            </body>
            </html>
            """, name != null ? name : "用户");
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

