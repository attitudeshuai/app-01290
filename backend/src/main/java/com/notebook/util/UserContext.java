package com.notebook.util;

import com.notebook.entity.SysUser;

/**
 * 用户上下文工具类 (ThreadLocal存储当前登录用户)
 */
public class UserContext {

    private static final ThreadLocal<SysUser> USER_HOLDER = new ThreadLocal<>();

    /**
     * 设置当前用户
     */
    public static void setCurrentUser(SysUser user) {
        USER_HOLDER.set(user);
    }

    /**
     * 获取当前用户
     */
    public static SysUser getCurrentUser() {
        return USER_HOLDER.get();
    }

    /**
     * 获取当前用户ID
     */
    public static Long getCurrentUserId() {
        SysUser user = USER_HOLDER.get();
        return user != null ? user.getId() : null;
    }

    /**
     * 获取当前用户角色ID
     */
    public static Integer getCurrentRoleId() {
        SysUser user = USER_HOLDER.get();
        return user != null ? user.getRoleId() : null;
    }

    /**
     * 清除当前用户
     */
    public static void clear() {
        USER_HOLDER.remove();
    }
}
