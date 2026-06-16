package com.notebook.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.notebook.dto.UserQueryDTO;
import com.notebook.entity.SysUser;
import org.apache.ibatis.annotations.Param;

/**
 * 用户Mapper接口
 */
public interface SysUserMapper extends BaseMapper<SysUser> {

    /**
     * 分页查询用户列表(带关联信息)
     */
    IPage<SysUser> selectUserPage(Page<SysUser> page, @Param("query") UserQueryDTO query);

    /**
     * 根据ID查询用户详情(带关联信息)
     */
    SysUser selectUserById(@Param("id") Long id);

    /**
     * 统计班级学生数量
     */
    Integer countByClassId(@Param("classId") Long classId);

    /**
     * 根据用户名查询用户
     */
    SysUser selectByUsername(@Param("username") String username);
}
