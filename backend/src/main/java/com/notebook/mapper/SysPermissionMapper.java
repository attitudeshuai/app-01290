package com.notebook.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.notebook.entity.SysPermission;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 权限Mapper接口
 */
@Mapper
public interface SysPermissionMapper extends BaseMapper<SysPermission> {

    /**
     * 根据角色ID查询权限列表
     */
    List<SysPermission> selectByRoleId(@Param("roleId") Integer roleId);
    
    /**
     * 根据角色ID查询权限ID列表
     */
    List<Integer> selectPermissionIdsByRoleId(@Param("roleId") Integer roleId);

    /**
     * 根据角色ID查询权限代码列表
     */
    List<String> selectPermissionCodesByRoleId(@Param("roleId") Integer roleId);
}
