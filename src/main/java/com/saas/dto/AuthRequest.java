package com.saas.dto;

import lombok.Data;

/**
 * 认证请求 DTO
 */
@Data
public class AuthRequest {
    private String email;
    private String password;
    private String name; // 注册时使用
}

