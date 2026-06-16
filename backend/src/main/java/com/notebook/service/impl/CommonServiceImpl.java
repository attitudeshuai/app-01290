package com.notebook.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.notebook.entity.SysClass;
import com.notebook.entity.SysConfig;
import com.notebook.entity.SysDepartment;
import com.notebook.entity.SysPermission;
import com.notebook.entity.SysRole;
import com.notebook.mapper.SysClassMapper;
import com.notebook.mapper.SysConfigMapper;
import com.notebook.mapper.SysDepartmentMapper;
import com.notebook.mapper.SysPermissionMapper;
import com.notebook.mapper.SysRoleMapper;
import com.notebook.service.CommonService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Date;
import java.util.List;

/**
 * 公共服务实现类
 */
@Service
public class CommonServiceImpl implements CommonService {

    @Autowired
    private SysRoleMapper roleMapper;

    @Autowired
    private SysDepartmentMapper departmentMapper;

    @Autowired
    private SysClassMapper classMapper;

    @Autowired
    private SysConfigMapper configMapper;

    @Autowired
    private SysPermissionMapper permissionMapper;

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @Autowired
    private com.notebook.mapper.SysMajorMapper majorMapper;

    @Override
    public List<SysRole> getAllRoles() {
        LambdaQueryWrapper<SysRole> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(SysRole::getStatus, 1).orderByAsc(SysRole::getId);
        return roleMapper.selectList(wrapper);
    }

    @Override
    public List<SysDepartment> getAllDepartments() {
        LambdaQueryWrapper<SysDepartment> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(SysDepartment::getStatus, 1).orderByAsc(SysDepartment::getSortOrder);
        return departmentMapper.selectList(wrapper);
    }

    @Override
    public List<SysClass> getClassesByDept(Long deptId) {
        return classMapper.selectByDeptId(deptId);
    }

    @Override
    public List<SysClass> getAllClasses() {
        LambdaQueryWrapper<SysClass> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(SysClass::getStatus, 1).orderByAsc(SysClass::getClassCode);
        return classMapper.selectList(wrapper);
    }

    @Override
    public List<SysConfig> getAllConfigs() {
        LambdaQueryWrapper<SysConfig> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(SysConfig::getStatus, 1);
        return configMapper.selectList(wrapper);
    }

    @Override
    public void updateConfig(String key, String value) {
        LambdaUpdateWrapper<SysConfig> wrapper = new LambdaUpdateWrapper<>();
        wrapper.eq(SysConfig::getConfigKey, key)
               .set(SysConfig::getConfigValue, value)
               .set(SysConfig::getUpdateTime, new Date());
        configMapper.update(null, wrapper);
    }

    @Override
    public String getConfigValue(String key) {
        return configMapper.selectValueByKey(key);
    }

    @Override
    public boolean isFeatureEnabled(String featureKey) {
        String value = getConfigValue(featureKey);
        return "1".equals(value) || "true".equalsIgnoreCase(value) || "on".equalsIgnoreCase(value);
    }

    @Override
    public List<SysPermission> getAllPermissions() {
        LambdaQueryWrapper<SysPermission> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(SysPermission::getStatus, 1).orderByAsc(SysPermission::getSortOrder);
        return permissionMapper.selectList(wrapper);
    }

    @Override
    public List<Integer> getRolePermissionIds(Integer roleId) {
        return permissionMapper.selectPermissionIdsByRoleId(roleId);
    }

    @Override
    @Transactional
    public void assignPermissions(Integer roleId, List<Integer> permissionIds) {
        // 删除原有权限
        jdbcTemplate.update("DELETE FROM sys_role_permission WHERE role_id = ?", roleId);
        
        // 插入新权限
        if (permissionIds != null && !permissionIds.isEmpty()) {
            for (Integer permissionId : permissionIds) {
                jdbcTemplate.update(
                    "INSERT INTO sys_role_permission (role_id, permission_id) VALUES (?, ?)",
                    roleId, permissionId
                );
            }
        }
    }

    @Override
    public void addDepartment(SysDepartment department) {
        department.setStatus(1);
        department.setCreateTime(new Date());
        departmentMapper.insert(department);
    }

    @Override
    public void updateDepartment(SysDepartment department) {
        departmentMapper.updateById(department);
    }

    @Override
    public void deleteDepartment(Long id) {
        // 检查是否有班级关联
        LambdaQueryWrapper<SysClass> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(SysClass::getDeptId, id);
        long count = classMapper.selectCount(wrapper);
        if (count > 0) {
            throw new com.notebook.exception.BusinessException("该院系下还有班级，无法删除");
        }
        departmentMapper.deleteById(id);
    }

    @Override
    public void addClass(SysClass sysClass) {
        sysClass.setStatus(1);
        sysClass.setCreateTime(new Date());
        classMapper.insert(sysClass);
    }

    @Override
    public void updateClass(SysClass sysClass) {
        classMapper.updateById(sysClass);
    }

    @Override
    public void deleteClass(Long id) {
        // 检查是否有学生关联
        long count = jdbcTemplate.queryForObject(
            "SELECT COUNT(*) FROM sys_user WHERE class_id = ? AND status != 2",
            Long.class, id
        );
        if (count > 0) {
            throw new com.notebook.exception.BusinessException("该班级下还有学生，无法删除");
        }
        classMapper.deleteById(id);
    }

    @Override
    public List<com.notebook.entity.SysMajor> getAllMajors() {
        return majorMapper.selectAllWithDept();
    }

    @Override
    public List<com.notebook.entity.SysMajor> getMajorsByDept(Long deptId) {
        if (deptId == null) {
            return getAllMajors();
        }
        return majorMapper.selectByDeptId(deptId);
    }

    @Override
    @Transactional
    public void addMajor(com.notebook.entity.SysMajor major) {
        major.setCreateTime(new Date());
        if (major.getStatus() == null) {
            major.setStatus(1);
        }
        if (major.getSortOrder() == null) {
            major.setSortOrder(0);
        }
        majorMapper.insert(major);
    }

    @Override
    @Transactional
    public void updateMajor(com.notebook.entity.SysMajor major) {
        majorMapper.updateById(major);
    }

    @Override
    @Transactional
    public void deleteMajor(Long id) {
        // 检查是否有课程关联
        int count = majorMapper.countCoursesByMajorId(id);
        if (count > 0) {
            throw new com.notebook.exception.BusinessException("该专业下还有课程，无法删除");
        }
        majorMapper.deleteById(id);
    }
}

