package com.notebook.service;

import com.notebook.dto.LoginDTO;
import com.notebook.dto.RegisterDTO;
import com.notebook.entity.SysUser;

import java.util.Map;

/**
 * 认证服务接口
 */
public interface AuthService {

    /**
     * 用户登录
     * @param dto 登录信息
     * @return 包含token和用户信息的Map
     */
    Map<String, Object> login(LoginDTO dto);

    /**
     * 用户注册
     * @param dto 注册信息
     */
    void register(RegisterDTO dto);

    /**
     * 获取当前用户信息
     * @return 用户信息
     */
    SysUser getCurrentUserInfo();
}
