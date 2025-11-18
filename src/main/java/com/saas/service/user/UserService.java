package com.saas.service.user;

import com.saas.entity.User;

import java.util.List;

/**
 * 用户服务接口
 * 定义所有用户相关的操作
 */
public interface UserService {
    
    /**
     * 获取所有用户
     * 
     * @return 用户列表
     */
    List<User> getAllUsers();
    
    /**
     * 根据 ID 获取用户
     * 
     * @param id 用户 ID
     * @return 用户信息
     * @throws com.saas.exception.ResourceNotFoundException 如果用户不存在
     */
    User getUserById(String id);
    
    /**
     * 根据邮箱获取用户
     * 
     * @param email 邮箱
     * @return 用户信息，如果不存在返回 null
     */
    User getUserByEmail(String email);
    
    /**
     * 创建用户
     * 
     * @param user 用户信息
     * @return 创建的用户
     * @throws com.saas.exception.ExternalServiceException 如果创建失败
     */
    User createUser(User user);
    
    /**
     * 更新用户
     * 
     * @param id 用户 ID
     * @param user 更新的用户信息
     * @return 更新后的用户
     * @throws com.saas.exception.ResourceNotFoundException 如果用户不存在
     * @throws com.saas.exception.ExternalServiceException 如果更新失败
     */
    User updateUser(String id, User user);
    
    /**
     * 删除用户
     * 
     * @param id 用户 ID
     * @throws com.saas.exception.ResourceNotFoundException 如果用户不存在
     * @throws com.saas.exception.ExternalServiceException 如果删除失败
     */
    void deleteUser(String id);
    
    /**
     * 检查邮箱是否已存在
     * 
     * @param email 邮箱
     * @return true 如果存在，false 如果不存在
     */
    boolean emailExists(String email);
}

