package com.notebook.controller;

import com.notebook.common.Result;
import com.notebook.dto.LoginDTO;
import com.notebook.dto.RegisterDTO;
import com.notebook.entity.SysUser;
import com.notebook.service.AuthService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

/**
 * 认证控制器
 */
@RestController
@RequestMapping("/auth")
public class AuthController {

    @Autowired
    private AuthService authService;

    /**
     * 用户登录
     */
    @PostMapping("/login")
    public Result<Map<String, Object>> login(@RequestBody @Validated LoginDTO dto) {
        Map<String, Object> result = authService.login(dto);
        return Result.success("登录成功", result);
    }

    /**
     * 用户注册
     */
    @PostMapping("/register")
    public Result<Void> register(@RequestBody @Validated RegisterDTO dto) {
        authService.register(dto);
        // 根据角色返回不同提示
        if (dto.getRoleId() == 4) {
            return Result.success("注册成功，请登录", null);
        } else {
            return Result.success("注册成功，请等待管理员审核", null);
        }
    }

    /**
     * 获取当前用户信息
     */
    @GetMapping("/info")
    public Result<SysUser> getCurrentUser() {
        SysUser user = authService.getCurrentUserInfo();
        return Result.success(user);
    }

    /**
     * 退出登录
     */
    @PostMapping("/logout")
    public Result<Void> logout() {
        // JWT无状态，客户端删除token即可
        return Result.success("退出成功", null);
    }
}
