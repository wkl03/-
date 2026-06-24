package com.minzu.auth.controller;

/**
 * Security 上下文工具类
 * 用于在线程中获取当前登录用户信息
 */
public class SecurityContext {
    
    private static final ThreadLocal<UserInfo> USER_INFO_HOLDER = new ThreadLocal<>();
    
    public static void setCurrentUser(Long userId, String username, String role) {
        UserInfo userInfo = new UserInfo(userId, username, role);
        USER_INFO_HOLDER.set(userInfo);
    }
    
    public static Long getCurrentUserId() {
        UserInfo userInfo = USER_INFO_HOLDER.get();
        return userInfo != null ? userInfo.getUserId() : null;
    }
    
    public static String getCurrentUsername() {
        UserInfo userInfo = USER_INFO_HOLDER.get();
        return userInfo != null ? userInfo.getUsername() : null;
    }
    
    public static String getCurrentRole() {
        UserInfo userInfo = USER_INFO_HOLDER.get();
        return userInfo != null ? userInfo.getRole() : null;
    }
    
    public static void clear() {
        USER_INFO_HOLDER.remove();
    }
    
    public static boolean isAdmin() {
        return "ADMIN".equals(getCurrentRole());
    }
    
    public record UserInfo(Long userId, String username, String role) {}
}
