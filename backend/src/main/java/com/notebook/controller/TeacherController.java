package com.notebook.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.notebook.common.Constants;
import com.notebook.common.Result;
import com.notebook.dto.NoteDTO;
import com.notebook.dto.NoteQueryDTO;
import com.notebook.dto.TaskDTO;
import com.notebook.entity.*;
import com.notebook.exception.BusinessException;
import com.notebook.service.*;
import com.notebook.util.UserContext;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 教师控制器
 */
@RestController
@RequestMapping("/teacher")
public class TeacherController {

    @Autowired
    private NoteService noteService;

    @Autowired
    private TaskService taskService;

    @Autowired
    private CourseService courseService;

    @Autowired
    private CommentService commentService;

    @Autowired
    private CommonService commonService;

    // ==================== 笔记管理 ====================

    /**
     * 获取我的笔记列表
     */
    @GetMapping("/notes")
    public Result<IPage<Note>> getMyNotes(NoteQueryDTO query) {
        query.setUserId(UserContext.getCurrentUserId());
        query.setNoteType(Constants.NoteType.TEACHER_NOTE);
        IPage<Note> page = noteService.getNotePage(query);
        return Result.success(page);
    }

    /**
     * 发布笔记
     */
    @PostMapping("/note")
    public Result<Void> publishNote(@RequestBody @Validated NoteDTO dto) {
        dto.setNoteType(Constants.NoteType.TEACHER_NOTE);
        noteService.saveNote(dto, UserContext.getCurrentUserId());
        return Result.success("发布成功", null);
    }

    /**
     * 编辑笔记
     */
    @PutMapping("/note/{id}")
    public Result<Void> updateNote(@PathVariable Long id, @RequestBody @Validated NoteDTO dto) {
        dto.setId(id);
        noteService.updateNote(dto, UserContext.getCurrentUserId());
        return Result.success("更新成功", null);
    }

    /**
     * 删除笔记
     */
    @DeleteMapping("/note/{id}")
    public Result<Void> deleteNote(@PathVariable Long id) {
        noteService.deleteNote(id, UserContext.getCurrentUserId());
        return Result.success("删除成功", null);
    }

    // ==================== 学生笔记管理 ====================

    /**
     * 获取学生笔记列表(本班学生)
     */
    @GetMapping("/student-notes")
    public Result<IPage<Note>> getStudentNotes(NoteQueryDTO query) {
        query.setNoteType(Constants.NoteType.STUDENT_NOTE);
        IPage<Note> page = noteService.getNotePage(query);
        return Result.success(page);
    }

    /**
     * 批阅学生笔记
     */
    @PutMapping("/student-note/{id}/review")
    public Result<Void> reviewStudentNote(@PathVariable Long id,
                                          @RequestParam(required = false) Double score,
                                          @RequestParam(required = false) String comment,
                                          @RequestParam(required = false) Integer isExcellent) {
        noteService.reviewNote(id, score, comment, isExcellent);
        return Result.success("批阅完成", null);
    }

    // ==================== 任务管理 ====================

    /**
     * 获取任务列表
     */
    @GetMapping("/tasks")
    public Result<IPage<Task>> getTasks(
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize,
            @RequestParam(required = false) Long courseId,
            @RequestParam(required = false) Integer status) {
        IPage<Task> page = taskService.getTaskPage(pageNum, pageSize, 
                UserContext.getCurrentUserId(), courseId, status);
        return Result.success(page);
    }

    /**
     * 获取任务详情
     */
    @GetMapping("/task/{id}")
    public Result<Task> getTaskById(@PathVariable Long id) {
        Task task = taskService.getTaskById(id);
        return Result.success(task);
    }

    /**
     * 创建任务
     */
    @PostMapping("/task")
    public Result<Void> createTask(@RequestBody @Validated TaskDTO dto) {
        if (!commonService.isFeatureEnabled("module_task")) {
            throw new BusinessException("任务管理模块已关闭");
        }
        taskService.createTask(dto, UserContext.getCurrentUserId());
        return Result.success("创建成功", null);
    }

    /**
     * 更新任务
     */
    @PutMapping("/task/{id}")
    public Result<Void> updateTask(@PathVariable Long id, @RequestBody @Validated TaskDTO dto) {
        if (!commonService.isFeatureEnabled("module_task")) {
            throw new BusinessException("任务管理模块已关闭");
        }
        dto.setId(id);
        taskService.updateTask(dto, UserContext.getCurrentUserId());
        return Result.success("更新成功", null);
    }

    /**
     * 删除任务
     */
    @DeleteMapping("/task/{id}")
    public Result<Void> deleteTask(@PathVariable Long id) {
        taskService.deleteTask(id, UserContext.getCurrentUserId());
        return Result.success("删除成功", null);
    }

    /**
     * 关闭任务
     */
    @PutMapping("/task/{id}/close")
    public Result<Void> closeTask(@PathVariable Long id) {
        taskService.closeTask(id, UserContext.getCurrentUserId());
        return Result.success("任务已关闭", null);
    }

    /**
     * 查看任务提交情况
     */
    @GetMapping("/task/{id}/submits")
    public Result<IPage<TaskSubmit>> getTaskSubmits(
            @PathVariable Long id,
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize) {
        IPage<TaskSubmit> page = taskService.getTaskSubmits(pageNum, pageSize, id);
        return Result.success(page);
    }

    // ==================== 互动答疑 ====================

    /**
     * 获取学生提问列表
     */
    @GetMapping("/questions")
    public Result<List<Comment>> getQuestions() {
        List<Comment> questions = commentService.getQuestionsByTeacher(UserContext.getCurrentUserId());
        return Result.success(questions);
    }

    /**
     * 回复提问
     */
    @PostMapping("/question/{id}/reply")
    public Result<Void> replyQuestion(@PathVariable Long id, @RequestParam String content) {
        commentService.replyComment(id, content, UserContext.getCurrentUserId());
        return Result.success("回复成功", null);
    }

    // ==================== 课程相关 ====================

    /**
     * 获取我的课程列表
     */
    @GetMapping("/courses")
    public Result<List<Course>> getMyCourses() {
        List<Course> courses = courseService.getTeacherCourses(UserContext.getCurrentUserId());
        return Result.success(courses);
    }

    /**
     * 获取课程章节
     */
    @GetMapping("/course/{courseId}/chapters")
    public Result<List<Chapter>> getChapters(@PathVariable Long courseId) {
        List<Chapter> chapters = courseService.getChaptersByCourse(courseId);
        return Result.success(chapters);
    }
}
