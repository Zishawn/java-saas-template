package com.saas.dto;

import com.saas.entity.User;
import lombok.Data;

/**
 * 认证响应 DTO
 */
@Data
public class AuthResponse {
    private User user;
    private String accessToken;
    private String refreshToken;
    private String expiresIn;
    private String tokenType;
}

