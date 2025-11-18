package com.saas.entity;

import jakarta.persistence.*;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 积分交易实体类
 * 对应数据库表: credit_transaction
 */
@Data
@Entity
@Table(name = "credit_transaction")
public class CreditTransaction {
    
    @Id
    @Column(name = "id", length = 255)
    private String id;
    
    @Column(name = "user_id", nullable = false, length = 255)
    private String userId;
    
    @Column(name = "type", nullable = false, length = 255)
    private String type; // 'earn', 'consume', 'expire' 等
    
    @Column(name = "description", length = 255)
    private String description;
    
    @Column(name = "amount", nullable = false)
    private Integer amount; // 正数=获得，负数=消耗
    
    @Column(name = "remaining_amount")
    private Integer remainingAmount;
    
    @Column(name = "payment_id", length = 255)
    private String paymentId; // 实际是 invoice_id
    
    @Column(name = "expiration_date")
    private LocalDateTime expirationDate;
    
    @Column(name = "expiration_date_processed_at")
    private LocalDateTime expirationDateProcessedAt;
    
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;
    
    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;
    
    // 关联关系
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", insertable = false, updatable = false)
    private User user;
    
    // 构造函数
    public CreditTransaction() {
        this.createdAt = LocalDateTime.now();
        this.updatedAt = LocalDateTime.now();
    }

    
    @PrePersist
    public void prePersist() {
        if (this.createdAt == null) {
            this.createdAt = LocalDateTime.now();
        }
        if (this.updatedAt == null) {
            this.updatedAt = LocalDateTime.now();
        }
    }
    
    @PreUpdate
    public void preUpdate() {
        this.updatedAt = LocalDateTime.now();
    }
}

