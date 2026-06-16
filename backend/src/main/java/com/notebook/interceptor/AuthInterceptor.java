package com.notebook.interceptor;

import com.notebook.common.Constants;
import com.notebook.entity.SysUser;
import com.notebook.exception.BusinessException;
import com.notebook.mapper.SysUserMapper;
import com.notebook.util.JwtUtil;
import com.notebook.util.UserContext;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

/**
 * 认证拦截器
 */
@Component
public class AuthInterceptor implements HandlerInterceptor {

    @Autowired
    private JwtUtil jwtUtil;

    @Autowired
    private SysUserMapper userMapper;

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) {
        // 获取Token
        String token = request.getHeader(Constants.TOKEN_HEADER);
        if (token == null || !token.startsWith(Constants.TOKEN_PREFIX)) {
            throw new BusinessException(401, "请先登录");
        }

        token = token.substring(Constants.TOKEN_PREFIX.length());

        // 验证Token
        if (!jwtUtil.validateToken(token)) {
            throw new BusinessException(401, "登录已过期，请重新登录");
        }

        // 获取用户信息
        Long userId = jwtUtil.getUserId(token);
        SysUser user = userMapper.selectById(userId);
        if (user == null) {
            throw new BusinessException(401, "用户不存在");
        }

        if (user.getStatus() != Constants.UserStatus.NORMAL) {
            throw new BusinessException(401, "账号状态异常");
        }

        // 存入ThreadLocal
        UserContext.setCurrentUser(user);
        return true;
    }

    @Override
    public void afterCompletion(HttpServletRequest request, HttpServletResponse response, 
                                Object handler, Exception ex) {
        // 清除ThreadLocal
        UserContext.clear();
    }
}
