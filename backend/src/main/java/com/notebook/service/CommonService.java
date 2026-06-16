package com.notebook.service;

import com.notebook.entity.SysClass;
import com.notebook.entity.SysConfig;
import com.notebook.entity.SysDepartment;
import com.notebook.entity.SysRole;

import java.util.List;

/**
 * 公共服务接口
 */
public interface CommonService {

    /**
     * 获取所有角色
     */
    List<SysRole> getAllRoles();

    /**
     * 获取所有院系
     */
    List<SysDepartment> getAllDepartments();

    /**
     * 获取院系下的班级
     */
    List<SysClass> getClassesByDept(Long deptId);

    /**
     * 获取所有班级
     */
    List<SysClass> getAllClasses();

    /**
     * 获取系统配置
     */
    List<SysConfig> getAllConfigs();

    /**
     * 更新系统配置
     */
    void updateConfig(String key, String value);

    /**
     * 获取配置值
     */
    String getConfigValue(String key);

    /**
     * 检查功能是否启用
     * @param featureKey 功能键名
     * @return 是否启用
     */
    boolean isFeatureEnabled(String featureKey);

    /**
     * 获取所有权限列表
     */
    List<com.notebook.entity.SysPermission> getAllPermissions();

    /**
     * 获取角色的权限ID列表
     */
    List<Integer> getRolePermissionIds(Integer roleId);

    /**
     * 为角色分配权限
     */
    void assignPermissions(Integer roleId, List<Integer> permissionIds);

    /**
     * 添加院系
     */
    void addDepartment(SysDepartment department);

    /**
     * 更新院系
     */
    void updateDepartment(SysDepartment department);

    /**
     * 删除院系
     */
    void deleteDepartment(Long id);

    /**
     * 添加班级
     */
    void addClass(SysClass sysClass);

    /**
     * 更新班级
     */
    void updateClass(SysClass sysClass);

    /**
     * 删除班级
     */
    void deleteClass(Long id);

    /**
     * 获取所有专业
     */
    List<com.notebook.entity.SysMajor> getAllMajors();

    /**
     * 根据院系ID获取专业
     */
    List<com.notebook.entity.SysMajor> getMajorsByDept(Long deptId);

    /**
     * 添加专业
     */
    void addMajor(com.notebook.entity.SysMajor major);

    /**
     * 更新专业
     */
    void updateMajor(com.notebook.entity.SysMajor major);

    /**
     * 删除专业
     */
    void deleteMajor(Long id);
}
