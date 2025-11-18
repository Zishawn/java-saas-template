package com.saas.service.user.impl;

import com.saas.entity.User;
import com.saas.exception.ExternalServiceException;
import com.saas.exception.ResourceNotFoundException;
import com.saas.service.supabase.SupabaseService;
import com.saas.service.user.UserService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.Collections;
import java.util.List;
import java.util.UUID;

/**
 * 用户服务实现
 * 使用 Supabase REST API 操作用户数据
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class UserServiceImpl implements UserService {
    
    private static final String TABLE_NAME = "user";
    private static final String SERVICE_NAME = "Supabase";
    
    private final SupabaseService supabaseService;
    
    @Override
    public List<User> getAllUsers() {
        try {
            return supabaseService.query(TABLE_NAME, User.class);
        } catch (RuntimeException e) {
            if (isTableNotFoundError(e)) {
                log.warn("查询用户列表时表不存在，返回空列表");
                return Collections.emptyList();
            }
            log.error("获取用户列表失败", e);
            throw new ExternalServiceException(SERVICE_NAME, "获取用户列表失败: " + e.getMessage(), e);
        } catch (Exception e) {
            log.error("获取用户列表失败", e);
            throw new ExternalServiceException(SERVICE_NAME, "获取用户列表失败: " + e.getMessage(), e);
        }
    }
    
    @Override
    public User getUserById(String id) {
        try {
            User user = supabaseService.findById(TABLE_NAME, id, User.class);
            if (user == null) {
                throw new ResourceNotFoundException("用户", id);
            }
            return user;
        } catch (ResourceNotFoundException e) {
            throw e;
        } catch (RuntimeException e) {
            if (isTableNotFoundError(e)) {
                log.warn("查询用户时表不存在，返回 null: {}", id);
                return null;
            }
            log.error("获取用户失败，ID: {}", id, e);
            throw new ExternalServiceException(SERVICE_NAME, "获取用户失败: " + e.getMessage(), e);
        } catch (Exception e) {
            log.error("获取用户失败，ID: {}", id, e);
            throw new ExternalServiceException(SERVICE_NAME, "获取用户失败: " + e.getMessage(), e);
        }
    }
    
    @Override
    public User getUserByEmail(String email) {
        try {
            List<User> users = supabaseService.query(TABLE_NAME, "email=eq." + email, User.class);
            return users.isEmpty() ? null : users.get(0);
        } catch (RuntimeException e) {
            if (isTableNotFoundError(e)) {
                log.warn("查询用户时表不存在，返回 null: {}", maskEmail(email));
                return null;
            }
            log.error("根据邮箱获取用户失败，email: {}", maskEmail(email), e);
            throw new ExternalServiceException(SERVICE_NAME, "获取用户失败: " + e.getMessage(), e);
        } catch (Exception e) {
            log.error("根据邮箱获取用户失败，email: {}", maskEmail(email), e);
            throw new ExternalServiceException(SERVICE_NAME, "获取用户失败: " + e.getMessage(), e);
        }
    }
    
    @Override
    public User createUser(User user) {
        try {
            // 如果没有 ID，生成一个 UUID
            if (user.getId() == null || user.getId().isEmpty()) {
                user.setId(UUID.randomUUID().toString());
            }
            
            // 设置时间戳
            LocalDateTime now = LocalDateTime.now();
            if (user.getCreatedAt() == null) {
                user.setCreatedAt(now);
            }
            user.setUpdatedAt(now);
            
            return supabaseService.insert(TABLE_NAME, user);
        } catch (Exception e) {
            log.error("创建用户失败", e);
            throw new ExternalServiceException(SERVICE_NAME, "创建用户失败: " + e.getMessage(), e);
        }
    }
    
    @Override
    public User updateUser(String id, User user) {
        try {
            // 检查用户是否存在
            User existingUser = getUserById(id);
            if (existingUser == null) {
                throw new ResourceNotFoundException("用户", id);
            }
            
            // 设置更新时间
            user.setUpdatedAt(LocalDateTime.now());
            
            return supabaseService.update(TABLE_NAME, id, user);
        } catch (ResourceNotFoundException e) {
            throw e;
        } catch (Exception e) {
            log.error("更新用户失败，ID: {}", id, e);
            throw new ExternalServiceException(SERVICE_NAME, "更新用户失败: " + e.getMessage(), e);
        }
    }
    
    @Override
    public void deleteUser(String id) {
        try {
            // 检查用户是否存在
            getUserById(id);
            
            supabaseService.delete(TABLE_NAME, id);
            log.info("用户删除成功，ID: {}", id);
        } catch (ResourceNotFoundException e) {
            throw e;
        } catch (Exception e) {
            log.error("删除用户失败，ID: {}", id, e);
            throw new ExternalServiceException(SERVICE_NAME, "删除用户失败: " + e.getMessage(), e);
        }
    }
    
    @Override
    public boolean emailExists(String email) {
        try {
            User user = getUserByEmail(email);
            return user != null;
        } catch (Exception e) {
            log.error("检查邮箱是否存在失败，email: {}", maskEmail(email), e);
            return false;
        }
    }
    
    // ========== 私有辅助方法 ==========
    
    private boolean isTableNotFoundError(RuntimeException e) {
        return e.getMessage() != null && e.getMessage().contains("不存在");
    }
    
    private String maskEmail(String email) {
        if (email == null || email.isEmpty()) {
            return "***";
        }
        int atIndex = email.indexOf('@');
        if (atIndex > 0) {
            String localPart = email.substring(0, atIndex);
            String domain = email.substring(atIndex);
            if (localPart.length() > 2) {
                return localPart.charAt(0) + "***" + domain;
            } else {
                return "***" + domain;
            }
        }
        return "***";
    }
}

