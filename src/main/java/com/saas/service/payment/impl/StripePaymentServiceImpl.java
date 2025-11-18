package com.saas.service.payment.impl;

import com.saas.config.StripeConfig;
import com.saas.exception.ExternalServiceException;
import com.saas.service.payment.PaymentService;
import com.stripe.Stripe;
import com.stripe.exception.StripeException;
import com.stripe.model.PaymentIntent;
import com.stripe.model.checkout.Session;
import com.stripe.param.PaymentIntentCreateParams;
import com.stripe.param.checkout.SessionCreateParams;
import jakarta.annotation.PostConstruct;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.Map;

/**
 * Stripe 支付服务实现
 * 通过 Stripe SDK 处理支付相关操作
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class StripePaymentServiceImpl implements PaymentService {
    
    private static final String SERVICE_NAME = "Stripe";
    
    private final StripeConfig config;
    
    @PostConstruct
    public void init() {
        Stripe.apiKey = config.getApiKey();
        log.info("Stripe API 初始化完成");
    }
    
    @Override
    public String createPaymentIntent(Long amount, String currency) {
        return createPaymentIntent(amount, currency, null);
    }
    
    @Override
    public String createPaymentIntent(Long amount, String currency, Map<String, String> metadata) {
        try {
            PaymentIntentCreateParams.Builder paramsBuilder = PaymentIntentCreateParams.builder()
                    .setAmount(amount)
                    .setCurrency(currency)
                    .setAutomaticPaymentMethods(
                            PaymentIntentCreateParams.AutomaticPaymentMethods.builder()
                                    .setEnabled(true)
                                    .build()
                    );
            
            if (metadata != null && !metadata.isEmpty()) {
                paramsBuilder.putAllMetadata(metadata);
            }
            
            PaymentIntent paymentIntent = PaymentIntent.create(paramsBuilder.build());
            log.info("创建支付意图成功，ID: {}", paymentIntent.getId());
            return paymentIntent.getClientSecret();
            
        } catch (StripeException e) {
            log.error("创建支付意图失败", e);
            throw new ExternalServiceException(SERVICE_NAME, "创建支付失败: " + e.getMessage(), e);
        } catch (Exception e) {
            log.error("创建支付意图失败", e);
            throw new ExternalServiceException(SERVICE_NAME, "创建支付失败: " + e.getMessage(), e);
        }
    }
    
    @Override
    public String createCheckoutSession(Long amount, String currency, String successUrl, String cancelUrl) {
        try {
            SessionCreateParams params = SessionCreateParams.builder()
                    .setMode(SessionCreateParams.Mode.PAYMENT)
                    .addLineItem(
                            SessionCreateParams.LineItem.builder()
                                    .setPriceData(
                                            SessionCreateParams.LineItem.PriceData.builder()
                                                    .setCurrency(currency)
                                                    .setUnitAmount(amount)
                                                    .setProductData(
                                                            SessionCreateParams.LineItem.PriceData.ProductData.builder()
                                                                    .setName("Product")
                                                                    .build()
                                                    )
                                                    .build()
                                    )
                                    .setQuantity(1L)
                                    .build()
                    )
                    .setSuccessUrl(successUrl)
                    .setCancelUrl(cancelUrl)
                    .build();
            
            Session session = Session.create(params);
            log.info("创建 Checkout Session 成功，ID: {}", session.getId());
            return session.getUrl();
            
        } catch (StripeException e) {
            log.error("创建 Checkout Session 失败", e);
            throw new ExternalServiceException(SERVICE_NAME, "创建支付会话失败: " + e.getMessage(), e);
        } catch (Exception e) {
            log.error("创建 Checkout Session 失败", e);
            throw new ExternalServiceException(SERVICE_NAME, "创建支付会话失败: " + e.getMessage(), e);
        }
    }
    
    @Override
    public boolean verifyWebhookSignature(String payload, String signature) {
        try {
            // Stripe Webhook 签名验证
            // 注意：这里需要根据 Stripe 的 Webhook 签名验证逻辑实现
            // 参考：https://stripe.com/docs/webhooks/signatures
            log.debug("验证 Webhook 签名");
            // TODO: 实现签名验证逻辑
            return true;
        } catch (Exception e) {
            log.error("验证 Webhook 签名失败", e);
            return false;
        }
    }
    
    @Override
    public Object createOneTimeCheckoutSession(Long amount, String currency, String productName, String successUrl, String cancelUrl) {
        try {
            SessionCreateParams params = SessionCreateParams.builder()
                    .setMode(SessionCreateParams.Mode.PAYMENT)
                    .addLineItem(
                            SessionCreateParams.LineItem.builder()
                                    .setPriceData(
                                            SessionCreateParams.LineItem.PriceData.builder()
                                                    .setCurrency(currency)
                                                    .setUnitAmount(amount)
                                                    .setProductData(
                                                            SessionCreateParams.LineItem.PriceData.ProductData.builder()
                                                                    .setName(productName)
                                                                    .build()
                                                    )
                                                    .build()
                                    )
                                    .setQuantity(1L)
                                    .build()
                    )
                    .setSuccessUrl(successUrl)
                    .setCancelUrl(cancelUrl)
                    .build();
            
            Session session = Session.create(params);
            log.info("创建一次性支付 Session 成功，ID: {}", session.getId());
            return session;
            
        } catch (StripeException e) {
            log.error("创建一次性支付 Session 失败", e);
            throw new ExternalServiceException(SERVICE_NAME, "创建支付会话失败: " + e.getMessage(), e);
        } catch (Exception e) {
            log.error("创建一次性支付 Session 失败", e);
            throw new ExternalServiceException(SERVICE_NAME, "创建支付会话失败: " + e.getMessage(), e);
        }
    }
    
    @Override
    public Object getCheckoutSession(String sessionId) {
        try {
            return Session.retrieve(sessionId);
        } catch (StripeException e) {
            log.error("获取 Checkout Session 失败，ID: {}", sessionId, e);
            throw new ExternalServiceException(SERVICE_NAME, "获取支付会话失败: " + e.getMessage(), e);
        } catch (Exception e) {
            log.error("获取 Checkout Session 失败，ID: {}", sessionId, e);
            throw new ExternalServiceException(SERVICE_NAME, "获取支付会话失败: " + e.getMessage(), e);
        }
    }
    
    @Override
    public String getPublishableKey() {
        return config.getPublishableKey();
    }
}

