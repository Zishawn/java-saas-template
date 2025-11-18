package com.saas.entity;

import jakarta.persistence.*;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 验证实体类（邮箱验证码、密码重置令牌等）
 * 对应数据库表: verification
 */
@Data
@Entity
@Table(name = "verification")
public class Verification {
    
    @Id
    @Column(name = "id", length = 255)
    private String id;
    
    @Column(name = "identifier", nullable = false, length = 255)
    private String identifier; // 通常是邮箱
    
    @Column(name = "value", nullable = false, length = 255)
    private String value; // 验证码或令牌
    
    @Column(name = "expires_at", nullable = false)
    private LocalDateTime expiresAt;
    
    @Column(name = "created_at")
    private LocalDateTime createdAt;
    
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;
    
    /**
     * 检查验证码是否过期
     */
    public boolean isExpired() {
        return LocalDateTime.now().isAfter(expiresAt);
    }
}

