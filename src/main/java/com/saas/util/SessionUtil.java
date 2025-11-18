package com.saas.util;

import com.saas.entity.User;
import jakarta.servlet.http.HttpSession;

/**
 * 会话工具类
 * 用于从 HttpSession 中获取用户信息
 */
public class SessionUtil {

    private static final String SESSION_USER = "user";
    private static final String SESSION_ACCESS_TOKEN = "accessToken";

    /**
     * 从会话中获取当前用户
     */
    public static User getCurrentUser(HttpSession session) {
        if (session == null) {
            return null;
        }
        return (User) session.getAttribute(SESSION_USER);
    }

    /**
     * 从会话中获取访问令牌
     */
    public static String getAccessToken(HttpSession session) {
        if (session == null) {
            return null;
        }
        return (String) session.getAttribute(SESSION_ACCESS_TOKEN);
    }

    /**
     * 检查用户是否已登录
     */
    public static boolean isLoggedIn(HttpSession session) {
        return getCurrentUser(session) != null;
    }
}

