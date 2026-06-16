package com.notebook.interceptor;

import com.notebook.common.Constants;
import com.notebook.exception.BusinessException;
import com.notebook.util.UserContext;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

/**
 * 角色权限拦截器
 */
@Component
public class RoleInterceptor implements HandlerInterceptor {

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) {
        String uri = request.getRequestURI();
        Integer roleId = UserContext.getCurrentRoleId();

        if (roleId == null) {
            throw new BusinessException(401, "请先登录");
        }

        // 根据URI前缀判断权限
        if (uri.contains("/admin/") && roleId != Constants.Role.ADMIN) {
            throw new BusinessException(403, "无权访问管理员功能");
        }

        if (uri.contains("/supervisor/") && roleId != Constants.Role.SUPERVISOR && roleId != Constants.Role.ADMIN) {
            throw new BusinessException(403, "无权访问督导功能");
        }

        if (uri.contains("/teacher/") && roleId != Constants.Role.TEACHER && roleId != Constants.Role.ADMIN) {
            throw new BusinessException(403, "无权访问教师功能");
        }

        if (uri.contains("/student/") && roleId != Constants.Role.STUDENT && roleId != Constants.Role.ADMIN) {
            throw new BusinessException(403, "无权访问学生功能");
        }

        return true;
    }
}
