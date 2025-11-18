package com.saas.service.payment;

import java.util.Map;

/**
 * 支付服务接口
 * 定义所有支付相关的操作
 */
public interface PaymentService {
    
    /**
     * 创建支付意图（Payment Intent）
     * 
     * @param amount 金额（单位：分，例如 1000 = $10.00）
     * @param currency 货币代码（例如 "usd", "eur"）
     * @return PaymentIntent 客户端密钥
     * @throws com.saas.exception.ExternalServiceException 如果创建失败
     */
    String createPaymentIntent(Long amount, String currency);
    
    /**
     * 创建支付意图（带元数据）
     * 
     * @param amount 金额（单位：分）
     * @param currency 货币代码
     * @param metadata 元数据
     * @return PaymentIntent 客户端密钥
     * @throws com.saas.exception.ExternalServiceException 如果创建失败
     */
    String createPaymentIntent(Long amount, String currency, Map<String, String> metadata);
    
    /**
     * 创建 Checkout Session
     * 
     * @param amount 金额（单位：分）
     * @param currency 货币代码
     * @param successUrl 支付成功后的重定向 URL
     * @param cancelUrl 支付取消后的重定向 URL
     * @return Checkout Session URL
     * @throws com.saas.exception.ExternalServiceException 如果创建失败
     */
    String createCheckoutSession(Long amount, String currency, String successUrl, String cancelUrl);
    
    /**
     * 验证 Webhook 签名
     * 
     * @param payload 请求体
     * @param signature 签名
     * @return true 如果签名有效
     */
    boolean verifyWebhookSignature(String payload, String signature);
    
    /**
     * 创建一次性支付的 Checkout Session
     * 
     * @param amount 金额（单位：分）
     * @param currency 货币代码
     * @param productName 产品名称
     * @param successUrl 支付成功后的重定向 URL
     * @param cancelUrl 支付取消后的重定向 URL
     * @return Checkout Session 对象
     * @throws com.saas.exception.ExternalServiceException 如果创建失败
     */
    Object createOneTimeCheckoutSession(Long amount, String currency, String productName, String successUrl, String cancelUrl);
    
    /**
     * 获取 Checkout Session 详情
     * 
     * @param sessionId Session ID
     * @return Checkout Session 对象
     * @throws com.saas.exception.ExternalServiceException 如果获取失败
     */
    Object getCheckoutSession(String sessionId);
    
    /**
     * 获取发布密钥（用于前端）
     * 
     * @return 发布密钥
     */
    String getPublishableKey();
}

