package com.saas.service.email;

import java.util.List;

/**
 * 邮件服务接口
 * 定义所有邮件发送相关的操作
 */
public interface EmailService {
    
    /**
     * 发送简单邮件
     * 
     * @param to 收件人邮箱
     * @param subject 主题
     * @param html 邮件内容（HTML）
     * @return 邮件 ID
     * @throws com.saas.exception.ExternalServiceException 如果发送失败
     */
    String sendEmail(String to, String subject, String html);
    
    /**
     * 发送邮件（支持多个收件人）
     * 
     * @param to 收件人邮箱列表
     * @param subject 主题
     * @param html 邮件内容（HTML）
     * @param from 发件人邮箱（可选，使用默认值如果为 null）
     * @return 邮件 ID
     * @throws com.saas.exception.ExternalServiceException 如果发送失败
     */
    String sendEmail(List<String> to, String subject, String html, String from);
    
    /**
     * 发送欢迎邮件
     * 
     * @param to 收件人邮箱
     * @param name 收件人姓名
     * @throws com.saas.exception.ExternalServiceException 如果发送失败
     */
    void sendWelcomeEmail(String to, String name);
}

