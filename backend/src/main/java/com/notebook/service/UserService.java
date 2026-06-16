package com.notebook.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.notebook.dto.UserQueryDTO;
import com.notebook.entity.SysUser;

import java.util.List;

/**
 * 用户服务接口
 */
public interface UserService {

    /**
     * 分页查询用户列表
     */
    IPage<SysUser> getUserPage(UserQueryDTO query);

    /**
     * 根据ID获取用户
     */
    SysUser getUserById(Long id);

    /**
     * 新增用户
     */
    void addUser(SysUser user);

    /**
     * 修改用户
     */
    void updateUser(SysUser user);

    /**
     * 删除用户
     */
    void deleteUser(Long id);

    /**
     * 审核用户(通过/驳回)
     */
    void auditUser(Long id, Integer status, String reason);

    /**
     * 重置密码
     */
    void resetPassword(Long id, String newPassword);

    /**
     * 获取教师列表
     */
    List<SysUser> getTeacherList();
}
