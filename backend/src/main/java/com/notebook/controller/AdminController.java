package com.notebook.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.notebook.common.Result;
import com.notebook.dto.UserQueryDTO;
import com.notebook.entity.*;
import com.notebook.mapper.SupervisorFeedbackMapper;
import com.notebook.service.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * 管理员控制器
 */
@RestController
@RequestMapping("/admin")
public class AdminController {

    @Autowired
    private UserService userService;

    @Autowired
    private CourseService courseService;

    @Autowired
    private SysLogService logService;

    @Autowired
    private CommonService commonService;

    @Autowired
    private BackupService backupService;

    @Autowired
    private SupervisorFeedbackMapper feedbackMapper;

    // ==================== 用户管理 ====================

    /**
     * 分页查询用户列表
     */
    @GetMapping("/users")
    public Result<IPage<SysUser>> getUserList(UserQueryDTO query) {
        IPage<SysUser> page = userService.getUserPage(query);
        return Result.success(page);
    }

    /**
     * 获取用户详情
     */
    @GetMapping("/user/{id}")
    public Result<SysUser> getUserById(@PathVariable Long id) {
        SysUser user = userService.getUserById(id);
        return Result.success(user);
    }

    /**
     * 新增用户
     */
    @PostMapping("/user")
    public Result<Void> addUser(@RequestBody SysUser user) {
        userService.addUser(user);
        return Result.success("新增成功", null);
    }

    /**
     * 修改用户
     */
    @PutMapping("/user/{id}")
    public Result<Void> updateUser(@PathVariable Long id, @RequestBody SysUser user) {
        user.setId(id);
        userService.updateUser(user);
        return Result.success("修改成功", null);
    }

    /**
     * 删除用户
     */
    @DeleteMapping("/user/{id}")
    public Result<Void> deleteUser(@PathVariable Long id) {
        userService.deleteUser(id);
        return Result.success("删除成功", null);
    }

    /**
     * 审核用户
     */
    @PutMapping("/user/{id}/audit")
    public Result<Void> auditUser(@PathVariable Long id, 
                                  @RequestParam Integer status,
                                  @RequestParam(required = false) String reason) {
        userService.auditUser(id, status, reason);
        return Result.success("审核完成", null);
    }

    /**
     * 重置密码
     */
    @PutMapping("/user/{id}/password")
    public Result<Void> resetPassword(@PathVariable Long id, @RequestParam String password) {
        userService.resetPassword(id, password);
        return Result.success("密码重置成功", null);
    }

    // ==================== 课程管理 ====================

    /**
     * 分页查询课程列表
     */
    @GetMapping("/courses")
    public Result<IPage<Course>> getCourseList(
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize,
            @RequestParam(required = false) String keyword) {
        IPage<Course> page = courseService.getCoursePage(pageNum, pageSize, keyword, null);
        return Result.success(page);
    }

    /**
     * 新增课程
     */
    @PostMapping("/course")
    public Result<Void> addCourse(@RequestBody Course course) {
        courseService.addCourse(course);
        return Result.success("新增成功", null);
    }

    /**
     * 修改课程
     */
    @PutMapping("/course/{id}")
    public Result<Void> updateCourse(@PathVariable Long id, @RequestBody Course course) {
        course.setId(id);
        courseService.updateCourse(course);
        return Result.success("修改成功", null);
    }

    /**
     * 删除课程
     */
    @DeleteMapping("/course/{id}")
    public Result<Void> deleteCourse(@PathVariable Long id) {
        courseService.deleteCourse(id);
        return Result.success("删除成功", null);
    }

    // ==================== 章节管理 ====================

    /**
     * 获取课程章节
     */
    @GetMapping("/course/{courseId}/chapters")
    public Result<List<Chapter>> getChapters(@PathVariable Long courseId) {
        List<Chapter> chapters = courseService.getChaptersByCourse(courseId);
        return Result.success(chapters);
    }

    /**
     * 新增章节
     */
    @PostMapping("/chapter")
    public Result<Void> addChapter(@RequestBody Chapter chapter) {
        courseService.addChapter(chapter);
        return Result.success("新增成功", null);
    }

    /**
     * 修改章节
     */
    @PutMapping("/chapter/{id}")
    public Result<Void> updateChapter(@PathVariable Long id, @RequestBody Chapter chapter) {
        chapter.setId(id);
        courseService.updateChapter(chapter);
        return Result.success("修改成功", null);
    }

    /**
     * 删除章节
     */
    @DeleteMapping("/chapter/{id}")
    public Result<Void> deleteChapter(@PathVariable Long id) {
        courseService.deleteChapter(id);
        return Result.success("删除成功", null);
    }

    // ==================== 系统日志 ====================

    /**
     * 查询系统日志
     */
    @GetMapping("/logs")
    public Result<IPage<SysLog>> getLogs(
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize,
            @RequestParam(required = false) Integer logType,
            @RequestParam(required = false) String username,
            @RequestParam(required = false) String startTime,
            @RequestParam(required = false) String endTime) {
        IPage<SysLog> page = logService.getLogPage(pageNum, pageSize, logType, username, startTime, endTime);
        return Result.success(page);
    }

    // ==================== 系统配置 ====================

    /**
     * 获取系统配置
     */
    @GetMapping("/configs")
    public Result<List<SysConfig>> getConfigs() {
        List<SysConfig> configs = commonService.getAllConfigs();
        return Result.success(configs);
    }

    /**
     * 更新系统配置
     */
    @PutMapping("/config")
    public Result<Void> updateConfig(@RequestParam String key, @RequestParam String value) {
        commonService.updateConfig(key, value);
        return Result.success("配置更新成功", null);
    }

    // ==================== 数据备份与恢复 ====================

    /**
     * 执行数据备份
     */
    @PostMapping("/backup")
    public Result<String> backup() {
        String filename = backupService.backup();
        return Result.success("备份成功", filename);
    }

    /**
     * 获取备份文件列表
     */
    @GetMapping("/backups")
    public Result<List<Map<String, Object>>> getBackupList() {
        List<Map<String, Object>> list = backupService.getBackupList();
        return Result.success(list);
    }

    /**
     * 恢复数据
     */
    @PostMapping("/restore")
    public Result<Void> restore(@RequestParam String filename) {
        backupService.restore(filename);
        return Result.success("数据恢复成功", null);
    }

    /**
     * 删除备份文件
     */
    @DeleteMapping("/backup/{filename}")
    public Result<Void> deleteBackup(@PathVariable String filename) {
        backupService.deleteBackup(filename);
        return Result.success("删除成功", null);
    }

    /**
     * 清理过期数据
     */
    @PostMapping("/clean")
    public Result<Integer> cleanExpiredData(@RequestParam(defaultValue = "365") Integer days) {
        int count = backupService.cleanExpiredData(days);
        return Result.success("清理完成", count);
    }

    // ==================== 督导反馈管理 ====================

    /**
     * 获取督导反馈列表
     */
    @GetMapping("/feedbacks")
    public Result<IPage<SupervisorFeedback>> getFeedbackList(
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize,
            @RequestParam(required = false) Integer status) {
        Page<SupervisorFeedback> page = new Page<>(pageNum, pageSize);
        IPage<SupervisorFeedback> result = feedbackMapper.selectFeedbackPage(page, null, status);
        return Result.success(result);
    }

    /**
     * 回复督导反馈
     */
    @PutMapping("/feedback/{id}/reply")
    public Result<Void> replyFeedback(@PathVariable Long id, @RequestParam String content) {
        SupervisorFeedback feedback = feedbackMapper.selectById(id);
        if (feedback == null) {
            return Result.error("反馈不存在");
        }
        feedback.setReplyContent(content);
        feedback.setReplyTime(new java.util.Date());
        feedback.setStatus(1);
        feedbackMapper.updateById(feedback);
        return Result.success("回复成功", null);
    }

    // ==================== 权限管理 ====================

    /**
     * 获取所有权限列表（树形结构）
     */
    @GetMapping("/permissions")
    public Result<List<SysPermission>> getAllPermissions() {
        List<SysPermission> permissions = commonService.getAllPermissions();
        return Result.success(permissions);
    }

    /**
     * 获取角色的权限ID列表
     */
    @GetMapping("/role/{roleId}/permissions")
    public Result<List<Integer>> getRolePermissions(@PathVariable Integer roleId) {
        List<Integer> permissionIds = commonService.getRolePermissionIds(roleId);
        return Result.success(permissionIds);
    }

    /**
     * 为角色分配权限
     */
    @PostMapping("/role/{roleId}/permissions")
    public Result<Void> assignPermissions(@PathVariable Integer roleId,
                                         @RequestBody List<Integer> permissionIds) {
        commonService.assignPermissions(roleId, permissionIds);
        return Result.success("权限分配成功", null);
    }

    // ==================== 院系管理 ====================

    /**
     * 获取院系列表
     */
    @GetMapping("/departments")
    public Result<List<SysDepartment>> getDepartmentList() {
        List<SysDepartment> departments = commonService.getAllDepartments();
        return Result.success(departments);
    }

    /**
     * 添加院系
     */
    @PostMapping("/department")
    public Result<Void> addDepartment(@RequestBody SysDepartment department) {
        commonService.addDepartment(department);
        return Result.success("添加成功", null);
    }

    /**
     * 更新院系
     */
    @PutMapping("/department/{id}")
    public Result<Void> updateDepartment(@PathVariable Long id, @RequestBody SysDepartment department) {
        department.setId(id);
        commonService.updateDepartment(department);
        return Result.success("更新成功", null);
    }

    /**
     * 删除院系
     */
    @DeleteMapping("/department/{id}")
    public Result<Void> deleteDepartment(@PathVariable Long id) {
        commonService.deleteDepartment(id);
        return Result.success("删除成功", null);
    }

    // ==================== 班级管理 ====================

    /**
     * 获取班级列表
     */
    @GetMapping("/classes")
    public Result<List<SysClass>> getClassList(@RequestParam(required = false) Long deptId) {
        List<SysClass> classes = deptId != null ? 
            commonService.getClassesByDept(deptId) : commonService.getAllClasses();
        return Result.success(classes);
    }

    /**
     * 添加班级
     */
    @PostMapping("/class")
    public Result<Void> addClass(@RequestBody SysClass sysClass) {
        commonService.addClass(sysClass);
        return Result.success("添加成功", null);
    }

    /**
     * 更新班级
     */
    @PutMapping("/class/{id}")
    public Result<Void> updateClass(@PathVariable Long id, @RequestBody SysClass sysClass) {
        sysClass.setId(id);
        commonService.updateClass(sysClass);
        return Result.success("更新成功", null);
    }

    /**
     * 删除班级
     */
    @DeleteMapping("/class/{id}")
    public Result<Void> deleteClass(@PathVariable Long id) {
        commonService.deleteClass(id);
        return Result.success("删除成功", null);
    }

    // ==================== 专业管理 ====================

    /**
     * 获取专业列表
     */
    @GetMapping("/majors")
    public Result<List<com.notebook.entity.SysMajor>> getMajorList(@RequestParam(required = false) Long deptId) {
        List<com.notebook.entity.SysMajor> majors = commonService.getMajorsByDept(deptId);
        return Result.success("查询成功", majors);
    }

    /**
     * 添加专业
     */
    @PostMapping("/major")
    public Result<Void> addMajor(@RequestBody com.notebook.entity.SysMajor major) {
        commonService.addMajor(major);
        return Result.success("添加成功", null);
    }

    /**
     * 更新专业
     */
    @PutMapping("/major/{id}")
    public Result<Void> updateMajor(@PathVariable Long id, @RequestBody com.notebook.entity.SysMajor major) {
        major.setId(id);
        commonService.updateMajor(major);
        return Result.success("更新成功", null);
    }

    /**
     * 删除专业
     */
    @DeleteMapping("/major/{id}")
    public Result<Void> deleteMajor(@PathVariable Long id) {
        commonService.deleteMajor(id);
        return Result.success("删除成功", null);
    }
}

