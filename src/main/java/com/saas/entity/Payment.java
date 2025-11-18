package com.saas.entity;

import jakarta.persistence.*;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 支付实体类
 * 对应数据库表: payment
 */
@Data
@Entity
@Table(name = "payment")
public class Payment {
    
    @Id
    @Column(name = "id", length = 255)
    private String id;
    
    @Column(name = "price_id", nullable = false, length = 255)
    private String priceId;
    
    @Column(name = "type", nullable = false, length = 255)
    private String type;
    
    @Column(name = "scene", length = 255)
    private String scene; // 'lifetime', 'credit', 'subscription'
    
    @Column(name = "interval", length = 255)
    private String interval;
    
    @Column(name = "user_id", nullable = false, length = 255)
    private String userId;
    
    @Column(name = "customer_id", nullable = false, length = 255)
    private String customerId;
    
    @Column(name = "subscription_id", length = 255)
    private String subscriptionId;
    
    @Column(name = "session_id", length = 255)
    private String sessionId;
    
    @Column(name = "invoice_id", unique = true, length = 255)
    private String invoiceId;
    
    @Column(name = "status", nullable = false, length = 255)
    private String status;
    
    @Column(name = "paid", nullable = false)
    private Boolean paid = false;
    
    @Column(name = "period_start")
    private LocalDateTime periodStart;
    
    @Column(name = "period_end")
    private LocalDateTime periodEnd;
    
    @Column(name = "cancel_at_period_end")
    private Boolean cancelAtPeriodEnd;
    
    @Column(name = "trial_start")
    private LocalDateTime trialStart;
    
    @Column(name = "trial_end")
    private LocalDateTime trialEnd;
    
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;
    
    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;
    
    // 关联关系
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", insertable = false, updatable = false)
    private User user;

    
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

