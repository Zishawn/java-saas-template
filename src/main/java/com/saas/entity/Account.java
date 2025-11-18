package com.saas.entity;

import jakarta.persistence.*;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 账户实体类（OAuth账户）
 * 对应数据库表: account
 */
@Data
@Entity
@Table(name = "account")
public class Account {
    
    @Id
    @Column(name = "id", length = 255)
    private String id;
    
    @Column(name = "account_id", nullable = false, length = 255)
    private String accountId; // 第三方账户ID
    
    @Column(name = "provider_id", nullable = false, length = 255)
    private String providerId; // 'github', 'google' 等
    
    @Column(name = "user_id", nullable = false, length = 255)
    private String userId;
    
    @Column(name = "access_token", length = 255)
    private String accessToken;
    
    @Column(name = "refresh_token", length = 255)
    private String refreshToken;
    
    @Column(name = "id_token", length = 255)
    private String idToken;
    
    @Column(name = "access_token_expires_at")
    private LocalDateTime accessTokenExpiresAt;
    
    @Column(name = "refresh_token_expires_at")
    private LocalDateTime refreshTokenExpiresAt;
    
    @Column(name = "scope", length = 255)
    private String scope;
    
    @Column(name = "password", length = 255)
    private String password; // 邮箱密码登录
    
    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt;
    
    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;
    
    // 关联关系
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", insertable = false, updatable = false)
    private User user;
    
    // 构造函数
    public Account() {
    }

    
    @PreUpdate
    public void preUpdate() {
        this.updatedAt = LocalDateTime.now();
    }
}

