package com.notebook.security;

import com.notebook.entity.SysPermission;
import com.notebook.entity.SysUser;
import com.notebook.mapper.SysPermissionMapper;
import com.notebook.mapper.SysUserMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

/**
 * Spring Security用户详情服务
 * 负责从数据库加载用户信息和权限
 */
@Service
public class CustomUserDetailsService implements UserDetailsService {

    @Autowired
    private SysUserMapper userMapper;

    @Autowired
    private SysPermissionMapper permissionMapper;

    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        // 查询用户
        SysUser user = userMapper.selectByUsername(username);
        
        if (user == null) {
            throw new UsernameNotFoundException("用户不存在: " + username);
        }

        // 构建权限列表
        List<GrantedAuthority> authorities = new ArrayList<>();
        
        // 添加角色权限
        String roleAuthority = mapRoleIdToAuthority(user.getRoleId());
        authorities.add(new SimpleGrantedAuthority(roleAuthority));
        
        // 加载用户的细粒度权限
        List<SysPermission> permissions = permissionMapper.selectByRoleId(user.getRoleId());
        for (SysPermission permission : permissions) {
            if (permission.getPermCode() != null && !permission.getPermCode().isEmpty()) {
                authorities.add(new SimpleGrantedAuthority(permission.getPermCode()));
            }
        }

        // 返回Spring Security的User对象
        return new User(
            user.getUsername(),
            user.getPassword(),
            user.getStatus() == 1,  // enabled: 状态为1表示启用
            true,  // accountNonExpired
            true,  // credentialsNonExpired
            true,  // accountNonLocked
            authorities
        );
    }

    /**
     * 将role_id映射为Spring Security的角色权限
     * 
     * @param roleId 角色ID (1=Admin, 2=Supervisor, 3=Teacher, 4=Student)
     * @return Spring Security角色字符串
     */
    private String mapRoleIdToAuthority(Integer roleId) {
        if (roleId == null) {
            throw new IllegalArgumentException("角色ID不能为空");
        }
        
        switch (roleId) {
            case 1:
                return "ROLE_ADMIN";
            case 2:
                return "ROLE_SUPERVISOR";
            case 3:
                return "ROLE_TEACHER";
            case 4:
                return "ROLE_STUDENT";
            default:
                throw new IllegalArgumentException("无效的角色ID: " + roleId);
        }
    }
}
