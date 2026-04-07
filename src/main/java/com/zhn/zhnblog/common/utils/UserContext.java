package com.zhn.zhnblog.common.utils;

import lombok.extern.slf4j.Slf4j;


public class UserContext {
    private static final ThreadLocal<Long> currentUserId = new ThreadLocal<>();
    private static final ThreadLocal<String> currentUserRole = new ThreadLocal<>();

    /**
     * 设置当前用户信息
     */
    public static void setCurrentUser(Long userId, String role) {
        currentUserId.set(userId);
        currentUserRole.set(role);
    }

    /**
     * 获取当前用户ID
     */
    public static Long getCurrentUserId() {
        return currentUserId.get();
    }

    /**
     * 获取当前用户角色（字符串，如 "ROLE_ADMIN" 或 "ROLE_USER"）
     */
    public static String getCurrentUserRole() {
        return currentUserRole.get();
    }

    /**
     * 判断当前用户是否为管理员
     */
    public static boolean isAdmin() {
        String role = getCurrentUserRole();
        // 注意：你的枚举值是 "ROLE_ADMIN" 和 "ROLE_USER"
        return "ROLE_ADMIN".equals(role);
    }

    /**
     * 清理上下文（请求结束后调用）
     */
    public static void clear() {
        currentUserId.remove();
        currentUserRole.remove();
    }
}