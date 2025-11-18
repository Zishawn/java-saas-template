package com.saas.entity;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.persistence.*;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 用户实体类
 * 对应数据库表: user
 */
@Data
@Entity
@Table(name = "user")
@JsonInclude(JsonInclude.Include.NON_NULL)  // 只序列化非 null 字段，避免插入数据库中不存在的字段
public class User {
    
    @Id
    @Column(name = "id", length = 255)
    private String id;
    
    @Column(name = "name", nullable = false, length = 255)
    private String name;
    
    @Column(name = "email", nullable = false, unique = true, length = 255)
    private String email;
    
    @Column(name = "email_verified", nullable = false)
    @JsonProperty("email_verified")
    private Boolean emailVerified;
    
    @Column(name = "image", length = 255)
    private String image;
    
    @Column(name = "created_at", nullable = false)
    @JsonProperty("created_at")
    @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss.SSSSSS", shape = JsonFormat.Shape.STRING)
    private LocalDateTime createdAt;
    
    @Column(name = "updated_at", nullable = false)
    @JsonProperty("updated_at")
    @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss.SSSSSS", shape = JsonFormat.Shape.STRING)
    private LocalDateTime updatedAt;
    
    @Column(name = "role", length = 255)
    private String role;
    
    @Column(name = "banned")
    private Boolean banned;
    
    @Column(name = "ban_reason", length = 255)
    @JsonProperty("ban_reason")
    private String banReason;
    
    @Column(name = "ban_expires")
    @JsonProperty("ban_expires")
    @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss.SSSSSS", shape = JsonFormat.Shape.STRING)
    private LocalDateTime banExpires;
    
    @Column(name = "customer_id", length = 255)
    @JsonProperty("customer_id")
    private String customerId;

    
    @PreUpdate
    public void preUpdate() {
        this.updatedAt = LocalDateTime.now();
    }
}

