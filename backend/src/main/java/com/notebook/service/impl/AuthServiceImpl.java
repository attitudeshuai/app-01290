package com.notebook.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.notebook.common.Constants;
import com.notebook.dto.LoginDTO;
import com.notebook.dto.RegisterDTO;
import com.notebook.entity.SysUser;
import com.notebook.exception.BusinessException;
import com.notebook.mapper.SysUserMapper;
import com.notebook.service.AuthService;
import com.notebook.service.SysLogService;
import com.notebook.util.JwtUtil;
import com.notebook.util.PasswordUtil;
import com.notebook.util.UserContext;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 认证服务实现类
 */
@Service
public class AuthServiceImpl implements AuthService {

    private static final Logger log = LoggerFactory.getLogger(AuthServiceImpl.class);

    @Autowired
    private SysUserMapper userMapper;

    @Autowired
    private JwtUtil jwtUtil;

    @Autowired
    private SysLogService logService;

    @Autowired
    private com.notebook.mapper.SysPermissionMapper permissionMapper;

    @Override
    public Map<String, Object> login(LoginDTO dto) {
        // 1. 查询用户
        LambdaQueryWrapper<SysUser> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(SysUser::getUsername, dto.getUsername());
        SysUser user = userMapper.selectOne(wrapper);

        if (user == null) {
            logService.saveLoginLog(dto.getUsername(), false, "用户不存在");
            throw new BusinessException("用户名或密码错误");
        }

        // 2. 验证角色是否匹配(防止越权登录)
        if (!user.getRoleId().equals(dto.getRoleId())) {
            logService.saveLoginLog(dto.getUsername(), false, "角色不匹配");
            throw new BusinessException("角色不匹配，登录失败");
        }

        // 3. 验证密码
        if (!PasswordUtil.verify(dto.getPassword(), user.getPassword())) {
            logService.saveLoginLog(dto.getUsername(), false, "密码错误");
            throw new BusinessException("用户名或密码错误");
        }

        // 4. 验证用户状态
        if (user.getStatus() == Constants.UserStatus.PENDING) {
            throw new BusinessException("账号待审核，请等待管理员审核通过");
        }
        if (user.getStatus() == Constants.UserStatus.DISABLED) {
            throw new BusinessException("账号已被禁用，请联系管理员");
        }
        if (user.getStatus() == Constants.UserStatus.REJECTED) {
            throw new BusinessException("账号注册已被驳回，请联系管理员");
        }

        // 5. 更新最后登录时间
        user.setLastLoginTime(new Date());
        userMapper.updateById(user);

        // 6. 生成Token
        String token = jwtUtil.generateToken(user.getId(), user.getUsername(), user.getRoleId());

        // 7. 记录登录日志
        logService.saveLoginLog(dto.getUsername(), true, "登录成功");

        // 8. 获取用户权限列表
        List<String> permissions = permissionMapper.selectPermissionCodesByRoleId(user.getRoleId());

        // 9. 返回结果
        Map<String, Object> result = new HashMap<>();
        result.put("token", token);
        user.setPassword(null); // 不返回密码
        result.put("user", userMapper.selectUserById(user.getId()));
        result.put("permissions", permissions);

        log.info("用户登录成功: {}", dto.getUsername());
        return result;
    }

    @Override
    public void register(RegisterDTO dto) {
        // 1. 检查用户名是否已存在
        LambdaQueryWrapper<SysUser> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(SysUser::getUsername, dto.getUsername());
        if (userMapper.selectCount(wrapper) > 0) {
            throw new BusinessException("用户名已存在");
        }

        // 2. 创建用户
        SysUser user = new SysUser();
        BeanUtils.copyProperties(dto, user);
        user.setPassword(PasswordUtil.encrypt(dto.getPassword()));
        user.setCreateTime(new Date());

        // 3. 设置用户状态
        // 学生注册后可直接登录，督导和教师需要审核
        if (dto.getRoleId() == Constants.Role.STUDENT) {
            user.setStatus(Constants.UserStatus.NORMAL);
        } else if (dto.getRoleId() == Constants.Role.TEACHER || dto.getRoleId() == Constants.Role.SUPERVISOR) {
            user.setStatus(Constants.UserStatus.PENDING);
        } else {
            throw new BusinessException("不支持注册该角色");
        }

        userMapper.insert(user);
        log.info("用户注册成功: {}, 角色: {}", dto.getUsername(), dto.getRoleId());
    }

    @Override
    public SysUser getCurrentUserInfo() {
        Long userId = UserContext.getCurrentUserId();
        if (userId == null) {
            throw new BusinessException(401, "请先登录");
        }
        SysUser user = userMapper.selectUserById(userId);
        if (user != null) {
            user.setPassword(null);
        }
        return user;
    }
}
