package com.notebook.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.notebook.common.Constants;
import com.notebook.dto.UserQueryDTO;
import com.notebook.entity.SysUser;
import com.notebook.exception.BusinessException;
import com.notebook.mapper.SysUserMapper;
import com.notebook.service.UserService;
import com.notebook.util.PasswordUtil;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.List;

/**
 * 用户服务实现类
 */
@Service
public class UserServiceImpl implements UserService {

    private static final Logger log = LoggerFactory.getLogger(UserServiceImpl.class);

    @Autowired
    private SysUserMapper userMapper;

    @Override
    public IPage<SysUser> getUserPage(UserQueryDTO query) {
        Page<SysUser> page = new Page<>(query.getPageNum(), query.getPageSize());
        return userMapper.selectUserPage(page, query);
    }

    @Override
    public SysUser getUserById(Long id) {
        return userMapper.selectUserById(id);
    }

    @Override
    public void addUser(SysUser user) {
        // 检查用户名是否存在
        LambdaQueryWrapper<SysUser> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(SysUser::getUsername, user.getUsername());
        if (userMapper.selectCount(wrapper) > 0) {
            throw new BusinessException("用户名已存在");
        }
        user.setPassword(PasswordUtil.encrypt(user.getPassword()));
        user.setStatus(Constants.UserStatus.NORMAL);
        user.setCreateTime(new Date());
        userMapper.insert(user);
        log.info("新增用户: {}", user.getUsername());
    }

    @Override
    public void updateUser(SysUser user) {
        SysUser existing = userMapper.selectById(user.getId());
        if (existing == null) {
            throw new BusinessException("用户不存在");
        }
        // 如果修改了用户名，检查是否重复
        if (!existing.getUsername().equals(user.getUsername())) {
            LambdaQueryWrapper<SysUser> wrapper = new LambdaQueryWrapper<>();
            wrapper.eq(SysUser::getUsername, user.getUsername());
            if (userMapper.selectCount(wrapper) > 0) {
                throw new BusinessException("用户名已存在");
            }
        }
        user.setUpdateTime(new Date());
        user.setPassword(null); // 不更新密码
        userMapper.updateById(user);
        log.info("更新用户: {}", user.getId());
    }

    @Override
    public void deleteUser(Long id) {
        SysUser user = userMapper.selectById(id);
        if (user == null) {
            throw new BusinessException("用户不存在");
        }
        if (user.getRoleId() == Constants.Role.ADMIN) {
            throw new BusinessException("不能删除管理员账号");
        }
        userMapper.deleteById(id);
        log.info("删除用户: {}", id);
    }

    @Override
    public void auditUser(Long id, Integer status, String reason) {
        SysUser user = userMapper.selectById(id);
        if (user == null) {
            throw new BusinessException("用户不存在");
        }
        user.setStatus(status);
        user.setUpdateTime(new Date());
        userMapper.updateById(user);
        log.info("审核用户: {}, 状态: {}", id, status);
    }

    @Override
    public void resetPassword(Long id, String newPassword) {
        SysUser user = userMapper.selectById(id);
        if (user == null) {
            throw new BusinessException("用户不存在");
        }
        user.setPassword(PasswordUtil.encrypt(newPassword));
        user.setUpdateTime(new Date());
        userMapper.updateById(user);
        log.info("重置用户密码: {}", id);
    }

    @Override
    public List<SysUser> getTeacherList() {
        LambdaQueryWrapper<SysUser> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(SysUser::getRoleId, Constants.Role.TEACHER)
               .eq(SysUser::getStatus, Constants.UserStatus.NORMAL)
               .orderByAsc(SysUser::getId);
        return userMapper.selectList(wrapper);
    }
}
