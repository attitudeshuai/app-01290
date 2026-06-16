package com.notebook.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.notebook.common.Result;
import com.notebook.dto.NoteQueryDTO;
import com.notebook.entity.Course;
import com.notebook.entity.Note;
import com.notebook.entity.SupervisorFeedback;
import com.notebook.entity.SysUser;
import com.notebook.mapper.SupervisorFeedbackMapper;
import com.notebook.service.CourseService;
import com.notebook.service.NoteService;
import com.notebook.service.UserService;
import com.notebook.util.UserContext;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.Date;
import java.util.List;
import java.util.Map;

/**
 * 督导控制器
 */
@RestController
@RequestMapping("/supervisor")
public class SupervisorController {

    @Autowired
    private NoteService noteService;

    @Autowired
    private SupervisorFeedbackMapper feedbackMapper;

    @Autowired
    private UserService userService;

    @Autowired
    private CourseService courseService;

    /**
     * 查看所有笔记(教师发布的)
     */
    @GetMapping("/notes")
    public Result<IPage<Note>> getAllNotes(NoteQueryDTO query) {
        query.setNoteType(1); // 只查教师笔记
        IPage<Note> page = noteService.getNotePage(query);
        return Result.success(page);
    }

    /**
     * 审核笔记
     */
    @PutMapping("/note/{id}/audit")
    public Result<Void> auditNote(@PathVariable Long id,
                                  @RequestParam Integer auditStatus,
                                  @RequestParam(required = false) String auditRemark) {
        noteService.auditNote(id, auditStatus, auditRemark);
        return Result.success("审核完成", null);
    }

    /**
     * 抽查学生笔记
     */
    @GetMapping("/spot-check")
    public Result<List<Note>> spotCheckNotes(@RequestParam(defaultValue = "10") Integer limit) {
        List<Note> notes = noteService.spotCheckNotes(limit);
        return Result.success(notes);
    }

    /**
     * 统计教师笔记发布频率
     */
    @GetMapping("/statistics/teacher-notes")
    public Result<List<Map<String, Object>>> getTeacherNoteStats(
            @RequestParam Long teacherId,
            @RequestParam(defaultValue = "month") String period) {
        List<Map<String, Object>> stats = noteService.countTeacherNotes(teacherId, period);
        return Result.success(stats);
    }

    /**
     * 统计课程笔记质量分布
     */
    @GetMapping("/statistics/note-quality")
    public Result<List<Map<String, Object>>> getNoteQualityStats(@RequestParam Long courseId) {
        List<Map<String, Object>> stats = noteService.countNoteQuality(courseId);
        return Result.success(stats);
    }

    /**
     * 获取概览统计
     */
    @GetMapping("/statistics/overview")
    public Result<Map<String, Object>> getOverviewStats() {
        Map<String, Object> stats = noteService.getOverviewStats();
        return Result.success(stats);
    }

    /**
     * 获取笔记发布趋势（近30天）
     */
    @GetMapping("/statistics/trend")
    public Result<List<Map<String, Object>>> getNoteTrend() {
        List<Map<String, Object>> trend = noteService.getNoteTrend();
        return Result.success(trend);
    }

    /**
     * 提交反馈建议
     */
    @PostMapping("/feedback")
    public Result<Void> submitFeedback(@RequestBody SupervisorFeedback feedback) {
        feedback.setSupervisorId(UserContext.getCurrentUserId());
        feedback.setStatus(0);
        feedback.setCreateTime(new Date());
        feedbackMapper.insert(feedback);
        return Result.success("反馈提交成功", null);
    }

    /**
     * 查看我的反馈列表
     */
    @GetMapping("/feedbacks")
    public Result<IPage<SupervisorFeedback>> getMyFeedbacks(
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize,
            @RequestParam(required = false) Integer status) {
        Page<SupervisorFeedback> page = new Page<>(pageNum, pageSize);
        IPage<SupervisorFeedback> result = feedbackMapper.selectFeedbackPage(page, 
                UserContext.getCurrentUserId(), status);
        return Result.success(result);
    }

    /**
     * 获取教师列表（用于统计筛选）
     */
    @GetMapping("/teachers")
    public Result<List<SysUser>> getTeachers() {
        List<SysUser> teachers = userService.getTeacherList();
        return Result.success(teachers);
    }

    /**
     * 获取课程列表（用于统计筛选）
     */
    @GetMapping("/courses")
    public Result<List<Course>> getCourses() {
        List<Course> courses = courseService.getAllCourses();
        return Result.success(courses);
    }
}
